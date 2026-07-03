package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.entity.QuestionnaireSubmission;
import com.chms.child_health_system.entity.QuestionnaireSubmissionVO;
import com.chms.child_health_system.entity.QuestionnaireTemplate;
import com.chms.child_health_system.mapper.QuestionnaireSubmissionMapper;
import com.chms.child_health_system.mapper.QuestionnaireTemplateMapper;
import com.chms.child_health_system.service.QuestionnaireService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionnaireServiceImpl implements QuestionnaireService {

    private final QuestionnaireTemplateMapper questionnaireTemplateMapper;
    private final QuestionnaireSubmissionMapper questionnaireSubmissionMapper;

    public QuestionnaireServiceImpl(QuestionnaireTemplateMapper questionnaireTemplateMapper,
                                    QuestionnaireSubmissionMapper questionnaireSubmissionMapper) {
        this.questionnaireTemplateMapper = questionnaireTemplateMapper;
        this.questionnaireSubmissionMapper = questionnaireSubmissionMapper;
    }

    @Override
    public QuestionnaireTemplate getCurrentTemplate() {
        return questionnaireTemplateMapper.findCurrent();
    }

    @Override
    public QuestionnaireTemplate getTemplateById(Integer id) {
        return questionnaireTemplateMapper.findById(id);
    }

    @Override
    public int submit(QuestionnaireSubmission submission) {
        return questionnaireSubmissionMapper.insert(submission);
    }

    @Override
    public QuestionnaireSubmission getById(Integer id) {
        return questionnaireSubmissionMapper.findById(id);
    }

    @Override
    public QuestionnaireSubmissionVO getDetailById(Integer id) {
        return questionnaireSubmissionMapper.findDetailById(id);
    }

    @Override
    public List<QuestionnaireSubmissionVO> getMySubmissions(Integer parentId) {
        return questionnaireSubmissionMapper.findByParentId(parentId);
    }

    @Override
    public List<QuestionnaireSubmissionVO> getDoctorSubmissions(Integer doctorId) {
        return questionnaireSubmissionMapper.findByDoctorId(doctorId);
    }

    @Override
    public Integer resolveDoctorId(Integer childId) {
        // 问卷提交时优先根据孩子最近关联业务推导医生，推导不到则允许为空
        return questionnaireSubmissionMapper.findLatestDoctorIdByChildId(childId);
    }
}
