package com.storerating.app.dto;

import com.storerating.app.entity.Role;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class UserDtos {

    @Data
    public static class CreateUserRequest {

        @NotBlank(message = "Name is required")
        @Size(min = 20, max = 60, message = "Name must be between 20 and 60 characters")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        private String email;

        @NotBlank(message = "Address is required")
        @Size(max = 400, message = "Address must not exceed 400 characters")
        private String address;

        @NotBlank(message = "Password is required")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*[!@#$%^&*(),.?\":{}|<>]).{8,16}$",
                message = "Password must be 8-16 characters and include at least one uppercase letter and one special character"
        )
        private String password;

        @NotNull(message = "Role is required")
        private Role role;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserResponse {
        private Long id;
        private String name;
        private String email;
        private String address;
        private Role role;
        /** Only populated for STORE_OWNER role */
        private Double rating;
    }

    @Data
    public static class UserFilterRequest {
        private String name;
        private String email;
        private String address;
        private Role role;
        private String sortBy;   // name, email, address, role
        private String sortDir;  // asc / desc
    }
}
