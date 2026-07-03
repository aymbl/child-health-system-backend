package com.chms.child_health_system.mapper;

import com.chms.child_health_system.entity.QuestionnaireSubmission;
import com.chms.child_health_system.entity.QuestionnaireSubmissionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QuestionnaireSubmissionMapper {

    int insert(QuestionnaireSubmission submission);

    QuestionnaireSubmission findById(@Param("id") Integer id);

    QuestionnaireSubmissionVO findDetailById(@Param("id") Integer id);

    List<QuestionnaireSubmissionVO> findByParentId(@Param("parentId") Integer parentId);

    List<QuestionnaireSubmissionVO> findByDoctorId(@Param("doctorId") Integer doctorId);

    Integer findLatestDoctorIdByChildId(@Param("childId") Integer childId);
}
