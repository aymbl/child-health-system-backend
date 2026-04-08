package com.chms.child_health_system.mapper;

import com.chms.child_health_system.entity.GrowthRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GrowthRecordMapper {

    List<GrowthRecord> selectList(@Param("childId") Integer childId,
                                  @Param("doctorId") Integer doctorId,
                                  @Param("recordDate") String recordDate);

    GrowthRecord selectById(@Param("id") Integer id);

    List<GrowthRecord> selectByChildId(@Param("childId") Integer childId);

    int insert(GrowthRecord growthRecord);

    int update(GrowthRecord growthRecord);

    int deleteById(@Param("id") Integer id);
}