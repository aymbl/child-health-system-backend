package com.chms.child_health_system.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chms.child_health_system.common.AuthUtil;
import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.common.TokenStore;
import com.chms.child_health_system.dto.ChangePasswordDTO;
import com.chms.child_health_system.dto.ForgotPasswordDTO;
import com.chms.child_health_system.dto.LoginDTO;
import com.chms.child_health_system.dto.ParentRegisterDTO;
import com.chms.child_health_system.dto.UserProfileUpdateDTO;
import com.chms.child_health_system.entity.User;
import com.chms.child_health_system.service.UserService;

@RestController
@RequestMapping("/users")
@CrossOrigin
public class UserController {

    private final UserService userService;
    private final TokenStore tokenStore;

    public UserController(UserService userService, TokenStore tokenStore) {
        this.userService = userService;
        this.tokenStore = tokenStore;
    }

    @GetMapping
    public Result<List<User>> findAll(String role) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        return Result.success(userService.findAll(role));
    }

    @GetMapping("/{id}")
    public Result<User> findById(@PathVariable Integer id) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        return Result.success(userService.findById(id));
    }

    @GetMapping("/me")
    public Result<Map<String, Object>> me() {
        if (!AuthUtil.isLoggedIn()) {
            return Result.error("无权访问");
        }
        User user = userService.findById(AuthUtil.currentUserId());
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(buildUserInfo(user));
    }

    @PostMapping
    public Result<Void> add(@RequestBody User user) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        userService.add(user);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody User user) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        userService.update(user);
        return Result.success();
    }

    @PutMapping("/me/profile")
    public Result<Map<String, Object>> updateMyProfile(@RequestBody UserProfileUpdateDTO dto) {
        if (!AuthUtil.hasRole("parent")) {
            return Result.error("无权访问");
        }
        if (dto == null) {
            return Result.error("参数不能为空");
        }
        if (dto.getRealName() == null || dto.getRealName().isBlank()) {
            return Result.error("真实姓名不能为空");
        }
        if (dto.getPhone() == null || dto.getPhone().isBlank()) {
            return Result.error("手机号不能为空");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            return Result.error("邮箱不能为空");
        }
        if (dto.getGender() == null || dto.getGender().isBlank()) {
            return Result.error("性别不能为空");
        }

        userService.updateProfile(AuthUtil.currentUserId(), dto);
        User updated = userService.findById(AuthUtil.currentUserId());
        return Result.success(buildUserInfo(updated));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        userService.delete(id);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO loginDTO) {
        User user = userService.login(loginDTO.getUsername(), loginDTO.getPassword());
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }

        String token = tokenStore.createToken(user);
        Map<String, Object> loginResult = new LinkedHashMap<>();
        loginResult.put("token", token);
        loginResult.put("userInfo", buildUserInfo(user));
        return Result.success(loginResult);
    }

    @PostMapping("/forgot-password")
    public Result<Void> forgotPassword(@RequestBody ForgotPasswordDTO dto) {
        if (dto == null) {
            return Result.error("参数不能为空");
        }
        if (dto.getUsername() == null || dto.getUsername().isBlank()) {
            return Result.error("用户名不能为空");
        }
        if (dto.getPhone() == null || dto.getPhone().isBlank()) {
            return Result.error("手机号不能为空");
        }
        if (dto.getNewPassword() == null || dto.getNewPassword().isBlank()) {
            return Result.error("新密码不能为空");
        }

        try {
            userService.resetPasswordByUsernameAndPhone(dto.getUsername(), dto.getPhone(), dto.getNewPassword());
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/doctors/options")
    public Result<List<Map<String, Object>>> doctorOptions() {
        if (!AuthUtil.hasAnyRole("parent", "admin")) {
            return Result.error("无权访问");
        }

        List<User> doctors = userService.findAll("doctor");
        List<Map<String, Object>> options = doctors.stream()
                .filter(user -> user.getStatus() == null || user.getStatus() == 1)
                .map(user -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", user.getId());
                    item.put("realName", user.getRealName());
                    item.put("username", user.getUsername());
                    return item;
                })
                .toList();

        return Result.success(options);
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody ParentRegisterDTO dto) {
        try {
            userService.register(dto);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/change-password")
    public Result<Void> changePassword(@RequestBody ChangePasswordDTO dto) {
        if (!AuthUtil.isLoggedIn()) {
            return Result.error("无权访问");
        }
        if (dto == null || dto.getCurrentPassword() == null || dto.getCurrentPassword().isBlank()) {
            return Result.error("当前密码不能为空");
        }
        if (dto.getNewPassword() == null || dto.getNewPassword().isBlank()) {
            return Result.error("新密码不能为空");
        }

        try {
            userService.changePassword(AuthUtil.currentUserId(), dto.getCurrentPassword(), dto.getNewPassword());
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7).trim();
            tokenStore.removeToken(token);
        }
        return Result.success();
    }

    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> userInfo = new LinkedHashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("phone", user.getPhone());
        userInfo.put("email", user.getEmail());
        userInfo.put("gender", user.getGender());
        userInfo.put("role", user.getRole());
        userInfo.put("status", user.getStatus());
        return userInfo;
    }
}
