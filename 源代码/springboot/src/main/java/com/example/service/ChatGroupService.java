package com.example.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.common.ChatConstants;
import com.example.entity.ChatGroup;
import com.example.entity.GroupMember;
import com.example.entity.User;
import com.example.exception.ServiceException;
import com.example.mapper.ChatGroupMapper;
import com.example.mapper.GroupMemberMapper;
import com.example.mapper.UserMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 群聊：创建、邀请、踢人、管理员、改名、公告
 */
@Service
public class ChatGroupService {

    @Resource
    private ChatGroupMapper chatGroupMapper;

    @Resource
    private GroupMemberMapper groupMemberMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private FriendService friendService;

    /**
     * 创建群聊并拉人（群主 + 成员列表，成员须为好友）
     */
    public ChatGroup createGroup(Integer ownerId, String name, List<Integer> memberIds) {
        if (name == null || name.trim().isEmpty()) {
            throw new ServiceException("群名称不能为空");
        }
        ChatGroup g = new ChatGroup();
        g.setName(name.trim());
        g.setOwnerId(ownerId);
        g.setCreateTime(LocalDateTime.now());
        chatGroupMapper.insert(g);

        addMemberInternal(g.getId(), ownerId, ChatConstants.ROLE_OWNER);
        Set<Integer> uniq = new HashSet<>();
        if (memberIds != null) {
            for (Integer mid : memberIds) {
                if (mid == null || mid.equals(ownerId) || uniq.contains(mid)) {
                    continue;
                }
                if (!friendService.isFriend(ownerId, mid)) {
                    throw new ServiceException("只能邀请好友入群：" + mid);
                }
                uniq.add(mid);
                addMemberInternal(g.getId(), mid, ChatConstants.ROLE_MEMBER);
            }
        }
        return chatGroupMapper.selectById(g.getId());
    }

    private void addMemberInternal(Integer groupId, Integer userId, int role) {
        GroupMember exist = groupMemberMapper.selectOne(
                Wrappers.<GroupMember>lambdaQuery()
                        .eq(GroupMember::getGroupId, groupId)
                        .eq(GroupMember::getUserId, userId));
        if (exist != null) {
            return;
        }
        GroupMember gm = new GroupMember();
        gm.setGroupId(groupId);
        gm.setUserId(userId);
        gm.setRole(role);
        gm.setCreateTime(LocalDateTime.now());
        groupMemberMapper.insert(gm);
    }

    /**
     * 邀请进群
     */
    public void inviteMembers(Integer groupId, Integer operatorId, List<Integer> userIds) {
        assertOperatorInGroup(groupId, operatorId);
        if (userIds == null) {
            return;
        }
        for (Integer uid : userIds) {
            if (uid == null) {
                continue;
            }
            if (!friendService.isFriend(operatorId, uid)) {
                throw new ServiceException("只能邀请好友：" + uid);
            }
            addMemberInternal(groupId, uid, ChatConstants.ROLE_MEMBER);
        }
        // 推送由上层或消息服务通知
    }

    /**
     * 踢人（群主或管理员）
     */
    public void kickMember(Integer groupId, Integer operatorId, Integer targetUserId) {
        GroupMember op = assertOperatorInGroup(groupId, operatorId);
        GroupMember tar = groupMemberMapper.selectOne(
                Wrappers.<GroupMember>lambdaQuery()
                        .eq(GroupMember::getGroupId, groupId)
                        .eq(GroupMember::getUserId, targetUserId));
        if (tar == null) {
            throw new ServiceException("目标不在群内");
        }
        if (tar.getRole().equals(ChatConstants.ROLE_OWNER)) {
            throw new ServiceException("不能踢出群主");
        }
        if (op.getRole().equals(ChatConstants.ROLE_MEMBER)) {
            throw new ServiceException("无权踢人");
        }
        if (op.getRole().equals(ChatConstants.ROLE_ADMIN) && tar.getRole().equals(ChatConstants.ROLE_ADMIN)) {
            throw new ServiceException("管理员不能踢管理员");
        }
        groupMemberMapper.deleteById(tar.getId());
    }

