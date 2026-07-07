package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天消息（私聊/群聊）
 */
@Data
@TableName("wx_message")
public class ChatMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** PRIVATE / GROUP */
    private String category;

    private Integer fromUserId;

    /** 私聊：接收方 */
    private Integer toUserId;

    /** 群聊 */
    private Integer groupId;

    /** TEXT IMAGE VIDEO FILE */
    private String msgType;

    private String content;
    private String mediaUrl;
    private String fileName;
    private Long fileSize;

    private Long quoteMessageId;
    private String atUserIds;

    /** 0否 1是 */
    private Integer recalled;

    private LocalDateTime createTime;

    /** 发送者 */
    @TableField(exist = false)
    private User fromUser;

    /** 被引用消息摘要 */
    @TableField(exist = false)
    private ChatMessage quoteMessage;
}
