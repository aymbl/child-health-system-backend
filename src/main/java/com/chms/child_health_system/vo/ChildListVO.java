package com.chms.child_health_system.vo;

import lombok.Data;

@Data
public class ChildListVO {

    private Integer id;
    private String name;
    private String gender;
    private String birthDate;
    private Integer parentId;
    private String parentName;
    private String phone;
    private String bloodType;
    private String allergyHistory;
    private Double birthHeight;
    private Double birthWeight;
    private String remark;
    private String createdAt;
    private String updatedAt;
}