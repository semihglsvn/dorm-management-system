package com.yurt_yonetim_api.pattern.state;

import com.yurt_yonetim_api.exception.InvalidStateTransitionException;
import com.yurt_yonetim_api.model.LeaveRequest;

public class RejectedLeaveState implements LeaveRequestState {

    @Override
    public void approve(LeaveRequest request, String comment) {
        throw new InvalidStateTransitionException("Rejected leave request cannot be approved.");
    }

    @Override
    public void reject(LeaveRequest request, String comment) {
        throw new InvalidStateTransitionException("Leave request is already rejected.");
    }
}