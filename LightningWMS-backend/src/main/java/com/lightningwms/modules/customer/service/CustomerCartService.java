package com.lightningwms.modules.customer.service;

import com.lightningwms.modules.customer.vo.CustomerCartSummaryVO;

import java.math.BigDecimal;

public interface CustomerCartService {

    CustomerCartSummaryVO getCartSummary(Long userId, Long warehouseId);

    void addItem(Long userId, Long productId, BigDecimal quantity, Long warehouseId);

    void updateItem(Long userId, Long cartItemId, BigDecimal quantity, Long warehouseId);

    void removeItem(Long userId, Long cartItemId);

    void clearCart(Long userId);
}
