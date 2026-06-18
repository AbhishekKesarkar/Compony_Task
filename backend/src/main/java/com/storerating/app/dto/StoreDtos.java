package com.storerating.app.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class StoreDtos {

    @Data
    public static class CreateStoreRequest {

        @NotBlank(message = "Store name is required")
        @Size(min = 1, max = 60, message = "Name must not exceed 60 characters")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        private String email;

        @NotBlank(message = "Address is required")
        @Size(max = 400, message = "Address must not exceed 400 characters")
        private String address;

        /** Optional: assign an existing STORE_OWNER user as owner */
        private Long ownerId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StoreResponse {
        private Long id;
        private String name;
        private String email;
        private String address;
        private Double overallRating;
        /** Only populated for normal-user store listing */
        private Integer userSubmittedRating;
        private Long ownerId;
    }

    @Data
    public static class StoreFilterRequest {
        private String name;
        private String email;
        private String address;
        private String sortBy;   // name, email, address, rating
        private String sortDir;  // asc / desc
    }
}
