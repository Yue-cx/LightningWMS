package com.lightningwms.modules.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.entity.WhArea;
import com.lightningwms.modules.inventory.entity.WhLocation;
import com.lightningwms.modules.inventory.mapper.InvStockMapper;
import com.lightningwms.modules.inventory.mapper.WhAreaMapper;
import com.lightningwms.modules.inventory.mapper.WhLocationMapper;
import com.lightningwms.modules.product.entity.ProdCategory;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.dto.CategorySaveDTO;
import com.lightningwms.modules.product.dto.ProductSaveDTO;
import com.lightningwms.modules.product.mapper.ProdCategoryMapper;
import com.lightningwms.modules.product.mapper.ProdProductMapper;
import com.lightningwms.modules.product.service.ProductService;
import com.lightningwms.modules.product.vo.CategoryDetailVO;
import com.lightningwms.modules.product.vo.CategoryListVO;
import com.lightningwms.modules.product.vo.CategoryOptionVO;
import com.lightningwms.modules.product.vo.ProductDetailVO;
import com.lightningwms.modules.product.vo.ProductExportVO;
import com.lightningwms.modules.product.vo.ProductListVO;
import com.lightningwms.modules.product.vo.ProductOptionVO;
import com.lightningwms.modules.product.vo.ProductStockSummaryVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl extends ServiceImpl<ProdProductMapper, ProdProduct> implements ProductService {

    private final ProdCategoryMapper prodCategoryMapper;
    private final InvStockMapper invStockMapper;
    private final WhAreaMapper whAreaMapper;
    private final WhLocationMapper whLocationMapper;

    public ProductServiceImpl(
        ProdCategoryMapper prodCategoryMapper,
        InvStockMapper invStockMapper,
        WhAreaMapper whAreaMapper,
        WhLocationMapper whLocationMapper
    ) {
        this.prodCategoryMapper = prodCategoryMapper;
        this.invStockMapper = invStockMapper;
        this.whAreaMapper = whAreaMapper;
        this.whLocationMapper = whLocationMapper;
    }

    @Override
    public PageResponse<CategoryListVO> pageCategories(long current, long size, String categoryCode, String categoryName, Integer status) {
        Page<ProdCategory> page = prodCategoryMapper.selectPage(
            new Page<>(current, size),
            buildCategoryQueryWrapper(categoryCode, categoryName, status)
        );
        return new PageResponse<>(
            page.getRecords().stream()
                .map(this::toCategoryListVO)
                .toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public java.util.List<CategoryListVO> listCategoriesForExport(String categoryCode, String categoryName, Integer status) {
        return prodCategoryMapper.selectList(buildCategoryQueryWrapper(categoryCode, categoryName, status)).stream()
            .map(this::toCategoryListVO)
            .toList();
    }

    @Override
    public CategoryDetailVO getCategoryDetail(Long categoryId) {
        ProdCategory category = prodCategoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException(30006, "商品分类不存在");
        }
        return new CategoryDetailVO(
            category.getId(),
            category.getCategoryCode(),
            category.getCategoryName(),
            category.getStatus(),
            category.getRemark()
        );
    }

    @Override
    public void createCategory(CategorySaveDTO dto) {
        validateCategoryNameUnique(dto.getCategoryName(), null);

        ProdCategory category = new ProdCategory();
        category.setCategoryCode(generateCategoryCode());
        applyCategoryChanges(category, dto, true);
        prodCategoryMapper.insert(category);
    }

    @Override
    public void updateCategory(Long categoryId, CategorySaveDTO dto) {
        ProdCategory category = prodCategoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException(30006, "商品分类不存在");
        }
        validateCategoryNameUnique(dto.getCategoryName(), categoryId);
        applyCategoryChanges(category, dto, false);
        prodCategoryMapper.updateById(category);
    }

    @Override
    public void updateCategoryStatus(Long categoryId, Integer status) {
        ProdCategory category = prodCategoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException(30006, "商品分类不存在");
        }
        if (status != null && status == 0) {
            validateCategoryDisableAllowed(categoryId);
        }
        category.setStatus(status);
        prodCategoryMapper.updateById(category);
    }

    @Override
    public PageResponse<ProductListVO> pageProducts(
        long current,
        long size,
        String skuCode,
        String productName,
        Long categoryId,
        Integer status,
        BigDecimal minSalePrice,
        BigDecimal maxSalePrice
    ) {
        LambdaQueryWrapper<ProdProduct> wrapper = buildProductQueryWrapper(
            skuCode,
            productName,
            categoryId,
            status,
            minSalePrice,
            maxSalePrice
        );

        Page<ProdProduct> page = page(new Page<>(current, size), wrapper);
        Map<Long, String> categoryMap = buildCategoryMap(page.getRecords());

        return new PageResponse<>(
            page.getRecords().stream()
                .map(product -> toProductListVO(product, categoryMap))
                .toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public java.util.List<ProductExportVO> listProductsForExport(
        String skuCode,
        String productName,
        Long categoryId,
        Integer status,
        BigDecimal minSalePrice,
        BigDecimal maxSalePrice
    ) {
        java.util.List<ProdProduct> products = list(
            buildProductQueryWrapper(skuCode, productName, categoryId, status, minSalePrice, maxSalePrice)
        );
        Map<Long, String> categoryMap = buildCategoryMap(products);
        return products.stream()
            .map(product -> toProductExportVO(product, categoryMap))
            .toList();
    }

    @Override
    public ProductStockSummaryVO getProductStockSummary(Long productId) {
        ProdProduct product = getById(productId);
        if (product == null) {
            return null;
        }

        var stocks = invStockMapper.selectList(
            Wrappers.<InvStock>lambdaQuery().eq(InvStock::getProductId, productId)
        );

        BigDecimal totalOnHand = stocks.stream()
            .map(InvStock::getQtyOnHand)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalLocked = stocks.stream()
            .map(InvStock::getQtyLocked)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalAvailable = stocks.stream()
            .map(InvStock::getQtyAvailable)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ProductStockSummaryVO(productId, product.getProductName(), totalOnHand, totalLocked, totalAvailable);
    }

    @Override
    public ProductDetailVO getProductDetail(Long productId) {
        ProdProduct product = getById(productId);
        if (product == null) {
            throw new BusinessException(30001, "商品不存在");
        }
        return new ProductDetailVO(
            product.getId(),
            product.getSkuCode(),
            product.getProductName(),
            product.getShortName(),
            product.getImageUrl(),
            product.getCategoryId(),
            product.getSpec(),
            product.getUnit(),
            product.getShelfLifeDays(),
            product.getPurchasePrice(),
            product.getSalePrice(),
            product.getStatus(),
            product.getRemark()
        );
    }

    @Override
    public void createProduct(ProductSaveDTO dto) {
        validateCategory(dto.getCategoryId());

        ProdProduct product = new ProdProduct();
        product.setSkuCode(generateProductSkuCode());
        applyProductChanges(product, dto, true);
        save(product);
    }

    @Override
    public void updateProduct(Long productId, ProductSaveDTO dto) {
        ProdProduct product = getById(productId);
        if (product == null) {
            throw new BusinessException(30001, "商品不存在");
        }
        validateCategory(dto.getCategoryId());

        applyProductChanges(product, dto, false);
        updateById(product);
    }

    @Override
    public void updateStatus(Long productId, Integer status) {
        ProdProduct product = getById(productId);
        if (product == null) {
            throw new BusinessException(30001, "商品不存在");
        }
        product.setStatus(status);
        updateById(product);
    }

    @Override
    public java.util.List<CategoryOptionVO> listCategoryOptions() {
        return prodCategoryMapper.selectList(
            Wrappers.<ProdCategory>lambdaQuery()
                .eq(ProdCategory::getStatus, 1)
                .orderByAsc(ProdCategory::getCreateTime)
                .orderByAsc(ProdCategory::getId)
        ).stream().map(category -> new CategoryOptionVO(
            category.getId(),
            category.getCategoryCode(),
            category.getCategoryName()
        )).toList();
    }

    @Override
    public java.util.List<ProductOptionVO> listProductOptions() {
        java.util.List<ProdProduct> products = list(
            Wrappers.<ProdProduct>lambdaQuery()
                .eq(ProdProduct::getStatus, 1)
                .orderByAsc(ProdProduct::getId)
        );
        Map<Long, String> categoryMap = buildCategoryMap(products);
        return products.stream().map(item -> new ProductOptionVO(
            item.getId(),
            item.getSkuCode(),
            item.getProductName(),
            item.getCategoryId(),
            categoryMap.getOrDefault(item.getCategoryId(), ""),
            item.getUnit(),
            item.getPurchasePrice(),
            item.getSalePrice()
        )).toList();
    }

    private Map<Long, String> buildCategoryMap(java.util.List<ProdProduct> products) {
        if (products.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Long> categoryIds = products.stream()
            .map(ProdProduct::getCategoryId)
            .filter(java.util.Objects::nonNull)
            .collect(Collectors.toSet());
        if (categoryIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return prodCategoryMapper.selectBatchIds(categoryIds).stream()
            .collect(Collectors.toMap(ProdCategory::getId, ProdCategory::getCategoryName));
    }

    private LambdaQueryWrapper<ProdCategory> buildCategoryQueryWrapper(String categoryCode, String categoryName, Integer status) {
        LambdaQueryWrapper<ProdCategory> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.hasText(categoryCode), ProdCategory::getCategoryCode, normalizeText(categoryCode));
        wrapper.like(StringUtils.hasText(categoryName), ProdCategory::getCategoryName, normalizeText(categoryName));
        wrapper.eq(status != null, ProdCategory::getStatus, status);
        wrapper.orderByAsc(ProdCategory::getCreateTime).orderByAsc(ProdCategory::getId);
        return wrapper;
    }

    private LambdaQueryWrapper<ProdProduct> buildProductQueryWrapper(
        String skuCode,
        String productName,
        Long categoryId,
        Integer status,
        BigDecimal minSalePrice,
        BigDecimal maxSalePrice
    ) {
        LambdaQueryWrapper<ProdProduct> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.hasText(skuCode), ProdProduct::getSkuCode, normalizeText(skuCode));
        wrapper.like(StringUtils.hasText(productName), ProdProduct::getProductName, normalizeText(productName));
        wrapper.eq(categoryId != null, ProdProduct::getCategoryId, categoryId);
        wrapper.eq(status != null, ProdProduct::getStatus, status);
        wrapper.ge(minSalePrice != null, ProdProduct::getSalePrice, minSalePrice);
        wrapper.le(maxSalePrice != null, ProdProduct::getSalePrice, maxSalePrice);
        wrapper.orderByAsc(ProdProduct::getSkuCode).orderByAsc(ProdProduct::getId);
        return wrapper;
    }

    private CategoryListVO toCategoryListVO(ProdCategory category) {
        return new CategoryListVO(
            category.getId(),
            category.getCategoryCode(),
            category.getCategoryName(),
            category.getStatus(),
            category.getStatus() != null && category.getStatus() == 1 ? "启用" : "停用",
            category.getRemark()
        );
    }

    private ProductListVO toProductListVO(ProdProduct product, Map<Long, String> categoryMap) {
        return new ProductListVO(
            product.getId(),
            product.getSkuCode(),
            product.getProductName(),
            product.getImageUrl(),
            categoryMap.getOrDefault(product.getCategoryId(), ""),
            product.getUnit(),
            product.getSalePrice(),
            product.getStatus(),
            translateProductStatus(product.getStatus())
        );
    }

    private ProductExportVO toProductExportVO(ProdProduct product, Map<Long, String> categoryMap) {
        return new ProductExportVO(
            product.getSkuCode(),
            product.getProductName(),
            product.getShortName(),
            categoryMap.getOrDefault(product.getCategoryId(), ""),
            product.getSpec(),
            product.getUnit(),
            product.getPurchasePrice(),
            product.getSalePrice(),
            product.getShelfLifeDays(),
            translateProductStatus(product.getStatus()),
            normalizeText(product.getRemark())
        );
    }

    private void validateCategory(Long categoryId) {
        ProdCategory category = prodCategoryMapper.selectById(categoryId);
        if (category == null || category.getStatus() == null || category.getStatus() != 1) {
            throw new BusinessException(30002, "商品分类不存在或已停用");
        }
    }

    private void validateCategoryNameUnique(String categoryName, Long excludedId) {
        if (!StringUtils.hasText(categoryName)) {
            throw new BusinessException(30009, "商品分类名称不能为空");
        }
        LambdaQueryWrapper<ProdCategory> wrapper = Wrappers.<ProdCategory>lambdaQuery()
            .eq(ProdCategory::getCategoryName, categoryName.trim());
        if (excludedId != null) {
            wrapper.ne(ProdCategory::getId, excludedId);
        }
        Long count = prodCategoryMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException(30010, "商品分类名称已存在");
        }
    }

    private void validateCategoryDisableAllowed(Long categoryId) {
        Long productCount = count(Wrappers.<ProdProduct>lambdaQuery().eq(ProdProduct::getCategoryId, categoryId));
        if (productCount != null && productCount > 0) {
            throw new BusinessException(30011, "当前分类已被商品使用，不能直接停用");
        }
        Long areaCount = whAreaMapper.selectCount(Wrappers.<WhArea>lambdaQuery().eq(WhArea::getCategoryId, categoryId));
        if (areaCount != null && areaCount > 0) {
            throw new BusinessException(30012, "当前分类已被仓库分区使用，不能直接停用");
        }
        Long locationCount = whLocationMapper.selectCount(Wrappers.<WhLocation>lambdaQuery().eq(WhLocation::getCategoryId, categoryId));
        if (locationCount != null && locationCount > 0) {
            throw new BusinessException(30013, "当前分类已被库位使用，不能直接停用");
        }
    }

    private void applyProductChanges(ProdProduct product, ProductSaveDTO dto, boolean creating) {
        if (creating && !StringUtils.hasText(product.getSkuCode())) {
            product.setSkuCode(generateProductSkuCode());
        }
        product.setProductName(dto.getProductName().trim());
        product.setShortName(normalizeText(dto.getShortName()));
        product.setImageUrl(normalizeText(dto.getImageUrl()));
        product.setCategoryId(dto.getCategoryId());
        product.setSpec(normalizeText(dto.getSpec()));
        product.setUnit(dto.getUnit().trim());
        product.setShelfLifeDays(dto.getShelfLifeDays() == null ? 0 : dto.getShelfLifeDays());
        product.setPurchasePrice(dto.getPurchasePrice() == null ? BigDecimal.ZERO : dto.getPurchasePrice());
        product.setSalePrice(dto.getSalePrice());
        product.setStatus(dto.getStatus() == null ? (creating ? 1 : product.getStatus()) : dto.getStatus());
        product.setRemark(normalizeText(dto.getRemark()));
    }

    private void applyCategoryChanges(ProdCategory category, CategorySaveDTO dto, boolean creating) {
        category.setParentId(0L);
        if (creating && !StringUtils.hasText(category.getCategoryCode())) {
            category.setCategoryCode(generateCategoryCode());
        }
        category.setCategoryName(dto.getCategoryName().trim());
        category.setStatus(dto.getStatus() == null ? (creating ? 1 : category.getStatus()) : dto.getStatus());
        category.setRemark(normalizeText(dto.getRemark()));
    }

    private String generateCategoryCode() {
        java.util.List<ProdCategory> categories = prodCategoryMapper.selectList(
            Wrappers.<ProdCategory>lambdaQuery()
                .select(ProdCategory::getCategoryCode)
        );
        int nextNumber = categories.stream()
            .map(ProdCategory::getCategoryCode)
            .filter(StringUtils::hasText)
            .map(code -> code.replace("CAT", ""))
            .filter(code -> code.matches("\\d+"))
            .map(Integer::parseInt)
            .max(Comparator.naturalOrder())
            .orElse(10000) + 1;
        return "CAT" + nextNumber;
    }

    private String generateProductSkuCode() {
        java.util.List<ProdProduct> products = list(
            Wrappers.<ProdProduct>lambdaQuery()
                .select(ProdProduct::getSkuCode)
        );
        int nextNumber = products.stream()
            .map(ProdProduct::getSkuCode)
            .filter(StringUtils::hasText)
            .map(code -> code.replace("SKU", ""))
            .filter(code -> code.matches("\\d+"))
            .map(Integer::parseInt)
            .max(Comparator.naturalOrder())
            .orElse(10000) + 1;
        return "SKU" + nextNumber;
    }

    private String translateProductStatus(Integer status) {
        return status != null && status == 1 ? "上架" : "下架";
    }

    private String normalizeText(String text) {
        return StringUtils.hasText(text) ? text.trim() : null;
    }
}
