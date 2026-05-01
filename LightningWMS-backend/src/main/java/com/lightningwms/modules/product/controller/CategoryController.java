package com.lightningwms.modules.product.controller;

import com.lightningwms.common.annotation.RoleAllowed;
import com.lightningwms.common.annotation.PermissionAllowed;
import com.lightningwms.common.annotation.OperationLog;
import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.common.utils.CsvExportUtils;
import com.lightningwms.modules.product.dto.CategorySaveDTO;
import com.lightningwms.modules.product.dto.ProductStatusDTO;
import com.lightningwms.modules.product.service.ProductService;
import com.lightningwms.modules.product.vo.CategoryDetailVO;
import com.lightningwms.modules.product.vo.CategoryListVO;
import com.lightningwms.modules.product.vo.CategoryOptionVO;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RoleAllowed({"ADMIN", "MANAGER", "PURCHASER"})
public class CategoryController {

    private final ProductService productService;

    public CategoryController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @PermissionAllowed({"product:category:view"})
    public ApiResponse<PageResponse<CategoryListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String categoryCode,
        @RequestParam(required = false) String categoryName,
        @RequestParam(required = false) Integer status
    ) {
        return ApiResponse.success(productService.pageCategories(current, size, categoryCode, categoryName, status));
    }

    @GetMapping("/export")
    @PermissionAllowed({"product:category:view"})
    @OperationLog(module = "商品分类", businessType = "EXPORT", remark = "导出商品分类")
    public void export(
        @RequestParam(required = false) String categoryCode,
        @RequestParam(required = false) String categoryName,
        @RequestParam(required = false) Integer status,
        HttpServletResponse response
    ) throws IOException {
        List<CategoryListVO> records = productService.listCategoriesForExport(categoryCode, categoryName, status);
        CsvExportUtils.writeCsv(
            response,
            "categories-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv",
            List.of("分类编码", "分类名称", "状态", "备注"),
            records.stream().map(item -> List.of(
                excelText(item.getCategoryCode()),
                safe(item.getCategoryName()),
                safe(item.getStatusText()),
                safe(item.getRemark())
            )).toList()
        );
    }

    @GetMapping("/{id}")
    @PermissionAllowed({"product:category:view"})
    public ApiResponse<CategoryDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(productService.getCategoryDetail(id));
    }

    @GetMapping("/options")
    @PermissionAllowed({"product:goods:view", "product:category:view", "inventory:location:view", "inventory:location:create", "inventory:location:update"})
    public ApiResponse<List<CategoryOptionVO>> options() {
        return ApiResponse.success(productService.listCategoryOptions());
    }

    @PostMapping
    @PermissionAllowed({"product:category:create"})
    @OperationLog(module = "商品分类", businessType = "CREATE", remark = "新增商品分类")
    public ApiResponse<Void> create(@Valid @RequestBody CategorySaveDTO dto) {
        productService.createCategory(dto);
        return ApiResponse.success("新增商品分类成功", null);
    }

    @PutMapping("/{id}")
    @PermissionAllowed({"product:category:update"})
    @OperationLog(module = "商品分类", businessType = "UPDATE", remark = "更新商品分类")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody CategorySaveDTO dto) {
        productService.updateCategory(id, dto);
        return ApiResponse.success("更新商品分类成功", null);
    }

    @PutMapping("/{id}/status")
    @PermissionAllowed({"product:category:status"})
    @OperationLog(module = "商品分类", businessType = "STATUS", remark = "更新商品分类状态")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody ProductStatusDTO dto) {
        productService.updateCategoryStatus(id, dto.getStatus());
        return ApiResponse.success("更新商品分类状态成功", null);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String excelText(String value) {
        String safeValue = safe(value);
        return safeValue.isEmpty() ? "" : "\t" + safeValue;
    }
}
