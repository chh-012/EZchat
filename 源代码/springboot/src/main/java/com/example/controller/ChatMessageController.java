package com.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.Result;
import com.example.entity.ChatMessage;
import com.example.service.ChatMessageService;
import com.example.util.TokenUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 聊天消息（历史、会话列表、HTTP 撤回）
 */
@RestController
@RequestMapping("/chat")
public class ChatMessageController {

    @Resource
    private ChatMessageService chatMessageService;

    /**
     * 会话列表：私聊 + 群最后一条消息
     */
    @GetMapping("/conversations")
    public Result<?> conversations() {
        return Result.success(chatMessageService.conversationOverview(TokenUtils.requireLogin().getId()));
    }

    /**
     * 私聊历史
     */
    @GetMapping("/private/history")
    public Result<?> privateHistory(@RequestParam Integer otherUserId,
                                    @RequestParam(defaultValue = "1") Integer currentPage,
                                    @RequestParam(defaultValue = "20") Integer pageSize) {
        Page<ChatMessage> page = chatMessageService.pagePrivateHistory(
                TokenUtils.requireLogin().getId(), otherUserId, currentPage, pageSize);
        return Result.success(page);
    }

    /**
     * 群历史
     */
    @GetMapping("/group/history")
    public Result<?> groupHistory(@RequestParam Integer groupId,
                                  @RequestParam(defaultValue = "1") Integer currentPage,
                                  @RequestParam(defaultValue = "20") Integer pageSize) {
        Page<ChatMessage> page = chatMessageService.pageGroupHistory(
                TokenUtils.requireLogin().getId(), groupId, currentPage, pageSize);
        return Result.success(page);
    }

    /**
     * HTTP 撤回（与 WebSocket 一致）
     */
    @PostMapping("/recall")
    public Result<?> recall(@RequestBody Map<String, Long> body) {
        Long mid = body.get("messageId");
        ChatMessage m = chatMessageService.recallMessage(mid, TokenUtils.requireLogin().getId());
        return Result.success(m);
    }
}
