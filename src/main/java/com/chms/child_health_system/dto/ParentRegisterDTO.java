package com.chms.child_health_system.dto;

import lombok.Data;

@Data
public class ParentRegisterDTO {
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private String gender;
}
