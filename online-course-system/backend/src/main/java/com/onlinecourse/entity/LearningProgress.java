package com.onlinecourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("learning_progress")
public class LearningProgress {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long studentId;
    
    private Long courseId;
    
    private Long lessonId;
    
    // 是否完成
    private Boolean completed;
    
    // 学习时长(秒)
    private Integer studyDuration;
    
    // 视频播放位置(秒)
    private Integer lastPosition;
    
    private LocalDateTime lastStudyTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
