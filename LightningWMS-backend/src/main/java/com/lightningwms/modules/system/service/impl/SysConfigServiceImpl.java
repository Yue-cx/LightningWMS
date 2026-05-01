package com.lightningwms.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.ConfigSaveDTO;
import com.lightningwms.modules.system.entity.SysConfig;
import com.lightningwms.modules.system.mapper.SysConfigMapper;
import com.lightningwms.modules.system.service.SysConfigService;
import com.lightningwms.modules.system.vo.ConfigDetailVO;
import com.lightningwms.modules.system.vo.ConfigListVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class SysConfigServiceImpl implements SysConfigService {

    private final SysConfigMapper sysConfigMapper;

    public SysConfigServiceImpl(SysConfigMapper sysConfigMapper) {
        this.sysConfigMapper = sysConfigMapper;
    }

    @Override
    public PageResponse<ConfigListVO> pageConfigs(long current, long size, String keyword, String configType) {
        LambdaQueryWrapper<SysConfig> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(query -> query
                .like(SysConfig::getConfigKey, keyword)
                .or()
                .like(SysConfig::getConfigName, keyword)
                .or()
                .like(SysConfig::getConfigValue, keyword)
                .or()
                .like(SysConfig::getRemark, keyword));
        }
        if (StringUtils.hasText(configType)) {
            wrapper.eq(SysConfig::getConfigType, normalizeConfigType(configType));
        }
        wrapper.orderByDesc(SysConfig::getId);

        Page<SysConfig> page = sysConfigMapper.selectPage(new Page<>(current, size), wrapper);
        return new PageResponse<>(
            page.getRecords().stream().map(item -> new ConfigListVO(
                item.getId(),
                item.getConfigKey(),
                item.getConfigName(),
                item.getConfigValue(),
                item.getConfigType(),
                item.getStatus(),
                translateStatus(item.getStatus()),
                item.getRemark()
            )).toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }

    @Override
    public ConfigDetailVO getConfigDetail(Long id) {
        SysConfig config = sysConfigMapper.selectById(id);
        if (config == null) {
            throw new BusinessException(23001, "系统参数不存在");
        }
        return new ConfigDetailVO(
            config.getId(),
            config.getConfigKey(),
            config.getConfigName(),
            config.getConfigValue(),
            config.getConfigType(),
            config.getStatus(),
            config.getRemark()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createConfig(ConfigSaveDTO dto) {
        validateStatus(dto.getStatus());
        validateConfigKey(dto.getConfigKey(), null);
        validateConfigName(dto.getConfigName(), null);

        SysConfig config = new SysConfig();
        config.setConfigKey(normalizeText(dto.getConfigKey()));
        config.setConfigName(normalizeText(dto.getConfigName()));
        config.setConfigValue(normalizeText(dto.getConfigValue()));
        config.setConfigType(normalizeConfigType(dto.getConfigType()));
        config.setStatus(dto.getStatus());
        config.setRemark(normalizeText(dto.getRemark()));
        sysConfigMapper.insert(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConfig(Long id, ConfigSaveDTO dto) {
        SysConfig config = sysConfigMapper.selectById(id);
        if (config == null) {
            throw new BusinessException(23001, "系统参数不存在");
        }
        validateStatus(dto.getStatus());
        validateConfigKey(dto.getConfigKey(), id);
        validateConfigName(dto.getConfigName(), id);

        config.setConfigKey(normalizeText(dto.getConfigKey()));
        config.setConfigName(normalizeText(dto.getConfigName()));
        config.setConfigValue(normalizeText(dto.getConfigValue()));
        config.setConfigType(normalizeConfigType(dto.getConfigType()));
        config.setStatus(dto.getStatus());
        config.setRemark(normalizeText(dto.getRemark()));
        sysConfigMapper.updateById(config);
    }

    @Override
    public void updateConfigStatus(Long id, Integer status) {
        validateStatus(status);
        SysConfig config = sysConfigMapper.selectById(id);
        if (config == null) {
            throw new BusinessException(23001, "系统参数不存在");
        }
        config.setStatus(status);
        sysConfigMapper.updateById(config);
    }

    private void validateConfigKey(String configKey, Long excludedId) {
        String normalizedKey = normalizeText(configKey);
        if (!StringUtils.hasText(normalizedKey)) {
            throw new BusinessException(23002, "参数键不能为空");
        }
        LambdaQueryWrapper<SysConfig> wrapper = Wrappers.<SysConfig>lambdaQuery()
            .eq(SysConfig::getConfigKey, normalizedKey);
        if (excludedId != null) {
            wrapper.ne(SysConfig::getId, excludedId);
        }
        if (sysConfigMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(23003, "参数键已存在");
        }
    }

    private void validateConfigName(String configName, Long excludedId) {
        String normalizedName = normalizeText(configName);
        if (!StringUtils.hasText(normalizedName)) {
            throw new BusinessException(23004, "参数名不能为空");
        }
        LambdaQueryWrapper<SysConfig> wrapper = Wrappers.<SysConfig>lambdaQuery()
            .eq(SysConfig::getConfigName, normalizedName);
        if (excludedId != null) {
            wrapper.ne(SysConfig::getId, excludedId);
        }
        if (sysConfigMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(23005, "参数名已存在");
        }
    }

    private void validateStatus(Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(23006, "状态值无效");
        }
    }

    private String normalizeConfigType(String configType) {
        String normalizedType = StringUtils.hasText(configType) ? configType.trim().toUpperCase() : "";
        if (!StringUtils.hasText(normalizedType)) {
            throw new BusinessException(23007, "参数类型不能为空");
        }
        return normalizedType;
    }

    private String normalizeText(String text) {
        return StringUtils.hasText(text) ? text.trim() : null;
    }

    private String translateStatus(Integer status) {
        return status != null && status == 1 ? "启用" : "停用";
    }
}
