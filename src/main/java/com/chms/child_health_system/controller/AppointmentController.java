package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.AuthUtil;
import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.entity.Appointment;
import com.chms.child_health_system.entity.AppointmentVO;
import com.chms.child_health_system.entity.Child;
import com.chms.child_health_system.service.AppointmentService;
import com.chms.child_health_system.service.ChildService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/appointments")
@CrossOrigin
public class AppointmentController {

    private static final String STATUS_PENDING = "待确认";
    private static final String STATUS_CONFIRMED = "已确认";
    private static final String STATUS_WAITING_VISIT = "待就诊";
    private static final String STATUS_REJECTED = "已拒绝";
    private static final String STATUS_COMPLETED = "已完成";
    private static final String STATUS_CANCELLED = "已取消";

    private final AppointmentService appointmentService;
    private final ChildService childService;

    public AppointmentController(AppointmentService appointmentService, ChildService childService) {
        this.appointmentService = appointmentService;
        this.childService = childService;
    }

    @PostMapping
    public Result addAppointment(@RequestBody Appointment appointment) {
        if (!AuthUtil.hasAnyRole("admin", "doctor")) {
            return Result.error("无权访问");
        }
        int rows = appointmentService.addAppointment(appointment);
        return rows > 0 ? Result.success("预约添加成功") : Result.error("预约添加失败");
    }

    @PostMapping("/apply")
    public Result applyAppointment(@RequestBody Appointment appointment) {
        if (!AuthUtil.hasRole("parent")) {
            return Result.error("无权访问");
        }
        if (!canAccessChild(appointment.getChildId())) {
            return Result.error("无权访问");
        }
        appointment.setParentId(AuthUtil.currentUserId());
        appointment.setStatus(STATUS_PENDING);
        int rows = appointmentService.applyAppointment(appointment);
        return rows > 0 ? Result.success("预约申请提交成功，请等待医生确认") : Result.error("申请失败");
    }

