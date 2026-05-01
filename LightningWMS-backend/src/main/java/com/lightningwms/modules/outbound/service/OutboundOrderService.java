package com.lightningwms.modules.outbound.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.outbound.dto.OutboundReviewDTO;
import com.lightningwms.modules.outbound.dto.OutboundSaveDTO;
import com.lightningwms.modules.outbound.entity.OutOutboundOrder;
import com.lightningwms.modules.outbound.vo.OutboundOrderDetailVO;
import com.lightningwms.modules.outbound.vo.OutboundOrderListVO;
import com.lightningwms.modules.outbound.vo.OutboundTraceVO;

public interface OutboundOrderService extends IService<OutOutboundOrder> {

    PageResponse<OutboundOrderListVO> pageOrders(
        long current,
        long size,
        String outboundNo,
        String waveNo,
        String reviewStatus,
        String outboundStatus,
        String reviewerName
    );

    java.util.List<OutboundOrderListVO> listOrdersForExport(
        String outboundNo,
        String waveNo,
        String reviewStatus,
        String outboundStatus,
        String reviewerName
    );

    OutboundOrderDetailVO getOrderDetail(Long id);

    OutboundTraceVO getTrace(Long id);

    void createOrder(OutboundSaveDTO dto);

    void autoCreateOrderForWave(Long waveId);

    void reviewOrder(Long id, OutboundReviewDTO dto);

    void confirmOrder(Long id);
}
