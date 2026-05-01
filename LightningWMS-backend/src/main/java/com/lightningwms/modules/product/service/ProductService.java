package com.lightningwms.modules.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.product.dto.CategorySaveDTO;
import com.lightningwms.modules.product.dto.ProductSaveDTO;
import com.lightningwms.modules.product.entity.ProdProduct;
import com.lightningwms.modules.product.vo.CategoryDetailVO;
import com.lightningwms.modules.product.vo.CategoryListVO;
import com.lightningwms.modules.product.vo.CategoryOptionVO;
import com.lightningwms.modules.product.vo.ProductDetailVO;
import com.lightningwms.modules.product.vo.ProductExportVO;
import com.lightningwms.modules.product.vo.ProductListVO;
import com.lightningwms.modules.product.vo.ProductOptionVO;
import com.lightningwms.modules.product.vo.ProductStockSummaryVO;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService extends IService<ProdProduct> {

    PageResponse<CategoryListVO> pageCategories(long current, long size, String categoryCode, String categoryName, Integer status);

    List<CategoryListVO> listCategoriesForExport(String categoryCode, String categoryName, Integer status);

    CategoryDetailVO getCategoryDetail(Long categoryId);

    void createCategory(CategorySaveDTO dto);

    void updateCategory(Long categoryId, CategorySaveDTO dto);

    void updateCategoryStatus(Long categoryId, Integer status);

    PageResponse<ProductListVO> pageProducts(
        long current,
        long size,
        String skuCode,
        String productName,
        Long categoryId,
        Integer status,
        BigDecimal minSalePrice,
        BigDecimal maxSalePrice
    );

    List<ProductExportVO> listProductsForExport(
        String skuCode,
        String productName,
        Long categoryId,
        Integer status,
        BigDecimal minSalePrice,
        BigDecimal maxSalePrice
    );

    ProductStockSummaryVO getProductStockSummary(Long productId);

    ProductDetailVO getProductDetail(Long productId);

    void createProduct(ProductSaveDTO dto);

    void updateProduct(Long productId, ProductSaveDTO dto);

    void updateStatus(Long productId, Integer status);

    List<CategoryOptionVO> listCategoryOptions();

    List<ProductOptionVO> listProductOptions();
}
