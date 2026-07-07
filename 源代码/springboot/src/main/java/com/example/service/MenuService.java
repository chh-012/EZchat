package com.example.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.entity.Menu;
import com.example.mapper.MenuMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 菜单业务层
 */
@Service
public class MenuService {
    @Resource
    MenuMapper menuMapper;


    /**
     * 新增菜单
     */
    public int create(Menu menu) {
        return menuMapper.insert(menu);
    }

    /**
     * 更新菜单
     */
    public int updateById(Menu menu) {
        return menuMapper.updateById(menu);
    }

    /**
     * 根据ID删除菜单
     */
    public int deleteById(Integer id) {
        return menuMapper.deleteById(id);
    }

    /**
     * 批量删除菜单
     */
    public int deleteBatch(List<Integer> ids) {
        return menuMapper.deleteBatchIds(ids);
    }

    /**
     * 根据ID查询菜单
     */
    public Menu getById(Integer id) {
        return menuMapper.selectById(id);
    }

    /**
     * 查询所有菜单（树形结构）
     */
    public List<Menu> getAll(String name) {
        LambdaQueryWrapper<Menu> queryWrapper = Wrappers.<Menu>lambdaQuery();
        queryWrapper.orderByAsc(Menu::getSortNum);
        if (StrUtil.isNotBlank(name)) {
            queryWrapper.like(Menu::getName, name);
        }
        // 查询所有数据
        List<Menu> list = menuMapper.selectList(queryWrapper);
        // 找出pid为null的一级菜单
        List<Menu> parentNodes = list.stream().filter(menu -> menu.getPid() == null).collect(Collectors.toList());
        // 找出一级菜单的子菜单
        for (Menu menu : parentNodes) {
            // 筛选所有数据中pid=父级id的数据就是二级菜单
            menu.setChildren(list.stream().filter(m -> menu.getId().equals(m.getPid())).collect(Collectors.toList()));
        }
        return parentNodes;
    }


    /**
     * 获取所有菜单ID
     */
    public List<Integer> getAllIds() {
        return menuMapper.selectList(null).stream()
                .map(Menu::getId)
                .collect(Collectors.toList()); // 显式收集为 List，终止 Stream 操作;
    }
}
