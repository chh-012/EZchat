package com.example.controller;


import com.example.common.Result;
import com.example.entity.Carousel;
import com.example.service.CarouselService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 轮播图控制器
 */
@RestController
@RequestMapping("/carousel")
public class CarouselController {

    @Resource
    private CarouselService carouselService;


    /**
     * 新增轮播图
     */
    @PostMapping
    public Result create(@RequestBody Carousel carousel) {
        carouselService.create(carousel);
        return Result.success();
    }

    /**
     * 更新轮播图
     */
    @PutMapping
    public Result updateById(@RequestBody Carousel carousel) {
        carouselService.updateById(carousel);
        return Result.success();
    }

    /**
     * 根据ID删除轮播图
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        carouselService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除轮播图
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        carouselService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 查询所有轮播图
     */
    @GetMapping
    public Result getAll() {
        return Result.success(carouselService.getAll());
    }

    /**
     * 根据ID查询轮播图
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(carouselService.getById(id));
    }

    /**
     * 分页查询轮播图
     */
    @GetMapping("/page")
    public Result getByPage(@RequestParam(defaultValue = "") String url,
                            @RequestParam Integer currentPage,
                            @RequestParam Integer pageSize) {
        return Result.success(carouselService.getByPage(url,currentPage,pageSize));
    }

}