    @GetMapping
    public Result getAllAppointments(
            @RequestParam(required = false) Integer parentId,
            @RequestParam(required = false) Integer childId,
            @RequestParam(required = false) String status) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        List<AppointmentVO> list = appointmentService.getAllAppointments(parentId, childId, status);
        return Result.success(list);
    }

    @GetMapping("/parent/{parentId}")
    public Result getAppointmentsByParentId(@PathVariable Integer parentId) {
        if (!AuthUtil.hasAnyRole("parent", "admin")) {
            return Result.error("无权访问");
        }
        Integer targetParentId = AuthUtil.isAdmin() ? parentId : AuthUtil.currentUserId();
        List<AppointmentVO> list = appointmentService.getAppointmentsByParentId(targetParentId);
        return Result.success(list);
    }

    @GetMapping("/doctor/me")
    public Result getMyDoctorAppointments() {
        if (!AuthUtil.hasRole("doctor")) {
            return Result.error("无权访问");
        }
        return Result.success(appointmentService.getAppointmentsByDoctorId(AuthUtil.currentUserId()));
    }

    @GetMapping("/doctor/{doctorId}")
    public Result getAppointmentsByDoctorId(@PathVariable Integer doctorId) {
        if (!AuthUtil.hasAnyRole("doctor", "admin")) {
            return Result.error("无权访问");
        }
        Integer targetDoctorId = AuthUtil.isAdmin() ? doctorId : AuthUtil.currentUserId();
        List<AppointmentVO> list = appointmentService.getAppointmentsByDoctorId(targetDoctorId);
        return Result.success(list);
    }

    @PutMapping
    public Result updateAppointment(@RequestBody Appointment appointment) {
        if (!AuthUtil.hasAnyRole("admin", "doctor")) {
            return Result.error("无权访问");
        }
        Appointment existed = appointmentService.getById(appointment.getId());
        if (!canAccessAppointment(existed)) {
            return Result.error("无权访问");
        }
        int rows = appointmentService.updateAppointment(appointment);
        return rows > 0 ? Result.success("预约修改成功") : Result.error("预约修改失败");
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        Appointment appointment = appointmentService.getById(id);
        if (!canAccessAppointment(appointment)) {
            return Result.error("无权访问");
        }
        return appointment != null ? Result.success(appointment) : Result.error("预约不存在");
    }

    @PutMapping("/{id}/doctor-confirm")
    public Result doctorConfirm(@PathVariable Integer id) {
        return doctorChangeStatus(id, STATUS_PENDING, STATUS_CONFIRMED, "预约已确认");
    }

    @PutMapping("/{id}/doctor-reject")
    public Result doctorReject(@PathVariable Integer id) {
        return doctorChangeStatus(id, STATUS_PENDING, STATUS_REJECTED, "预约已拒绝");
    }

    @PutMapping("/{id}/doctor-complete")
    public Result doctorComplete(@PathVariable Integer id) {
        return doctorCompleteStatus(id);
    }

    @PutMapping("/{id}/parent-cancel")
    public Result parentCancel(@PathVariable Integer id) {
        if (!AuthUtil.hasRole("parent")) {
            return Result.error("无权访问");
        }
        Appointment existed = appointmentService.getById(id);
        if (!canAccessAppointment(existed)) {
            return Result.error("无权访问");
        }
        if (!STATUS_PENDING.equals(existed.getStatus())
                && !STATUS_CONFIRMED.equals(existed.getStatus())
                && !STATUS_WAITING_VISIT.equals(existed.getStatus())) {
            return Result.error("当前状态不允许取消");
        }
        int rows = appointmentService.updateStatus(id, STATUS_CANCELLED);
        return rows > 0 ? Result.success("预约已取消") : Result.error("取消失败");
    }

    /**
     * 管理员协调使用的通用状态接口，不作为家长申请、医生审批的主流程入口。
     */
    @PutMapping("/{id}/status")
    public Result updateStatus(
            @PathVariable Integer id,
            @RequestParam(required = false) String status,
            @RequestBody(required = false) Map<String, Object> body) {

        String finalStatus = status;
        if ((finalStatus == null || finalStatus.trim().isEmpty()) && body != null && body.get("status") != null) {
            finalStatus = String.valueOf(body.get("status"));
        }
        if (finalStatus == null || finalStatus.trim().isEmpty()) {
            return Result.error("状态不能为空");
        }

        Appointment existed = appointmentService.getById(id);
        if (!canAccessAppointment(existed)) {
            return Result.error("无权访问");
        }

        if (AuthUtil.hasRole("parent")) {
                    if (!STATUS_CANCELLED.equals(finalStatus)
                    || (!STATUS_PENDING.equals(existed.getStatus())
                    && !STATUS_CONFIRMED.equals(existed.getStatus())
                    && !STATUS_WAITING_VISIT.equals(existed.getStatus()))) {
                return Result.error("当前状态不允许取消");
            }
            int rows = appointmentService.updateStatus(id, STATUS_CANCELLED);
            return rows > 0 ? Result.success("预约已取消") : Result.error("取消失败");
        }

        if (AuthUtil.hasRole("doctor") && !isValidDoctorTransition(existed.getStatus(), finalStatus)) {
            return Result.error("非法状态流转");
        }

        if (AuthUtil.isAdmin() && !isKnownStatus(finalStatus)) {
            return Result.error("未知预约状态");
        }

        int rows = appointmentService.updateStatus(id, finalStatus);
        return rows > 0 ? Result.success("状态修改成功") : Result.error("状态修改失败");
    }

    @DeleteMapping("/{id}")
    public Result deleteAppointment(@PathVariable Integer id) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        Appointment existed = appointmentService.getById(id);
        if (!canAccessAppointment(existed)) {
            return Result.error("无权访问");
        }
        int rows = appointmentService.deleteById(id);
        return rows > 0 ? Result.success("删除成功") : Result.error("删除失败");
    }

    private Result doctorChangeStatus(Integer id, String expectedStatus, String targetStatus, String successMessage) {
        if (!AuthUtil.hasRole("doctor")) {
            return Result.error("无权访问");
        }
        Appointment existed = appointmentService.getById(id);
        if (!canAccessAppointment(existed)) {
            return Result.error("无权访问");
        }
        if (!expectedStatus.equals(existed.getStatus())) {
            return Result.error("当前状态不允许执行该操作");
        }
        int rows = appointmentService.updateStatus(id, targetStatus);
        return rows > 0 ? Result.success(successMessage) : Result.error("操作失败");
    }

    private Result doctorCompleteStatus(Integer id) {
        if (!AuthUtil.hasRole("doctor")) {
            return Result.error("无权访问");
        }
        Appointment existed = appointmentService.getById(id);
        if (!canAccessAppointment(existed)) {
            return Result.error("无权访问");
        }
        if (!STATUS_CONFIRMED.equals(existed.getStatus()) && !STATUS_WAITING_VISIT.equals(existed.getStatus())) {
            return Result.error("当前状态不允许执行该操作");
        }
        int rows = appointmentService.updateStatus(id, STATUS_COMPLETED);
        return rows > 0 ? Result.success("就诊已完成") : Result.error("操作失败");
    }

    private boolean isValidDoctorTransition(String currentStatus, String targetStatus) {
        return (STATUS_PENDING.equals(currentStatus)
                && (STATUS_CONFIRMED.equals(targetStatus) || STATUS_REJECTED.equals(targetStatus)))
                || ((STATUS_CONFIRMED.equals(currentStatus) || STATUS_WAITING_VISIT.equals(currentStatus))
                && STATUS_COMPLETED.equals(targetStatus));
    }

    private boolean isKnownStatus(String status) {
        return STATUS_PENDING.equals(status)
                || STATUS_CONFIRMED.equals(status)
                || STATUS_WAITING_VISIT.equals(status)
                || STATUS_REJECTED.equals(status)
                || STATUS_COMPLETED.equals(status)
                || STATUS_CANCELLED.equals(status);
    }

    private boolean canAccessAppointment(Appointment appointment) {
        if (appointment == null) {
            return false;
        }
        if (AuthUtil.isAdmin()) {
            return true;
        }
        if (AuthUtil.hasRole("doctor")) {
            return appointment.getDoctorId() != null && appointment.getDoctorId().equals(AuthUtil.currentUserId());
        }
        if (AuthUtil.hasRole("parent")) {
            return appointment.getParentId() != null && appointment.getParentId().equals(AuthUtil.currentUserId());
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
