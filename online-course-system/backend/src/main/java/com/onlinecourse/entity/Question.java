package com.onlinecourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("question")
public class Question {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long assignmentId;
    
    // 题目类型: CHOICE, MULTI_CHOICE, FILL, SHORT_ANSWER
    private String type;
    
    private String content;
    
    // 选项(JSON格式)
    private String options;
    
    // 正确答案
    private String answer;
    
    private Integer score;
    
    private Integer sortOrder;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
