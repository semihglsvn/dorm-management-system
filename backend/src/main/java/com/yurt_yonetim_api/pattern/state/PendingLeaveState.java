package com.yurt_yonetim_api.pattern.state;

import com.yurt_yonetim_api.model.LeaveRequest;
import com.yurt_yonetim_api.model.LeaveStatus;

public class PendingLeaveState implements LeaveRequestState {

    @Override
    public void approve(LeaveRequest request, String comment) {
        request.setStatus(LeaveStatus.APPROVED);
        request.setStaffComment(comment);
    }

    @Override
    public void reject(LeaveRequest request, String comment) {
        request.setStatus(LeaveStatus.REJECTED);
        request.setStaffComment(comment);
    }
}