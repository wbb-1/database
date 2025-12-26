package com.onlinecourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    
    private String password;
    
    private String email;
    
    private String phone;
    
    private String realName;
    
    private String avatar;
    
    // 角色: STUDENT, TEACHER, ADMIN
    private String role;
    
    // 教师认证状态: PENDING, APPROVED, REJECTED
    private String certificationStatus;
    
    // 教师资质证明
    private String qualification;
    
    // 账户状态: ACTIVE, FROZEN, DELETED
    private String status;
    
    private LocalDateTime lastLoginTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
