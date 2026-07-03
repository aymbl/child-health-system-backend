package com.chms.child_health_system.controller;

import com.chms.child_health_system.common.AuthUtil;
import com.chms.child_health_system.common.Result;
import com.chms.child_health_system.entity.Child;
import com.chms.child_health_system.service.ChildService;
import com.chms.child_health_system.vo.ChildListVO;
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
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        return Result.success(childService.selectAll(name, gender));
    }

    @GetMapping("/{id}")
    public Result<Child> findById(@PathVariable Integer id) {
        Child child = childService.findById(id);
        if (!canAccessChild(child)) {
            return Result.error("无权访问");
        }
        return Result.success(child);
    }

    @GetMapping("/parent/{parentId}")
    public Result<List<Child>> findByParentId(@PathVariable Integer parentId) {
        if (!AuthUtil.hasAnyRole("parent", "admin")) {
            return Result.error("无权访问");
        }
        Integer targetParentId = AuthUtil.isAdmin() ? parentId : AuthUtil.currentUserId();
        return Result.success(childService.findByParentId(targetParentId));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Child child) {
        if (!AuthUtil.hasAnyRole("admin", "parent")) {
            return Result.error("无权访问");
        }
        if (AuthUtil.hasRole("parent")) {
            child.setParentId(AuthUtil.currentUserId());
        }
        childService.add(child);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Child child) {
        if (!AuthUtil.hasAnyRole("admin", "parent")) {
            return Result.error("无权访问");
        }
        Child existed = childService.findById(child.getId());
        if (!canAccessChild(existed)) {
            return Result.error("无权访问");
        }
        if (AuthUtil.hasRole("parent")) {
            child.setParentId(AuthUtil.currentUserId());
        }
        childService.update(child);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        if (!AuthUtil.isAdmin()) {
            return Result.error("无权访问");
        }
        Child existed = childService.findById(id);
        if (!canAccessChild(existed)) {
            return Result.error("无权访问");
        }
        childService.delete(id);
        return Result.success();
    }

    private boolean canAccessChild(Child child) {
        if (child == null) {
            return false;
        }
        if (AuthUtil.isAdmin()) {
            return true;
        }
        return AuthUtil.hasRole("parent")
                && child.getParentId() != null
                && child.getParentId().equals(AuthUtil.currentUserId());
    }
}
