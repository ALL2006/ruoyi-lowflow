package com.ruoyi.leave.utils;

import com.ruoyi.leave.domain.WorkflowLeave;

import java.util.Date;
import java.util.concurrent.TimeUnit;

public class CalculateLeaveDays {

    public static long calculateLeaveDays(Date startDate, Date endDate) {
        if (startDate != null && endDate != null && !startDate.after(endDate)) {
            // 将日期转换为 LocalDate 进行计算
            java.time.LocalDate startLocalDate = startDate.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();
            java.time.LocalDate endLocalDate = endDate.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            // 计算包含起始日和结束日的天数
            long days = java.time.temporal.ChronoUnit.DAYS.between(startLocalDate, endLocalDate) + 1;

            return days > 0 ? days : 0;
        }
        return 0;
    }


}
