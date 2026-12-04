package com.yurt_yonetim_api.pattern.observer;

import com.yurt_yonetim_api.model.LeaveRequest;

public interface LeaveStatusObserver {
    void onLeaveDecision(LeaveRequest leaveRequest);
}