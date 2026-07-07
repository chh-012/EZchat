package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 朋友圈评论
 */
@Data
@TableName("wx_moment_comment")
public class MomentComment {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer momentId;
    private Integer userId;

    private String content;

    /** 回复谁（显示「回复 某某：」） */
    private Integer replyToUserId;

    private Integer parentId;

    private LocalDateTime createTime;

    @TableField(exist = false)
    private User user;

    @TableField(exist = false)
    private User replyToUser;
}
