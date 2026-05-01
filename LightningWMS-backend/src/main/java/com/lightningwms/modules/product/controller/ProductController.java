package com.lightningwms.modules.product.controller;

import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.common.utils.CsvExportUtils;
import com.lightningwms.modules.product.dto.ProductSaveDTO;
import com.lightningwms.modules.product.dto.ProductStatusDTO;
import com.lightningwms.modules.product.service.ProductService;
import com.lightningwms.modules.product.vo.ProductDetailVO;
import com.lightningwms.modules.product.vo.ProductExportVO;
import com.lightningwms.modules.product.vo.ProductListVO;
import com.lightningwms.modules.product.vo.ProductOptionVO;
import com.lightningwms.modules.product.vo.ProductStockSummaryVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RoleAllowed({"ADMIN", "MANAGER", "PURCHASER"})
@PermissionAllowed({"product:goods:view"})
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ApiResponse<PageResponse<ProductListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String skuCode,
        @RequestParam(required = false) String productName,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) BigDecimal minSalePrice,
        @RequestParam(required = false) BigDecimal maxSalePrice
    ) {
        return ApiResponse.success(productService.pageProducts(current, size, skuCode, productName, categoryId, status, minSalePrice, maxSalePrice));
    }

    @GetMapping("/export")
    @PermissionAllowed({"product:goods:view"})
    @OperationLog(module = "商品管理", businessType = "EXPORT", remark = "导出商品")
    public void export(
        @RequestParam(required = false) String skuCode,
        @RequestParam(required = false) String productName,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) BigDecimal minSalePrice,
        @RequestParam(required = false) BigDecimal maxSalePrice,
        HttpServletResponse response
    ) throws IOException {
        List<ProductExportVO> records = productService.listProductsForExport(
            skuCode,
            productName,
            categoryId,
            status,
            minSalePrice,
            maxSalePrice
        );
        CsvExportUtils.writeCsv(
            response,
            "products-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv",
            List.of("商品编码", "商品名称", "商品简称", "分类", "规格", "单位", "采购价", "销售价", "保质期(天)", "状态", "备注"),
            records.stream().map(item -> List.of(
                excelText(item.getSkuCode()),
                safe(item.getProductName()),
                safe(item.getShortName()),
                safe(item.getCategoryName()),
                safe(item.getSpec()),
                safe(item.getUnit()),
                safe(decimalText(item.getPurchasePrice())),
                safe(decimalText(item.getSalePrice())),
                safe(item.getShelfLifeDays() == null ? null : String.valueOf(item.getShelfLifeDays())),
                safe(item.getStatusText()),
                safe(item.getRemark())
            )).toList()
        );
    }

    @GetMapping("/options")
    public ApiResponse<List<ProductOptionVO>> options() {
        return ApiResponse.success(productService.listProductOptions());
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(productService.getProductDetail(id));
    }

    @PostMapping
    @PermissionAllowed({"product:goods:create"})
    @OperationLog(module = "商品管理", businessType = "CREATE", remark = "新增商品")
    public ApiResponse<Void> create(@Valid @RequestBody ProductSaveDTO dto) {
        productService.createProduct(dto);
        return ApiResponse.success("新增商品成功", null);
    }

    @PutMapping("/{id}")
    @PermissionAllowed({"product:goods:update"})
    @OperationLog(module = "商品管理", businessType = "UPDATE", remark = "更新商品")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody ProductSaveDTO dto) {
        productService.updateProduct(id, dto);
        return ApiResponse.success("更新商品成功", null);
    }

    @PutMapping("/{id}/status")
    @PermissionAllowed({"product:goods:status"})
    @OperationLog(module = "商品管理", businessType = "STATUS", remark = "更新商品状态")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody ProductStatusDTO dto) {
        productService.updateStatus(id, dto.getStatus());
        return ApiResponse.success("更新商品状态成功", null);
    }

    @GetMapping("/{id}/stock-summary")
    public ApiResponse<ProductStockSummaryVO> stockSummary(@PathVariable Long id) {
        return ApiResponse.success(productService.getProductStockSummary(id));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String excelText(String value) {
        String safeValue = safe(value);
        return safeValue.isEmpty() ? "" : "\t" + safeValue;
    }

    private String decimalText(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }
}
