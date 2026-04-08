package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.service.DashboardService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/adminhome")
@CrossOrigin
public class AdminHomeController {

    private final DashboardService dashboardService;

    public AdminHomeController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        return Result.success(dashboardService.getStats());
    }

    @GetMapping("/recent-appointments")
    public Result<List<Map<String, Object>>> getRecentAppointments() {
        return Result.success(dashboardService.getRecentAppointments());
    }

    @GetMapping("/latest-notices")
    public Result<List<Map<String, Object>>> getLatestNotices() {
        return Result.success(dashboardService.getLatestNotices());
    }
}