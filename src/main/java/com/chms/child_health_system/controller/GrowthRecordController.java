package com.chms.child_health_system.controller;

import com.chms.child_health_system.entity.GrowthRecord;
import com.chms.child_health_system.service.GrowthRecordService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/growthRecords")
@CrossOrigin
public class GrowthRecordController {

    @Resource
    private GrowthRecordService growthRecordService;

    /**
     * 列表查询
     * 支持按 childId、doctorId、recordDate 条件查询
     */
    @GetMapping
    public Map<String, Object> getList(
            @RequestParam(required = false) Integer childId,
            @RequestParam(required = false) Integer doctorId,
            @RequestParam(required = false) String recordDate) {

        List<GrowthRecord> list = growthRecordService.getList(childId, doctorId, recordDate);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("message", "查询成功");
        result.put("data", list);
        return result;
    }

    /**
     * 根据id查询详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Integer id) {
        GrowthRecord growthRecord = growthRecordService.getById(id);

        Map<String, Object> result = new HashMap<>();
        if (growthRecord != null) {
            result.put("code", 1);
            result.put("message", "查询成功");
            result.put("data", growthRecord);
        } else {
            result.put("code", 0);
            result.put("message", "记录不存在");
            result.put("data", null);
        }
        return result;
    }

    /**
     * 根据儿童id查询成长记录
     */
    @GetMapping("/child/{childId}")
    public Map<String, Object> getByChildId(@PathVariable Integer childId) {
        List<GrowthRecord> list = growthRecordService.getByChildId(childId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("message", "查询成功");
        result.put("data", list);
        return result;
    }

    /**
     * 新增成长记录
     */
    @PostMapping
    public Map<String, Object> add(@RequestBody GrowthRecord growthRecord) {
        boolean success = growthRecordService.add(growthRecord);

        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 1);
            result.put("message", "新增成功");
            result.put("data", growthRecord);
        } else {
            result.put("code", 0);
            result.put("message", "新增失败");
            result.put("data", null);
        }
        return result;
    }

    /**
     * 修改成长记录
     */
    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Integer id, @RequestBody GrowthRecord growthRecord) {
        growthRecord.setId(id);
        boolean success = growthRecordService.update(growthRecord);

        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 1);
            result.put("message", "修改成功");
            result.put("data", growthRecord);
        } else {
            result.put("code", 0);
            result.put("message", "修改失败");
            result.put("data", null);
        }
        return result;
    }

    /**
     * 删除成长记录
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        boolean success = growthRecordService.deleteById(id);

        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 1);
            result.put("message", "删除成功");
        } else {
            result.put("code", 0);
            result.put("message", "删除失败");
        }
        return result;
    }
}