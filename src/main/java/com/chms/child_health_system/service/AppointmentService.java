package com.chms.child_health_system.service;

import java.util.List;

import com.chms.child_health_system.entity.Appointment;
import com.chms.child_health_system.entity.AppointmentVO;

public interface AppointmentService {

    int addAppointment(Appointment appointment);

    List<AppointmentVO> getAllAppointments(Integer parentId, Integer childId, String status);

    List<AppointmentVO> getAppointmentsByParentId(Integer parentId);

    List<AppointmentVO> getAppointmentsByDoctorId(Integer doctorId);

    Appointment getById(Integer id);

    int updateAppointment(Appointment appointment);

    int updateStatus(Integer id, String status);

    int deleteById(Integer id);

    int applyAppointment(Appointment appointment);
}
