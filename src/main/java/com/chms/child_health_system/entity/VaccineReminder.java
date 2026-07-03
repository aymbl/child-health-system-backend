package com.chms.child_health_system.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class VaccineReminder {

    private Integer id;
    private Integer childId;
    private Integer doctorId;
    private String vaccineName;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date scheduledDate;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date reminderDate;

    // 状态：待确认 / 已确认 / 已拒绝 / 已接种 / 已过期
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date vaccinatedDate;

    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updatedAt;

    // 联表查询展示字段
    private String childName;
    private String doctorName;
    private Integer parentId;
}
