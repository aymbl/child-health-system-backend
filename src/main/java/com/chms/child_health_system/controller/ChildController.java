package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.entity.Child;
import com.chms.child_health_system.service.ChildService;
import com.chms.child_health_system.vo.ChildListVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/children")
@CrossOrigin
public class ChildController {

    private final ChildService childService;

    public ChildController(ChildService childService) {
        this.childService = childService;
    }

    @GetMapping
    public Result<List<ChildListVO>> selectAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String gender) {
        return Result.success(childService.selectAll(name, gender));
    }

    @GetMapping("/{id}")
    public Result<Child> findById(@PathVariable Integer id) {
        return Result.success(childService.findById(id));
    }

    @GetMapping("/parent/{parentId}")
    public Result<List<Child>> findByParentId(@PathVariable Integer parentId) {
        return Result.success(childService.findByParentId(parentId));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Child child) {
        childService.add(child);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Child child) {
        childService.update(child);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        childService.delete(id);
        return Result.success();
    }
}