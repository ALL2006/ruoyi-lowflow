package com.ruoyi.activiti.mapper;

import com.ruoyi.activiti.domain.ActCcRecord;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface ActCcRecordMapper {

    int insertCcRecord(ActCcRecord record);

    List<ActCcRecord> selectByReceiverId(@Param("receiverId") String receiverId);

    int selectUnreadCountByReceiverId(@Param("receiverId") String receiverId);

    int markAsRead(@Param("id") Long id, @Param("receiverId") String receiverId);

    int markAllAsRead(@Param("receiverId") String receiverId);
}
