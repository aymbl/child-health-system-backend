package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.entity.CheckRecord;
import com.chms.child_health_system.entity.CheckRecordVO;
import com.chms.child_health_system.mapper.CheckRecordMapper;
import com.chms.child_health_system.service.CheckRecordService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CheckRecordServiceImpl implements CheckRecordService {

    private final CheckRecordMapper checkRecordMapper;

    public CheckRecordServiceImpl(CheckRecordMapper checkRecordMapper) {
        this.checkRecordMapper = checkRecordMapper;
    }

    @Override
    public int addCheckRecord(CheckRecord checkRecord) {
        return checkRecordMapper.insert(checkRecord);
    }

    @Override
    public List<CheckRecordVO> getAllCheckRecords() {
        return checkRecordMapper.findAll();
    }

    @Override
    public List<CheckRecordVO> getCheckRecordsByChildId(Integer childId) {
        return checkRecordMapper.findByChildId(childId);
    }

    @Override
    public List<CheckRecordVO> getCheckRecordsByDoctorId(Integer doctorId) {
        return checkRecordMapper.findByDoctorId(doctorId);
    }

    @Override
    public List<CheckRecordVO> getCheckRecordsByParentId(Integer parentId) {
        return checkRecordMapper.getCheckRecordsByParentId(parentId);
    }

    @Override
    public CheckRecord getById(Integer id) {
        return checkRecordMapper.findById(id);
    }

    @Override
    public int updateCheckRecord(CheckRecord checkRecord) {
        return checkRecordMapper.update(checkRecord);
    }

    @Override
    public int deleteById(Integer id) {
        return checkRecordMapper.deleteById(id);
    }
}