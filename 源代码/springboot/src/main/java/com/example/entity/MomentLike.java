package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 朋友圈点赞
 */
@Data
@TableName("wx_moment_like")
public class MomentLike {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer momentId;
    private Integer userId;

    private LocalDateTime createTime;
}
