package com.chms.child_health_system.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class QuestionnaireSubmissionVO {
    private Integer id;
    private Integer templateId;
    private String templateName;
    private Integer childId;
    private String childName;
    private Integer parentId;
    private String parentName;
    private Integer doctorId;
    private String doctorName;
    private String answersJson;
    private String summary;
    private LocalDateTime submittedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
