package com.chms.child_health_system.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.chms.child_health_system.common.RedisCacheService;
import com.chms.child_health_system.entity.CheckRecord;
import com.chms.child_health_system.entity.CheckRecordVO;
import com.chms.child_health_system.mapper.CheckRecordMapper;
import com.chms.child_health_system.service.CheckRecordService;

@Service
public class CheckRecordServiceImpl implements CheckRecordService {

    private final CheckRecordMapper checkRecordMapper;
    private final RedisCacheService redisCacheService;

    public CheckRecordServiceImpl(CheckRecordMapper checkRecordMapper, RedisCacheService redisCacheService) {
        this.checkRecordMapper = checkRecordMapper;
        this.redisCacheService = redisCacheService;
    }

    @Override
    public int addCheckRecord(CheckRecord checkRecord) {
        int rows = checkRecordMapper.insert(checkRecord);
        evictIfChanged(rows);
        return rows;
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
        int rows = checkRecordMapper.update(checkRecord);
        evictIfChanged(rows);
        return rows;
    }

@Override
    public int deleteById(Integer id) {
        int rows = checkRecordMapper.deleteById(id);
        evictIfChanged(rows);
        return rows;
    }

    @Override
    public int applyCheckRecord(CheckRecord checkRecord) {
        // 家长申请，设为pending，doctor待分配
        checkRecord.setResult("pending"); // 用result模拟status
        int rows = checkRecordMapper.insert(checkRecord);
        evictIfChanged(rows);
        return rows;
    }

    private void evictIfChanged(int rows) {
        if (rows > 0) {
            redisCacheService.evictHomeCache();
        }
    }
}
