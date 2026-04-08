package com.chms.child_health_system.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class VaccinationRecord {

    private Integer id;
    private Integer childId;
    private String vaccineName;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date vaccinationDate;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date nextDueDate;

    private String status;
    private String remark;
    private Integer doctorId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updatedAt;

    // 联表展示字段
    private String childName;
    private String doctorName;
    private Integer parentId;
}