package com.lightningwms.modules.customer.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.modules.customer.dto.CustomerAddressSaveRequest;
import com.lightningwms.modules.customer.entity.CustUserAddress;
import com.lightningwms.modules.customer.mapper.CustUserAddressMapper;
import com.lightningwms.modules.customer.service.CustomerAddressService;
import com.lightningwms.modules.customer.vo.CustomerAddressVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerAddressServiceImpl implements CustomerAddressService {

    private final CustUserAddressMapper custUserAddressMapper;

    public CustomerAddressServiceImpl(CustUserAddressMapper custUserAddressMapper) {
        this.custUserAddressMapper = custUserAddressMapper;
    }

    @Override
    public List<CustomerAddressVO> listAddresses(Long userId) {
        return custUserAddressMapper.selectList(
            Wrappers.<CustUserAddress>lambdaQuery()
                .eq(CustUserAddress::getUserId, userId)
                .orderByDesc(CustUserAddress::getIsDefault)
                .orderByDesc(CustUserAddress::getUpdateTime)
                .orderByDesc(CustUserAddress::getId)
        ).stream().map(this::toVO).toList();
    }

    @Override
    public CustomerAddressVO getAddress(Long userId, Long addressId) {
        return toVO(requireAddressEntity(userId, addressId));
    }

    @Override
    public CustUserAddress requireAddressEntity(Long userId, Long addressId) {
        CustUserAddress address = custUserAddressMapper.selectOne(
            Wrappers.<CustUserAddress>lambdaQuery()
                .eq(CustUserAddress::getId, addressId)
                .eq(CustUserAddress::getUserId, userId)
                .last("LIMIT 1")
        );
        if (address == null) {
            throw new BusinessException(13011, "收货地址不存在");
        }
        return address;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAddress(Long userId, CustomerAddressSaveRequest request) {
        boolean shouldDefault = Boolean.TRUE.equals(request.getDefaultAddress()) || countAddress(userId) == 0;
        if (shouldDefault) {
            clearDefaultFlag(userId);
        }

        CustUserAddress entity = new CustUserAddress();
        entity.setUserId(userId);
        entity.setReceiverName(request.getReceiverName().trim());
        entity.setReceiverPhone(request.getReceiverPhone().trim());
        entity.setAddress(request.getAddress().trim());
        entity.setIsDefault(shouldDefault ? 1 : 0);
        custUserAddressMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, Long addressId, CustomerAddressSaveRequest request) {
        CustUserAddress entity = requireAddressEntity(userId, addressId);
        boolean shouldDefault = Boolean.TRUE.equals(request.getDefaultAddress());
        if (countAddress(userId) == 1) {
            shouldDefault = true;
        }
        if (shouldDefault) {
            clearDefaultFlag(userId);
        }

        entity.setReceiverName(request.getReceiverName().trim());
        entity.setReceiverPhone(request.getReceiverPhone().trim());
        entity.setAddress(request.getAddress().trim());
        entity.setIsDefault(shouldDefault ? 1 : 0);
        custUserAddressMapper.updateById(entity);
        ensureDefaultAddress(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long userId, Long addressId) {
        CustUserAddress entity = requireAddressEntity(userId, addressId);
        custUserAddressMapper.deleteById(entity.getId());
        ensureDefaultAddress(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long userId, Long addressId) {
        requireAddressEntity(userId, addressId);
        clearDefaultFlag(userId);
        CustUserAddress target = new CustUserAddress();
        target.setId(addressId);
        target.setIsDefault(1);
        custUserAddressMapper.updateById(target);
    }

    private long countAddress(Long userId) {
        return custUserAddressMapper.selectCount(
            Wrappers.<CustUserAddress>lambdaQuery()
                .eq(CustUserAddress::getUserId, userId)
        );
    }

    private void clearDefaultFlag(Long userId) {
        List<CustUserAddress> addresses = custUserAddressMapper.selectList(
            Wrappers.<CustUserAddress>lambdaQuery()
                .eq(CustUserAddress::getUserId, userId)
                .eq(CustUserAddress::getIsDefault, 1)
        );
        for (CustUserAddress address : addresses) {
            address.setIsDefault(0);
            custUserAddressMapper.updateById(address);
        }
    }

    private void ensureDefaultAddress(Long userId) {
        long count = custUserAddressMapper.selectCount(
            Wrappers.<CustUserAddress>lambdaQuery()
                .eq(CustUserAddress::getUserId, userId)
                .eq(CustUserAddress::getIsDefault, 1)
        );
        if (count > 0) {
            return;
        }
        CustUserAddress fallback = custUserAddressMapper.selectOne(
            Wrappers.<CustUserAddress>lambdaQuery()
                .eq(CustUserAddress::getUserId, userId)
                .orderByDesc(CustUserAddress::getUpdateTime)
                .orderByDesc(CustUserAddress::getId)
                .last("LIMIT 1")
        );
        if (fallback != null) {
            fallback.setIsDefault(1);
            custUserAddressMapper.updateById(fallback);
        }
    }

    private CustomerAddressVO toVO(CustUserAddress address) {
        if (address == null) {
            return null;
        }
        return new CustomerAddressVO(
            address.getId(),
            address.getReceiverName(),
            address.getReceiverPhone(),
            address.getAddress(),
            address.getIsDefault() != null && address.getIsDefault() == 1
        );
    }
}
