package com.lightningwms.modules.customer.service;

import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.customer.dto.CustomerOrderCreateRequest;
import com.lightningwms.modules.customer.vo.CustomerCheckoutVO;
import com.lightningwms.modules.customer.vo.CustomerOrderDetailVO;
import com.lightningwms.modules.customer.vo.CustomerOrderListVO;
import com.lightningwms.modules.customer.vo.CustomerOrderStatusSummaryVO;
import com.lightningwms.modules.customer.vo.CustomerOrderSubmitVO;

public interface CustomerOrderService {

    CustomerCheckoutVO getCheckout(Long userId, Long warehouseId);

    CustomerOrderSubmitVO submitOrder(Long userId, CustomerOrderCreateRequest request);

    void payOrder(Long userId, Long orderId);

    void cancelOrder(Long userId, Long orderId);

    PageResponse<CustomerOrderListVO> pageOrders(Long userId, long current, long size, String status);

    CustomerOrderDetailVO getOrderDetail(Long userId, Long orderId);

    CustomerOrderStatusSummaryVO getOrderStatusSummary(Long userId);
}
