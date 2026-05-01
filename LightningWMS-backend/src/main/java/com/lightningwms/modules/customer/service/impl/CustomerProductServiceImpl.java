package com.lightningwms.modules.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.customer.service.CustomerProductService;
import com.lightningwms.modules.customer.vo.CustomerCategoryVO;
import com.lightningwms.modules.customer.vo.CustomerProductDetailVO;
import com.lightningwms.modules.customer.vo.CustomerProductListVO;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.mapper.InvStockMapper;
import com.lightningwms.modules.product.entity.ProdCategory;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.mapper.ProdCategoryMapper;
import com.lightningwms.modules.product.mapper.ProdProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CustomerProductServiceImpl implements CustomerProductService {

    private final ProdCategoryMapper prodCategoryMapper;
    private final ProdProductMapper prodProductMapper;
    private final InvStockMapper invStockMapper;

    public CustomerProductServiceImpl(
        ProdCategoryMapper prodCategoryMapper,
        ProdProductMapper prodProductMapper,
        InvStockMapper invStockMapper
    ) {
        this.prodCategoryMapper = prodCategoryMapper;
        this.prodProductMapper = prodProductMapper;
        this.invStockMapper = invStockMapper;
    }

    @Override
    public List<CustomerCategoryVO> listCategories() {
        return prodCategoryMapper.selectList(
            Wrappers.<ProdCategory>lambdaQuery()
                .eq(ProdCategory::getStatus, 1)
                .orderByAsc(ProdCategory::getCreateTime)
                .orderByAsc(ProdCategory::getId)
        ).stream().map(item -> new CustomerCategoryVO(
            item.getId(),
            item.getCategoryCode(),
            item.getCategoryName()
        )).toList();
    }

    @Override
    public PageResponse<CustomerProductListVO> pageProducts(long current, long size, Long categoryId, String keyword, Long warehouseId) {
        Page<ProdProduct> page = new Page<>(current, size);
        Set<Long> availableProductIds = listAvailableProductIds(warehouseId);
        if (availableProductIds != null && availableProductIds.isEmpty()) {
            return new PageResponse<>(List.of(), 0, current, size);
        }
        LambdaQueryWrapper<ProdProduct> wrapper = Wrappers.<ProdProduct>lambdaQuery()
            .eq(ProdProduct::getStatus, 1)
            .in(availableProductIds != null, ProdProduct::getId, availableProductIds)
            .eq(categoryId != null, ProdProduct::getCategoryId, categoryId)
            .and(StringUtils.hasText(keyword), query -> query
                .like(ProdProduct::getProductName, keyword.trim())
                .or()
                .like(ProdProduct::getSkuCode, keyword.trim())
                .or()
                .like(ProdProduct::getShortName, keyword.trim())
            )
            .orderByAsc(ProdProduct::getSkuCode)
            .orderByAsc(ProdProduct::getId);
        Page<ProdProduct> result = prodProductMapper.selectPage(page, wrapper);
        Map<Long, ProdCategory> categoryMap = buildCategoryMap(result.getRecords());
        Map<Long, BigDecimal> availableMap = buildAvailableMap(
            result.getRecords().stream().map(ProdProduct::getId).collect(Collectors.toSet()),
            warehouseId
        );

        return new PageResponse<>(
            result.getRecords().stream()
                .filter(product -> isCategoryVisible(product.getCategoryId(), categoryMap))
                .map(product -> toCustomerProductListVO(product, categoryMap, availableMap))
                .toList(),
            result.getTotal(),
            result.getCurrent(),
            result.getSize()
        );
    }

    @Override
    public CustomerProductDetailVO getProductDetail(Long id, Long warehouseId) {
        ProdProduct product = prodProductMapper.selectById(id);
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException(12001, "商品不存在或已下架");
        }
        ProdCategory category = product.getCategoryId() == null ? null : prodCategoryMapper.selectById(product.getCategoryId());
        if (category != null && (category.getStatus() == null || category.getStatus() != 1)) {
            throw new BusinessException(12001, "商品不存在或已下架");
        }
        BigDecimal availableQty = buildAvailableMap(Set.of(product.getId()), warehouseId).getOrDefault(product.getId(), BigDecimal.ZERO);
        return new CustomerProductDetailVO(
            product.getId(),
            product.getSkuCode(),
            product.getProductName(),
            product.getShortName(),
            product.getImageUrl(),
            product.getCategoryId(),
            category == null ? "" : category.getCategoryName(),
            product.getSpec(),
            product.getUnit(),
            product.getShelfLifeDays(),
            product.getSalePrice(),
            availableQty,
            product.getRemark()
        );
    }

    private CustomerProductListVO toCustomerProductListVO(
        ProdProduct product,
        Map<Long, ProdCategory> categoryMap,
        Map<Long, BigDecimal> availableMap
    ) {
        ProdCategory category = categoryMap.get(product.getCategoryId());
        return new CustomerProductListVO(
            product.getId(),
            product.getSkuCode(),
            product.getProductName(),
            product.getImageUrl(),
            product.getCategoryId(),
            category == null ? "" : category.getCategoryName(),
            product.getSpec(),
            product.getUnit(),
            product.getSalePrice(),
            availableMap.getOrDefault(product.getId(), BigDecimal.ZERO)
        );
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

    private Set<Long> listAvailableProductIds(Long warehouseId) {
        if (warehouseId == null) {
            return null;
        }
        return invStockMapper.selectList(
            Wrappers.<InvStock>lambdaQuery()
                .eq(InvStock::getWarehouseId, warehouseId)
                .gt(InvStock::getQtyAvailable, BigDecimal.ZERO)
        ).stream()
            .map(InvStock::getProductId)
            .filter(java.util.Objects::nonNull)
            .collect(Collectors.toSet());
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

    private boolean isCategoryVisible(Long categoryId, Map<Long, ProdCategory> categoryMap) {
        if (categoryId == null) {
            return true;
        }
        ProdCategory category = categoryMap.get(categoryId);
        return category == null || (category.getStatus() != null && category.getStatus() == 1);
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
