package com.lightningwms.modules.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.order.dto.OrderItemSaveDTO;
import com.lightningwms.modules.order.dto.OrderSaveDTO;
import com.lightningwms.modules.order.entity.SoOrder;
import com.lightningwms.modules.order.vo.OrderDetailVO;
import com.lightningwms.modules.order.vo.OrderListVO;

import java.util.List;

public interface SalesOrderService extends IService<SoOrder> {

    PageResponse<OrderListVO> pageOrders(
        long current,
        long size,
        String orderNo,
        String receiverName,
        String receiverPhone,
        String status,
        String deliveryTimeSlot
    );

    java.util.List<OrderListVO> listOrdersForExport(
        String orderNo,
        String receiverName,
        String receiverPhone,
        String status,
        String deliveryTimeSlot
    );

    OrderDetailVO getOrderDetail(Long id);

    void createOrder(OrderSaveDTO dto);

    Long createCustomerOrder(
        Long customerId,
        Long warehouseId,
        String receiverName,
        String receiverPhone,
        String deliveryAddress,
        String deliveryTimeSlot,
        List<OrderItemSaveDTO> itemList,
        String remark
    );

    void payWaitingCustomerOrder(Long id);

    void cancelWaitingCustomerOrder(Long id);

    void cancelExpiredWaitingPaymentOrders();

    void updateOrder(Long id, OrderSaveDTO dto);

    void updateStatus(Long id, String status);
}
