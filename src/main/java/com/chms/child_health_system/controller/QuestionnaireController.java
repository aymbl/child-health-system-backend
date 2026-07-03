package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.AuthUtil;
import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.dto.QuestionnaireSubmitDTO;
import com.chms.child_health_system.entity.Child;
import com.chms.child_health_system.entity.QuestionnaireSubmission;
import com.chms.child_health_system.entity.QuestionnaireSubmissionVO;
import com.chms.child_health_system.entity.QuestionnaireTemplate;
import com.chms.child_health_system.service.ChildService;
import com.chms.child_health_system.service.QuestionnaireService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/questionnaires")
@CrossOrigin
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;
    private final ChildService childService;

    public QuestionnaireController(QuestionnaireService questionnaireService, ChildService childService) {
        this.questionnaireService = questionnaireService;
        this.childService = childService;
    }

    @GetMapping("/template/current")
    public Result<QuestionnaireTemplate> currentTemplate() {
        if (!AuthUtil.hasRole("parent")) {
            return Result.error("无权访问");
        }
        QuestionnaireTemplate template = questionnaireService.getCurrentTemplate();
        return template != null ? Result.success(template) : Result.error("当前问卷模板不存在");
    }

    @PostMapping("/submit")
    public Result<Void> submit(@RequestBody QuestionnaireSubmitDTO dto) {
        if (!AuthUtil.hasRole("parent")) {
            return Result.error("无权访问");
        }
        String validationMessage = validateSubmit(dto);
        if (validationMessage != null) {
            return Result.error(validationMessage);
        }

        Child child = childService.findById(dto.getChildId());
        if (child == null || child.getParentId() == null || !child.getParentId().equals(AuthUtil.currentUserId())) {
            return Result.error("无权访问该儿童信息");
        }

        QuestionnaireTemplate template = questionnaireService.getTemplateById(dto.getTemplateId());
        if (template == null || template.getStatus() == null || template.getStatus() != 1) {
            return Result.error("问卷模板不存在或未启用");
        }

        QuestionnaireSubmission submission = new QuestionnaireSubmission();
        submission.setTemplateId(template.getId());
        submission.setChildId(child.getId());
        submission.setParentId(AuthUtil.currentUserId());
        submission.setDoctorId(questionnaireService.resolveDoctorId(child.getId()));
        submission.setAnswersJson(dto.getAnswersJson().trim());
        submission.setSummary(normalizeSummary(dto.getSummary()));
        submission.setSubmittedAt(LocalDateTime.now());

        int rows = questionnaireService.submit(submission);
        return rows > 0 ? Result.success() : Result.error("问卷提交失败");
    }

    @GetMapping("/my")
    public Result<List<QuestionnaireSubmissionVO>> myList() {
        if (!AuthUtil.hasRole("parent")) {
            return Result.error("无权访问");
        }
        return Result.success(questionnaireService.getMySubmissions(AuthUtil.currentUserId()));
    }

    @GetMapping("/doctor/me")
    public Result<List<QuestionnaireSubmissionVO>> doctorList() {
        if (!AuthUtil.hasRole("doctor")) {
            return Result.error("无权访问");
        }
        return Result.success(questionnaireService.getDoctorSubmissions(AuthUtil.currentUserId()));
    }

    @GetMapping("/{id}")
    public Result<QuestionnaireSubmissionVO> detail(@PathVariable Integer id) {
        QuestionnaireSubmission submission = questionnaireService.getById(id);
        if (submission == null) {
            return Result.error("问卷记录不存在");
        }
        if (!canAccess(submission)) {
            return Result.error("无权访问");
        }

        QuestionnaireSubmissionVO detail = questionnaireService.getDetailById(id);
        return detail != null ? Result.success(detail) : Result.error("问卷记录不存在");
    }

    private boolean canAccess(QuestionnaireSubmission submission) {
        if (AuthUtil.isAdmin()) {
            return true;
        }
        if (AuthUtil.hasRole("parent")) {
            return submission.getParentId() != null && submission.getParentId().equals(AuthUtil.currentUserId());
        }
        if (AuthUtil.hasRole("doctor")) {
            return submission.getDoctorId() != null && submission.getDoctorId().equals(AuthUtil.currentUserId());
        }
        return false;
    }

    private String validateSubmit(QuestionnaireSubmitDTO dto) {
        if (dto == null) {
            return "提交参数不能为空";
        }
        if (dto.getTemplateId() == null) {
            return "模板参数不能为空";
        }
        if (dto.getChildId() == null) {
            return "请选择孩子";
        }
        if (dto.getAnswersJson() == null || dto.getAnswersJson().trim().isEmpty()) {
            return "问卷答案不能为空";
        }
        return null;
    }

    private String normalizeSummary(String summary) {
        if (summary == null || summary.trim().isEmpty()) {
            return "已提交随访问卷";
        }
        return summary.trim().length() > 255 ? summary.trim().substring(0, 255) : summary.trim();
    }
}
