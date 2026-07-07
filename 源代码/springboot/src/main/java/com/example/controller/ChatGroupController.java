package com.example.controller;

import com.example.common.Result;
import com.example.entity.ChatGroup;
import com.example.entity.GroupMember;
import com.example.service.ChatGroupService;
import com.example.util.TokenUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 群聊管理
 */
@RestController
@RequestMapping("/group")
public class ChatGroupController {

    @Resource
    private ChatGroupService chatGroupService;

    /**
     * 创建群聊
     */
    @PostMapping
    public Result<?> create(@RequestBody Map<String, Object> body) {
        Integer uid = TokenUtils.requireLogin().getId();
        String name = (String) body.get("name");
        @SuppressWarnings("unchecked")
        List<Integer> memberIds = (List<Integer>) body.get("memberIds");
        ChatGroup g = chatGroupService.createGroup(uid, name, memberIds);
        return Result.success(g);
    }

    /**
     * 邀请成员
     */
    @PostMapping("/{groupId}/invite")
    public Result<?> invite(@PathVariable Integer groupId, @RequestBody Map<String, Object> body) {
        Integer uid = TokenUtils.requireLogin().getId();
        @SuppressWarnings("unchecked")
        List<Integer> userIds = (List<Integer>) body.get("userIds");
        chatGroupService.inviteMembers(groupId, uid, userIds);
        return Result.success();
    }

    /**
     * 踢人
     */
    @PostMapping("/{groupId}/kick")
    public Result<?> kick(@PathVariable Integer groupId, @RequestBody Map<String, Integer> body) {
        Integer uid = TokenUtils.requireLogin().getId();
        chatGroupService.kickMember(groupId, uid, body.get("userId"));
        return Result.success();
    }

    /**
     * 设置管理员
     */
    @PostMapping("/{groupId}/admin")
    public Result<?> admin(@PathVariable Integer groupId, @RequestBody Map<String, Object> body) {
        Integer uid = TokenUtils.requireLogin().getId();
        Integer target = (Integer) body.get("userId");
        Boolean asAdmin = (Boolean) body.get("asAdmin");
        chatGroupService.setAdmin(groupId, uid, target, Boolean.TRUE.equals(asAdmin));
        return Result.success();
    }

    /**
     * 修改群名
     */
    @PutMapping("/{groupId}/name")
    public Result<?> rename(@PathVariable Integer groupId, @RequestBody Map<String, String> body) {
        Integer uid = TokenUtils.requireLogin().getId();
        chatGroupService.updateName(groupId, uid, body.get("name"));
        return Result.success();
    }

    /**
     * 修改群公告
     */
    @PutMapping("/{groupId}/announcement")
    public Result<?> announcement(@PathVariable Integer groupId, @RequestBody Map<String, String> body) {
        Integer uid = TokenUtils.requireLogin().getId();
        chatGroupService.updateAnnouncement(groupId, uid, body.get("announcement"));
        return Result.success();
    }

    /**
     * 退群
     */
    @PostMapping("/{groupId}/leave")
    public Result<?> leave(@PathVariable Integer groupId) {
        Integer uid = TokenUtils.requireLogin().getId();
        chatGroupService.leaveGroup(groupId, uid);
        return Result.success();
    }

    /**
     * 我的群列表
     */
    @GetMapping("/list")
    public Result<?> list() {
        return Result.success(chatGroupService.listMyGroups(TokenUtils.requireLogin().getId()));
    }

    /**
     * 群成员
     */
    @GetMapping("/{groupId}/members")
    public Result<?> members(@PathVariable Integer groupId) {
        Integer uid = TokenUtils.requireLogin().getId();
        if (!chatGroupService.isMember(groupId, uid)) {
            return Result.error("无权查看");
        }
        List<GroupMember> list = chatGroupService.listMembers(groupId);
        return Result.success(list);
    }

    /**
     * 群详情
     */
    @GetMapping("/{groupId}")
    public Result<?> detail(@PathVariable Integer groupId) {
        Integer uid = TokenUtils.requireLogin().getId();
        if (!chatGroupService.isMember(groupId, uid)) {
            return Result.error("无权查看");
        }
        return Result.success(chatGroupService.getById(groupId));
    }
}
