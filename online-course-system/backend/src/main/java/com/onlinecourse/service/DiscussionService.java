package com.onlinecourse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.onlinecourse.common.PageResult;
import com.onlinecourse.entity.Discussion;
import com.onlinecourse.mapper.DiscussionMapper;
import com.onlinecourse.security.SecurityUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DiscussionService extends ServiceImpl<DiscussionMapper, Discussion> {

    public Long createPost(Long courseId, String title, String content, Boolean isAnnouncement) {
        Discussion discussion = new Discussion();
        discussion.setCourseId(courseId);
        discussion.setUserId(SecurityUtils.getCurrentUserId());
        discussion.setTitle(title);
        discussion.setContent(content);
        discussion.setPinned(false);
        discussion.setIsAnnouncement(isAnnouncement != null ? isAnnouncement : false);
        discussion.setViewCount(0);
        discussion.setReplyCount(0);
        this.save(discussion);
        return discussion.getId();
    }

    public Long replyPost(Long parentId, String content) {
        Discussion parent = this.getById(parentId);
        if (parent == null) {
            throw new RuntimeException("帖子不存在");
        }

        Discussion reply = new Discussion();
        reply.setCourseId(parent.getCourseId());
        reply.setUserId(SecurityUtils.getCurrentUserId());
        reply.setParentId(parentId);
        reply.setContent(content);
        reply.setPinned(false);
        reply.setIsAnnouncement(false);
        reply.setViewCount(0);
        reply.setReplyCount(0);
        this.save(reply);

        // 更新父帖子回复数
        parent.setReplyCount(parent.getReplyCount() + 1);
        this.updateById(parent);

        return reply.getId();
    }

    public PageResult<Discussion> getCourseDiscussions(Long courseId, Integer page, Integer size) {
        Page<Discussion> pageParam = new Page<>(page, size);
        Page<Discussion> result = this.page(pageParam, new LambdaQueryWrapper<Discussion>()
                .eq(Discussion::getCourseId, courseId)
                .isNull(Discussion::getParentId)
                .orderByDesc(Discussion::getPinned)
                .orderByDesc(Discussion::getCreateTime));
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public Discussion getPostDetail(Long id) {
        Discussion discussion = this.getById(id);
        if (discussion == null) {
            throw new RuntimeException("帖子不存在");
        }
        // 增加浏览次数
        discussion.setViewCount(discussion.getViewCount() + 1);
        this.updateById(discussion);
        return discussion;
    }

    public List<Discussion> getReplies(Long parentId) {
        return this.list(new LambdaQueryWrapper<Discussion>()
                .eq(Discussion::getParentId, parentId)
                .orderByAsc(Discussion::getCreateTime));
    }

    public void pinPost(Long id, Boolean pinned) {
        Discussion discussion = this.getById(id);
        if (discussion == null) {
            throw new RuntimeException("帖子不存在");
        }
        discussion.setPinned(pinned);
        this.updateById(discussion);
    }

    public void deletePost(Long id) {
        Discussion discussion = this.getById(id);
        if (discussion == null) {
            throw new RuntimeException("帖子不存在");
        }
        // 检查权限
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!SecurityUtils.isAdmin() && !SecurityUtils.isTeacher() 
                && !discussion.getUserId().equals(currentUserId)) {
            throw new RuntimeException("无权删除此帖子");
        }
        this.removeById(id);
    }
}
