package com.example.service;

import cn.hutool.core.collection.CollUtil;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.entity.Menu;
import com.example.entity.Role;
import com.example.entity.RoleMenu;
import com.example.mapper.MenuMapper;
import com.example.mapper.RoleMapper;
import com.example.mapper.RoleMenuMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 角色业务层
 */
@Service
public class RoleService{
    @Resource
    private RoleMapper roleMapper;

    @Resource
    private RoleMenuMapper roleMenuMapper;

    @Resource
    private MenuMapper menuMapper;
    /**
     * 新增角色
     */
    public int create(Role role) {
        return roleMapper.insert(role);
    }

    /**
     * 更新角色
     */
    public int updateById(Role role) {
        return roleMapper.updateById(role);
    }

    /**
     * 根据ID删除角色
     */
    public int deleteById(Integer id) {
        return roleMapper.deleteById(id);
    }

    /**
     * 批量删除角色
     */
    public int deleteBatch(List<Integer> ids) {
        return roleMapper.deleteBatchIds(ids);
    }

    /**
     * 查询所有角色
     */
    public List<Role> getAll() {
        return roleMapper.selectList(null);
    }

    /**
     * 根据ID查询角色
     */
    public Role getById(Integer id) {
        return roleMapper.selectById(id);
    }

    /**
     * 分页查询角色
     */
    public Page<Role> getByPage(String name, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<Role> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.orderByDesc(Role::getId);
        if (StringUtils.isNotBlank(name)) {
            queryWrapper.like(Role::getName, name);

        }
        return roleMapper.selectPage(new Page<>(pageNum,pageSize),queryWrapper);
    }
}
