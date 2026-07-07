package com.example.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.common.ChatConstants;
import com.example.entity.FriendRelation;
import com.example.entity.FriendRequest;
import com.example.entity.User;
import com.example.exception.ServiceException;
import com.example.mapper.FriendRelationMapper;
import com.example.mapper.FriendRequestMapper;
import com.example.mapper.UserMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 好友：搜索、申请、同意、删除、列表
 */
@Service
public class FriendService {

    @Resource
    private FriendRequestMapper friendRequestMapper;

    @Resource
    private FriendRelationMapper friendRelationMapper;

    @Resource
    private UserMapper userMapper;

    /**
     * 按账号/昵称模糊搜索可添加用户（排除自己、已是好友）
     */
    public List<User> searchUsers(Integer currentUserId, String keyword) {
        if (StringUtils.isBlank(keyword)) {
            throw new ServiceException("请输入搜索关键词");
        }
        LambdaQueryWrapper<User> w = Wrappers.<User>lambdaQuery()
                .ne(User::getId, currentUserId)
                .eq(User::getStatus, 1)
                .and(q -> q.like(User::getUsername, keyword).or().like(User::getNickname, keyword));
        List<User> list = userMapper.selectList(w);
        // 已是好友的排除
        List<FriendRelation> frs = friendRelationMapper.selectList(
                Wrappers.<FriendRelation>lambdaQuery().eq(FriendRelation::getUserId, currentUserId));
        java.util.Set<Integer> friendIds = frs.stream().map(FriendRelation::getFriendId).collect(Collectors.toSet());
        list.removeIf(u -> friendIds.contains(u.getId()));
        // 脱敏
        for (User u : list) {
            u.setPassword(null);
            u.setToken(null);
            u.setMenus(null);
        }
        return list;
    }

    /**
     * 发起好友申请
     */
    public FriendRequest sendRequest(Integer fromUserId, Integer toUserId) {
        if (toUserId == null) {
            throw new ServiceException("请选择要添加的用户");
        }
        if (fromUserId.equals(toUserId)) {
            throw new ServiceException("不能添加自己");
        }
        User target = userMapper.selectById(toUserId);
        if (target == null || target.getStatus() == 0) {
            throw new ServiceException("用户不存在或已禁用");
        }
        FriendRelation exist = friendRelationMapper.selectOne(
                Wrappers.<FriendRelation>lambdaQuery()
                        .eq(FriendRelation::getUserId, fromUserId)
                        .eq(FriendRelation::getFriendId, toUserId));
        if (exist != null) {
            throw new ServiceException("已是好友");
        }
        // uk_from_to 对 (from,to) 全局唯一，不能只拦待处理：历史已拒绝/已同意仍占一行，需更新而非 insert
        FriendRequest old = friendRequestMapper.selectOne(
                Wrappers.<FriendRequest>lambdaQuery()
                        .eq(FriendRequest::getFromUserId, fromUserId)
                        .eq(FriendRequest::getToUserId, toUserId));
        if (old != null) {
            if (Integer.valueOf(ChatConstants.REQ_PENDING).equals(old.getStatus())) {
                throw new ServiceException("已发送过申请，请等待对方处理");
            }
            old.setStatus(ChatConstants.REQ_PENDING);
            old.setCreateTime(LocalDateTime.now());
            old.setUpdateTime(LocalDateTime.now());
            friendRequestMapper.updateById(old);
            return friendRequestMapper.selectById(old.getId());
        }
        FriendRequest req = new FriendRequest();
        req.setFromUserId(fromUserId);
        req.setToUserId(toUserId);
        req.setStatus(ChatConstants.REQ_PENDING);
        req.setCreateTime(LocalDateTime.now());
        req.setUpdateTime(LocalDateTime.now());
        friendRequestMapper.insert(req);
        return friendRequestMapper.selectById(req.getId());
    }

