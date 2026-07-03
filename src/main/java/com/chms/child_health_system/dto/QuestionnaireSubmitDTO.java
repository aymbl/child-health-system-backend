package com.chms.child_health_system.dto;

import lombok.Data;

@Data
public class QuestionnaireSubmitDTO {
    private Integer templateId;
    private Integer childId;
    private String answersJson;
    private String summary;
}
