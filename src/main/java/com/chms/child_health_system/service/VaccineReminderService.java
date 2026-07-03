package com.chms.child_health_system.service;

import com.chms.child_health_system.entity.VaccineReminder;

import java.util.Date;
import java.util.List;

public interface VaccineReminderService {

    List<VaccineReminder> list(String childName, String vaccineName, String status);

    List<VaccineReminder> listByParentId(Integer parentId);

    List<VaccineReminder> listByDoctorId(Integer doctorId);

    VaccineReminder getById(Integer id);

    boolean add(VaccineReminder vaccineReminder);

    boolean update(VaccineReminder vaccineReminder);

    boolean delete(Integer id);

    void refreshExpiredStatus();

    void completeReminder(Integer childId, String vaccineName, Date vaccinatedDate);

    int applyVaccineReminder(VaccineReminder vaccineReminder);
}
