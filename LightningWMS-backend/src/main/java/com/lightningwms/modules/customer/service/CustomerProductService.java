package com.lightningwms.modules.customer.service;

import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.customer.vo.CustomerCategoryVO;
import com.lightningwms.modules.customer.vo.CustomerProductDetailVO;
import com.lightningwms.modules.customer.vo.CustomerProductListVO;

import java.util.List;

public interface CustomerProductService {

    List<CustomerCategoryVO> listCategories();

    PageResponse<CustomerProductListVO> pageProducts(long current, long size, Long categoryId, String keyword, Long warehouseId);

    CustomerProductDetailVO getProductDetail(Long id, Long warehouseId);
}
