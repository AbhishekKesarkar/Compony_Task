package com.storerating.app.service;

import com.storerating.app.dto.RatingDtos.StoreOwnerDashboardResponse;
import com.storerating.app.dto.RatingDtos.StoreRaterResponse;
import com.storerating.app.entity.Rating;
import com.storerating.app.entity.Store;
import com.storerating.app.exception.ResourceNotFoundException;
import com.storerating.app.repository.RatingRepository;
import com.storerating.app.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreOwnerService {

    private final StoreRepository storeRepository;
    private final RatingRepository ratingRepository;

    public StoreOwnerDashboardResponse getDashboard(Long ownerId) {
        Store store = storeRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("No store is assigned to this owner account"));

        List<Rating> ratings = ratingRepository.findByStoreId(store.getId());

        List<StoreRaterResponse> raters = ratings.stream()
                .map(r -> StoreRaterResponse.builder()
                        .userId(r.getUser().getId())
                        .userName(r.getUser().getName())
                        .userEmail(r.getUser().getEmail())
                        .ratingValue(r.getValue())
                        .ratedAt(r.getUpdatedAt())
                        .build())
                .toList();

        Double avgRating = ratingRepository.findAverageRatingForStore(store.getId());

        return StoreOwnerDashboardResponse.builder()
                .averageRating(avgRating == null ? 0.0 : Math.round(avgRating * 10) / 10.0)
                .totalRatings(ratings.size())
                .raters(raters)
                .build();
    }
}
