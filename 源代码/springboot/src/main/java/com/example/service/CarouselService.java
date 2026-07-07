package com.example.service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.entity.Carousel;
import com.example.mapper.CarouselMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 轮播图业务层
 */
@Service
public class CarouselService {
    @Resource
    CarouselMapper carouselMapper;

    /**
     * 新增轮播图
     */
    public int create(Carousel carousel) {
        return carouselMapper.insert(carousel);
    }

    /**
     * 更新轮播图
     */
    public int updateById(Carousel carousel) {
        return carouselMapper.updateById(carousel);
    }

    /**
     * 根据ID删除轮播图
     */
    public int deleteById(Integer id) {
        return carouselMapper.deleteById(id);
    }

    /**
     * 批量删除轮播图
     */
    public int deleteBatch(List<Integer> ids) {
        return carouselMapper.deleteBatchIds(ids);
    }

    /**
     * 查询所有轮播图
     */
    public List<Carousel> getAll() {
        return carouselMapper.selectList(null);
    }

    /**
     * 根据ID查询轮播图
     */
    public Carousel getById(Integer id) {
        return carouselMapper.selectById(id);
    }

    /**
     * 分页查询轮播图
     */
    public Page<Carousel> getByPage(String url, Integer currentPage, Integer pageSize) {
        LambdaQueryWrapper<Carousel> queryWrapper = Wrappers.lambdaQuery();
        if (StringUtils.isNotBlank(url)) {
            queryWrapper.like(Carousel::getUrl, url);
        }
        return carouselMapper.selectPage(new Page<>(currentPage, pageSize), queryWrapper);
    }
}
