package com.ruoyi.activiti.mapper;

import com.ruoyi.activiti.domain.WfFormVersion;
import org.apache.ibatis.annotations.Param;

public interface WfFormVersionMapper {

    int insert(WfFormVersion wfFormVersion);

    WfFormVersion selectByDesignIdAndVersion(@Param("designId") Long designId, @Param("version") Integer version);

    WfFormVersion selectLatestByDesignId(@Param("designId") Long designId);
}
