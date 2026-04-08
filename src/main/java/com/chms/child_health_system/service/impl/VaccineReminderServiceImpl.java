package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.entity.VaccineReminder;
import com.chms.child_health_system.mapper.VaccineReminderMapper;
import com.chms.child_health_system.service.VaccineReminderService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;

import java.util.Date;
import java.util.List;

@Service
public class VaccineReminderServiceImpl implements VaccineReminderService {

    @Resource
    private VaccineReminderMapper vaccineReminderMapper;

    @Override
    public List<VaccineReminder> list(String childName, String vaccineName, String status) {
        vaccineReminderMapper.updateExpiredStatus();
        return vaccineReminderMapper.selectList(childName, vaccineName, status);
    }

    @Override
    public List<VaccineReminder> listByParentId(Integer parentId) {
        vaccineReminderMapper.updateExpiredStatus();
        return vaccineReminderMapper.selectByParentId(parentId);
    }

    @Override
    public VaccineReminder getById(Integer id) {
        return vaccineReminderMapper.selectById(id);
    }

    @Override
    public boolean add(VaccineReminder vaccineReminder) {
        return vaccineReminderMapper.insert(vaccineReminder) > 0;
    }

    @Override
    public boolean update(VaccineReminder vaccineReminder) {
        return vaccineReminderMapper.updateById(vaccineReminder) > 0;
    }

    @Override
    public boolean delete(Integer id) {
        return vaccineReminderMapper.deleteById(id) > 0;
    }

    @Override
    public void refreshExpiredStatus() {
        vaccineReminderMapper.updateExpiredStatus();
    }

    @Override
    public void completeReminder(Integer childId, String vaccineName, Date vaccinatedDate) {
        vaccineReminderMapper.completeByChildIdAndVaccineName(childId, vaccineName, vaccinatedDate);
    }
}