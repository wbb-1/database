package com.onlinecourse.dto;

import lombok.Data;

@Data
public class LessonDTO {
    private Long id;
    private Long chapterId;
    private Long courseId;
    private String title;
    private String resourceType;
    private String resourceUrl;
    private Integer duration;
    private Integer sortOrder;
    private Boolean completed;
    private Integer lastPosition;
}
