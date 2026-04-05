package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.entity.Appointment;
import com.chms.child_health_system.entity.AppointmentVO;
import com.chms.child_health_system.service.AppointmentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointments")
@CrossOrigin
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public Result addAppointment(@RequestBody Appointment appointment) {
        int rows = appointmentService.addAppointment(appointment);
        return rows > 0 ? Result.success("预约添加成功") : Result.error("预约添加失败");
    }

    @GetMapping
    public Result getAllAppointments(
            @RequestParam(required = false) Integer parentId,
            @RequestParam(required = false) Integer childId,
            @RequestParam(required = false) String status) {
        List<AppointmentVO> list = appointmentService.getAllAppointments(parentId, childId, status);
        return Result.success(list);
    }

    @GetMapping("/parent/{parentId}")
    public Result getAppointmentsByParentId(@PathVariable Integer parentId) {
        List<AppointmentVO> list = appointmentService.getAppointmentsByParentId(parentId);
        return Result.success(list);
    }

    @GetMapping("/doctor/{doctorId}")
    public Result getAppointmentsByDoctorId(@PathVariable Integer doctorId) {
        List<AppointmentVO> list = appointmentService.getAppointmentsByDoctorId(doctorId);
        return Result.success(list);
    }

    @PutMapping
    public Result updateAppointment(@RequestBody Appointment appointment) {
        int rows = appointmentService.updateAppointment(appointment);
        return rows > 0 ? Result.success("预约修改成功") : Result.error("预约修改失败");
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        Appointment appointment = appointmentService.getById(id);
        return appointment != null ? Result.success(appointment) : Result.error("预约不存在");
    }

    @PutMapping("/{id}/status")
    public Result updateStatus(@PathVariable Integer id, @RequestParam String status) {
        int rows = appointmentService.updateStatus(id, status);
        return rows > 0 ? Result.success("状态修改成功") : Result.error("状态修改失败");
    }

    @DeleteMapping("/{id}")
    public Result deleteAppointment(@PathVariable Integer id) {
        int rows = appointmentService.deleteById(id);
        return rows > 0 ? Result.success("删除成功") : Result.error("删除失败");
    }
}