package com.chms.child_health_system.mapper;

import com.chms.child_health_system.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper {
    List<User> selectAll(String role);

    User selectById(Integer id);

    int insert(User user);

    int updateById(User user);

    int deleteById(Integer id);

    User selectByUsernameAndPassword(String username, String password); // Login method
}