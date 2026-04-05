package com.chms.child_health_system.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Child {
    private Integer id;
    private String name;
    private String gender;
    private LocalDate birthDate;
    private Integer parentId;
    private String bloodType;
    private String allergyHistory;
    private BigDecimal birthHeight;
    private BigDecimal birthWeight;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}