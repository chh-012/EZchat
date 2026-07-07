package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.GroupMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * 群成员 Mapper
 */
@Mapper
public interface GroupMemberMapper extends BaseMapper<GroupMember> {
}
