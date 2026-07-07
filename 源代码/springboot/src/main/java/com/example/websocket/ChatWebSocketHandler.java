package com.example.websocket;

import cn.hutool.json.JSONUtil;
import com.example.common.ChatConstants;
import com.example.dto.WsClientCommand;
import com.example.entity.ChatMessage;
import com.example.exception.ServiceException;
import com.example.service.ChatMessageService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 聊天 WebSocket：收发 JSON 指令，推送新消息/撤回结果
 */
@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    @Resource
    private ChatMessageService chatMessageService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Integer userId = (Integer) session.getAttributes().get("userId");
        if (userId != null) {
            ChatSessionManager.bind(userId, session);
            sendJson(session, pongEnvelope("CONNECTED", userId));
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        Integer userId = (Integer) session.getAttributes().get("userId");
        if (userId == null) {
            return;
        }
        try {
            WsClientCommand cmd = JSONUtil.toBean(message.getPayload(), WsClientCommand.class);
            if (cmd == null || cmd.getAction() == null) {
                return;
            }
            if ("PING".equalsIgnoreCase(cmd.getAction())) {
                sendJson(session, pongEnvelope("PONG", null));
                return;
            }
            if ("RECALL".equalsIgnoreCase(cmd.getAction())) {
                ChatMessage m = chatMessageService.recallMessage(cmd.getMessageId(), userId);
                // recallMessage 内已推送 RECALLED
                sendJson(session, pongEnvelope("RECALL_OK", m.getId()));
                return;
            }
            if ("SEND".equalsIgnoreCase(cmd.getAction())) {
                ChatMessage saved;
                if (ChatConstants.CAT_PRIVATE.equals(cmd.getCategory())) {
                    saved = chatMessageService.savePrivateMessage(userId, cmd.getToUserId(),
                            cmd.getMsgType(), cmd.getContent(), cmd.getMediaUrl(),
                            cmd.getFileName(), cmd.getFileSize(), cmd.getQuoteMessageId(), cmd.getAtUserIds());
                } else if (ChatConstants.CAT_GROUP.equals(cmd.getCategory())) {
                    saved = chatMessageService.saveGroupMessage(userId, cmd.getGroupId(),
                            cmd.getMsgType(), cmd.getContent(), cmd.getMediaUrl(),
                            cmd.getFileName(), cmd.getFileSize(), cmd.getQuoteMessageId(), cmd.getAtUserIds());
                } else {
                    throw new ServiceException("未知会话类型");
                }
                chatMessageService.broadcastNewMessage(saved);
                return;
            }
        } catch (ServiceException e) {
            sendJson(session, errorEnvelope(e.getMessage()));
        } catch (Exception e) {
            sendJson(session, errorEnvelope("处理失败"));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Integer userId = (Integer) session.getAttributes().get("userId");
        if (userId != null) {
            ChatSessionManager.unbind(userId);
        }
    }

    private Map<String, Object> pongEnvelope(String event, Object payload) {
        Map<String, Object> m = new HashMap<>();
        m.put("event", event);
        m.put("payload", payload);
        return m;
    }

    private Map<String, Object> errorEnvelope(String msg) {
        Map<String, Object> m = new HashMap<>();
        m.put("event", "ERROR");
        m.put("msg", msg);
        return m;
    }

    private void sendJson(WebSocketSession session, Object obj) {
        if (session == null || !session.isOpen()) {
            return;
        }
        try {
            session.sendMessage(new TextMessage(JSONUtil.toJsonStr(obj)));
        } catch (Exception ignored) {
        }
    }
}
