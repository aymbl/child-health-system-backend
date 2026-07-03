package com.chms.child_health_system.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Feedback {
    private Integer id;
    private String type;
    private Integer userId;
    private Integer targetDoctorId;
    private String title;
    private String content;
    private String status;
    private String replyContent;
    private Integer replyAdminId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
