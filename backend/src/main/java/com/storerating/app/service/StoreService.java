package com.storerating.app.service;

import com.storerating.app.dto.RatingDtos.RatingResponse;
import com.storerating.app.dto.RatingDtos.SubmitRatingRequest;
import com.storerating.app.dto.StoreDtos.StoreFilterRequest;
import com.storerating.app.dto.StoreDtos.StoreResponse;
import com.storerating.app.entity.Rating;
import com.storerating.app.entity.Store;
import com.storerating.app.entity.User;
import com.storerating.app.exception.ResourceNotFoundException;
import com.storerating.app.repository.RatingRepository;
import com.storerating.app.repository.StoreRepository;
import com.storerating.app.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;
    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;

    /**
     * Lists stores for a normal user, including overall rating and the
     * current user's own submitted rating (if any).
     */
    public List<StoreResponse> listStoresForUser(Long userId, StoreFilterRequest filter) {
        Specification<Store> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getName() != null && !filter.getName().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + filter.getName().toLowerCase(Locale.ROOT) + "%"));
            }
            if (filter.getAddress() != null && !filter.getAddress().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("address")), "%" + filter.getAddress().toLowerCase(Locale.ROOT) + "%"));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = "rating".equalsIgnoreCase(filter.getSortBy())
                ? Sort.unsorted()
                : buildSort(filter.getSortBy(), filter.getSortDir());

        List<Store> stores = storeRepository.findAll(spec, sort);

        List<StoreResponse> result = new ArrayList<>();
        for (Store store : stores) {
            Double avgRating = ratingRepository.findAverageRatingForStore(store.getId());

            Integer userRating = ratingRepository.findByUserIdAndStoreId(userId, store.getId())
                    .map(Rating::getValue)
                    .orElse(null);

            result.add(StoreResponse.builder()
                    .id(store.getId())
                    .name(store.getName())
                    .email(store.getEmail())
                    .address(store.getAddress())
                    .overallRating(avgRating == null ? 0.0 : Math.round(avgRating * 10) / 10.0)
                    .userSubmittedRating(userRating)
                    .build());
        }

        if ("rating".equalsIgnoreCase(filter.getSortBy())) {
            boolean desc = "desc".equalsIgnoreCase(filter.getSortDir());
            result.sort((a, b) -> {
                double ra = a.getOverallRating() == null ? 0 : a.getOverallRating();
                double rb = b.getOverallRating() == null ? 0 : b.getOverallRating();
                return desc ? Double.compare(rb, ra) : Double.compare(ra, rb);
            });
        }

        return result;
    }

    @Transactional
    public RatingResponse submitOrUpdateRating(Long userId, Long storeId, SubmitRatingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found"));

        Rating rating = ratingRepository.findByUserAndStore(user, store)
                .orElseGet(() -> Rating.builder()
                        .user(user)
                        .store(store)
                        .build());

        rating.setValue(request.getValue());
        rating = ratingRepository.save(rating);

        return RatingResponse.builder()
                .id(rating.getId())
                .storeId(store.getId())
                .value(rating.getValue())
                .updatedAt(rating.getUpdatedAt())
                .build();
    }

    private Sort buildSort(String sortBy, String sortDir) {
        List<String> allowed = List.of("name", "email", "address");
        String field = (sortBy != null && allowed.contains(sortBy.toLowerCase(Locale.ROOT)))
                ? sortBy.toLowerCase(Locale.ROOT)
                : "name";

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(direction, field);
    }
}
