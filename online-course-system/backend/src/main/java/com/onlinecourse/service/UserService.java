package com.onlinecourse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.onlinecourse.common.PageResult;
import com.onlinecourse.dto.LoginRequest;
import com.onlinecourse.dto.LoginResponse;
import com.onlinecourse.dto.RegisterRequest;
import com.onlinecourse.entity.User;
import com.onlinecourse.mapper.UserMapper;
import com.onlinecourse.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new RuntimeException("账户已被冻结或删除");
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        this.updateById(user);
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .email(user.getEmail())
                .role(user.getRole())
                .avatar(user.getAvatar())
                .build();
    }

    public void register(RegisterRequest request) {
        // 检查用户名是否已存在
        if (this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername())) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (this.count(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, request.getEmail())) > 0) {
            throw new RuntimeException("邮箱已被注册");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRealName(request.getRealName());
        user.setRole(request.getRole());
        user.setStatus("ACTIVE");
        
        // 教师需要认证
        if ("TEACHER".equals(request.getRole())) {
            user.setCertificationStatus("PENDING");
            user.setQualification(request.getQualification());
        }
        
        this.save(user);
    }

    public PageResult<User> getTeacherPendingList(Integer page, Integer size) {
        Page<User> pageParam = new Page<>(page, size);
        Page<User> result = this.page(pageParam, new LambdaQueryWrapper<User>()
                .eq(User::getRole, "TEACHER")
                .eq(User::getCertificationStatus, "PENDING")
                .orderByDesc(User::getCreateTime));
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public void approveTeacher(Long userId, Boolean approved, String comment) {
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setCertificationStatus(approved ? "APPROVED" : "REJECTED");
        this.updateById(user);
    }

    public PageResult<User> getUserList(String role, String status, String keyword, Integer page, Integer size) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(role)) {
            wrapper.eq(User::getRole, role);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(User::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getRealName, keyword)
                    .or().like(User::getEmail, keyword));
        }
        wrapper.orderByDesc(User::getCreateTime);
        
        Page<User> result = this.page(pageParam, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public void updateUserStatus(Long userId, String status) {
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        this.updateById(user);
    }

    public void updateUserRole(Long userId, String role) {
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 验证角色有效性
        if (!"STUDENT".equals(role) && !"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            throw new RuntimeException("无效的角色类型");
        }
        user.setRole(role);
        // 如果升级为教师，自动设置认证状态为已通过
        if ("TEACHER".equals(role)) {
            user.setCertificationStatus("APPROVED");
        }
        this.updateById(user);
    }
}
