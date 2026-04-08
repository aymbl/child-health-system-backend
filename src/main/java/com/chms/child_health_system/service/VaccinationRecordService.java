package com.chms.child_health_system.service;

import com.chms.child_health_system.entity.VaccinationRecord;

import java.util.List;

public interface VaccinationRecordService {

    List<VaccinationRecord> list(String childName, String vaccineName, String status);

    List<VaccinationRecord> listByParentId(Integer parentId);

    List<VaccinationRecord> listByDoctorId(Integer doctorId);

    VaccinationRecord getById(Integer id);

    boolean add(VaccinationRecord vaccinationRecord);

    boolean update(VaccinationRecord vaccinationRecord);

    boolean delete(Integer id);
}