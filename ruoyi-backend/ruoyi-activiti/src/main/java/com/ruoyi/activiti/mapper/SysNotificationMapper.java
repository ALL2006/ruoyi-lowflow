package com.ruoyi.activiti.mapper;

import com.ruoyi.activiti.domain.SysNotification;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface SysNotificationMapper {

    int insertNotification(SysNotification notification);

    List<SysNotification> selectUnreadByUserId(@Param("userId") Long userId);

    int selectUnreadCountByUserId(@Param("userId") Long userId);

    int markAsRead(@Param("id") Long id, @Param("userId") Long userId);

    int markAllAsRead(@Param("userId") Long userId);

    List<SysNotification> selectByUserId(@Param("userId") Long userId);
}
