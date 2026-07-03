package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.AuthUtil;
import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.entity.Notice;
import com.chms.child_health_system.entity.NoticeVO;
import com.chms.child_health_system.service.NoticeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notices")
@CrossOrigin
public class NoticeController {

    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @PostMapping
    public Result addNotice(@RequestBody Notice notice) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        if (notice.getPublisherId() == null) {
            notice.setPublisherId(1);
        }
        if (notice.getStatus() == null) {
            notice.setStatus(1);
        }
        if (notice.getCategory() == null || notice.getCategory().trim().isEmpty()) {
            notice.setCategory("系统通知");
        }
        if (notice.getIsTop() == null) {
            notice.setIsTop(0);
        }

        int rows = noticeService.addNotice(notice);
        return rows > 0 ? Result.success("通知添加成功") : Result.error("通知添加失败");
    }

    @GetMapping
    public Result getAllNotices(@RequestParam(required = false) String title) {
        List<NoticeVO> list = noticeService.getAllNotices(title);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        Notice notice = noticeService.getById(id);
        return notice != null ? Result.success(notice) : Result.error("通知不存在");
    }

    @PutMapping
    public Result updateNotice(@RequestBody Notice notice) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        if (notice.getCategory() == null || notice.getCategory().trim().isEmpty()) {
            notice.setCategory("系统通知");
        }
        if (notice.getIsTop() == null) {
            notice.setIsTop(0);
        }

        int rows = noticeService.updateNotice(notice);
        return rows > 0 ? Result.success("通知修改成功") : Result.error("通知修改失败");
    }

    @PutMapping("/{id}/status")
    public Result updateStatus(@PathVariable Integer id, @RequestParam Integer status) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        int rows = noticeService.updateStatus(id, status);
        return rows > 0 ? Result.success("状态修改成功") : Result.error("状态修改失败");
    }

    @DeleteMapping("/{id}")
    public Result deleteNotice(@PathVariable Integer id) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        int rows = noticeService.deleteById(id);
        return rows > 0 ? Result.success("删除成功") : Result.error("删除失败");
    }
}
