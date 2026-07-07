package com.example.controller;

import com.example.common.Result;
import com.example.entity.FriendRequest;
import com.example.service.FriendService;
import com.example.util.TokenUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 好友：搜索、申请、列表、删除
 */
@RestController
@RequestMapping("/friend")
public class FriendController {

    @Resource
    private FriendService friendService;

    /**
     * 搜索用户（账号/昵称）
     */
    @GetMapping("/search")
    public Result<?> search(@RequestParam String keyword) {
        Integer uid = requireUserId();
        return Result.success(friendService.searchUsers(uid, keyword));
    }

    /**
     * 发起好友申请
     */
    @PostMapping("/request")
    public Result<?> sendRequest(@RequestBody Map<String, Integer> body) {
        Integer uid = requireUserId();
        Integer to = body.get("toUserId");
        return Result.success(friendService.sendRequest(uid, to));
    }

    /**
     * 同意申请
     */
    @PostMapping("/request/{id}/accept")
    public Result<?> accept(@PathVariable Integer id) {
        friendService.acceptRequest(id, requireUserId());
        return Result.success();
    }

    /**
     * 拒绝申请
     */
    @PostMapping("/request/{id}/reject")
    public Result<?> reject(@PathVariable Integer id) {
        friendService.rejectRequest(id, requireUserId());
        return Result.success();
    }

    /**
     * 收到的待处理申请
     */
    @GetMapping("/incoming")
    public Result<?> incoming() {
        List<FriendRequest> list = friendService.listIncoming(requireUserId());
        return Result.success(list);
    }

    /**
     * 好友列表
     */
    @GetMapping("/list")
    public Result<?> list() {
        return Result.success(friendService.listFriends(requireUserId()));
    }

    /**
     * 删除好友
     */
    @DeleteMapping("/{friendId}")
    public Result<?> delete(@PathVariable Integer friendId) {
        friendService.deleteFriend(requireUserId(), friendId);
        return Result.success();
    }

    /**
     * 是否已是好友
     */
    @GetMapping("/check/{friendId}")
    public Result<?> check(@PathVariable Integer friendId) {
        Map<String, Object> m = new HashMap<>();
        m.put("isFriend", friendService.isFriend(requireUserId(), friendId));
        return Result.success(m);
    }

    private Integer requireUserId() {
        return TokenUtils.requireLogin().getId();
    }
}
