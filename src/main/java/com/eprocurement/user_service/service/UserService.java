package com.eprocurement.user_service.service;

import com.eprocurement.user_service.dto.CreateUserRequest;
import com.eprocurement.user_service.dto.DepartmentDto;
import com.eprocurement.user_service.dto.UserProfileResponse;
import com.eprocurement.user_service.entity.Department;
import com.eprocurement.user_service.entity.UserProfile;
import com.eprocurement.user_service.repository.DepartmentRepository;
import com.eprocurement.user_service.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

        private final UserProfileRepository userProfileRepository;
        private final DepartmentRepository departmentRepository;

        // In a real microservice, this would call Auth Service via Feign Client
        // based on 'USE_CASES.md': Admin creates user -> System creates Auth Account ->
        // System creates Profile
        @Transactional
        public UserProfileResponse createUserInternal(CreateUserRequest request) {
                Department department = departmentRepository.findById(request.getDepartmentId())
                                .orElseThrow(() -> new RuntimeException("Department not found"));

                // Placeholder: Call Auth Service to create User and get Auth ID
                UUID authUserId = UUID.randomUUID(); // Mocked Auth ID

                UserProfile profile = UserProfile.builder()
                                .userId(authUserId)
                                .firstName(request.getFullName()) // Simplified for now
                                .department(department)
                                .position(request.getJobTitle())
                                .isDeleted(false)
                                .build();

                profile = userProfileRepository.save(profile);

                return UserProfileResponse.builder()
                                .id(profile.getId())
                                .userId(profile.getUserId())
                                .fullName(profile.getFirstName())
                                .email(request.getEmail())
                                .position(profile.getPosition())
                                .status("PENDING_ACTIVATION")
                                .department(DepartmentDto.builder()
                                                .id(department.getId())
                                                .name(department.getName())
                                                .build())
                                .build();
        }

        public UserProfileResponse getUserProfile(UUID id) {
                UserProfile profile = userProfileRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("User profile not found"));

                return mapToResponse(profile);
        }

        @Transactional
        public void deactivateUser(UUID id) {
                UserProfile profile = userProfileRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("User profile not found"));
                profile.setDeleted(true);
                userProfileRepository.save(profile);
                // TODO: Publish UserDeactivatedEvent
        }

        @Transactional
        public void updateUserRoles(UUID id, com.eprocurement.user_service.dto.UpdateUserRoleRequest request) {
                UserProfile profile = userProfileRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("User profile not found"));

                // In real impl: Call Auth Service to update roles
                System.out.println("Mocking Auth Service call to update roles for user: " + profile.getUserId());
                System.out.println("New Roles: " + request.getRoles());

                // TODO: Publish UserRolesUpdatedEvent
        }

        private UserProfileResponse mapToResponse(UserProfile profile) {
                return UserProfileResponse.builder()
                                .id(profile.getId())
                                .userId(profile.getUserId())
                                .fullName(profile.getFirstName())
                                .position(profile.getPosition())
                                .status(profile.isDeleted() ? "INACTIVE" : "ACTIVE")
                                .department(DepartmentDto.builder()
                                                .id(profile.getDepartment() != null ? profile.getDepartment().getId()
                                                                : null)
                                                .name(profile.getDepartment() != null
                                                                ? profile.getDepartment().getName()
                                                                : null)
                                                .build())
                                .build();
        }
}
