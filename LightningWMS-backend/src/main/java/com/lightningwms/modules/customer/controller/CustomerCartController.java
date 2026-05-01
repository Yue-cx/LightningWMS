package com.lightningwms.modules.customer.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.modules.customer.dto.CustomerCartItemSaveRequest;
import com.lightningwms.modules.customer.dto.CustomerCartItemUpdateRequest;
import com.lightningwms.modules.customer.entity.CustUser;
import com.lightningwms.modules.customer.service.CustomerCartService;
import com.lightningwms.modules.customer.support.CustomerLoginResolver;
import com.lightningwms.modules.customer.vo.CustomerCartSummaryVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/cart")
public class CustomerCartController {

    private final CustomerCartService customerCartService;
    private final CustomerLoginResolver customerLoginResolver;

    public CustomerCartController(CustomerCartService customerCartService, CustomerLoginResolver customerLoginResolver) {
        this.customerCartService = customerCartService;
        this.customerLoginResolver = customerLoginResolver;
    }

    @GetMapping
    public ApiResponse<CustomerCartSummaryVO> summary(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @RequestParam(required = false) Long warehouseId
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        return ApiResponse.success(customerCartService.getCartSummary(user.getId(), warehouseId));
    }

    @PostMapping
    public ApiResponse<Void> addItem(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @Valid @RequestBody CustomerCartItemSaveRequest request
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        customerCartService.addItem(user.getId(), request.getProductId(), request.getQuantity(), request.getWarehouseId());
        return ApiResponse.success("加入购物车成功", null);
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> updateItem(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id,
        @Valid @RequestBody CustomerCartItemUpdateRequest request
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        customerCartService.updateItem(user.getId(), id, request.getQuantity(), request.getWarehouseId());
        return ApiResponse.success("更新购物车成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> removeItem(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        customerCartService.removeItem(user.getId(), id);
        return ApiResponse.success("移除购物车成功", null);
    }

    @DeleteMapping
    public ApiResponse<Void> clearCart(
        @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        customerCartService.clearCart(user.getId());
        return ApiResponse.success("清空购物车成功", null);
    }
}
