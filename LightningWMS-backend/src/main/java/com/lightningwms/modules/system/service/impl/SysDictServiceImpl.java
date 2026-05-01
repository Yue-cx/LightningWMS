package com.lightningwms.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lightningwms.common.exception.BusinessException;
import com.lightningwms.common.result.PageResponse;
import com.lightningwms.modules.system.dto.DictDataSaveDTO;
import com.lightningwms.modules.system.dto.DictTypeSaveDTO;
import com.lightningwms.modules.system.entity.SysDictData;
import com.lightningwms.modules.system.entity.SysDictType;
import com.lightningwms.modules.system.mapper.SysDictDataMapper;
import com.lightningwms.modules.system.mapper.SysDictTypeMapper;
import com.lightningwms.modules.system.service.SysDictService;
import com.lightningwms.modules.system.vo.DictDataDetailVO;
import com.lightningwms.modules.system.vo.DictDataListVO;
import com.lightningwms.modules.system.vo.DictTypeDetailVO;
import com.lightningwms.modules.system.vo.DictTypeListVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SysDictServiceImpl implements SysDictService {

    private final SysDictTypeMapper sysDictTypeMapper;
    private final SysDictDataMapper sysDictDataMapper;

    public SysDictServiceImpl(SysDictTypeMapper sysDictTypeMapper, SysDictDataMapper sysDictDataMapper) {
        this.sysDictTypeMapper = sysDictTypeMapper;
        this.sysDictDataMapper = sysDictDataMapper;
    }

    @Override
    public PageResponse<DictTypeListVO> pageDictTypes(long current, long size, String keyword) {
        LambdaQueryWrapper<SysDictType> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(query -> query
                .like(SysDictType::getDictName, keyword)
                .or()
                .like(SysDictType::getDictCode, keyword)
                .or()
                .like(SysDictType::getRemark, keyword));
        }
        wrapper.orderByDesc(SysDictType::getId);

        Page<SysDictType> page = sysDictTypeMapper.selectPage(new Page<>(current, size), wrapper);
        Map<String, Integer> dataCountMap = buildDataCountMap(page.getRecords());

        return new PageResponse<>(
            page.getRecords().stream().map(item -> new DictTypeListVO(
                item.getId(),
                item.getDictName(),
                item.getDictCode(),
                dataCountMap.getOrDefault(item.getDictCode(), 0),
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
    public DictTypeDetailVO getDictTypeDetail(Long id) {
        SysDictType dictType = sysDictTypeMapper.selectById(id);
        if (dictType == null) {
            throw new BusinessException(22001, "字典类型不存在");
        }
        return new DictTypeDetailVO(
            dictType.getId(),
            dictType.getDictName(),
            dictType.getDictCode(),
            dictType.getStatus(),
            dictType.getRemark()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDictType(DictTypeSaveDTO dto) {
        validateStatus(dto.getStatus());
        validateDictTypeCode(dto.getDictCode(), null);
        validateDictTypeName(dto.getDictName(), null);

        SysDictType dictType = new SysDictType();
        dictType.setDictName(normalizeText(dto.getDictName()));
        dictType.setDictCode(normalizeDictCode(dto.getDictCode()));
        dictType.setStatus(dto.getStatus());
        dictType.setRemark(normalizeText(dto.getRemark()));
        sysDictTypeMapper.insert(dictType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDictType(Long id, DictTypeSaveDTO dto) {
        SysDictType dictType = sysDictTypeMapper.selectById(id);
        if (dictType == null) {
            throw new BusinessException(22001, "字典类型不存在");
        }
        validateStatus(dto.getStatus());
        validateDictTypeCode(dto.getDictCode(), id);
        validateDictTypeName(dto.getDictName(), id);

        String oldCode = dictType.getDictCode();
        String newCode = normalizeDictCode(dto.getDictCode());

        dictType.setDictName(normalizeText(dto.getDictName()));
        dictType.setDictCode(newCode);
        dictType.setStatus(dto.getStatus());
        dictType.setRemark(normalizeText(dto.getRemark()));
        sysDictTypeMapper.updateById(dictType);

        if (!oldCode.equals(newCode)) {
            sysDictDataMapper.update(
                null,
                Wrappers.<SysDictData>lambdaUpdate()
                    .eq(SysDictData::getDictTypeCode, oldCode)
                    .set(SysDictData::getDictTypeCode, newCode)
            );
        }
    }

    @Override
    public void updateDictTypeStatus(Long id, Integer status) {
        validateStatus(status);
        SysDictType dictType = sysDictTypeMapper.selectById(id);
        if (dictType == null) {
            throw new BusinessException(22001, "字典类型不存在");
        }
        dictType.setStatus(status);
        sysDictTypeMapper.updateById(dictType);
    }

    @Override
    public PageResponse<DictDataListVO> pageDictData(long current, long size, String dictTypeCode, String keyword) {
        LambdaQueryWrapper<SysDictData> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(dictTypeCode)) {
            wrapper.eq(SysDictData::getDictTypeCode, normalizeDictCode(dictTypeCode));
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(query -> query
                .like(SysDictData::getLabel, keyword)
                .or()
                .like(SysDictData::getValue, keyword)
                .or()
                .like(SysDictData::getRemark, keyword));
        }
        wrapper.orderByAsc(SysDictData::getSortNo).orderByAsc(SysDictData::getId);

        Page<SysDictData> page = sysDictDataMapper.selectPage(new Page<>(current, size), wrapper);
        Map<String, String> dictNameMap = buildDictNameMap(page.getRecords());

        return new PageResponse<>(
            page.getRecords().stream().map(item -> new DictDataListVO(
                item.getId(),
                item.getDictTypeCode(),
                dictNameMap.getOrDefault(item.getDictTypeCode(), item.getDictTypeCode()),
                item.getLabel(),
                item.getValue(),
                item.getSortNo(),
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
    public DictDataDetailVO getDictDataDetail(Long id) {
        SysDictData dictData = sysDictDataMapper.selectById(id);
        if (dictData == null) {
            throw new BusinessException(22006, "字典数据不存在");
        }
        return new DictDataDetailVO(
            dictData.getId(),
            dictData.getDictTypeCode(),
            dictData.getLabel(),
            dictData.getValue(),
            dictData.getSortNo(),
            dictData.getStatus(),
            dictData.getRemark()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDictData(DictDataSaveDTO dto) {
        validateStatus(dto.getStatus());
        String dictTypeCode = validateDictTypeExists(dto.getDictTypeCode());
        validateDictDataLabel(dictTypeCode, dto.getLabel(), null);
        validateDictDataValue(dictTypeCode, dto.getValue(), null);

        SysDictData dictData = new SysDictData();
        dictData.setDictTypeCode(dictTypeCode);
        dictData.setLabel(normalizeText(dto.getLabel()));
        dictData.setValue(normalizeText(dto.getValue()));
        dictData.setSortNo(normalizeSort(dto.getSortNo()));
        dictData.setStatus(dto.getStatus());
        dictData.setRemark(normalizeText(dto.getRemark()));
        sysDictDataMapper.insert(dictData);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDictData(Long id, DictDataSaveDTO dto) {
        SysDictData dictData = sysDictDataMapper.selectById(id);
        if (dictData == null) {
            throw new BusinessException(22006, "字典数据不存在");
        }
        validateStatus(dto.getStatus());
        String dictTypeCode = validateDictTypeExists(dto.getDictTypeCode());
        validateDictDataLabel(dictTypeCode, dto.getLabel(), id);
        validateDictDataValue(dictTypeCode, dto.getValue(), id);

        dictData.setDictTypeCode(dictTypeCode);
        dictData.setLabel(normalizeText(dto.getLabel()));
        dictData.setValue(normalizeText(dto.getValue()));
        dictData.setSortNo(normalizeSort(dto.getSortNo()));
        dictData.setStatus(dto.getStatus());
        dictData.setRemark(normalizeText(dto.getRemark()));
        sysDictDataMapper.updateById(dictData);
    }

    @Override
    public void updateDictDataStatus(Long id, Integer status) {
        validateStatus(status);
        SysDictData dictData = sysDictDataMapper.selectById(id);
        if (dictData == null) {
            throw new BusinessException(22006, "字典数据不存在");
        }
        dictData.setStatus(status);
        sysDictDataMapper.updateById(dictData);
    }

    private Map<String, Integer> buildDataCountMap(List<SysDictType> dictTypes) {
        if (dictTypes.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<String> dictCodes = dictTypes.stream().map(SysDictType::getDictCode).collect(Collectors.toSet());
        return sysDictDataMapper.selectList(
            Wrappers.<SysDictData>lambdaQuery()
                .in(SysDictData::getDictTypeCode, dictCodes)
        ).stream().collect(Collectors.toMap(
            SysDictData::getDictTypeCode,
            item -> 1,
            Integer::sum
        ));
    }

    private Map<String, String> buildDictNameMap(List<SysDictData> dictDataList) {
        if (dictDataList.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<String> dictCodes = dictDataList.stream().map(SysDictData::getDictTypeCode).collect(Collectors.toSet());
        return sysDictTypeMapper.selectList(
            Wrappers.<SysDictType>lambdaQuery().in(SysDictType::getDictCode, dictCodes)
        ).stream().collect(Collectors.toMap(SysDictType::getDictCode, SysDictType::getDictName));
    }

    private void validateDictTypeCode(String dictCode, Long excludedId) {
        String normalizedCode = normalizeDictCode(dictCode);
        if (!StringUtils.hasText(normalizedCode)) {
            throw new BusinessException(22002, "字典编码不能为空");
        }
        LambdaQueryWrapper<SysDictType> wrapper = Wrappers.<SysDictType>lambdaQuery()
            .eq(SysDictType::getDictCode, normalizedCode);
        if (excludedId != null) {
            wrapper.ne(SysDictType::getId, excludedId);
        }
        if (sysDictTypeMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(22003, "字典编码已存在");
        }
    }

    private void validateDictTypeName(String dictName, Long excludedId) {
        String normalizedName = normalizeText(dictName);
        if (!StringUtils.hasText(normalizedName)) {
            throw new BusinessException(22004, "字典名称不能为空");
        }
        LambdaQueryWrapper<SysDictType> wrapper = Wrappers.<SysDictType>lambdaQuery()
            .eq(SysDictType::getDictName, normalizedName);
        if (excludedId != null) {
            wrapper.ne(SysDictType::getId, excludedId);
        }
        if (sysDictTypeMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(22005, "字典名称已存在");
        }
    }

    private String validateDictTypeExists(String dictTypeCode) {
        String normalizedCode = normalizeDictCode(dictTypeCode);
        if (!StringUtils.hasText(normalizedCode)) {
            throw new BusinessException(22007, "字典类型编码不能为空");
        }
        Long count = sysDictTypeMapper.selectCount(
            Wrappers.<SysDictType>lambdaQuery()
                .eq(SysDictType::getDictCode, normalizedCode)
        );
        if (count == null || count == 0) {
            throw new BusinessException(22008, "字典类型不存在");
        }
        return normalizedCode;
    }

    private void validateDictDataLabel(String dictTypeCode, String label, Long excludedId) {
        String normalizedLabel = normalizeText(label);
        if (!StringUtils.hasText(normalizedLabel)) {
            throw new BusinessException(22009, "字典标签不能为空");
        }
        LambdaQueryWrapper<SysDictData> wrapper = Wrappers.<SysDictData>lambdaQuery()
            .eq(SysDictData::getDictTypeCode, dictTypeCode)
            .eq(SysDictData::getLabel, normalizedLabel);
        if (excludedId != null) {
            wrapper.ne(SysDictData::getId, excludedId);
        }
        if (sysDictDataMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(22010, "同一字典类型下标签已存在");
        }
    }

    private void validateDictDataValue(String dictTypeCode, String value, Long excludedId) {
        String normalizedValue = normalizeText(value);
        if (!StringUtils.hasText(normalizedValue)) {
            throw new BusinessException(22011, "字典值不能为空");
        }
        LambdaQueryWrapper<SysDictData> wrapper = Wrappers.<SysDictData>lambdaQuery()
            .eq(SysDictData::getDictTypeCode, dictTypeCode)
            .eq(SysDictData::getValue, normalizedValue);
        if (excludedId != null) {
            wrapper.ne(SysDictData::getId, excludedId);
        }
        if (sysDictDataMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(22012, "同一字典类型下字典值已存在");
        }
    }

    private void validateStatus(Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(22013, "状态值无效");
        }
    }

    private Integer normalizeSort(Integer sortNo) {
        return sortNo == null ? 0 : sortNo;
    }

    private String normalizeDictCode(String dictCode) {
        return StringUtils.hasText(dictCode) ? dictCode.trim().toUpperCase() : "";
    }

    private String normalizeText(String text) {
        return StringUtils.hasText(text) ? text.trim() : null;
    }

    private String translateStatus(Integer status) {
        return status != null && status == 1 ? "启用" : "停用";
    }
}
