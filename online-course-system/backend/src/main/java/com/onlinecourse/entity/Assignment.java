package com.onlinecourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("assignment")
public class Assignment {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long courseId;
    
    private String title;
    
    private String description;
    
    // 作业类型: HOMEWORK, EXAM
    private String type;
    
    // 满分
    private Integer totalScore;
    
    private LocalDateTime startTime;
    
    private LocalDateTime deadline;
    
    // 考试时长(分钟)
    private Integer duration;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
