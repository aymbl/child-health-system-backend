package com.chms.child_health_system.mapper;

import com.chms.child_health_system.entity.CheckRecord;
import com.chms.child_health_system.entity.CheckRecordVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CheckRecordMapper {

    int insert(CheckRecord checkRecord);

    List<CheckRecordVO> findAll();

    List<CheckRecordVO> findByChildId(Integer childId);

    List<CheckRecordVO> findByDoctorId(Integer doctorId);

    List<CheckRecordVO> getCheckRecordsByParentId(Integer parentId);

    CheckRecord findById(Integer id);

    int update(CheckRecord checkRecord);

    int deleteById(Integer id);
}