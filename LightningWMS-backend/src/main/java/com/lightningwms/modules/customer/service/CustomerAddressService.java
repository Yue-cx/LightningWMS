package com.lightningwms.modules.customer.service;

import com.lightningwms.modules.customer.dto.CustomerAddressSaveRequest;
import com.lightningwms.modules.customer.entity.CustUserAddress;
import com.lightningwms.modules.customer.vo.CustomerAddressVO;

import java.util.List;

public interface CustomerAddressService {

    List<CustomerAddressVO> listAddresses(Long userId);

    CustomerAddressVO getAddress(Long userId, Long addressId);

    CustUserAddress requireAddressEntity(Long userId, Long addressId);

    void saveAddress(Long userId, CustomerAddressSaveRequest request);

    void updateAddress(Long userId, Long addressId, CustomerAddressSaveRequest request);

    void deleteAddress(Long userId, Long addressId);

    void setDefaultAddress(Long userId, Long addressId);
}
