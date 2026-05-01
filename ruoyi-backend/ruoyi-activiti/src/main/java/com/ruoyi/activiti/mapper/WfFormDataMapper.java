package com.ruoyi.activiti.mapper;

import com.ruoyi.activiti.domain.WfFormData;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface WfFormDataMapper {
    int batchInsert(@Param("list") List<WfFormData> list);

    List<WfFormData> selectByBusinessKey(@Param("businessKey") String businessKey);

    List<Map<String, Object>> countByDesignId(@Param("designId") Long designId);

    List<Map<String, Object>> fieldStats(@Param("designId") Long designId, @Param("fieldKey") String fieldKey);
}
