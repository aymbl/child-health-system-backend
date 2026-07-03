package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.AuthUtil;
import com.chms.child_health_system.entity.Child;
import com.chms.child_health_system.entity.GrowthRecord;
import com.chms.child_health_system.service.ChildService;
import com.chms.child_health_system.service.GrowthRecordService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/growthRecords")
@CrossOrigin
public class GrowthRecordController {

    @Resource
    private GrowthRecordService growthRecordService;

    @Resource
    private ChildService childService;

    @GetMapping
    public Map<String, Object> getList(
            @RequestParam(required = false) Integer childId,
            @RequestParam(required = false) Integer doctorId,
            @RequestParam(required = false) String recordDate) {

        if (AuthUtil.hasRole("parent")) {
            return errorResult("无权访问");
        }

        Integer targetDoctorId = doctorId;
        if (AuthUtil.hasRole("doctor")) {
            targetDoctorId = AuthUtil.currentUserId();
        }

        List<GrowthRecord> list = growthRecordService.getList(childId, targetDoctorId, recordDate);
        return successResult(list);
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Integer id) {
        GrowthRecord growthRecord = growthRecordService.getById(id);
        if (!canAccessGrowthRecord(growthRecord)) {
            return errorResult("无权访问");
        }
        if (growthRecord == null) {
            return errorResult("记录不存在");
        }
        return successResult(growthRecord);
    }

    @GetMapping("/child/{childId}")
    public Map<String, Object> getByChildId(@PathVariable Integer childId) {
        Child child = childService.findById(childId);
        if (child == null) {
            return errorResult("记录不存在");
        }
        if (AuthUtil.hasRole("parent")) {
            if (child.getParentId() == null || !child.getParentId().equals(AuthUtil.currentUserId())) {
                return errorResult("无权访问");
            }
        } else if (!AuthUtil.hasAnyRole("admin", "doctor")) {
            return errorResult("无权访问");
        }
        List<GrowthRecord> list = growthRecordService.getByChildId(childId);
        return successResult(list);
    }

    @PostMapping
    public Map<String, Object> add(@RequestBody GrowthRecord growthRecord) {
        if (!AuthUtil.hasAnyRole("admin", "doctor")) {
            return errorResult("无权访问");
        }
        if (AuthUtil.hasRole("doctor")) {
            growthRecord.setDoctorId(AuthUtil.currentUserId());
        }
        boolean success = growthRecordService.add(growthRecord);
        if (!success) {
            return errorResult("新增失败");
        }
        return successResult(growthRecord, "新增成功");
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Integer id, @RequestBody GrowthRecord growthRecord) {
        if (!AuthUtil.hasAnyRole("admin", "doctor")) {
            return errorResult("无权访问");
        }
        GrowthRecord existed = growthRecordService.getById(id);
        if (!canAccessGrowthRecord(existed)) {
            return errorResult("无权访问");
        }
        growthRecord.setId(id);
        if (AuthUtil.hasRole("doctor")) {
            growthRecord.setDoctorId(AuthUtil.currentUserId());
        }
        boolean success = growthRecordService.update(growthRecord);
        if (!success) {
            return errorResult("修改失败");
        }
        return successResult(growthRecord, "修改成功");
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        if (!AuthUtil.isAdmin()) {
            return errorResult("无权访问");
        }
        GrowthRecord existed = growthRecordService.getById(id);
        if (!canAccessGrowthRecord(existed)) {
            return errorResult("无权访问");
        }
        boolean success = growthRecordService.deleteById(id);
        if (!success) {
            return errorResult("删除失败");
        }
        return successResult(null, "删除成功");
    }

    private Map<String, Object> successResult(Object data) {
        return successResult(data, "查询成功");
    }

    private Map<String, Object> successResult(Object data, String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("message", message);
        result.put("data", data);
        return result;
    }

    private Map<String, Object> errorResult(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("message", message);
        result.put("data", null);
        return result;
    }

    private boolean canAccessGrowthRecord(GrowthRecord growthRecord) {
        if (growthRecord == null) {
            return false;
        }
        if (AuthUtil.isAdmin()) {
            return true;
        }
        if (AuthUtil.hasRole("doctor")) {
            return growthRecord.getDoctorId() != null && growthRecord.getDoctorId().equals(AuthUtil.currentUserId());
        }
        if (AuthUtil.hasRole("parent")) {
            Child child = childService.findById(growthRecord.getChildId());
            return child != null && child.getParentId() != null && child.getParentId().equals(AuthUtil.currentUserId());
        }
        return false;
    }
}
