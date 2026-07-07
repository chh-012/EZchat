package com.example.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.ChatConstants;
import com.example.entity.ChatMessage;
import com.example.entity.ChatGroup;
import com.example.entity.FriendRelation;
import com.example.entity.User;
import com.example.exception.ServiceException;
import com.example.mapper.ChatMessageMapper;
import com.example.mapper.FriendRelationMapper;
import com.example.mapper.UserMapper;
import com.example.websocket.ChatSessionManager;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 聊天消息：发送、历史、撤回、会话列表数据组装
 */
@Service
public class ChatMessageService {

    @Resource
    private ChatMessageMapper chatMessageMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private FriendService friendService;

    @Resource
    private ChatGroupService chatGroupService;

    @Resource
    private FriendRelationMapper friendRelationMapper;

    /**
     * 保存私聊消息（业务校验后落库）
     */
    public ChatMessage savePrivateMessage(Integer fromUserId, Integer toUserId, String msgType,
                                          String content, String mediaUrl, String fileName, Long fileSize,
                                          Long quoteMessageId, List<Integer> atUserIds) {
        if (!friendService.isFriend(fromUserId, toUserId)) {
            throw new ServiceException("非好友不能发消息");
        }
        ChatMessage m = buildBaseMessage(ChatConstants.CAT_PRIVATE, msgType, fromUserId, content, mediaUrl, fileName, fileSize, quoteMessageId, atUserIds);
        m.setToUserId(toUserId);
        m.setGroupId(null);
        chatMessageMapper.insert(m);
        return enrichMessage(chatMessageMapper.selectById(m.getId()));
    }

    /**
     * 保存群消息
     */
    public ChatMessage saveGroupMessage(Integer fromUserId, Integer groupId, String msgType,
                                        String content, String mediaUrl, String fileName, Long fileSize,
                                        Long quoteMessageId, List<Integer> atUserIds) {
        if (!chatGroupService.isMember(groupId, fromUserId)) {
            throw new ServiceException("您不在该群");
        }
        ChatMessage m = buildBaseMessage(ChatConstants.CAT_GROUP, msgType, fromUserId, content, mediaUrl, fileName, fileSize, quoteMessageId, atUserIds);
        m.setToUserId(null);
        m.setGroupId(groupId);
        chatMessageMapper.insert(m);
        return enrichMessage(chatMessageMapper.selectById(m.getId()));
    }

    private ChatMessage buildBaseMessage(String category, String msgType, Integer fromUserId,
                                         String content, String mediaUrl, String fileName, Long fileSize,
                                         Long quoteMessageId, List<Integer> atUserIds) {
        ChatMessage m = new ChatMessage();
        m.setCategory(category);
        m.setMsgType(msgType == null ? ChatConstants.MSG_TEXT : msgType);
        m.setFromUserId(fromUserId);
        m.setContent(content);
        m.setMediaUrl(mediaUrl);
        m.setFileName(fileName);
        m.setFileSize(fileSize);
        m.setQuoteMessageId(quoteMessageId);
        if (atUserIds != null && !atUserIds.isEmpty()) {
            m.setAtUserIds(atUserIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        }
        m.setRecalled(0);
        m.setCreateTime(LocalDateTime.now());
        return m;
    }

    /**
     * 填充发送者、引用消息
     */
    public ChatMessage enrichMessage(ChatMessage m) {
        if (m == null) {
            return null;
        }
        User u = userMapper.selectById(m.getFromUserId());
        if (u != null) {
            u.setPassword(null);
            m.setFromUser(u);
        }
        if (m.getQuoteMessageId() != null) {
            ChatMessage q = chatMessageMapper.selectById(m.getQuoteMessageId());
            if (q != null) {
                User qu = userMapper.selectById(q.getFromUserId());
                if (qu != null) {
                    qu.setPassword(null);
                    q.setFromUser(qu);
                }
                m.setQuoteMessage(q);
            }
        }
        return m;
    }

    /**
     * 私聊历史分页
     */
    public Page<ChatMessage> pagePrivateHistory(Integer me, Integer other, int current, int size) {
        if (!friendService.isFriend(me, other)) {
            throw new ServiceException("非好友无法查看记录");
        }
        LambdaQueryWrapper<ChatMessage> w = Wrappers.<ChatMessage>lambdaQuery()
                .eq(ChatMessage::getCategory, ChatConstants.CAT_PRIVATE)
                .and(x -> x.and(a -> a.eq(ChatMessage::getFromUserId, me).eq(ChatMessage::getToUserId, other))
                        .or(a -> a.eq(ChatMessage::getFromUserId, other).eq(ChatMessage::getToUserId, me)))
                .orderByDesc(ChatMessage::getCreateTime);
        Page<ChatMessage> page = chatMessageMapper.selectPage(new Page<>(current, size), w);
        for (ChatMessage cm : page.getRecords()) {
            enrichMessage(cm);
        }
        return page;
    }

    /**
     * 群历史分页
     */
    public Page<ChatMessage> pageGroupHistory(Integer userId, Integer groupId, int current, int size) {
        if (!chatGroupService.isMember(groupId, userId)) {
            throw new ServiceException("无权查看群消息");
        }
        LambdaQueryWrapper<ChatMessage> w = Wrappers.<ChatMessage>lambdaQuery()
                .eq(ChatMessage::getCategory, ChatConstants.CAT_GROUP)
                .eq(ChatMessage::getGroupId, groupId)
                .orderByDesc(ChatMessage::getCreateTime);
        Page<ChatMessage> page = chatMessageMapper.selectPage(new Page<>(current, size), w);
        for (ChatMessage cm : page.getRecords()) {
            enrichMessage(cm);
        }
        return page;
    }

    /**
     * 撤回消息（2 分钟内，仅发送者）
     */
    public ChatMessage recallMessage(Long messageId, Integer operatorId) {
        ChatMessage m = chatMessageMapper.selectById(messageId);
        if (m == null) {
            throw new ServiceException("消息不存在");
        }
        if (!m.getFromUserId().equals(operatorId)) {
            throw new ServiceException("只能撤回自己的消息");
        }
        if (m.getRecalled() != null && m.getRecalled() == 1) {
            return m;
        }
        long minutes = ChronoUnit.MINUTES.between(m.getCreateTime(), LocalDateTime.now());
        if (minutes > 2) {
            throw new ServiceException("超过2分钟不能撤回");
        }
        m.setRecalled(1);
        chatMessageMapper.updateById(m);
        pushRecall(m);
        return m;
    }

    /**
     * 撤回事件推送给会话相关用户
     */
    private void pushRecall(ChatMessage m) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("messageId", m.getId());
        Map<String, Object> env = new HashMap<>();
        env.put("event", "RECALLED");
        env.put("payload", payload);
        if (ChatConstants.CAT_PRIVATE.equals(m.getCategory())) {
            ChatSessionManager.sendToUser(m.getFromUserId(), env);
            ChatSessionManager.sendToUser(m.getToUserId(), env);
        } else if (m.getGroupId() != null) {
            ChatSessionManager.sendToUsers(chatGroupService.memberUserIds(m.getGroupId()), env);
        }
    }

