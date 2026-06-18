package com.storerating.app.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

public class RatingDtos {

    @Data
    public static class SubmitRatingRequest {

        @NotNull(message = "Rating value is required")
        @Min(value = 1, message = "Rating must be between 1 and 5")
        @Max(value = 5, message = "Rating must be between 1 and 5")
        private Integer value;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RatingResponse {
        private Long id;
        private Long storeId;
        private Integer value;
        private Instant updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StoreRaterResponse {
        private Long userId;
        private String userName;
        private String userEmail;
        private Integer ratingValue;
        private Instant ratedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DashboardResponse {
        private long totalUsers;
        private long totalStores;
        private long totalRatings;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StoreOwnerDashboardResponse {
        private Double averageRating;
        private long totalRatings;
        private java.util.List<StoreRaterResponse> raters;
    }
}
