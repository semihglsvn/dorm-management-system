package com.yurt_yonetim_api.pattern.factory;

import com.yurt_yonetim_api.dto.UserCreateRequest;
import com.yurt_yonetim_api.exception.BusinessRuleException;
import com.yurt_yonetim_api.model.BaseUser;
import com.yurt_yonetim_api.model.Role;
import com.yurt_yonetim_api.model.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentUserFactory implements UserFactory {

    @Override
    public Role supportedRole() {
        return Role.STUDENT;
    }

    @Override
    public BaseUser createUser(UserCreateRequest request, String encodedPassword) {
        if (request.studentNumber() == null || request.studentNumber().isBlank()) {
            throw new BusinessRuleException("Student number is required for student accounts.");
        }
        if (request.firstName() == null || request.firstName().isBlank()
                || request.lastName() == null || request.lastName().isBlank()) {
            throw new BusinessRuleException("First name and last name are required for student accounts.");
        }

        Student student = new Student();
        student.setUsername(request.username().trim());
        student.setEmail(request.email().trim().toLowerCase());
        student.setPasswordHash(encodedPassword);
        student.setPhone(request.phone());
        student.setRole(Role.STUDENT);
        student.setStudentNumber(request.studentNumber().trim());
        student.setFirstName(request.firstName().trim());
        student.setLastName(request.lastName().trim());
        student.setAddress(request.address());
        return student;
    }
}