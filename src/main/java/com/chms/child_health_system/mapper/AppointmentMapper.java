package com.chms.child_health_system.mapper;

import com.chms.child_health_system.entity.Appointment;
import com.chms.child_health_system.entity.AppointmentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AppointmentMapper {

    int insert(Appointment appointment);

    List<AppointmentVO> findAll(@Param("parentId") Integer parentId,
                                @Param("childId") Integer childId,
                                @Param("status") String status);

    List<AppointmentVO> findByParentId(Integer parentId);

    List<AppointmentVO> findByDoctorId(Integer doctorId);

    Appointment findById(Integer id);

    int update(Appointment appointment);

    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    int deleteById(Integer id);
}