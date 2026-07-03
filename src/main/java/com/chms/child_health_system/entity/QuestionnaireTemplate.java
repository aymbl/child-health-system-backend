package com.chms.child_health_system.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class QuestionnaireTemplate {
    private Integer id;
    private String code;
    private String name;
    private Integer version;
    private String description;
    private String questionsJson;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
