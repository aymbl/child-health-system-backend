package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.dto.ParentRegisterDTO;
import com.chms.child_health_system.dto.UserProfileUpdateDTO;
import com.chms.child_health_system.entity.User;
import com.chms.child_health_system.mapper.UserMapper;
import com.chms.child_health_system.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private static final PasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public List<User> findAll(String role) {
        return userMapper.selectAll(role);
    }

    @Override
    public User findById(Integer id) {
        return userMapper.selectById(id);
    }

    @Override
    public void add(User user) {
        encodePasswordIfNeeded(user);
        userMapper.insert(user);
    }

    @Override
    public void update(User user) {
        encodePasswordIfNeeded(user);
        userMapper.updateById(user);
    }

    @Override
    public void delete(Integer id) {
        userMapper.deleteById(id);
    }

    @Override
    public User login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null || user.getPassword() == null) {
            return null;
        }
        return PASSWORD_ENCODER.matches(password, user.getPassword()) ? user : null;
    }

    @Override
    public void register(ParentRegisterDTO dto) {
        Integer count = userMapper.existsByUsername(dto.getUsername());
        if (count > 0) {
            throw new RuntimeException("Username already exists");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(PASSWORD_ENCODER.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setGender(dto.getGender());
        user.setRole("parent");
        user.setStatus(1);
        userMapper.insert(user);
    }

    @Override
    public void changePassword(Integer userId, String currentPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getPassword() == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!PASSWORD_ENCODER.matches(currentPassword, user.getPassword())) {
            throw new RuntimeException("当前密码错误");
        }
        userMapper.updatePasswordById(userId, PASSWORD_ENCODER.encode(newPassword));
    }

    @Override
    public void updateProfile(Integer userId, UserProfileUpdateDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setGender(dto.getGender());
        user.setPassword(null);
        userMapper.updateById(user);
    }

    @Override
    public void resetPasswordByUsernameAndPhone(String username, String phone, String newPassword) {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getPhone() == null || !user.getPhone().equals(phone)) {
            throw new RuntimeException("用户名与手机号不匹配");
        }
        userMapper.updatePasswordById(user.getId(), PASSWORD_ENCODER.encode(newPassword));
    }

    private void encodePasswordIfNeeded(User user) {
        if (user == null || user.getPassword() == null || user.getPassword().isBlank()) {
            return;
        }
        if (user.getPassword().startsWith("$2a$")
                || user.getPassword().startsWith("$2b$")
                || user.getPassword().startsWith("$2y$")) {
            return;
        }
        user.setPassword(PASSWORD_ENCODER.encode(user.getPassword()));
    }
}
