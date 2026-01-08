package com.eprocurement.user_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private UUID id; // internal user profile id
    private UUID userId; // auth user id
    private String fullName;
    private String email;
    private DepartmentDto department;
    private String position;
    private String status;
}
