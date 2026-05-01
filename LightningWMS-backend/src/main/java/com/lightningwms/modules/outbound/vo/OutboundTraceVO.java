package com.lightningwms.modules.outbound.vo;

import com.lightningwms.modules.inventory.vo.InventoryRecordListVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OutboundTraceVO {

    private Long id;
    private String outboundNo;
    private String reviewStatus;
    private String reviewStatusText;
    private String outboundStatus;
    private String outboundStatusText;
    private String reviewerName;
    private LocalDateTime createTime;
    private LocalDateTime reviewTime;
    private LocalDateTime outboundTime;
    private String remark;
    private OutboundTraceWaveVO wave;
    private List<OutboundTraceOrderVO> orderList;
    private List<OutboundTraceTaskVO> taskList;
    private List<OutboundOrderItemVO> itemList;
    private List<InventoryRecordListVO> inventoryRecordList;
    private List<OutboundTraceEventVO> traceTimeline;
}
