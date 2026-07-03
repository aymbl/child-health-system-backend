package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.AuthUtil;
import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.entity.Child;
import com.chms.child_health_system.entity.VaccineReminder;
import com.chms.child_health_system.service.ChildService;
import com.chms.child_health_system.service.VaccineReminderService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/vaccineReminders")
@CrossOrigin
public class VaccineReminderController {

    private static final String STATUS_PENDING = "待确认";
    private static final String STATUS_CONFIRMED = "已确认";
    private static final String STATUS_REJECTED = "已拒绝";

    @Resource
    private VaccineReminderService vaccineReminderService;

    @Resource
    private ChildService childService;

    @GetMapping
    public Result<List<VaccineReminder>> list(
            @RequestParam(required = false) String childName,
            @RequestParam(required = false) String vaccineName,
            @RequestParam(required = false) String status) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        return Result.success(vaccineReminderService.list(childName, vaccineName, status));
    }

    @GetMapping("/parent/{parentId}")
    public Result<List<VaccineReminder>> listByParentId(@PathVariable Integer parentId) {
        if (!AuthUtil.hasAnyRole("parent", "admin")) {
            return Result.error("无权访问");
        }
        Integer targetParentId = AuthUtil.isAdmin() ? parentId : AuthUtil.currentUserId();
        return Result.success(vaccineReminderService.listByParentId(targetParentId));
    }

    @GetMapping("/doctor/me")
    public Result<List<VaccineReminder>> listByCurrentDoctor() {
        if (!AuthUtil.hasRole("doctor")) {
            return Result.error("无权访问");
        }
        return Result.success(vaccineReminderService.listByDoctorId(AuthUtil.currentUserId()));
    }

    @GetMapping("/{id}")
    public Result<VaccineReminder> getById(@PathVariable Integer id) {
        VaccineReminder vaccineReminder = vaccineReminderService.getById(id);
        if (vaccineReminder == null) {
            return Result.error("未找到对应的疫苗申请/提醒记录");
        }
        if (!canAccessVaccineReminder(vaccineReminder)) {
            return Result.error("无权访问");
        }
        return Result.success(vaccineReminder);
    }

    @PostMapping("/apply")
    public Result<?> applyVaccineReminder(@RequestBody VaccineReminder vaccineReminder) {
        if (!AuthUtil.hasRole("parent")) {
            return Result.error("无权访问");
        }
        if (!canAccessChild(vaccineReminder.getChildId())) {
            return Result.error("无权访问");
        }
        if (vaccineReminder.getDoctorId() == null) {
            return Result.error("请选择负责医生");
        }
        if (vaccineReminder.getVaccineName() == null || vaccineReminder.getVaccineName().trim().isEmpty()) {
            return Result.error("疫苗名称不能为空");
        }
        if (vaccineReminder.getScheduledDate() == null) {
            return Result.error("计划接种日期不能为空");
        }

        vaccineReminder.setStatus(STATUS_PENDING);
        int rows = vaccineReminderService.applyVaccineReminder(vaccineReminder);
        return rows > 0 ? Result.success("疫苗申请提交成功") : Result.error("申请失败");
    }

    @PutMapping("/{id}/doctor-confirm")
    public Result<?> doctorConfirm(@PathVariable Integer id) {
        return doctorChangeStatus(id, STATUS_PENDING, STATUS_CONFIRMED, "疫苗申请已确认");
    }

    @PutMapping("/{id}/doctor-reject")
    public Result<?> doctorReject(@PathVariable Integer id) {
        return doctorChangeStatus(id, STATUS_PENDING, STATUS_REJECTED, "疫苗申请已拒绝");
    }

    @PutMapping("/refreshExpired")
    public Result<?> refreshExpired() {
        if (!AuthUtil.hasAnyRole("admin", "parent")) {
            return Result.error("无权访问");
        }
        vaccineReminderService.refreshExpiredStatus();
        return Result.success("提醒状态已刷新");
    }

    private Result<?> doctorChangeStatus(Integer id, String expectedStatus, String targetStatus, String successMessage) {
        if (!AuthUtil.hasRole("doctor")) {
            return Result.error("无权访问");
        }
        VaccineReminder existed = vaccineReminderService.getById(id);
        if (!canAccessVaccineReminder(existed)) {
            return Result.error("无权访问");
        }
        if (!expectedStatus.equals(existed.getStatus())) {
            return Result.error("当前状态不允许执行该操作");
        }
        existed.setStatus(targetStatus);
        boolean flag = vaccineReminderService.update(existed);
        return flag ? Result.success(successMessage) : Result.error("操作失败");
    }

    private boolean canAccessVaccineReminder(VaccineReminder vaccineReminder) {
        if (vaccineReminder == null) {
            return false;
        }
        if (AuthUtil.isAdmin()) {
            return true;
        }
        if (AuthUtil.hasRole("doctor")) {
            return vaccineReminder.getDoctorId() != null && vaccineReminder.getDoctorId().equals(AuthUtil.currentUserId());
        }
        if (AuthUtil.hasRole("parent")) {
            return vaccineReminder.getParentId() != null && vaccineReminder.getParentId().equals(AuthUtil.currentUserId());
        }
        return false;
    }

    private boolean canAccessChild(Integer childId) {
        if (childId == null) {
            return false;
        }
        Child child = childService.findById(childId);
        return child != null
                && child.getParentId() != null
                && child.getParentId().equals(AuthUtil.currentUserId());
    }
}
