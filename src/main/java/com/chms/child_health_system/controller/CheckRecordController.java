package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.AuthUtil;
import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.entity.Child;
import com.chms.child_health_system.entity.CheckRecord;
import com.chms.child_health_system.entity.CheckRecordVO;
import com.chms.child_health_system.service.ChildService;
import com.chms.child_health_system.service.CheckRecordService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/checkRecords")
@CrossOrigin
public class CheckRecordController {

    private final CheckRecordService checkRecordService;
    private final ChildService childService;

    public CheckRecordController(CheckRecordService checkRecordService, ChildService childService) {
        this.checkRecordService = checkRecordService;
        this.childService = childService;
    }

    @PostMapping
    public Result addCheckRecord(@RequestBody CheckRecord checkRecord) {
        if (!AuthUtil.hasAnyRole("admin", "doctor")) {
            return Result.error("无权访问");
        }
        if (AuthUtil.hasRole("doctor")) {
            checkRecord.setDoctorId(AuthUtil.currentUserId());
        }
        int rows = checkRecordService.addCheckRecord(checkRecord);
        return rows > 0 ? Result.success("体检记录添加成功") : Result.error("体检记录添加失败");
    }

    @PostMapping("/apply")
    public Result applyCheckRecord(@RequestBody CheckRecord checkRecord) {
        if (!AuthUtil.hasRole("parent")) {
            return Result.error("无权访问");
        }
        if (!canAccessChild(checkRecord.getChildId())) {
            return Result.error("无权访问");
        }
        int rows = checkRecordService.applyCheckRecord(checkRecord);
        return rows > 0 ? Result.success("体检申请提交成功，等待安排") : Result.error("申请失败");
    }

    @GetMapping
    public Result getAllCheckRecords() {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        List<CheckRecordVO> list = checkRecordService.getAllCheckRecords();
        return Result.success(list);
    }

    @GetMapping("/child/{childId}")
    public Result getCheckRecordsByChildId(@PathVariable Integer childId) {
        List<CheckRecordVO> list = checkRecordService.getCheckRecordsByChildId(childId);
        return Result.success(list);
    }

    @GetMapping("/doctor/{doctorId}")
    public Result getCheckRecordsByDoctorId(@PathVariable Integer doctorId) {
        if (!AuthUtil.hasAnyRole("doctor", "admin")) {
            return Result.error("无权访问");
        }
        Integer targetDoctorId = AuthUtil.isAdmin() ? doctorId : AuthUtil.currentUserId();
        List<CheckRecordVO> list = checkRecordService.getCheckRecordsByDoctorId(targetDoctorId);
        return Result.success(list);
    }

    @GetMapping("/parent/{parentId}")
    public Result getCheckRecordsByParentId(@PathVariable Integer parentId) {
        if (!AuthUtil.hasAnyRole("parent", "admin")) {
            return Result.error("无权访问");
        }
        Integer targetParentId = AuthUtil.isAdmin() ? parentId : AuthUtil.currentUserId();
        List<CheckRecordVO> list = checkRecordService.getCheckRecordsByParentId(targetParentId);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        CheckRecord checkRecord = checkRecordService.getById(id);
        if (!canAccessCheckRecord(checkRecord)) {
            return Result.error("无权访问");
        }
        return checkRecord != null ? Result.success(checkRecord) : Result.error("记录不存在");
    }

    @PutMapping
    public Result updateCheckRecord(@RequestBody CheckRecord checkRecord) {
        if (!AuthUtil.hasAnyRole("admin", "doctor")) {
            return Result.error("无权访问");
        }
        CheckRecord existed = checkRecordService.getById(checkRecord.getId());
        if (!canAccessCheckRecord(existed)) {
            return Result.error("无权访问");
        }
        if (AuthUtil.hasRole("doctor")) {
            checkRecord.setDoctorId(AuthUtil.currentUserId());
        }
        int rows = checkRecordService.updateCheckRecord(checkRecord);
        return rows > 0 ? Result.success("体检记录修改成功") : Result.error("体检记录修改失败");
    }

    @DeleteMapping("/{id}")
    public Result deleteCheckRecord(@PathVariable Integer id) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        CheckRecord existed = checkRecordService.getById(id);
        if (!canAccessCheckRecord(existed)) {
            return Result.error("无权访问");
        }
        int rows = checkRecordService.deleteById(id);
        return rows > 0 ? Result.success("删除成功") : Result.error("删除失败");
    }

    private boolean canAccessCheckRecord(CheckRecord checkRecord) {
        if (checkRecord == null) {
            return false;
        }
        if (AuthUtil.isAdmin()) {
            return true;
        }
        if (AuthUtil.hasRole("doctor")) {
            return checkRecord.getDoctorId() != null && checkRecord.getDoctorId().equals(AuthUtil.currentUserId());
        }
        if (AuthUtil.hasRole("parent")) {
            Child child = childService.findById(checkRecord.getChildId());
            return child != null && child.getParentId() != null && child.getParentId().equals(AuthUtil.currentUserId());
        }
        return false;
    }

    private boolean canAccessChild(Integer childId) {
        if (childId == null) {
            return false;
        }
        Child child = childService.findById(childId);
        return child != null
                && child.getParentId() != null
                && child.getParentId().equals(AuthUtil.currentUserId());
    }
}
