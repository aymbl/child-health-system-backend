package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.entity.Feedback;
import com.chms.child_health_system.entity.FeedbackVO;
import com.chms.child_health_system.mapper.FeedbackMapper;
import com.chms.child_health_system.service.FeedbackService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackMapper feedbackMapper;

    public FeedbackServiceImpl(FeedbackMapper feedbackMapper) {
        this.feedbackMapper = feedbackMapper;
    }

    @Override
    public int addFeedback(Feedback feedback) {
        if (feedback.getStatus() == null || feedback.getStatus().trim().isEmpty()) {
            feedback.setStatus("pending");
        }
        return feedbackMapper.insert(feedback);
    }

    @Override
    public Feedback getById(Integer id) {
        return feedbackMapper.findById(id);
    }

    @Override
    public FeedbackVO getDetailById(Integer id) {
        return feedbackMapper.findDetailById(id);
    }

    @Override
    public List<FeedbackVO> getMyFeedback(Integer userId) {
        return feedbackMapper.findByUserId(userId);
    }

    @Override
    public List<FeedbackVO> getDoctorFeedback(Integer doctorId) {
        return feedbackMapper.findByDoctorId(doctorId);
    }

    @Override
    public List<FeedbackVO> getAll(String type, String status) {
        return feedbackMapper.findAll(type, status);
    }

    @Override
    public int updateStatus(Integer id, String status) {
        return feedbackMapper.updateStatus(id, status);
    }

    @Override
    public int reply(Integer id, String replyContent, Integer adminId) {
        return feedbackMapper.updateReply(id, replyContent, adminId, "replied");
    }
}
