package com.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.Result;
import com.example.entity.Moment;
import com.example.service.MomentService;
import com.example.util.TokenUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 朋友圈
 */
@RestController
@RequestMapping("/moment")
public class MomentController {

    @Resource
    private MomentService momentService;

    /**
     * 发布朋友圈
     */
    @PostMapping
    public Result<?> publish(@RequestBody Map<String, String> body) {
        Integer uid = TokenUtils.requireLogin().getId();
        Moment m = momentService.publish(uid, body.get("content"), body.get("imagesJson"));
        return Result.success(m);
    }

    /**
     * 好友圈 + 自己
     */
    @GetMapping("/feed")
    public Result<?> feed(@RequestParam(defaultValue = "1") Integer currentPage,
                          @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Moment> page = momentService.pageFeed(TokenUtils.requireLogin().getId(), currentPage, pageSize);
        return Result.success(page);
    }

    /**
     * 某用户朋友圈
     */
    @GetMapping("/user/{userId}")
    public Result<?> userMoments(@PathVariable Integer userId,
                                 @RequestParam(defaultValue = "1") Integer currentPage,
                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Moment> page = momentService.pageUserMoments(userId, TokenUtils.requireLogin().getId(), currentPage, pageSize);
        return Result.success(page);
    }

    /**
     * 删除动态
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        momentService.deleteMoment(id, TokenUtils.requireLogin().getId());
        return Result.success();
    }

    /**
     * 评论 / 回复
     */
    @PostMapping("/{momentId}/comment")
    public Result<?> comment(@PathVariable Integer momentId, @RequestBody Map<String, Object> body) {
        Integer uid = TokenUtils.requireLogin().getId();
        String content = (String) body.get("content");
        Integer replyTo = (Integer) body.get("replyToUserId");
        Integer parentId = (Integer) body.get("parentId");
        Moment m = momentService.addCommentAndGetMoment(momentId, uid, content, replyTo, parentId);
        return Result.success(m);
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/comment/{commentId}")
    public Result<?> deleteComment(@PathVariable Integer commentId) {
        momentService.deleteComment(commentId, TokenUtils.requireLogin().getId());
        return Result.success();
    }

    /**
     * 点赞 / 取消赞
     */
    @PostMapping("/{momentId}/like")
    public Result<?> like(@PathVariable Integer momentId) {
        Moment m = momentService.toggleLikeAndGet(momentId, TokenUtils.requireLogin().getId());
        return Result.success(m);
    }
}
