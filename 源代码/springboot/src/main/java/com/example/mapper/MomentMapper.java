package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.Moment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 朋友圈 Mapper
 */
@Mapper
public interface MomentMapper extends BaseMapper<Moment> {
}
