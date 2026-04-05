package com.chms.child_health_system.mapper;

import com.chms.child_health_system.entity.Child;
import com.chms.child_health_system.vo.ChildListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChildMapper {

    List<ChildListVO> selectAll(@Param("name") String name, @Param("gender") String gender);

    Child selectById(Integer id);

    List<Child> selectByParentId(Integer parentId);

    int insert(Child child);

    int updateById(Child child);

    int deleteById(Integer id);
}