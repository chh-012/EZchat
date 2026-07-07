package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.MomentComment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 朋友圈评论 Mapper
 */
@Mapper
public interface MomentCommentMapper extends BaseMapper<MomentComment> {
}
