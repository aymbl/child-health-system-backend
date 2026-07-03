package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.AuthUtil;
import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.dto.FeedbackReplyDTO;
import com.chms.child_health_system.dto.FeedbackStatusDTO;
import com.chms.child_health_system.entity.Feedback;
import com.chms.child_health_system.entity.FeedbackVO;
import com.chms.child_health_system.service.FeedbackService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/feedback")
@CrossOrigin
public class FeedbackController {

    private static final Set<String> ALLOWED_TYPES = Set.of("suggestion", "system", "doctor");
    private static final Set<String> ALLOWED_STATUSES = Set.of("pending", "processing", "replied", "closed");

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public Result<Void> add(@RequestBody Feedback feedback) {
        if (!AuthUtil.hasRole("parent")) {
            return Result.error("无权访问");
        }

        String validationMessage = validateCreate(feedback);
        if (validationMessage != null) {
            return Result.error(validationMessage);
        }

        feedback.setUserId(AuthUtil.currentUserId());
        if (!"doctor".equals(feedback.getType())) {
            feedback.setTargetDoctorId(null);
        }
        feedback.setStatus("pending");
        feedback.setReplyContent(null);
        feedback.setReplyAdminId(null);

        int rows = feedbackService.addFeedback(feedback);
        return rows > 0 ? Result.success() : Result.error("反馈提交失败");
    }

    @GetMapping("/my")
    public Result<List<FeedbackVO>> my() {
        if (!AuthUtil.hasRole("parent")) {
            return Result.error("无权访问");
        }
        return Result.success(feedbackService.getMyFeedback(AuthUtil.currentUserId()));
    }

    @GetMapping("/doctor/me")
    public Result<List<FeedbackVO>> doctorMy() {
        if (!AuthUtil.hasRole("doctor")) {
            return Result.error("无权访问");
        }
        return Result.success(feedbackService.getDoctorFeedback(AuthUtil.currentUserId()));
    }

    @GetMapping
    public Result<List<FeedbackVO>> list(@RequestParam(required = false) String type,
                                         @RequestParam(required = false) String status) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        if (type != null && !type.isBlank() && !ALLOWED_TYPES.contains(type)) {
            return Result.error("反馈类型非法");
        }
        if (status != null && !status.isBlank() && !ALLOWED_STATUSES.contains(status)) {
            return Result.error("状态参数非法");
        }
        return Result.success(feedbackService.getAll(type, status));
    }

    @GetMapping("/{id}")
    public Result<FeedbackVO> detail(@PathVariable Integer id) {
        Feedback feedback = feedbackService.getById(id);
        if (feedback == null) {
            return Result.error("反馈不存在");
        }
        if (!canAccess(feedback)) {
            return Result.error("无权访问");
        }

        FeedbackVO detail = feedbackService.getDetailById(id);
        return detail != null ? Result.success(detail) : Result.error("反馈不存在");
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Integer id, @RequestBody FeedbackStatusDTO dto) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        if (dto == null || dto.getStatus() == null || !ALLOWED_STATUSES.contains(dto.getStatus())) {
            return Result.error("状态参数非法");
        }

        Feedback feedback = feedbackService.getById(id);
        if (feedback == null) {
            return Result.error("反馈不存在");
        }

        int rows = feedbackService.updateStatus(id, dto.getStatus());
        return rows > 0 ? Result.success() : Result.error("状态修改失败");
    }

    @PutMapping("/{id}/reply")
    public Result<Void> reply(@PathVariable Integer id, @RequestBody FeedbackReplyDTO dto) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        if (dto == null || dto.getReplyContent() == null || dto.getReplyContent().trim().isEmpty()) {
            return Result.error("回复内容不能为空");
        }

        Feedback feedback = feedbackService.getById(id);
        if (feedback == null) {
            return Result.error("反馈不存在");
        }

        int rows = feedbackService.reply(id, dto.getReplyContent().trim(), AuthUtil.currentUserId());
        return rows > 0 ? Result.success() : Result.error("回复失败");
    }

    private String validateCreate(Feedback feedback) {
        if (feedback == null) {
            return "参数不能为空";
        }
        if (feedback.getType() == null || !ALLOWED_TYPES.contains(feedback.getType())) {
            return "反馈类型非法";
        }
        if (feedback.getTitle() == null || feedback.getTitle().trim().isEmpty()) {
            return "标题不能为空";
        }
        if (feedback.getContent() == null || feedback.getContent().trim().isEmpty()) {
            return "内容不能为空";
        }
        if ("doctor".equals(feedback.getType()) && feedback.getTargetDoctorId() == null) {
            return "医生反馈需要关联医生";
        }
        return null;
    }

    private boolean canAccess(Feedback feedback) {
        if (AuthUtil.isAdmin()) {
            return true;
        }
        if (AuthUtil.hasRole("parent")) {
            return feedback.getUserId() != null && feedback.getUserId().equals(AuthUtil.currentUserId());
        }
        if (AuthUtil.hasRole("doctor")) {
            return "doctor".equals(feedback.getType())
                    && feedback.getTargetDoctorId() != null
                    && feedback.getTargetDoctorId().equals(AuthUtil.currentUserId());
        }
        return false;
    }
}
