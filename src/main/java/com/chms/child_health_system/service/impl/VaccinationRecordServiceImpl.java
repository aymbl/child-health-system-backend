package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.entity.VaccinationRecord;
import com.chms.child_health_system.mapper.VaccinationRecordMapper;
import com.chms.child_health_system.service.VaccinationRecordService;
import com.chms.child_health_system.service.VaccineReminderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VaccinationRecordServiceImpl implements VaccinationRecordService {

    @Resource
    private VaccinationRecordMapper vaccinationRecordMapper;

    @Resource
    private VaccineReminderService vaccineReminderService;

    @Override
    public List<VaccinationRecord> list(String childName, String vaccineName, String status) {
        return vaccinationRecordMapper.selectList(childName, vaccineName, status);
    }

    @Override
    public List<VaccinationRecord> listByParentId(Integer parentId) {
        return vaccinationRecordMapper.selectByParentId(parentId);
    }

    @Override
    public List<VaccinationRecord> listByDoctorId(Integer doctorId) {
        return vaccinationRecordMapper.selectByDoctorId(doctorId);
    }

    @Override
    public VaccinationRecord getById(Integer id) {
        return vaccinationRecordMapper.selectById(id);
    }

    @Override
    public boolean add(VaccinationRecord vaccinationRecord) {
        boolean flag = vaccinationRecordMapper.insert(vaccinationRecord) > 0;
        syncReminderIfCompleted(flag, vaccinationRecord);
        return flag;
    }

    @Override
    public boolean update(VaccinationRecord vaccinationRecord) {
        boolean flag = vaccinationRecordMapper.updateById(vaccinationRecord) > 0;
        syncReminderIfCompleted(flag, vaccinationRecord);
        return flag;
    }

    @Override
    public boolean delete(Integer id) {
        return vaccinationRecordMapper.deleteById(id) > 0;
    }

    private void syncReminderIfCompleted(boolean saved, VaccinationRecord record) {
        if (saved
                && "已接种".equals(record.getStatus())
                && record.getChildId() != null
                && record.getVaccineName() != null
                && record.getVaccinationDate() != null) {
            vaccineReminderService.completeReminder(
                    record.getChildId(),
                    record.getVaccineName(),
                    record.getVaccinationDate()
            );
        }
    }

}
