package com.onlinecourse.controller;

import com.onlinecourse.common.PageResult;
import com.onlinecourse.common.Result;
import com.onlinecourse.entity.User;
import com.onlinecourse.security.SecurityUtils;
import com.onlinecourse.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/me")
    public Result<User> getCurrentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userService.getById(userId);
        user.setPassword(null);
        return Result.success(user);
    }

    @Operation(summary = "更新个人信息")
    @PutMapping("/me")
    public Result<Void> updateProfile(@RequestBody User user) {
        Long userId = SecurityUtils.getCurrentUserId();
        user.setId(userId);
        user.setPassword(null);
        user.setRole(null);
        user.setStatus(null);
        userService.updateById(user);
        return Result.success();
    }

    @Operation(summary = "获取用户列表(管理员)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<User>> getUserList(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        PageResult<User> result = userService.getUserList(role, status, keyword, page, size);
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(result);
    }

    @Operation(summary = "获取待审核教师列表(管理员)")
    @GetMapping("/teachers/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<User>> getPendingTeachers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        PageResult<User> result = userService.getTeacherPendingList(page, size);
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(result);
    }

    @Operation(summary = "审核教师认证(管理员)")
    @PostMapping("/teachers/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> approveTeacher(
            @PathVariable Long id,
            @RequestParam Boolean approved,
            @RequestParam(required = false) String comment) {
        userService.approveTeacher(id, approved, comment);
        return Result.success();
    }

    @Operation(summary = "更新用户状态(管理员)")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateUserStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        userService.updateUserStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "修改用户角色(管理员)")
    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateUserRole(
            @PathVariable Long id,
            @RequestParam String role) {
        userService.updateUserRole(id, role);
        return Result.success();
    }
}
