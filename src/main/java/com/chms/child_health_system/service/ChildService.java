package com.chms.child_health_system.service;

import com.chms.child_health_system.entity.Child;
import com.chms.child_health_system.vo.ChildListVO;

import java.util.List;

public interface ChildService {

    List<ChildListVO> selectAll(String name, String gender);

    Child findById(Integer id);

    List<Child> findByParentId(Integer parentId);

    void add(Child child);

    void update(Child child);

    void delete(Integer id);
}