package com.lightningwms.modules.customer.controller;

import com.lightningwms.common.result.ApiResponse;
import com.lightningwms.modules.customer.dto.CustomerAddressSaveRequest;
import com.lightningwms.modules.customer.entity.CustUser;
import com.lightningwms.modules.customer.service.CustomerAddressService;
import com.lightningwms.modules.customer.support.CustomerLoginResolver;
import com.lightningwms.modules.customer.vo.CustomerAddressVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customer/addresses")
public class CustomerAddressController {

    private final CustomerAddressService customerAddressService;
    private final CustomerLoginResolver customerLoginResolver;

    public CustomerAddressController(CustomerAddressService customerAddressService, CustomerLoginResolver customerLoginResolver) {
        this.customerAddressService = customerAddressService;
        this.customerLoginResolver = customerLoginResolver;
    }

    @GetMapping
    public ApiResponse<List<CustomerAddressVO>> list(
        @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        return ApiResponse.success(customerAddressService.listAddresses(user.getId()));
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerAddressVO> detail(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        return ApiResponse.success(customerAddressService.getAddress(user.getId(), id));
    }

    @PostMapping
    public ApiResponse<Void> save(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @Valid @RequestBody CustomerAddressSaveRequest request
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        customerAddressService.saveAddress(user.getId(), request);
        return ApiResponse.success("保存地址成功", null);
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id,
        @Valid @RequestBody CustomerAddressSaveRequest request
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        customerAddressService.updateAddress(user.getId(), id, request);
        return ApiResponse.success("更新地址成功", null);
    }

    @PutMapping("/{id}/default")
    public ApiResponse<Void> setDefault(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        customerAddressService.setDefaultAddress(user.getId(), id);
        return ApiResponse.success("默认地址已更新", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable Long id
    ) {
        CustUser user = customerLoginResolver.require(authorization);
        customerAddressService.deleteAddress(user.getId(), id);
        return ApiResponse.success("删除地址成功", null);
    }
}
