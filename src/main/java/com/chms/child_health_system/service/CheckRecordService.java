package com.chms.child_health_system.service;

import com.chms.child_health_system.entity.CheckRecord;
import com.chms.child_health_system.entity.CheckRecordVO;

import java.util.List;

public interface CheckRecordService {

    int addCheckRecord(CheckRecord checkRecord);

    List<CheckRecordVO> getAllCheckRecords();

    List<CheckRecordVO> getCheckRecordsByChildId(Integer childId);

    List<CheckRecordVO> getCheckRecordsByDoctorId(Integer doctorId);

    List<CheckRecordVO> getCheckRecordsByParentId(Integer parentId);

    CheckRecord getById(Integer id);

    int updateCheckRecord(CheckRecord checkRecord);

    int deleteById(Integer id);
}