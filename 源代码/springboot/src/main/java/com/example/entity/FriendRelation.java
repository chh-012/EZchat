package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 好友关系实体（单向一行：userId 的好友为 friendId）
 */
@Data
@TableName("wx_friend")
public class FriendRelation {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer userId;
    private Integer friendId;

    /** 备注名 */
    private String remark;

    private LocalDateTime createTime;

    /** 好友用户详情 */
    @TableField(exist = false)
    private User friendUser;
}
