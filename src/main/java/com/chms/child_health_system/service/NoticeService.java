package com.chms.child_health_system.service;

import com.chms.child_health_system.entity.Notice;
import com.chms.child_health_system.entity.NoticeVO;

import java.util.List;

public interface NoticeService {

    int addNotice(Notice notice);

    List<NoticeVO> getAllNotices(String title);

    Notice getById(Integer id);

    int updateNotice(Notice notice);

    int updateStatus(Integer id, Integer status);

    int deleteById(Integer id);
}