package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.common.RedisCacheService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.chms.child_health_system.mapper.DashboardMapper;
import com.chms.child_health_system.service.DashboardService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final Duration HOME_CACHE_TTL = Duration.ofMinutes(5);

    private final DashboardMapper dashboardMapper;
    private final RedisCacheService redisCacheService;

    public DashboardServiceImpl(DashboardMapper dashboardMapper, RedisCacheService redisCacheService) {
        this.dashboardMapper = dashboardMapper;
        this.redisCacheService = redisCacheService;
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> cached = redisCacheService.getJson(
                RedisCacheService.HOME_ADMIN_STATS,
                new TypeReference<Map<String, Object>>() {
                }
        );
        if (cached != null) {
            return cached;
        }

        Map<String, Object> map = new HashMap<>();
        map.put("childCount", dashboardMapper.countChildren());
        map.put("todayAppointmentCount", dashboardMapper.countTodayAppointments());
        map.put("checkRecordCount", dashboardMapper.countCheckRecords());
        redisCacheService.setJson(RedisCacheService.HOME_ADMIN_STATS, map, HOME_CACHE_TTL);
        return map;
    }

    @Override
    public List<Map<String, Object>> getRecentAppointments() {
        List<Map<String, Object>> cached = redisCacheService.getJson(
                RedisCacheService.HOME_ADMIN_RECENT_APPOINTMENTS,
                new TypeReference<List<Map<String, Object>>>() {
                }
        );
        if (cached != null) {
            return cached;
        }

        List<Map<String, Object>> list = dashboardMapper.selectRecentAppointments();
        redisCacheService.setJson(RedisCacheService.HOME_ADMIN_RECENT_APPOINTMENTS, list, HOME_CACHE_TTL);
        return list;
    }

    @Override
    public List<Map<String, Object>> getLatestNotices() {
        List<Map<String, Object>> cached = redisCacheService.getJson(
                RedisCacheService.HOME_ADMIN_LATEST_NOTICES,
                new TypeReference<List<Map<String, Object>>>() {
                }
        );
        if (cached != null) {
            return cached;
        }

        List<Map<String, Object>> list = dashboardMapper.selectLatestNotices();
        redisCacheService.setJson(RedisCacheService.HOME_ADMIN_LATEST_NOTICES, list, HOME_CACHE_TTL);
        return list;
    }
}
