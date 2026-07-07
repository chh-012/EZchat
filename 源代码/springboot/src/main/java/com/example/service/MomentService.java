package com.example.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.entity.FriendRelation;
import com.example.entity.Moment;
import com.example.entity.MomentComment;
import com.example.entity.MomentLike;
import com.example.entity.User;
import com.example.exception.ServiceException;
import com.example.mapper.FriendRelationMapper;
import com.example.mapper.MomentCommentMapper;
import com.example.mapper.MomentLikeMapper;
import com.example.mapper.MomentMapper;
import com.example.mapper.UserMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 朋友圈：发动态、列表、评论、点赞
 */
@Service
public class MomentService {

    @Resource
    private MomentMapper momentMapper;

    @Resource
    private MomentCommentMapper momentCommentMapper;

    @Resource
    private MomentLikeMapper momentLikeMapper;

    @Resource
    private FriendRelationMapper friendRelationMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private FriendService friendService;

    /**
     * 发布朋友圈（文字 + 图片 JSON）
     */
    public Moment publish(Integer userId, String content, String imagesJson) {
        if (StringUtils.isBlank(content) && StringUtils.isBlank(imagesJson)) {
            throw new ServiceException("内容不能为空");
        }
        Moment m = new Moment();
        m.setUserId(userId);
        m.setContent(content);
        m.setImagesJson(imagesJson);
        m.setCreateTime(LocalDateTime.now());
        momentMapper.insert(m);
        return fillMoment(momentMapper.selectById(m.getId()), userId);
    }

    /**
     * 好友圈 + 自己（分页）
     */
    public Page<Moment> pageFeed(Integer viewerId, int current, int size) {
        List<Integer> uidList = friendRelationMapper.selectList(
                        Wrappers.<FriendRelation>lambdaQuery().eq(FriendRelation::getUserId, viewerId))
                .stream()
                .map(FriendRelation::getFriendId)
                .collect(Collectors.toList());
        uidList.add(viewerId);
        LambdaQueryWrapper<Moment> w = Wrappers.<Moment>lambdaQuery()
                .in(Moment::getUserId, uidList)
                .orderByDesc(Moment::getCreateTime);
        Page<Moment> page = momentMapper.selectPage(new Page<>(current, size), w);
        for (Moment mo : page.getRecords()) {
            fillMoment(mo, viewerId);
        }
        return page;
    }

    /**
     * 某用户朋友圈（需为好友或本人）
     */
    public Page<Moment> pageUserMoments(Integer targetUserId, Integer viewerId, int current, int size) {
        if (!viewerId.equals(targetUserId) && !friendService.isFriend(viewerId, targetUserId)) {
            throw new ServiceException("仅好友可见对方朋友圈");
        }
        LambdaQueryWrapper<Moment> w = Wrappers.<Moment>lambdaQuery()
                .eq(Moment::getUserId, targetUserId)
                .orderByDesc(Moment::getCreateTime);
        Page<Moment> page = momentMapper.selectPage(new Page<>(current, size), w);
        for (Moment mo : page.getRecords()) {
            fillMoment(mo, viewerId);
        }
        return page;
    }

    /**
     * 删除自己的动态
     */
    public void deleteMoment(Integer momentId, Integer userId) {
        Moment m = momentMapper.selectById(momentId);
        if (m == null || !m.getUserId().equals(userId)) {
            throw new ServiceException("无权删除");
        }
        momentCommentMapper.delete(Wrappers.<MomentComment>lambdaQuery().eq(MomentComment::getMomentId, momentId));
        momentLikeMapper.delete(Wrappers.<MomentLike>lambdaQuery().eq(MomentLike::getMomentId, momentId));
        momentMapper.deleteById(momentId);
    }

    /**
     * 评论 / 回复
     */
    public MomentComment addComment(Integer momentId, Integer userId, String content,
                                      Integer replyToUserId, Integer parentId) {
        Moment m = momentMapper.selectById(momentId);
        if (m == null) {
            throw new ServiceException("动态不存在");
        }
        if (!canViewMoment(m.getUserId(), userId)) {
            throw new ServiceException("无权评论");
        }
        MomentComment c = new MomentComment();
        c.setMomentId(momentId);
        c.setUserId(userId);
        c.setContent(content);
        c.setReplyToUserId(replyToUserId);
        c.setParentId(parentId);
        c.setCreateTime(LocalDateTime.now());
        momentCommentMapper.insert(c);
        return fillComment(momentCommentMapper.selectById(c.getId()));
    }

