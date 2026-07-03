package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.common.RedisCacheService;
import com.chms.child_health_system.entity.Appointment;
import com.chms.child_health_system.entity.AppointmentVO;
import com.chms.child_health_system.mapper.AppointmentMapper;
import com.chms.child_health_system.service.AppointmentService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private static final String STATUS_PENDING = "待确认";

    private final AppointmentMapper appointmentMapper;
    private final RedisCacheService redisCacheService;

    public AppointmentServiceImpl(AppointmentMapper appointmentMapper, RedisCacheService redisCacheService) {
        this.appointmentMapper = appointmentMapper;
        this.redisCacheService = redisCacheService;
    }

    @Override
    public int addAppointment(Appointment appointment) {
        if (appointment.getStatus() == null || appointment.getStatus().trim().isEmpty()) {
            appointment.setStatus(STATUS_PENDING);
        }
        int rows = appointmentMapper.insert(appointment);
        evictIfChanged(rows);
        return rows;
    }

    @Override
    public List<AppointmentVO> getAllAppointments(Integer parentId, Integer childId, String status) {
        return appointmentMapper.findAll(parentId, childId, status);
    }

    @Override
    public List<AppointmentVO> getAppointmentsByParentId(Integer parentId) {
        return appointmentMapper.findByParentId(parentId);
    }

    @Override
    public List<AppointmentVO> getAppointmentsByDoctorId(Integer doctorId) {
        return appointmentMapper.findByDoctorId(doctorId);
    }

    @Override
    public int updateAppointment(Appointment appointment) {
        int rows = appointmentMapper.update(appointment);
        evictIfChanged(rows);
        return rows;
    }

    @Override
    public Appointment getById(Integer id) {
        return appointmentMapper.findById(id);
    }

    @Override
    public int updateStatus(Integer id, String status) {
        int rows = appointmentMapper.updateStatus(id, status);
        evictIfChanged(rows);
        return rows;
    }

    @Override
    public int deleteById(Integer id) {
        int rows = appointmentMapper.deleteById(id);
        evictIfChanged(rows);
        return rows;
    }

    @Override
    public int applyAppointment(Appointment appointment) {
        // 家长提交的预约申请统一进入待确认状态，后续由负责医生处理。
        appointment.setStatus(STATUS_PENDING);
        int rows = appointmentMapper.insert(appointment);
        evictIfChanged(rows);
        return rows;
    }

    private void evictIfChanged(int rows) {
        if (rows > 0) {
            redisCacheService.evictHomeCache();
        }
    }
}
