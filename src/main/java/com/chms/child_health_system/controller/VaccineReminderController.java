package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.entity.VaccineReminder;
import com.chms.child_health_system.service.VaccineReminderService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/vaccineReminders")
@CrossOrigin
public class VaccineReminderController {

    @Resource
    private VaccineReminderService vaccineReminderService;

    /**
     * 管理员端：查询全部提醒
     * 支持按儿童姓名、疫苗名称、状态筛选
     */
    @GetMapping
    public Result<List<VaccineReminder>> list(
            @RequestParam(required = false) String childName,
            @RequestParam(required = false) String vaccineName,
            @RequestParam(required = false) String status) {

        List<VaccineReminder> list = vaccineReminderService.list(childName, vaccineName, status);
        return Result.success(list);
    }

    /**
     * 家长端：查询当前家长自己孩子的提醒
     */
    @GetMapping("/parent/{parentId}")
    public Result<List<VaccineReminder>> listByParentId(@PathVariable Integer parentId) {
        List<VaccineReminder> list = vaccineReminderService.listByParentId(parentId);
        return Result.success(list);
    }

    /**
     * 根据ID查询详情
     */
    @GetMapping("/{id}")
    public Result<VaccineReminder> getById(@PathVariable Integer id) {
        VaccineReminder vaccineReminder = vaccineReminderService.getById(id);
        if (vaccineReminder == null) {
            return Result.error("未找到对应的疫苗提醒记录");
        }
        return Result.success(vaccineReminder);
    }

    /**
     * 新增
     */
    @PostMapping
    public Result<?> add(@RequestBody VaccineReminder vaccineReminder) {
        if (vaccineReminder.getChildId() == null) {
            return Result.error("儿童ID不能为空");
        }
        if (vaccineReminder.getVaccineName() == null || vaccineReminder.getVaccineName().trim().isEmpty()) {
            return Result.error("疫苗名称不能为空");
        }
        if (vaccineReminder.getScheduledDate() == null) {
            return Result.error("应接种日期不能为空");
        }

        // 默认状态
        if (vaccineReminder.getStatus() == null || vaccineReminder.getStatus().trim().isEmpty()) {
            vaccineReminder.setStatus("待接种");
        }

        boolean flag = vaccineReminderService.add(vaccineReminder);
        return flag ? Result.success() : Result.error("新增失败");
    }

    /**
     * 修改
     */
    @PutMapping
    public Result<?> update(@RequestBody VaccineReminder vaccineReminder) {
        if (vaccineReminder.getId() == null) {
            return Result.error("ID不能为空");
        }
        if (vaccineReminder.getChildId() == null) {
            return Result.error("儿童ID不能为空");
        }
        if (vaccineReminder.getVaccineName() == null || vaccineReminder.getVaccineName().trim().isEmpty()) {
            return Result.error("疫苗名称不能为空");
        }
        if (vaccineReminder.getScheduledDate() == null) {
            return Result.error("应接种日期不能为空");
        }

        boolean flag = vaccineReminderService.update(vaccineReminder);
        return flag ? Result.success() : Result.error("修改失败");
    }

    /**
     * 删除
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        boolean flag = vaccineReminderService.delete(id);
        return flag ? Result.success() : Result.error("删除失败");
    }

    /**
     * 手动刷新过期状态（可选）
     */
    @PutMapping("/refreshExpired")
    public Result<?> refreshExpired() {
        vaccineReminderService.refreshExpiredStatus();
        return Result.success();
    }
}