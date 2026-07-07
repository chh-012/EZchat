package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 朋友圈动态
 */
@Data
@TableName("wx_moment")
public class Moment {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    private String content;

    /** 图片 URL 的 JSON 数组字符串 */
    private String imagesJson;

    private LocalDateTime createTime;

    /** 发布者 */
    @TableField(exist = false)
    private User user;

    /** 评论列表（接口组装） */
    @TableField(exist = false)
    private List<MomentComment> comments;

    /** 点赞用户 id 列表（接口组装） */
    @TableField(exist = false)
    private List<Integer> likeUserIds;

    /** 点赞用户（头像、昵称，顺序同点赞时间） */
    @TableField(exist = false)
    private List<User> likeUsers;

    /** 当前用户是否已赞 */
    @TableField(exist = false)
    private Boolean liked;
}
