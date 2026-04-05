package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.entity.Appointment;
import com.chms.child_health_system.entity.AppointmentVO;
import com.chms.child_health_system.mapper.AppointmentMapper;
import com.chms.child_health_system.service.AppointmentService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentMapper appointmentMapper;

    public AppointmentServiceImpl(AppointmentMapper appointmentMapper) {
        this.appointmentMapper = appointmentMapper;
    }

    @Override
    public int addAppointment(Appointment appointment) {
        if (appointment.getStatus() == null || appointment.getStatus().trim().isEmpty()) {
            appointment.setStatus("待确认");
        }
        return appointmentMapper.insert(appointment);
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
        return appointmentMapper.update(appointment);
    }

    @Override
    public Appointment getById(Integer id) {
        return appointmentMapper.findById(id);
    }

    @Override
    public int updateStatus(Integer id, String status) {
        return appointmentMapper.updateStatus(id, status);
    }

    @Override
    public int deleteById(Integer id) {
        return appointmentMapper.deleteById(id);
    }
}