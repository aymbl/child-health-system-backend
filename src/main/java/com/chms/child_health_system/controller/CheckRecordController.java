package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.entity.CheckRecord;
import com.chms.child_health_system.entity.CheckRecordVO;
import com.chms.child_health_system.service.CheckRecordService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/checkRecords")
@CrossOrigin
public class CheckRecordController {

    private final CheckRecordService checkRecordService;

    public CheckRecordController(CheckRecordService checkRecordService) {
        this.checkRecordService = checkRecordService;
    }

    @PostMapping
    public Result addCheckRecord(@RequestBody CheckRecord checkRecord) {
        int rows = checkRecordService.addCheckRecord(checkRecord);
        return rows > 0 ? Result.success("体检记录添加成功") : Result.error("体检记录添加失败");
    }

    @GetMapping
    public Result getAllCheckRecords() {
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
        List<CheckRecordVO> list = checkRecordService.getCheckRecordsByDoctorId(doctorId);
        return Result.success(list);
    }

    @GetMapping("/parent/{parentId}")
    public Result getCheckRecordsByParentId(@PathVariable Integer parentId) {
        List<CheckRecordVO> list = checkRecordService.getCheckRecordsByParentId(parentId);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        CheckRecord checkRecord = checkRecordService.getById(id);
        return checkRecord != null ? Result.success(checkRecord) : Result.error("记录不存在");
    }

    @PutMapping
    public Result updateCheckRecord(@RequestBody CheckRecord checkRecord) {
        int rows = checkRecordService.updateCheckRecord(checkRecord);
        return rows > 0 ? Result.success("体检记录修改成功") : Result.error("体检记录修改失败");
    }

    @DeleteMapping("/{id}")
    public Result deleteCheckRecord(@PathVariable Integer id) {
        int rows = checkRecordService.deleteById(id);
        return rows > 0 ? Result.success("删除成功") : Result.error("删除失败");
    }
}