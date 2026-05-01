package com.lightningwms.modules.customer.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.modules.customer.entity.CustCartItem;
import com.lightningwms.modules.customer.mapper.CustCartItemMapper;
import com.lightningwms.modules.customer.service.CustomerCartService;
import com.lightningwms.modules.customer.vo.CustomerCartItemVO;
import com.lightningwms.modules.customer.vo.CustomerCartSummaryVO;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.mapper.InvStockMapper;
import com.lightningwms.modules.product.entity.ProdCategory;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.mapper.ProdCategoryMapper;
import com.lightningwms.modules.product.mapper.ProdProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CustomerCartServiceImpl implements CustomerCartService {

    private final CustCartItemMapper custCartItemMapper;
    private final ProdProductMapper prodProductMapper;
    private final ProdCategoryMapper prodCategoryMapper;
    private final InvStockMapper invStockMapper;

    public CustomerCartServiceImpl(
        CustCartItemMapper custCartItemMapper,
        ProdProductMapper prodProductMapper,
        ProdCategoryMapper prodCategoryMapper,
        InvStockMapper invStockMapper
    ) {
        this.custCartItemMapper = custCartItemMapper;
        this.prodProductMapper = prodProductMapper;
        this.prodCategoryMapper = prodCategoryMapper;
        this.invStockMapper = invStockMapper;
    }

    @Override
    public CustomerCartSummaryVO getCartSummary(Long userId, Long warehouseId) {
        List<CustCartItem> cartItems = custCartItemMapper.selectList(
            Wrappers.<CustCartItem>lambdaQuery()
                .eq(CustCartItem::getUserId, userId)
                .orderByDesc(CustCartItem::getUpdateTime)
                .orderByDesc(CustCartItem::getId)
        );
        if (cartItems.isEmpty()) {
            return new CustomerCartSummaryVO(List.of(), BigDecimal.ZERO, BigDecimal.ZERO);
        }
        Map<Long, ProdProduct> productMap = prodProductMapper.selectBatchIds(
            cartItems.stream().map(CustCartItem::getProductId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(ProdProduct::getId, Function.identity()));
        Map<Long, ProdCategory> categoryMap = buildCategoryMap(productMap.values().stream().toList());
        Map<Long, BigDecimal> availableMap = buildAvailableMap(productMap.keySet(), warehouseId);

        List<CustomerCartItemVO> items = cartItems.stream()
            .filter(item -> productMap.containsKey(item.getProductId()))
            .map(item -> toCartItemVO(item, productMap, categoryMap, availableMap))
            .toList();
        BigDecimal totalQty = items.stream().map(CustomerCartItemVO::getQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalAmount = items.stream().map(CustomerCartItemVO::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CustomerCartSummaryVO(items, totalQty, totalAmount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addItem(Long userId, Long productId, BigDecimal quantity, Long warehouseId) {
        ProdProduct product = validateProduct(productId);
        validateAvailableQuantity(productId, quantity, warehouseId);

        CustCartItem existing = custCartItemMapper.selectAnyByUserAndProduct(userId, productId);
        if (existing != null) {
            BigDecimal currentQuantity = isDeleted(existing) ? BigDecimal.ZERO : safe(existing.getQuantity());
            BigDecimal nextQuantity = currentQuantity.add(safe(quantity));
            validateAvailableQuantity(productId, nextQuantity, warehouseId);
            custCartItemMapper.restoreOrUpdateQuantity(existing.getId(), nextQuantity);
            return;
        }

        CustCartItem item = new CustCartItem();
        item.setUserId(userId);
        item.setProductId(product.getId());
        item.setQuantity(quantity);
        custCartItemMapper.insert(item);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateItem(Long userId, Long cartItemId, BigDecimal quantity, Long warehouseId) {
        CustCartItem item = requireCartItem(userId, cartItemId);
        validateProduct(item.getProductId());
        validateAvailableQuantity(item.getProductId(), quantity, warehouseId);
        item.setQuantity(quantity);
        custCartItemMapper.updateById(item);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeItem(Long userId, Long cartItemId) {
        CustCartItem item = requireCartItem(userId, cartItemId);
        custCartItemMapper.physicalDeleteByIdAndUser(item.getId(), userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCart(Long userId) {
        custCartItemMapper.physicalDeleteByUser(userId);
    }

    private CustomerCartItemVO toCartItemVO(
        CustCartItem item,
        Map<Long, ProdProduct> productMap,
        Map<Long, ProdCategory> categoryMap,
        Map<Long, BigDecimal> availableMap
    ) {
        ProdProduct product = productMap.get(item.getProductId());
        ProdCategory category = product == null ? null : categoryMap.get(product.getCategoryId());
        BigDecimal quantity = safe(item.getQuantity());
        BigDecimal salePrice = product == null ? BigDecimal.ZERO : safe(product.getSalePrice());
        return new CustomerCartItemVO(
            item.getId(),
            item.getProductId(),
            product == null ? "" : product.getProductName(),
            product == null ? "" : product.getImageUrl(),
            category == null ? "" : category.getCategoryName(),
            product == null ? "" : product.getSpec(),
            product == null ? "" : product.getUnit(),
            salePrice,
            quantity,
            availableMap.getOrDefault(item.getProductId(), BigDecimal.ZERO),
            salePrice.multiply(quantity)
        );
    }

    private CustCartItem requireCartItem(Long userId, Long cartItemId) {
        CustCartItem item = custCartItemMapper.selectOne(
            Wrappers.<CustCartItem>lambdaQuery()
                .eq(CustCartItem::getId, cartItemId)
                .eq(CustCartItem::getUserId, userId)
                .last("limit 1")
        );
        if (item == null) {
            throw new BusinessException(13001, "购物车商品不存在");
        }
        return item;
    }

    private ProdProduct validateProduct(Long productId) {
        ProdProduct product = prodProductMapper.selectById(productId);
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException(13002, "商品不存在或已下架");
        }
        return product;
    }

    private void validateAvailableQuantity(Long productId, BigDecimal quantity, Long warehouseId) {
        BigDecimal availableQty = buildAvailableMap(Set.of(productId), warehouseId).getOrDefault(productId, BigDecimal.ZERO);
        if (availableQty.compareTo(safe(quantity)) < 0) {
            throw new BusinessException(13003, "商品库存不足");
        }
    }

    private Map<Long, ProdCategory> buildCategoryMap(List<ProdProduct> products) {
        Set<Long> categoryIds = products == null
            ? Collections.emptySet()
            : products.stream()
                .map(ProdProduct::getCategoryId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
        if (categoryIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return prodCategoryMapper.selectBatchIds(categoryIds).stream()
            .collect(Collectors.toMap(ProdCategory::getId, Function.identity()));
    }

    private Map<Long, BigDecimal> buildAvailableMap(Set<Long> productIds, Long warehouseId) {
        if (productIds == null || productIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return invStockMapper.selectList(
            Wrappers.<InvStock>lambdaQuery()
                .in(InvStock::getProductId, productIds)
                .eq(warehouseId != null, InvStock::getWarehouseId, warehouseId)
        ).stream().collect(Collectors.groupingBy(
            InvStock::getProductId,
            Collectors.reducing(BigDecimal.ZERO, item -> safe(item.getQtyAvailable()), BigDecimal::add)
        ));
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private boolean isDeleted(CustCartItem item) {
        return item != null && item.getDeleted() != null && item.getDeleted() != 0;
    }
}
