package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 群聊实体
 */
@Data
@TableName("wx_group")
public class ChatGroup {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String name;
    private String avatar;

    /** 群主 */
    private Integer ownerId;

    /** 群公告 */
    private String announcement;

    private LocalDateTime createTime;

    /** 群主用户信息 */
    @TableField(exist = false)
    private User owner;
}
