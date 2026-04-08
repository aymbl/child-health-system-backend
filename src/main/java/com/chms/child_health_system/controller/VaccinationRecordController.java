package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.entity.VaccinationRecord;
import com.chms.child_health_system.service.VaccinationRecordService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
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
        return Result.success(vaccinationRecordService.list(childName, vaccineName, status));
    }

    @GetMapping("/parent/{parentId}")
    public Result<List<VaccinationRecord>> listByParentId(@PathVariable Integer parentId) {
        return Result.success(vaccinationRecordService.listByParentId(parentId));
    }

    @GetMapping("/doctor/{doctorId}")
    public Result<List<VaccinationRecord>> listByDoctorId(@PathVariable Integer doctorId) {
        return Result.success(vaccinationRecordService.listByDoctorId(doctorId));
    }

    @GetMapping("/{id}")
    public Result<VaccinationRecord> getById(@PathVariable Integer id) {
        VaccinationRecord record = vaccinationRecordService.getById(id);
        if (record == null) {
            return Result.error("未找到对应的接种记录");
        }
        return Result.success(record);
    }

    @PostMapping
    public Result<?> add(@RequestBody VaccinationRecord vaccinationRecord) {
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
        boolean flag = vaccinationRecordService.delete(id);
        return flag ? Result.success() : Result.error("删除失败");
    }
}