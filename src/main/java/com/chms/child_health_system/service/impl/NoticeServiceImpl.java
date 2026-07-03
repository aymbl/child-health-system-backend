package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.common.RedisCacheService;
import com.chms.child_health_system.entity.Notice;
import com.chms.child_health_system.entity.NoticeVO;
import com.chms.child_health_system.mapper.NoticeMapper;
import com.chms.child_health_system.service.NoticeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    private final NoticeMapper noticeMapper;
    private final RedisCacheService redisCacheService;

    public NoticeServiceImpl(NoticeMapper noticeMapper, RedisCacheService redisCacheService) {
        this.noticeMapper = noticeMapper;
        this.redisCacheService = redisCacheService;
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
        int rows = noticeMapper.insert(notice);
        evictIfChanged(rows);
        return rows;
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
        int rows = noticeMapper.update(notice);
        evictIfChanged(rows);
        return rows;
    }

    @Override
    public int updateStatus(Integer id, Integer status) {
        int rows = noticeMapper.updateStatus(id, status);
        evictIfChanged(rows);
        return rows;
    }

    @Override
    public int deleteById(Integer id) {
        int rows = noticeMapper.deleteById(id);
        evictIfChanged(rows);
        return rows;
    }

    private void evictIfChanged(int rows) {
        if (rows > 0) {
            redisCacheService.evictHomeCache();
        }
    }
}
