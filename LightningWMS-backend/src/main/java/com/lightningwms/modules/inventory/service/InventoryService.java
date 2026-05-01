package com.lightningwms.modules.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.inventory.entity.InvStock;
import com.lightningwms.modules.inventory.vo.InventoryAlertSummaryVO;
import com.lightningwms.modules.inventory.vo.InventoryAlertProductVO;
import com.lightningwms.modules.inventory.vo.InventoryListVO;
import com.lightningwms.modules.inventory.vo.InventoryRecordListVO;
import com.lightningwms.modules.inventory.vo.ProductStockLocationVO;

import java.math.BigDecimal;
import java.util.List;

public interface InventoryService extends IService<InvStock> {

    PageResponse<InventoryListVO> pageStocks(long current, long size, String skuCode, String productName, String warningStatus);

    List<InventoryListVO> listStocksForExport(String skuCode, String productName, String warningStatus);

    PageResponse<InventoryAlertProductVO> pageAlertProducts(long current, long size, String scene);

    PageResponse<InventoryRecordListVO> pageStockRecords(
        long current,
        long size,
        String recordNo,
        String productName,
        String locationCode,
        String bizType,
        String bizNo,
        String changeType
    );

    List<ProductStockLocationVO> listProductStocks(Long productId);

    InventoryAlertSummaryVO getAlertSummary();

    void updateProductSafetyStock(Long productId, BigDecimal safetyStock);
}
