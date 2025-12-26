package com.onlinecourse.dto;

import lombok.Data;
import java.util.List;

@Data
public class ChapterDTO {
    private Long id;
    private Long courseId;
    private String title;
    private String description;
    private Integer sortOrder;
    private List<LessonDTO> lessons;
}
