package com.chms.child_health_system.mapper;

import com.chms.child_health_system.entity.VaccineReminder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface VaccineReminderMapper {

    List<VaccineReminder> selectList(@Param("childName") String childName,
                                     @Param("vaccineName") String vaccineName,
                                     @Param("status") String status);

    List<VaccineReminder> selectByParentId(@Param("parentId") Integer parentId);

    List<VaccineReminder> selectByDoctorId(@Param("doctorId") Integer doctorId);

    VaccineReminder selectById(@Param("id") Integer id);

    int insert(VaccineReminder vaccineReminder);

    int updateById(VaccineReminder vaccineReminder);

    int deleteById(@Param("id") Integer id);

    int updateExpiredStatus();

    int completeByChildIdAndVaccineName(@Param("childId") Integer childId,
                                        @Param("vaccineName") String vaccineName,
                                        @Param("vaccinatedDate") Date vaccinatedDate);
}
