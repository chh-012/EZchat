package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 好友申请实体
 */
@Data
@TableName("wx_friend_request")
public class FriendRequest {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 申请人 */
    private Integer fromUserId;

    /** 被申请人 */
    private Integer toUserId;

    /** 0待处理 1已同意 2已拒绝 */
    private Integer status;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 申请人信息（非表字段） */
    @TableField(exist = false)
    private User fromUser;

    /** 被申请人信息（非表字段） */
    @TableField(exist = false)
    private User toUser;
}
