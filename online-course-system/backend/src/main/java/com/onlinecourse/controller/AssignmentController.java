package com.onlinecourse.controller;

import com.onlinecourse.common.PageResult;
import com.onlinecourse.common.Result;
import com.onlinecourse.entity.Assignment;
import com.onlinecourse.entity.Question;
import com.onlinecourse.entity.Submission;
import com.onlinecourse.service.AssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "作业考试管理")
@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    @Autowired
    private AssignmentService assignmentService;

    @Operation(summary = "创建作业/考试(教师)")
    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Long> createAssignment(
            @RequestParam Long courseId,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam String type,
            @RequestParam Integer totalScore,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime deadline,
            @RequestParam(required = false) Integer duration) {
        Long id = assignmentService.createAssignment(courseId, title, description, type, totalScore, startTime, deadline, duration);
        return Result.success(id);
    }

    @Operation(summary = "获取课程作业列表")
    @GetMapping("/course/{courseId}")
    public Result<List<Assignment>> getCourseAssignments(@PathVariable Long courseId) {
        return Result.success(assignmentService.getCourseAssignments(courseId));
    }

    @Operation(summary = "获取作业详情和题目")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getAssignmentDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        result.put("assignment", assignmentService.getAssignmentDetail(id));
        result.put("questions", assignmentService.getAssignmentQuestions(id));
        return Result.success(result);
    }

    @Operation(summary = "添加题目(教师)")
    @PostMapping("/{id}/questions")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> addQuestion(
            @PathVariable Long id,
            @RequestParam String type,
            @RequestParam String content,
            @RequestParam(required = false) String options,
            @RequestParam String answer,
            @RequestParam Integer score,
            @RequestParam(required = false) Integer sortOrder) {
        assignmentService.addQuestion(id, type, content, options, answer, score, sortOrder);
        return Result.success();
    }

    @Operation(summary = "提交作业(学生)")
    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Void> submitAssignment(@PathVariable Long id, @RequestBody String answers) {
        try {
            assignmentService.submitAssignment(id, answers);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "获取我的提交(学生)")
    @GetMapping("/{id}/my-submission")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Submission> getMySubmission(@PathVariable Long id) {
        return Result.success(assignmentService.getMySubmission(id));
    }

    @Operation(summary = "获取作业提交列表(教师)")
    @GetMapping("/{id}/submissions")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<PageResult<Submission>> getSubmissions(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(assignmentService.getAssignmentSubmissions(id, page, size));
    }

    @Operation(summary = "批改作业(教师)")
    @PostMapping("/submissions/{submissionId}/grade")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> gradeSubmission(
            @PathVariable Long submissionId,
            @RequestParam Integer score,
            @RequestParam(required = false) String feedback) {
        assignmentService.gradeSubmission(submissionId, score, feedback);
        return Result.success();
    }

    @Operation(summary = "删除作业(教师)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> deleteAssignment(@PathVariable Long id) {
        assignmentService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "更新题目(教师)")
    @PutMapping("/questions/{questionId}")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> updateQuestion(
            @PathVariable Long questionId,
            @RequestParam String type,
            @RequestParam String content,
            @RequestParam(required = false) String options,
            @RequestParam String answer,
            @RequestParam Integer score) {
        assignmentService.updateQuestion(questionId, type, content, options, answer, score);
        return Result.success();
    }

    @Operation(summary = "删除题目(教师)")
    @DeleteMapping("/questions/{questionId}")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> deleteQuestion(@PathVariable Long questionId) {
        assignmentService.deleteQuestion(questionId);
        return Result.success();
    }
}
