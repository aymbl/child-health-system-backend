package com.chms.child_health_system.service;

import com.chms.child_health_system.entity.GrowthRecord;

import java.util.List;

public interface GrowthRecordService {

    List<GrowthRecord> getList(Integer childId, Integer doctorId, String recordDate);

    GrowthRecord getById(Integer id);

    List<GrowthRecord> getByChildId(Integer childId);

    boolean add(GrowthRecord growthRecord);

    boolean update(GrowthRecord growthRecord);

    boolean deleteById(Integer id);
}