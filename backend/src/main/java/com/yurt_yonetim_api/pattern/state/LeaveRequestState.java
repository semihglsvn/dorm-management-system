package com.yurt_yonetim_api.pattern.state;

import com.yurt_yonetim_api.model.LeaveRequest;

public interface LeaveRequestState {
    void approve(LeaveRequest request, String comment);
    void reject(LeaveRequest request, String comment);
}