package com.lightningwms.modules.customer.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.customer.service.CustomerProductService;
import com.lightningwms.modules.customer.vo.CustomerProductDetailVO;
import com.lightningwms.modules.customer.vo.CustomerProductListVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/products")
public class CustomerProductController {

    private final CustomerProductService customerProductService;

    public CustomerProductController(CustomerProductService customerProductService) {
        this.customerProductService = customerProductService;
    }

    @GetMapping
    public ApiResponse<PageResponse<CustomerProductListVO>> list(
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "20") long size,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Long warehouseId
    ) {
        return ApiResponse.success(customerProductService.pageProducts(current, size, categoryId, keyword, warehouseId));
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerProductDetailVO> detail(
        @PathVariable Long id,
        @RequestParam(required = false) Long warehouseId
    ) {
        return ApiResponse.success(customerProductService.getProductDetail(id, warehouseId));
    }
}
