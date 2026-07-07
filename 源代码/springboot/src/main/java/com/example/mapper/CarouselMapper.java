package com.example.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.Carousel;
import org.apache.ibatis.annotations.Mapper;

/**
 * 轮播图Mapper接口
 */
@Mapper
public interface CarouselMapper extends BaseMapper<Carousel> {
}
