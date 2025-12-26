package com.onlinecourse.controller;

import com.onlinecourse.common.PageResult;
import com.onlinecourse.common.Result;
import com.onlinecourse.entity.Discussion;
import com.onlinecourse.service.DiscussionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "讨论区管理")
@RestController
@RequestMapping("/api/discussions")
public class DiscussionController {

    @Autowired
    private DiscussionService discussionService;

    @Operation(summary = "发表帖子")
    @PostMapping
    public Result<Long> createPost(
            @RequestParam Long courseId,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) Boolean isAnnouncement) {
        Long id = discussionService.createPost(courseId, title, content, isAnnouncement);
        return Result.success(id);
    }

    @Operation(summary = "回复帖子")
    @PostMapping("/{parentId}/reply")
    public Result<Long> replyPost(@PathVariable Long parentId, @RequestParam String content) {
        Long id = discussionService.replyPost(parentId, content);
        return Result.success(id);
    }

    @Operation(summary = "获取课程讨论列表")
    @GetMapping("/course/{courseId}")
    public Result<PageResult<Discussion>> getCourseDiscussions(
            @PathVariable Long courseId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(discussionService.getCourseDiscussions(courseId, page, size));
    }

    @Operation(summary = "获取帖子详情及回复")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getPostDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        result.put("post", discussionService.getPostDetail(id));
        result.put("replies", discussionService.getReplies(id));
        return Result.success(result);
    }

    @Operation(summary = "置顶/取消置顶(教师)")
    @PostMapping("/{id}/pin")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> pinPost(@PathVariable Long id, @RequestParam Boolean pinned) {
        discussionService.pinPost(id, pinned);
        return Result.success();
    }

    @Operation(summary = "删除帖子")
    @DeleteMapping("/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        try {
            discussionService.deletePost(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
