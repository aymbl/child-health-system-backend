package com.chms.child_health_system.service;

import com.chms.child_health_system.entity.User;

import java.util.List;

public interface UserService {

    List<User> findAll(String role);

    User findById(Integer id);

    void add(User user);

    void update(User user);

    void delete(Integer id);

    User login(String username, String password); // Login method
}