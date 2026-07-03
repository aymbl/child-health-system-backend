package com.chms.child_health_system.mapper;

import com.chms.child_health_system.entity.QuestionnaireTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface QuestionnaireTemplateMapper {

    QuestionnaireTemplate findCurrent();

    QuestionnaireTemplate findById(@Param("id") Integer id);
}
