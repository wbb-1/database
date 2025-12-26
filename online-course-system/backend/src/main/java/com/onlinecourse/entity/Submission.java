package com.onlinecourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("submission")
public class Submission {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long assignmentId;
    
    private Long studentId;
    
    // 提交答案(JSON格式)
    private String answers;
    
    private Integer score;
    
    // 教师评语
    private String feedback;
    
    // 状态: SUBMITTED, GRADED
    private String status;
    
    private LocalDateTime submitTime;
    
    private LocalDateTime gradeTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
