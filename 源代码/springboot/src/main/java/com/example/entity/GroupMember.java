package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 群成员实体
 */
@Data
@TableName("wx_group_member")
public class GroupMember {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer groupId;
    private Integer userId;

    /** 0成员 1管理员 2群主 */
    private Integer role;

    private LocalDateTime createTime;

    /** 成员用户 */
    @TableField(exist = false)
    private User user;
}
