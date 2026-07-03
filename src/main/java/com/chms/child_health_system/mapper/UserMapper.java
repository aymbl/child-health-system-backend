package com.chms.child_health_system.mapper;

import com.chms.child_health_system.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    List<User> selectAll(String role);

    User selectById(Integer id);

    int insert(User user);

    int updateById(User user);

    int deleteById(Integer id);

    User selectByUsername(String username);

    Integer existsByUsername(String username);

    int updatePasswordById(@Param("id") Integer id, @Param("password") String password);
}