    /**
     * 同意好友申请
     */
    public void acceptRequest(Integer requestId, Integer operatorUserId) {
        FriendRequest req = friendRequestMapper.selectById(requestId);
        if (req == null || !req.getToUserId().equals(operatorUserId)) {
            throw new ServiceException("申请不存在或无权操作");
        }
        if (!req.getStatus().equals(ChatConstants.REQ_PENDING)) {
            throw new ServiceException("该申请已处理");
        }
        req.setStatus(ChatConstants.REQ_ACCEPTED);
        req.setUpdateTime(LocalDateTime.now());
        friendRequestMapper.updateById(req);
        addBidirectionalFriends(req.getFromUserId(), req.getToUserId());
    }

    /**
     * 拒绝好友申请
     */
    public void rejectRequest(Integer requestId, Integer operatorUserId) {
        FriendRequest req = friendRequestMapper.selectById(requestId);
        if (req == null || !req.getToUserId().equals(operatorUserId)) {
            throw new ServiceException("申请不存在或无权操作");
        }
        if (!req.getStatus().equals(ChatConstants.REQ_PENDING)) {
            return;
        }
        req.setStatus(ChatConstants.REQ_REJECTED);
        req.setUpdateTime(LocalDateTime.now());
        friendRequestMapper.updateById(req);
    }

    /**
     * 建立双向好友关系
     */
    private void addBidirectionalFriends(Integer a, Integer b) {
        insertFriendIfAbsent(a, b);
        insertFriendIfAbsent(b, a);
    }

    private void insertFriendIfAbsent(Integer userId, Integer friendId) {
        FriendRelation one = friendRelationMapper.selectOne(
                Wrappers.<FriendRelation>lambdaQuery()
                        .eq(FriendRelation::getUserId, userId)
                        .eq(FriendRelation::getFriendId, friendId));
        if (one == null) {
            FriendRelation fr = new FriendRelation();
            fr.setUserId(userId);
            fr.setFriendId(friendId);
            fr.setCreateTime(LocalDateTime.now());
            friendRelationMapper.insert(fr);
        }
    }

    /**
     * 收到的待处理申请
     */
    public List<FriendRequest> listIncoming(Integer userId) {
        List<FriendRequest> list = friendRequestMapper.selectList(
                Wrappers.<FriendRequest>lambdaQuery()
                        .eq(FriendRequest::getToUserId, userId)
                        .eq(FriendRequest::getStatus, ChatConstants.REQ_PENDING)
                        .orderByDesc(FriendRequest::getCreateTime));
        for (FriendRequest r : list) {
            r.setFromUser(userMapper.selectById(r.getFromUserId()));
            if (r.getFromUser() != null) {
                r.getFromUser().setPassword(null);
            }
        }
        return list;
    }

    /**
     * 我的好友列表（含好友用户信息）
     */
    public List<FriendRelation> listFriends(Integer userId) {
        List<FriendRelation> list = friendRelationMapper.selectList(
                Wrappers.<FriendRelation>lambdaQuery()
                        .eq(FriendRelation::getUserId, userId)
                        .orderByDesc(FriendRelation::getCreateTime));
        for (FriendRelation fr : list) {
            User u = userMapper.selectById(fr.getFriendId());
            if (u != null) {
                u.setPassword(null);
                fr.setFriendUser(u);
            }
        }
        return list;
    }

    /**
     * 删除好友（双向删除）
     */
    public void deleteFriend(Integer userId, Integer friendId) {
        friendRelationMapper.delete(
                Wrappers.<FriendRelation>lambdaQuery()
                        .eq(FriendRelation::getUserId, userId)
                        .eq(FriendRelation::getFriendId, friendId));
        friendRelationMapper.delete(
                Wrappers.<FriendRelation>lambdaQuery()
                        .eq(FriendRelation::getUserId, friendId)
                        .eq(FriendRelation::getFriendId, userId));
    }

    /**
     * 判断是否好友
     */
    public boolean isFriend(Integer userId, Integer friendId) {
        return friendRelationMapper.selectOne(
                Wrappers.<FriendRelation>lambdaQuery()
                        .eq(FriendRelation::getUserId, userId)
                        .eq(FriendRelation::getFriendId, friendId)) != null;
    }
}
