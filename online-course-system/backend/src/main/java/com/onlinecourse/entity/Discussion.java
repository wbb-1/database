package com.onlinecourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("discussion")
public class Discussion {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long courseId;
    
    private Long userId;
    
    // 父帖子ID(用于回复)
    private Long parentId;
    
    private String title;
    
    private String content;
    
    // 是否置顶
    private Boolean pinned;
    
    // 是否为公告
    private Boolean isAnnouncement;
    
    private Integer viewCount;
    
    private Integer replyCount;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
