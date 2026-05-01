package com.lightningwms.modules.system.service;

import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.DictDataSaveDTO;
import com.lightningwms.modules.system.dto.DictTypeSaveDTO;
import com.lightningwms.modules.system.vo.DictDataDetailVO;
import com.lightningwms.modules.system.vo.DictDataListVO;
import com.lightningwms.modules.system.vo.DictTypeDetailVO;
import com.lightningwms.modules.system.vo.DictTypeListVO;

public interface SysDictService {

    PageResponse<DictTypeListVO> pageDictTypes(long current, long size, String keyword);

    DictTypeDetailVO getDictTypeDetail(Long id);

    void createDictType(DictTypeSaveDTO dto);

    void updateDictType(Long id, DictTypeSaveDTO dto);

    void updateDictTypeStatus(Long id, Integer status);

    PageResponse<DictDataListVO> pageDictData(long current, long size, String dictTypeCode, String keyword);

    DictDataDetailVO getDictDataDetail(Long id);

    void createDictData(DictDataSaveDTO dto);

    void updateDictData(Long id, DictDataSaveDTO dto);

    void updateDictDataStatus(Long id, Integer status);
}
