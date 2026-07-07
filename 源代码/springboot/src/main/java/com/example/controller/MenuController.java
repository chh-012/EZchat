package com.example.controller;

import com.example.common.Result;
import com.example.entity.Menu;
import com.example.service.DictService;
import com.example.service.MenuService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


import org.springframework.web.bind.annotation.RestController;

/**
 * 菜单控制器
 */
@RestController
@RequestMapping("/menu")
public class MenuController {

    @Resource
    private MenuService menuService;

    @Resource
    private DictService dictService;

    /**
     * 新增菜单
     */
    @PostMapping
    public Result create(@RequestBody Menu menu) {
        return Result.success(menuService.create(menu));
    }

    /**
     * 更新菜单
     */
    @PutMapping
    public Result updateById(@RequestBody Menu menu) {
        return Result.success(menuService.updateById(menu));
    }

    /**
     * 根据ID删除菜单
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Integer id) {
        return Result.success(menuService.deleteById(id));
    }

    /**
     * 批量删除菜单
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        menuService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 查询所有菜单
     */
    @GetMapping
    public Result getAll(@RequestParam(defaultValue = "") String name) {
        return Result.success(menuService.getAll(name));
    }

    /**
     * 获取所有菜单ID
     */
    @GetMapping("/ids")
    public Result getAllIds() {
        return Result.success(menuService.getAllIds());//[id1,id2]
    }

    /**
     * 根据ID查询菜单
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(menuService.getById(id));
    }

    /**
     * 获取所有图标
     */
    @GetMapping("/icons")
    public Result getAllIcons() {
        return Result.success(dictService.getAllIcons());
    }

}

