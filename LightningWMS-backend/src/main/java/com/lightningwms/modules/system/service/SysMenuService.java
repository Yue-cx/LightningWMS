package com.lightningwms.modules.system.service;

import com.lightningwms.modules.system.dto.MenuSaveDTO;
import com.lightningwms.modules.system.vo.MenuDetailVO;
import com.lightningwms.modules.system.vo.MenuTreeVO;

import java.util.List;

public interface SysMenuService {

    List<MenuTreeVO> listMenuTree();

    List<MenuTreeVO> listMenusByUserId(Long userId);

    MenuDetailVO getMenuDetail(Long id);

    void createMenu(MenuSaveDTO dto);

    void updateMenu(Long id, MenuSaveDTO dto);

    void updateStatus(Long id, Integer status);
}
