package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.entity.GrowthRecord;
import com.chms.child_health_system.mapper.GrowthRecordMapper;
import com.chms.child_health_system.service.GrowthRecordService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

@Service
public class GrowthRecordServiceImpl implements GrowthRecordService {

    @Resource
    private GrowthRecordMapper growthRecordMapper;

    @Override
    public List<GrowthRecord> getList(Integer childId, Integer doctorId, String recordDate) {
        return growthRecordMapper.selectList(childId, doctorId, recordDate);
    }

    @Override
    public GrowthRecord getById(Integer id) {
        return growthRecordMapper.selectById(id);
    }

    @Override
    public List<GrowthRecord> getByChildId(Integer childId) {
        return growthRecordMapper.selectByChildId(childId);
    }

    @Override
    public boolean add(GrowthRecord growthRecord) {
        return growthRecordMapper.insert(growthRecord) > 0;
    }

    @Override
    public boolean update(GrowthRecord growthRecord) {
        return growthRecordMapper.update(growthRecord) > 0;
    }

    @Override
    public boolean deleteById(Integer id) {
        return growthRecordMapper.deleteById(id) > 0;
    }
}
