package com.chms.child_health_system.dto;

import lombok.Data;

@Data
public class ForgotPasswordDTO {
    private String username;
    private String phone;
    private String newPassword;
}
