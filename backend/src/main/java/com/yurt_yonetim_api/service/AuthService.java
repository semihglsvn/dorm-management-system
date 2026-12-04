package com.yurt_yonetim_api.service;

import com.yurt_yonetim_api.dto.AuthResponse;
import com.yurt_yonetim_api.dto.LoginRequest;
import com.yurt_yonetim_api.dto.UserCreateRequest;
import com.yurt_yonetim_api.exception.DuplicateResourceException;
import com.yurt_yonetim_api.exception.InvalidCredentialsException;
import com.yurt_yonetim_api.model.BaseUser;
import com.yurt_yonetim_api.model.Staff;
import com.yurt_yonetim_api.model.Student;
import com.yurt_yonetim_api.pattern.factory.UserFactory;
import com.yurt_yonetim_api.pattern.factory.UserFactoryProvider;
import com.yurt_yonetim_api.repository.BaseUserRepository;
import com.yurt_yonetim_api.repository.StaffRepository;
import com.yurt_yonetim_api.repository.StudentRepository;
import com.yurt_yonetim_api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final BaseUserRepository baseUserRepository;
    private final StudentRepository studentRepository;
    private final StaffRepository staffRepository;
    private final UserFactoryProvider userFactoryProvider;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse registerUser(UserCreateRequest request) {
        String normalizedUsername = request.username().trim();
        String normalizedEmail = request.email().trim().toLowerCase();

        if (baseUserRepository.existsByUsername(normalizedUsername)) {
            throw new DuplicateResourceException("Username is already taken.");
        }
        if (baseUserRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Email is already registered.");
        }

        if (request.studentNumber() != null && !request.studentNumber().isBlank()
                && studentRepository.existsByStudentNumber(request.studentNumber().trim())) {
            throw new DuplicateResourceException("Student number is already registered.");
        }

        if (request.staffNumber() != null && !request.staffNumber().isBlank()
                && staffRepository.existsByStaffNumber(request.staffNumber().trim())) {
            throw new DuplicateResourceException("Staff number is already registered.");
        }

        UserFactory factory = userFactoryProvider.getFactory(request.role());
        String encodedPassword = passwordEncoder.encode(request.password());
        BaseUser createdUser = factory.createUser(request, encodedPassword);
        BaseUser savedUser = baseUserRepository.save(createdUser);

        String token = jwtService.generateToken(savedUser);
        return new AuthResponse(
                token,
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getRole(),
                savedUser.getDisplayName()
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String loginKey = request.identifier().trim();

        BaseUser user = findByLoginIdentifier(loginKey)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid credentials.");
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getDisplayName()
        );
    }

    private Optional<BaseUser> findByLoginIdentifier(String identifier) {
        Optional<BaseUser> byUsernameOrEmail = baseUserRepository.findByUsernameOrEmail(
                identifier,
                identifier.toLowerCase()
        );
        if (byUsernameOrEmail.isPresent()) {
            return byUsernameOrEmail;
        }

        Optional<Student> byStudentNumber = studentRepository.findByStudentNumber(identifier);
        if (byStudentNumber.isPresent()) {
            return Optional.of(byStudentNumber.get());
        }

        Optional<Staff> byStaffNumber = staffRepository.findByStaffNumber(identifier);
        return byStaffNumber.map(staff -> staff);
    }
}