package com.yurt_yonetim_api.pattern.state;

import com.yurt_yonetim_api.model.LeaveStatus;
import org.springframework.stereotype.Component;

@Component
public class LeaveStateResolver {

    public LeaveRequestState resolve(LeaveStatus status) {
        return switch (status) {
            case PENDING -> new PendingLeaveState();
            case APPROVED -> new ApprovedLeaveState();
            case REJECTED -> new RejectedLeaveState();
        };
    }
}