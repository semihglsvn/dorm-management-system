package com.yurt_yonetim_api.pattern.observer;

import com.yurt_yonetim_api.model.LeaveRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LeaveAuditLogObserver implements LeaveStatusObserver {

    @Override
    public void onLeaveDecision(LeaveRequest leaveRequest) {
        log.info(
                "Leave decision recorded -> leaveId={}, studentNumber={}, status={}, dates={}..{}",
                leaveRequest.getId(),
                leaveRequest.getStudent().getStudentNumber(),
                leaveRequest.getStatus(),
                leaveRequest.getStartDate(),
                leaveRequest.getEndDate()
        );
    }
}