    /**
     * 发表评论后返回组装后的动态（供前端局部更新）
     */
    public Moment addCommentAndGetMoment(Integer momentId, Integer userId, String content,
                                         Integer replyToUserId, Integer parentId) {
        addComment(momentId, userId, content, replyToUserId, parentId);
        Moment mo = momentMapper.selectById(momentId);
        return fillMoment(mo, userId);
    }

    /**
     * 删除自己的评论
     */
    public void deleteComment(Integer commentId, Integer userId) {
        MomentComment c = momentCommentMapper.selectById(commentId);
        if (c == null || !c.getUserId().equals(userId)) {
            throw new ServiceException("无权删除");
        }
        momentCommentMapper.deleteById(commentId);
    }

    /**
     * 点赞 / 取消赞
     */
    public boolean toggleLike(Integer momentId, Integer userId) {
        Moment m = momentMapper.selectById(momentId);
        if (m == null) {
            throw new ServiceException("动态不存在");
        }
        if (!canViewMoment(m.getUserId(), userId)) {
            throw new ServiceException("无权操作");
        }
        MomentLike exist = momentLikeMapper.selectOne(
                Wrappers.<MomentLike>lambdaQuery()
                        .eq(MomentLike::getMomentId, momentId)
                        .eq(MomentLike::getUserId, userId));
        if (exist != null) {
            momentLikeMapper.deleteById(exist.getId());
            return false;
        }
        MomentLike lk = new MomentLike();
        lk.setMomentId(momentId);
        lk.setUserId(userId);
        lk.setCreateTime(LocalDateTime.now());
        momentLikeMapper.insert(lk);
        return true;
    }

    /**
     * 点赞 / 取消赞后返回组装后的动态（供前端局部更新，避免整表刷新）
     */
    public Moment toggleLikeAndGet(Integer momentId, Integer userId) {
        toggleLike(momentId, userId);
        Moment mo = momentMapper.selectById(momentId);
        return fillMoment(mo, userId);
    }

    private boolean canViewMoment(Integer authorId, Integer viewerId) {
        return viewerId.equals(authorId) || friendService.isFriend(viewerId, authorId);
    }

    private Moment fillMoment(Moment mo, Integer viewerId) {
        if (mo == null) {
            return null;
        }
        User u = userMapper.selectById(mo.getUserId());
        if (u != null) {
            u.setPassword(null);
            mo.setUser(u);
        }
        List<MomentComment> comments = momentCommentMapper.selectList(
                Wrappers.<MomentComment>lambdaQuery()
                        .eq(MomentComment::getMomentId, mo.getId())
                        .orderByAsc(MomentComment::getCreateTime));
        List<MomentComment> filled = new ArrayList<>();
        for (MomentComment c : comments) {
            filled.add(fillComment(c));
        }
        mo.setComments(filled);
        List<MomentLike> likes = momentLikeMapper.selectList(
                Wrappers.<MomentLike>lambdaQuery()
                        .eq(MomentLike::getMomentId, mo.getId())
                        .orderByAsc(MomentLike::getCreateTime));
        mo.setLikeUserIds(likes.stream().map(MomentLike::getUserId).collect(Collectors.toList()));
        mo.setLiked(mo.getLikeUserIds().contains(viewerId));
        List<User> likeUsers = new ArrayList<>();
        for (MomentLike lk : likes) {
            User liker = userMapper.selectById(lk.getUserId());
            if (liker != null) {
                liker.setPassword(null);
                likeUsers.add(liker);
            }
        }
        mo.setLikeUsers(likeUsers);
        return mo;
    }

    private MomentComment fillComment(MomentComment c) {
        User u = userMapper.selectById(c.getUserId());
        if (u != null) {
            u.setPassword(null);
            c.setUser(u);
        }
        if (c.getReplyToUserId() != null) {
            User ru = userMapper.selectById(c.getReplyToUserId());
            if (ru != null) {
                ru.setPassword(null);
                c.setReplyToUser(ru);
            }
        }
        return c;
    }
}
