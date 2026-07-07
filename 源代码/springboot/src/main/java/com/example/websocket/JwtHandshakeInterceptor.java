package com.example.websocket;

import cn.hutool.core.util.StrUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.example.entity.User;
import com.example.service.UserService;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Map;

/**
 * WebSocket 握手：从 URL 查询参数 token 校验 JWT，将 userId 放入 Session 属性
 */
@Component
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    @Resource
    private UserService userService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        if (!(request instanceof ServletServerHttpRequest)) {
            return false;
        }
        String query = ((ServletServerHttpRequest) request).getServletRequest().getQueryString();
        String token = extractToken(query);
        if (StrUtil.isBlank(token)) {
            return false;
        }
        String userIdStr;
        try {
            userIdStr = JWT.decode(token).getAudience().get(0);
        } catch (JWTDecodeException e) {
            return false;
        }
        User user = userService.getById(Integer.valueOf(userIdStr));
        if (user == null) {
            return false;
        }
        try {
            JWTVerifier verifier = JWT.require(Algorithm.HMAC256(user.getPassword())).build();
            verifier.verify(token);
        } catch (JWTVerificationException e) {
            return false;
        }
        attributes.put("userId", user.getId());
        return true;
    }

    private String extractToken(String query) {
        if (query == null) {
            return null;
        }
        for (String part : query.split("&")) {
            int i = part.indexOf('=');
            if (i > 0 && "token".equals(part.substring(0, i))) {
                String v = part.substring(i + 1);
                try {
                    // Java 8：decode 第二参数为编码名字符串（Java 10+ 才支持 Charset 重载）
                    return URLDecoder.decode(v, "UTF-8");
                } catch (UnsupportedEncodingException e) {
                    return v;
                }
            }
        }
        return null;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
    }
}
