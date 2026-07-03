package com.chms.child_health_system.service;

import com.chms.child_health_system.entity.Feedback;
import com.chms.child_health_system.entity.FeedbackVO;

import java.util.List;

public interface FeedbackService {

    int addFeedback(Feedback feedback);

    Feedback getById(Integer id);

    FeedbackVO getDetailById(Integer id);

    List<FeedbackVO> getMyFeedback(Integer userId);

    List<FeedbackVO> getDoctorFeedback(Integer doctorId);

    List<FeedbackVO> getAll(String type, String status);

    int updateStatus(Integer id, String status);

    int reply(Integer id, String replyContent, Integer adminId);
}
