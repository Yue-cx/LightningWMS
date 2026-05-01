package com.lightningwms.modules.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.purchase.dto.PurchaseInboundConfirmDTO;
import com.lightningwms.modules.purchase.dto.PurchaseOrderSaveDTO;
import com.lightningwms.modules.purchase.entity.PurOrder;
import com.lightningwms.modules.purchase.vo.PurchaseInboundRecordVO;
import com.lightningwms.modules.purchase.vo.PurchaseOrderDetailVO;
import com.lightningwms.modules.purchase.vo.PurchaseOrderListVO;

import java.time.LocalDate;
import java.util.List;

public interface PurchaseOrderService extends IService<PurOrder> {

    PageResponse<PurchaseOrderListVO> pageOrders(
        long current,
        long size,
        String orderNo,
        String status,
        Long warehouseId,
        LocalDate expectedStartDate,
        LocalDate expectedEndDate
    );

    List<PurchaseOrderListVO> listOrdersForExport(
        String orderNo,
        String status,
        Long warehouseId,
        LocalDate expectedStartDate,
        LocalDate expectedEndDate
    );

    PurchaseOrderDetailVO getOrderDetail(Long id);

    void createOrder(PurchaseOrderSaveDTO dto);

    void updateOrder(Long id, PurchaseOrderSaveDTO dto);

    void updateStatus(Long id, String status);

    void confirmInbound(Long id, PurchaseInboundConfirmDTO dto);

    List<PurchaseInboundRecordVO> listInboundRecords(Long id);
}
