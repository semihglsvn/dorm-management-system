package com.yurt_yonetim_api.pattern.observer;

import com.yurt_yonetim_api.model.LeaveRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LeaveRequestEventPublisher {

    private final List<LeaveStatusObserver> observers;

    public void notifyDecision(LeaveRequest leaveRequest) {
        for (LeaveStatusObserver observer : observers) {
            observer.onLeaveDecision(leaveRequest);
        }
    }
}