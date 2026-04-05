package com.chms.child_health_system.service;

import java.util.List;
import java.util.Map;

public interface DashboardService {
    Map<String, Object> getStats();

    List<Map<String, Object>> getRecentAppointments();

    List<Map<String, Object>> getLatestNotices();
}