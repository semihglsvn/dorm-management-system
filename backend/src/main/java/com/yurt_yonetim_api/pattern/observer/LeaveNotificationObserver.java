package com.yurt_yonetim_api.pattern.observer;

import com.yurt_yonetim_api.model.LeaveRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LeaveNotificationObserver implements LeaveStatusObserver {

    @Override
    public void onLeaveDecision(LeaveRequest leaveRequest) {
        log.info(
                "Notification queued for student email={} regarding leaveId={} status={}",
                leaveRequest.getStudent().getEmail(),
                leaveRequest.getId(),
                leaveRequest.getStatus()
        );
    }
}