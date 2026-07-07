package com.example.controller;


import com.example.common.Result;
import com.example.entity.Role;
import com.example.entity.RoleMenu;
import com.example.service.RoleMenuService;
import com.example.service.RoleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 角色菜单关联控制器
 */
@RestController
@RequestMapping("/roleMenu")
public class RoleMenuController {

    @Resource
    private RoleService roleService;

    @Resource
    private RoleMenuService roleMenuService;

    /**
     * 设置角色菜单
     */
    @PostMapping("/{roleId}")
    public Result setRoleMenu(@PathVariable Integer roleId, @RequestBody List<Integer> menuIds) {
        roleMenuService.setRoleMenu(roleId, menuIds);
        return Result.success();
    }

    /**
     * 根据角色ID查询菜单
     */
    @GetMapping("/{roleId}")
    public Result getById(@PathVariable Integer roleId) {
        return Result.success( roleMenuService.getById(roleId));
    }

}

