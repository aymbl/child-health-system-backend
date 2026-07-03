package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.AuthUtil;
import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.entity.VaccinationRecord;
import com.chms.child_health_system.service.VaccinationRecordService;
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

import java.util.List;

@RestController
@RequestMapping("/vaccinationRecords")
@CrossOrigin
public class VaccinationRecordController {

    @Resource
    private VaccinationRecordService vaccinationRecordService;

    @GetMapping
    public Result<List<VaccinationRecord>> list(
            @RequestParam(required = false) String childName,
            @RequestParam(required = false) String vaccineName,
            @RequestParam(required = false) String status) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        return Result.success(vaccinationRecordService.list(childName, vaccineName, status));
    }

    @GetMapping("/parent/{parentId}")
    public Result<List<VaccinationRecord>> listByParentId(@PathVariable Integer parentId) {
        if (!AuthUtil.hasAnyRole("parent", "admin")) {
            return Result.error("无权访问");
        }
        Integer targetParentId = AuthUtil.isAdmin() ? parentId : AuthUtil.currentUserId();
        return Result.success(vaccinationRecordService.listByParentId(targetParentId));
    }

    @GetMapping("/doctor/{doctorId}")
    public Result<List<VaccinationRecord>> listByDoctorId(@PathVariable Integer doctorId) {
        if (!AuthUtil.hasAnyRole("doctor", "admin")) {
            return Result.error("无权访问");
        }
        Integer targetDoctorId = AuthUtil.isAdmin() ? doctorId : AuthUtil.currentUserId();
        return Result.success(vaccinationRecordService.listByDoctorId(targetDoctorId));
    }

    @GetMapping("/{id}")
    public Result<VaccinationRecord> getById(@PathVariable Integer id) {
        VaccinationRecord record = vaccinationRecordService.getById(id);
        if (!canAccessVaccinationRecord(record)) {
            return Result.error("无权访问");
        }
        if (record == null) {
            return Result.error("未找到对应的接种记录");
        }
        return Result.success(record);
    }

    @PostMapping
    public Result<?> add(@RequestBody VaccinationRecord vaccinationRecord) {
        if (!AuthUtil.hasAnyRole("admin", "doctor")) {
            return Result.error("无权访问");
        }
        if (AuthUtil.hasRole("doctor")) {
            vaccinationRecord.setDoctorId(AuthUtil.currentUserId());
        }
        if (vaccinationRecord.getChildId() == null) {
            return Result.error("儿童ID不能为空");
        }
        if (vaccinationRecord.getVaccineName() == null || vaccinationRecord.getVaccineName().trim().isEmpty()) {
            return Result.error("疫苗名称不能为空");
        }
        if (vaccinationRecord.getStatus() == null || vaccinationRecord.getStatus().trim().isEmpty()) {
            return Result.error("状态不能为空");
        }

        boolean flag = vaccinationRecordService.add(vaccinationRecord);
        return flag ? Result.success() : Result.error("新增失败");
    }

    @PutMapping
    public Result<?> update(@RequestBody VaccinationRecord vaccinationRecord) {
        if (!AuthUtil.hasAnyRole("admin", "doctor")) {
            return Result.error("无权访问");
        }
        VaccinationRecord existed = vaccinationRecordService.getById(vaccinationRecord.getId());
        if (!canAccessVaccinationRecord(existed)) {
            return Result.error("无权访问");
        }
        if (AuthUtil.hasRole("doctor")) {
            vaccinationRecord.setDoctorId(AuthUtil.currentUserId());
        }
        if (vaccinationRecord.getId() == null) {
            return Result.error("ID不能为空");
        }
        if (vaccinationRecord.getChildId() == null) {
            return Result.error("儿童ID不能为空");
        }
        if (vaccinationRecord.getVaccineName() == null || vaccinationRecord.getVaccineName().trim().isEmpty()) {
            return Result.error("疫苗名称不能为空");
        }
        if (vaccinationRecord.getStatus() == null || vaccinationRecord.getStatus().trim().isEmpty()) {
            return Result.error("状态不能为空");
        }

        boolean flag = vaccinationRecordService.update(vaccinationRecord);
        return flag ? Result.success() : Result.error("修改失败");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        VaccinationRecord existed = vaccinationRecordService.getById(id);
        if (!canAccessVaccinationRecord(existed)) {
            return Result.error("无权访问");
        }
        boolean flag = vaccinationRecordService.delete(id);
        return flag ? Result.success() : Result.error("删除失败");
    }

    private boolean canAccessVaccinationRecord(VaccinationRecord record) {
        if (record == null) {
            return false;
        }
        if (AuthUtil.isAdmin()) {
            return true;
        }
        if (AuthUtil.hasRole("doctor")) {
            return record.getDoctorId() != null && record.getDoctorId().equals(AuthUtil.currentUserId());
        }
        if (AuthUtil.hasRole("parent")) {
            return record.getParentId() != null && record.getParentId().equals(AuthUtil.currentUserId());
        }
        return false;
    }
}
