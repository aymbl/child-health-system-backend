package com.chms.child_health_system.service.impl;

import com.chms.child_health_system.common.RedisCacheService;
import com.chms.child_health_system.entity.Child;
import com.chms.child_health_system.mapper.ChildMapper;
import com.chms.child_health_system.service.ChildService;
import com.chms.child_health_system.vo.ChildListVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChildServiceImpl implements ChildService {

    private final ChildMapper childMapper;
    private final RedisCacheService redisCacheService;

    public ChildServiceImpl(ChildMapper childMapper, RedisCacheService redisCacheService) {
        this.childMapper = childMapper;
        this.redisCacheService = redisCacheService;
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
        redisCacheService.evictHomeCache();
    }

    @Override
    public void update(Child child) {
        childMapper.updateById(child);
        redisCacheService.evictHomeCache();
    }

    @Override
    public void delete(Integer id) {
        childMapper.deleteById(id);
        redisCacheService.evictHomeCache();
    }
}
