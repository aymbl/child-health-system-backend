package com.chms.child_health_system.dto;

import lombok.Data;

@Data
public class UserProfileUpdateDTO {
    private String realName;
    private String phone;
    private String email;
    private String gender;
}
