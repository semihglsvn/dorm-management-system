package com.yurt_yonetim_api.pattern.singleton;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class DormitoryPolicyManager {

    private static volatile DormitoryPolicyManager instance;

    private final int maxLeaveDays;
    private final boolean allowPastStartDate;

    private DormitoryPolicyManager() {
        this.maxLeaveDays = 30;
        this.allowPastStartDate = false;
    }

    public static DormitoryPolicyManager getInstance() {
        if (instance == null) {
            synchronized (DormitoryPolicyManager.class) {
                if (instance == null) {
                    instance = new DormitoryPolicyManager();
                }
            }
        }
        return instance;
    }

    public int getMaxLeaveDays() {
        return maxLeaveDays;
    }

    public boolean isAllowPastStartDate() {
        return allowPastStartDate;
    }

    public long calculateLeaveDays(LocalDate startDate, LocalDate endDate) {
        return ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }
}