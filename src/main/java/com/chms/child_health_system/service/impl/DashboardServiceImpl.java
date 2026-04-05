package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.mapper.DashboardMapper;
import com.chms.child_health_system.service.DashboardService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;

    public DashboardServiceImpl(DashboardMapper dashboardMapper) {
        this.dashboardMapper = dashboardMapper;
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> map = new HashMap<>();
        map.put("childCount", dashboardMapper.countChildren());
        map.put("todayAppointmentCount", dashboardMapper.countTodayAppointments());
        map.put("checkRecordCount", dashboardMapper.countCheckRecords());
        return map;
    }

    @Override
    public List<Map<String, Object>> getRecentAppointments() {
        return dashboardMapper.selectRecentAppointments();
    }

    @Override
    public List<Map<String, Object>> getLatestNotices() {
        return dashboardMapper.selectLatestNotices();
    }
}