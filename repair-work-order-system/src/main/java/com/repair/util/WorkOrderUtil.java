package com.repair.util;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class WorkOrderUtil {
    public static String generateWorkOrderNo() {
        return "WO" + System.currentTimeMillis();
    }

    public static boolean isOverdue(LocalDateTime createdAt, Integer timeoutHours) {
        if (createdAt == null) return false;
        LocalDateTime deadline = createdAt.plusHours(timeoutHours);
        return LocalDateTime.now().isAfter(deadline);
    }

    public static Long getElapsedMinutes(LocalDateTime startTime) {
        if (startTime == null) return 0L;
        return ChronoUnit.MINUTES.between(startTime, LocalDateTime.now());
    }
}
