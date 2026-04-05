package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.entity.Child;
import com.chms.child_health_system.mapper.ChildMapper;
import com.chms.child_health_system.service.ChildService;
import com.chms.child_health_system.vo.ChildListVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChildServiceImpl implements ChildService {

    private final ChildMapper childMapper;

    public ChildServiceImpl(ChildMapper childMapper) {
        this.childMapper = childMapper;
    }

    @Override
    public List<ChildListVO> selectAll(String name, String gender) {
        return childMapper.selectAll(name, gender);
    }

    @Override
    public Child findById(Integer id) {
        return childMapper.selectById(id);
    }

    @Override
    public List<Child> findByParentId(Integer parentId) {
        return childMapper.selectByParentId(parentId);
    }

    @Override
    public void add(Child child) {
        childMapper.insert(child);
    }

    @Override
    public void update(Child child) {
        childMapper.updateById(child);
    }

    @Override
    public void delete(Integer id) {
        childMapper.deleteById(id);
    }
}