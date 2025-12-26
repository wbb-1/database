package com.onlinecourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("course")
public class Course {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private String description;
    
    private String coverImage;
    
    private Long teacherId;
    
    private Long categoryId;
    
    private BigDecimal price;
    
    // 课程状态: DRAFT, PENDING, APPROVED, REJECTED, PUBLISHED, OFFLINE
    private String status;
    
    // 审核意见
    private String auditComment;
    
    private Integer enrollCount;
    
    private Integer viewCount;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
