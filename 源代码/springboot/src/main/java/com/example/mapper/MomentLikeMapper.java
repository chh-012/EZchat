package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.MomentLike;
import org.apache.ibatis.annotations.Mapper;

/**
 * 朋友圈点赞 Mapper
 */
@Mapper
public interface MomentLikeMapper extends BaseMapper<MomentLike> {
}
