package com.chms.child_health_system.service;

import java.util.List;

import com.chms.child_health_system.dto.ParentRegisterDTO;
import com.chms.child_health_system.dto.UserProfileUpdateDTO;
import com.chms.child_health_system.entity.User;

public interface UserService {

    List<User> findAll(String role);

    User findById(Integer id);

    void add(User user);

    void update(User user);

    void delete(Integer id);

    User login(String username, String password);

    void register(ParentRegisterDTO dto);

    void changePassword(Integer userId, String currentPassword, String newPassword);

    void updateProfile(Integer userId, UserProfileUpdateDTO dto);

    void resetPasswordByUsernameAndPhone(String username, String phone, String newPassword);
}
