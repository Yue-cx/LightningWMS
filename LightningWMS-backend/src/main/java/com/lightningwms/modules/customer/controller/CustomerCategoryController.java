package com.lightningwms.modules.customer.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.modules.customer.service.CustomerProductService;
import com.lightningwms.modules.customer.vo.CustomerCategoryVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customer/categories")
public class CustomerCategoryController {

    private final CustomerProductService customerProductService;

    public CustomerCategoryController(CustomerProductService customerProductService) {
        this.customerProductService = customerProductService;
    }

    @GetMapping
    public ApiResponse<List<CustomerCategoryVO>> list() {
        return ApiResponse.success(customerProductService.listCategories());
    }
}
