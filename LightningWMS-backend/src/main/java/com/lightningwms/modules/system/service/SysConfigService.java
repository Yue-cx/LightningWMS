package com.lightningwms.modules.system.service;

import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.ConfigSaveDTO;
import com.lightningwms.modules.system.vo.ConfigDetailVO;
import com.lightningwms.modules.system.vo.ConfigListVO;

public interface SysConfigService {

    PageResponse<ConfigListVO> pageConfigs(long current, long size, String keyword, String configType);

    ConfigDetailVO getConfigDetail(Long id);

    void createConfig(ConfigSaveDTO dto);

    void updateConfig(Long id, ConfigSaveDTO dto);

    void updateConfigStatus(Long id, Integer status);
}
