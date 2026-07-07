package com.example.controller;


import com.example.common.Result;
import com.example.entity.Role;
import com.example.service.RoleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 角色控制器
 */
@RestController
@RequestMapping("/role")
public class RoleController {

    @Resource
    private RoleService roleService;

    /**
     * 新增角色
     */
    @PostMapping
    public Result create(@RequestBody Role role) {
        roleService.create(role);
        return Result.success();
    }

    /**
     * 更新角色
     */
    @PutMapping
    public Result updateById(@RequestBody Role role) {
        roleService.updateById(role);
        return Result.success();
    }

    /**
     * 根据ID删除角色
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Integer id) {
        roleService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除角色
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        roleService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 查询所有角色
     */
    @GetMapping
    public Result getAll() {
        return Result.success(roleService.getAll());
    }

    /**
     * 根据ID查询角色
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(roleService.getById(id));
    }

    /**
     * 分页查询角色
     */
    @GetMapping("/page")
    public Result getByPage(@RequestParam(defaultValue = "") String name,
                           @RequestParam Integer currentPage,
                           @RequestParam Integer pageSize) {
        return Result.success(roleService.getByPage(name,currentPage,pageSize));
    }
}

