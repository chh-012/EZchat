package com.example.dto;

import lombok.Data;

import java.util.List;

/**
 * WebSocket 客户端发送的命令（JSON 反序列化）
 */
@Data
public class WsClientCommand {

    /** SEND / RECALL / PING */
    private String action;

    private String category;

    private Integer toUserId;
    private Integer groupId;

    private String msgType;
    private String content;
    private String mediaUrl;
    private String fileName;
    private Long fileSize;

    private Long quoteMessageId;
    private List<Integer> atUserIds;

    private Long messageId;
}
