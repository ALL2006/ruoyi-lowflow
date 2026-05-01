package com.ruoyi.activiti.mapper;

import com.ruoyi.activiti.domain.WfNodeFieldPermission;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface WfNodeFieldPermissionMapper {

    List<WfNodeFieldPermission> selectByDesignIdAndNode(@Param("designId") Long designId, @Param("nodeId") String nodeId);

    List<WfNodeFieldPermission> selectByDesignId(@Param("designId") Long designId);

    int batchInsert(@Param("list") List<WfNodeFieldPermission> list);

    int deleteByDesignIdAndNode(@Param("designId") Long designId, @Param("nodeId") String nodeId);
}
