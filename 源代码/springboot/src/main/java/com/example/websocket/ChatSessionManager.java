package com.example.websocket;

import cn.hutool.json.JSONUtil;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 在线会话管理：按用户 ID 绑定 WebSocket，用于推送消息
 */
public final class ChatSessionManager {

    private static final Map<Integer, WebSocketSession> SESSIONS = new ConcurrentHashMap<>();

    private ChatSessionManager() {
    }

    public static void bind(Integer userId, WebSocketSession session) {
        SESSIONS.put(userId, session);
    }

    public static void unbind(Integer userId) {
        SESSIONS.remove(userId);
    }

    /**
     * 向指定用户推送 JSON 对象
     */
    public static void sendToUser(Integer userId, Object payload) {
        WebSocketSession s = SESSIONS.get(userId);
        if (s == null || !s.isOpen()) {
            return;
        }
        try {
            s.sendMessage(new TextMessage(JSONUtil.toJsonStr(payload)));
        } catch (IOException ignored) {
            SESSIONS.remove(userId);
        }
    }

    /**
     * 向多人推送（群消息）
     */
    public static void sendToUsers(Set<Integer> userIds, Object payload) {
        if (userIds == null) {
            return;
        }
        for (Integer uid : userIds) {
            sendToUser(uid, payload);
        }
    }
}
