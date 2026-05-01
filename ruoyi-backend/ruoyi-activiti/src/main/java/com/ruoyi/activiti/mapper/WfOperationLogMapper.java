package com.ruoyi.activiti.mapper;

import com.ruoyi.activiti.domain.WfOperationLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface WfOperationLogMapper {
    int insert(WfOperationLog log);

    List<WfOperationLog> selectByBusinessKey(@Param("businessKey") String businessKey);

    List<WfOperationLog> selectByProcessInstanceId(@Param("processInstanceId") String processInstanceId);

    List<WfOperationLog> selectRecent(@Param("limit") int limit);
}
