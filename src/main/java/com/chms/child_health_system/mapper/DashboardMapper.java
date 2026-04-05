package com.chms.child_health_system.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface DashboardMapper {

    Integer countChildren();

    Integer countTodayAppointments();

    Integer countCheckRecords();

    List<Map<String, Object>> selectRecentAppointments();

    List<Map<String, Object>> selectLatestNotices();
}