    /**
     * 设置/取消管理员（仅群主）
     */
    public void setAdmin(Integer groupId, Integer ownerId, Integer targetUserId, boolean asAdmin) {
        ChatGroup g = chatGroupMapper.selectById(groupId);
        if (g == null || !g.getOwnerId().equals(ownerId)) {
            throw new ServiceException("仅群主可设置管理员");
        }
        if (targetUserId.equals(ownerId)) {
            throw new ServiceException("不能对群主操作");
        }
        GroupMember tar = groupMemberMapper.selectOne(
                Wrappers.<GroupMember>lambdaQuery()
                        .eq(GroupMember::getGroupId, groupId)
                        .eq(GroupMember::getUserId, targetUserId));
        if (tar == null) {
            throw new ServiceException("用户不在群内");
        }
        tar.setRole(asAdmin ? ChatConstants.ROLE_ADMIN : ChatConstants.ROLE_MEMBER);
        groupMemberMapper.updateById(tar);
    }

    /**
     * 修改群名（群主或管理员）
     */
    public void updateName(Integer groupId, Integer operatorId, String name) {
        GroupMember op = assertOperatorInGroup(groupId, operatorId);
        if (op.getRole().equals(ChatConstants.ROLE_MEMBER)) {
            throw new ServiceException("无权修改群名");
        }
        ChatGroup g = new ChatGroup();
        g.setId(groupId);
        g.setName(name.trim());
        chatGroupMapper.updateById(g);
    }

    /**
     * 更新群公告
     */
    public void updateAnnouncement(Integer groupId, Integer operatorId, String announcement) {
        GroupMember op = assertOperatorInGroup(groupId, operatorId);
        if (op.getRole().equals(ChatConstants.ROLE_MEMBER)) {
            throw new ServiceException("无权修改公告");
        }
        ChatGroup g = new ChatGroup();
        g.setId(groupId);
        g.setAnnouncement(announcement);
        chatGroupMapper.updateById(g);
    }

    /**
     * 退群
     */
    public void leaveGroup(Integer groupId, Integer userId) {
        ChatGroup g = chatGroupMapper.selectById(groupId);
        if (g == null) {
            throw new ServiceException("群不存在");
        }
        if (g.getOwnerId().equals(userId)) {
            throw new ServiceException("请先转让群主再退群");
        }
        groupMemberMapper.delete(
                Wrappers.<GroupMember>lambdaQuery()
                        .eq(GroupMember::getGroupId, groupId)
                        .eq(GroupMember::getUserId, userId));
    }

    /**
     * 我加入的群列表
     */
    public List<ChatGroup> listMyGroups(Integer userId) {
        List<GroupMember> ms = groupMemberMapper.selectList(
                Wrappers.<GroupMember>lambdaQuery().eq(GroupMember::getUserId, userId));
        List<ChatGroup> list = new ArrayList<>();
        for (GroupMember m : ms) {
            ChatGroup g = chatGroupMapper.selectById(m.getGroupId());
            if (g != null) {
                list.add(g);
            }
        }
        return list;
    }

    /**
     * 群成员列表
     */
    public List<GroupMember> listMembers(Integer groupId) {
        List<GroupMember> ms = groupMemberMapper.selectList(
                Wrappers.<GroupMember>lambdaQuery()
                        .eq(GroupMember::getGroupId, groupId)
                        .orderByAsc(GroupMember::getRole));
        for (GroupMember gm : ms) {
            User u = userMapper.selectById(gm.getUserId());
            if (u != null) {
                u.setPassword(null);
                gm.setUser(u);
            }
        }
        return ms;
    }

    public ChatGroup getById(Integer groupId) {
        return chatGroupMapper.selectById(groupId);
    }

    /**
     * 群成员 userId 集合（用于推送）
     */
    public Set<Integer> memberUserIds(Integer groupId) {
        return groupMemberMapper.selectList(
                        Wrappers.<GroupMember>lambdaQuery().eq(GroupMember::getGroupId, groupId))
                .stream()
                .map(GroupMember::getUserId)
                .collect(Collectors.toSet());
    }

    public boolean isMember(Integer groupId, Integer userId) {
        return groupMemberMapper.selectOne(
                Wrappers.<GroupMember>lambdaQuery()
                        .eq(GroupMember::getGroupId, groupId)
                        .eq(GroupMember::getUserId, userId)) != null;
    }

    private GroupMember assertOperatorInGroup(Integer groupId, Integer userId) {
        GroupMember op = groupMemberMapper.selectOne(
                Wrappers.<GroupMember>lambdaQuery()
                        .eq(GroupMember::getGroupId, groupId)
                        .eq(GroupMember::getUserId, userId));
        if (op == null) {
            throw new ServiceException("您不在该群");
        }
        return op;
    }
}
