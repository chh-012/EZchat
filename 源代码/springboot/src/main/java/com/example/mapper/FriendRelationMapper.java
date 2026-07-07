package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.FriendRelation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 好友关系 Mapper
 */
@Mapper
public interface FriendRelationMapper extends BaseMapper<FriendRelation> {
}
