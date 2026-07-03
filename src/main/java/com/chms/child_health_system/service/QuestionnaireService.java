package com.chms.child_health_system.service;

import com.chms.child_health_system.entity.QuestionnaireSubmission;
import com.chms.child_health_system.entity.QuestionnaireSubmissionVO;
import com.chms.child_health_system.entity.QuestionnaireTemplate;

import java.util.List;

public interface QuestionnaireService {

    QuestionnaireTemplate getCurrentTemplate();

    QuestionnaireTemplate getTemplateById(Integer id);

    int submit(QuestionnaireSubmission submission);

    QuestionnaireSubmission getById(Integer id);

    QuestionnaireSubmissionVO getDetailById(Integer id);

    List<QuestionnaireSubmissionVO> getMySubmissions(Integer parentId);

    List<QuestionnaireSubmissionVO> getDoctorSubmissions(Integer doctorId);

    Integer resolveDoctorId(Integer childId);
}
