package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.FriendRequest;
import org.apache.ibatis.annotations.Mapper;

/**
 * 好友申请 Mapper（仅使用 MyBatis-Plus BaseMapper，无手写 SQL）
 */
@Mapper
public interface FriendRequestMapper extends BaseMapper<FriendRequest> {
}
