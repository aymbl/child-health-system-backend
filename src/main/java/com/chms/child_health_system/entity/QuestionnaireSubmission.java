package com.chms.child_health_system.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class QuestionnaireSubmission {
    private Integer id;
    private Integer templateId;
    private Integer childId;
    private Integer parentId;
    private Integer doctorId;
    private String answersJson;
    private String summary;
    private LocalDateTime submittedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
