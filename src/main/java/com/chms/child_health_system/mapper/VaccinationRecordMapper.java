package com.chms.child_health_system.mapper;

import com.chms.child_health_system.entity.VaccinationRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VaccinationRecordMapper {

    List<VaccinationRecord> selectList(@Param("childName") String childName,
                                       @Param("vaccineName") String vaccineName,
                                       @Param("status") String status);

    List<VaccinationRecord> selectByParentId(@Param("parentId") Integer parentId);

    List<VaccinationRecord> selectByDoctorId(@Param("doctorId") Integer doctorId);

    VaccinationRecord selectById(@Param("id") Integer id);

    int insert(VaccinationRecord vaccinationRecord);

    int updateById(VaccinationRecord vaccinationRecord);

    int deleteById(@Param("id") Integer id);
}