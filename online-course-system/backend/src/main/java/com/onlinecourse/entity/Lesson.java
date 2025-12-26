package com.onlinecourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("lesson")
public class Lesson {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long chapterId;
    
    private Long courseId;
    
    private String title;
    
    // 资源类型: VIDEO, DOC, PDF, PPT
    private String resourceType;
    
    private String resourceUrl;
    
    // 视频时长(秒)
    private Integer duration;
    
    private Integer sortOrder;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