    /**
     * WebSocket 推送新消息给会话参与者
     */
    public void broadcastNewMessage(ChatMessage m) {
        Map<String, Object> env = new HashMap<>();
        env.put("event", "MESSAGE");
        env.put("payload", m);
        if (ChatConstants.CAT_PRIVATE.equals(m.getCategory())) {
            ChatSessionManager.sendToUser(m.getToUserId(), env);
            ChatSessionManager.sendToUser(m.getFromUserId(), env);
        } else if (m.getGroupId() != null) {
            ChatSessionManager.sendToUsers(chatGroupService.memberUserIds(m.getGroupId()), env);
        }
    }

    /**
     * 两人之间最后一条消息
     */
    public ChatMessage lastPrivateBetween(Integer a, Integer b) {
        LambdaQueryWrapper<ChatMessage> w = Wrappers.<ChatMessage>lambdaQuery()
                .eq(ChatMessage::getCategory, ChatConstants.CAT_PRIVATE)
                .and(x -> x.and(y -> y.eq(ChatMessage::getFromUserId, a).eq(ChatMessage::getToUserId, b))
                        .or(y -> y.eq(ChatMessage::getFromUserId, b).eq(ChatMessage::getToUserId, a)))
                .orderByDesc(ChatMessage::getCreateTime);
        Page<ChatMessage> p = chatMessageMapper.selectPage(new Page<>(1, 1), w);
        if (p.getRecords().isEmpty()) {
            return null;
        }
        return enrichMessage(p.getRecords().get(0));
    }

    /**
     * 群最后一条消息
     */
    public ChatMessage lastGroupMessage(Integer groupId) {
        LambdaQueryWrapper<ChatMessage> w = Wrappers.<ChatMessage>lambdaQuery()
                .eq(ChatMessage::getCategory, ChatConstants.CAT_GROUP)
                .eq(ChatMessage::getGroupId, groupId)
                .orderByDesc(ChatMessage::getCreateTime);
        Page<ChatMessage> p = chatMessageMapper.selectPage(new Page<>(1, 1), w);
        if (p.getRecords().isEmpty()) {
            return null;
        }
        return enrichMessage(p.getRecords().get(0));
    }

    /**
     * 会话列表：私聊 + 群
     */
    public Map<String, Object> conversationOverview(Integer userId) {
        List<Map<String, Object>> privates = new ArrayList<>();
        List<FriendRelation> friends = friendRelationMapper.selectList(
                Wrappers.<FriendRelation>lambdaQuery().eq(FriendRelation::getUserId, userId));
        for (FriendRelation fr : friends) {
            User u = userMapper.selectById(fr.getFriendId());
            if (u != null) {
                u.setPassword(null);
            }
            ChatMessage last = lastPrivateBetween(userId, fr.getFriendId());
            Map<String, Object> row = new HashMap<>();
            row.put("friendUser", u);
            row.put("remark", fr.getRemark());
            row.put("lastMessage", last);
            privates.add(row);
        }
        List<Map<String, Object>> groups = new ArrayList<>();
        List<ChatGroup> gs = chatGroupService.listMyGroups(userId);
        for (ChatGroup g : gs) {
            ChatMessage last = lastGroupMessage(g.getId());
            Map<String, Object> row = new HashMap<>();
            row.put("group", g);
            row.put("lastMessage", last);
            groups.add(row);
        }
        Map<String, Object> res = new HashMap<>();
        res.put("privates", privates);
        res.put("groups", groups);
        return res;
    }
}
