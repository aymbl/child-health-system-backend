package com.chms.child_health_system.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class VaccineReminder {

    private Integer id;

    // 对应 vaccine_reminder.child_id
    private Integer childId;

    // 疫苗名称
    private String vaccineName;

    // 应接种日期
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date scheduledDate;

    // 提醒日期
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date reminderDate;

    // 状态：待接种 / 已接种 / 已过期
    private String status;

    // 实际接种日期
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date vaccinatedDate;

    // 备注
    private String remark;

    // 创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;

    // 更新时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updatedAt;

    // ====== 下面是联表查询出来的展示字段，不是 vaccine_reminder 原表字段 ======
    private String childName;
    private Integer parentId;
}