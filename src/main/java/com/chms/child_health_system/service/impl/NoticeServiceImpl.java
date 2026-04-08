package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.entity.Notice;
import com.chms.child_health_system.entity.NoticeVO;
import com.chms.child_health_system.mapper.NoticeMapper;
import com.chms.child_health_system.service.NoticeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    private final NoticeMapper noticeMapper;

    public NoticeServiceImpl(NoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    @Override
    public int addNotice(Notice notice) {
        if (notice.getStatus() == null) {
            notice.setStatus(1);
        }
        if (notice.getCategory() == null || notice.getCategory().trim().isEmpty()) {
            notice.setCategory("系统通知");
        }
        if (notice.getIsTop() == null) {
            notice.setIsTop(0);
        }
        return noticeMapper.insert(notice);
    }

    @Override
    public List<NoticeVO> getAllNotices(String title) {
        return noticeMapper.findAll(title);
    }

    @Override
    public Notice getById(Integer id) {
        return noticeMapper.findById(id);
    }

    @Override
    public int updateNotice(Notice notice) {
        return noticeMapper.update(notice);
    }

    @Override
    public int updateStatus(Integer id, Integer status) {
        return noticeMapper.updateStatus(id, status);
    }

    @Override
    public int deleteById(Integer id) {
        return noticeMapper.deleteById(id);
    }
}