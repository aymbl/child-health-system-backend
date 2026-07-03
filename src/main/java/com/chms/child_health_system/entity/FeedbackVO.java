package com.chms.child_health_system.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FeedbackVO {
    private Integer id;
    private String type;
    private Integer userId;
    private String userName;
    private Integer targetDoctorId;
    private String targetDoctorName;
    private String title;
    private String content;
    private String status;
    private String replyContent;
    private Integer replyAdminId;
    private String replyAdminName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
