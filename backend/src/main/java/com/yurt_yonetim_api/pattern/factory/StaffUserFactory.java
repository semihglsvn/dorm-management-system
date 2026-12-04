package com.yurt_yonetim_api.pattern.factory;

import com.yurt_yonetim_api.dto.UserCreateRequest;
import com.yurt_yonetim_api.exception.BusinessRuleException;
import com.yurt_yonetim_api.model.BaseUser;
import com.yurt_yonetim_api.model.Role;
import com.yurt_yonetim_api.model.Staff;
import org.springframework.stereotype.Component;

@Component
public class StaffUserFactory implements UserFactory {

    @Override
    public Role supportedRole() {
        return Role.STAFF;
    }

    @Override
    public BaseUser createUser(UserCreateRequest request, String encodedPassword) {
        if (request.staffNumber() == null || request.staffNumber().isBlank()) {
            throw new BusinessRuleException("Staff number is required for staff accounts.");
        }
        if (request.firstName() == null || request.firstName().isBlank()
                || request.lastName() == null || request.lastName().isBlank()) {
            throw new BusinessRuleException("First name and last name are required for staff accounts.");
        }

        Staff staff = new Staff();
        staff.setUsername(request.username().trim());
        staff.setEmail(request.email().trim().toLowerCase());
        staff.setPasswordHash(encodedPassword);
        staff.setPhone(request.phone());
        staff.setRole(Role.STAFF);
        staff.setStaffNumber(request.staffNumber().trim());
        staff.setFirstName(request.firstName().trim());
        staff.setLastName(request.lastName().trim());
        staff.setTitle(request.title());
        return staff;
    }
}