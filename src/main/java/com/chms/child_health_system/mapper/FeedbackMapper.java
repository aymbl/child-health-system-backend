package com.chms.child_health_system.mapper;

import com.chms.child_health_system.entity.Feedback;
import com.chms.child_health_system.entity.FeedbackVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FeedbackMapper {

    int insert(Feedback feedback);

    Feedback findById(@Param("id") Integer id);

    FeedbackVO findDetailById(@Param("id") Integer id);

    List<FeedbackVO> findByUserId(@Param("userId") Integer userId);

    List<FeedbackVO> findByDoctorId(@Param("doctorId") Integer doctorId);

    List<FeedbackVO> findAll(@Param("type") String type, @Param("status") String status);

    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    int updateReply(@Param("id") Integer id,
                    @Param("replyContent") String replyContent,
                    @Param("replyAdminId") Integer replyAdminId,
                    @Param("status") String status);
}
