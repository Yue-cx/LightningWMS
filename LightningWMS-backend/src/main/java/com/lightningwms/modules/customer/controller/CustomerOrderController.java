package com.lightningwms.modules.customer.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.customer.dto.CustomerOrderCreateRequest;
import com.lightningwms.modules.customer.entity.CustUser;
import com.lightningwms.modules.customer.service.CustomerOrderService;
import com.lightningwms.modules.customer.support.CustomerLoginResolver;
import com.lightningwms.modules.customer.vo.CustomerCheckoutVO;
import com.lightningwms.modules.customer.vo.CustomerOrderDetailVO;
import com.lightningwms.modules.customer.vo.CustomerOrderListVO;
import com.lightningwms.modules.customer.vo.CustomerOrderStatusSummaryVO;
import com.lightningwms.modules.customer.vo.CustomerOrderSubmitVO;
import jakarta.validation.Valid;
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
@RequestMapping("/api/customer/orders")
public class CustomerOrderController {

    private final CustomerOrderService customerOrderService;
    private final CustomerLoginResolver customerLoginResolver;

    public CustomerOrderController(CustomerOrderService customerOrderService, CustomerLoginResolver customerLoginResolver) {
        this.customerOrderService = customerOrderService;
        this.customerLoginResolver = customerLoginResolver;
    }

    @GetMapping("/checkout")
    public ApiResponse<CustomerCheckoutVO> checkout(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @RequestParam(required = false) Long warehouseId
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        return ApiResponse.success(customerOrderService.getCheckout(user.getId(), warehouseId));
    }

    @GetMapping("/summary")
    public ApiResponse<CustomerOrderStatusSummaryVO> summary(
        @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        return ApiResponse.success(customerOrderService.getOrderStatusSummary(user.getId()));
    }

    @GetMapping
    public ApiResponse<PageResponse<CustomerOrderListVO>> page(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @RequestParam(defaultValue = "1") long current,
        @RequestParam(defaultValue = "10") long size,
        @RequestParam(required = false) String status
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        return ApiResponse.success(customerOrderService.pageOrders(user.getId(), current, size, status));
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerOrderDetailVO> detail(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        return ApiResponse.success(customerOrderService.getOrderDetail(user.getId(), id));
    }

    @PostMapping
    public ApiResponse<CustomerOrderSubmitVO> submit(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @Valid @RequestBody CustomerOrderCreateRequest request
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        return ApiResponse.success("提交订单成功", customerOrderService.submitOrder(user.getId(), request));
    }

    @PutMapping("/{id}/pay")
    public ApiResponse<Void> pay(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        customerOrderService.payOrder(user.getId(), id);
        return ApiResponse.success("支付成功", null);
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<Void> cancel(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        customerOrderService.cancelOrder(user.getId(), id);
        return ApiResponse.success("订单已取消", null);
    }
}
