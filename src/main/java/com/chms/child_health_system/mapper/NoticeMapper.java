package com.chms.child_health_system.mapper;

import com.chms.child_health_system.entity.Notice;
import com.chms.child_health_system.entity.NoticeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NoticeMapper {

    int insert(Notice notice);

    List<NoticeVO> findAll(@Param("title") String title);

    Notice findById(Integer id);

    int update(Notice notice);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    int deleteById(Integer id);
}