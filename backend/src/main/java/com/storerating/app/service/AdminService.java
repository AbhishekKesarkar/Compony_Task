package com.storerating.app.service;

import com.storerating.app.dto.RatingDtos.DashboardResponse;
import com.storerating.app.dto.StoreDtos.*;
import com.storerating.app.dto.UserDtos.*;
import com.storerating.app.entity.Role;
import com.storerating.app.entity.Store;
import com.storerating.app.entity.User;
import com.storerating.app.exception.BadRequestException;
import com.storerating.app.exception.DuplicateResourceException;
import com.storerating.app.exception.ResourceNotFoundException;
import com.storerating.app.repository.RatingRepository;
import com.storerating.app.repository.StoreRepository;
import com.storerating.app.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final RatingRepository ratingRepository;
    private final PasswordEncoder passwordEncoder;

    // ---------- Dashboard ----------

    public DashboardResponse getDashboard() {
        return DashboardResponse.builder()
                .totalUsers(userRepository.count())
                .totalStores(storeRepository.count())
                .totalRatings(ratingRepository.count())
                .build();
    }

    // ---------- User management ----------

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A user with this email already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .address(request.getAddress())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        user = userRepository.save(user);
        return toUserResponse(user, null);
    }

    public List<UserResponse> listUsers(UserFilterRequest filter) {
        Specification<User> spec = buildUserSpecification(filter);

        Sort sort = buildSort(filter.getSortBy(), filter.getSortDir(),
                List.of("name", "email", "address", "role"), "name");

        List<User> users = userRepository.findAll(spec, sort);

        List<UserResponse> result = new ArrayList<>();
        for (User user : users) {
            Double rating = null;
            if (user.getRole() == Role.STORE_OWNER) {
                rating = storeRepository.findByOwner(user)
                        .map(store -> ratingRepository.findAverageRatingForStore(store.getId()))
                        .orElse(null);
            }
            result.add(toUserResponse(user, rating));
        }
        return result;
    }

    public UserResponse getUserDetails(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Double rating = null;
        if (user.getRole() == Role.STORE_OWNER) {
            rating = storeRepository.findByOwner(user)
                    .map(store -> ratingRepository.findAverageRatingForStore(store.getId()))
                    .orElse(null);
        }
        return toUserResponse(user, rating);
    }

    private Specification<User> buildUserSpecification(UserFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getName() != null && !filter.getName().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + filter.getName().toLowerCase(Locale.ROOT) + "%"));
            }
            if (filter.getEmail() != null && !filter.getEmail().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("email")), "%" + filter.getEmail().toLowerCase(Locale.ROOT) + "%"));
            }
            if (filter.getAddress() != null && !filter.getAddress().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("address")), "%" + filter.getAddress().toLowerCase(Locale.ROOT) + "%"));
            }
            if (filter.getRole() != null) {
                predicates.add(cb.equal(root.get("role"), filter.getRole()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    // ---------- Store management ----------

    @Transactional
    public StoreResponse createStore(CreateStoreRequest request) {
        if (storeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A store with this email already exists");
        }

        Store.StoreBuilder builder = Store.builder()
                .name(request.getName())
                .email(request.getEmail())
                .address(request.getAddress());

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner user not found"));

            if (owner.getRole() != Role.STORE_OWNER) {
                throw new BadRequestException("Assigned owner must have role STORE_OWNER");
            }

            if (storeRepository.findByOwner(owner).isPresent()) {
                throw new BadRequestException("This user is already assigned as owner of another store");
            }

            builder.owner(owner);
        }

        Store store = storeRepository.save(builder.build());
        return toStoreResponse(store, null);
    }

    public List<StoreResponse> listStores(StoreFilterRequest filter) {
        Specification<Store> spec = buildStoreSpecification(filter);

        // Sorting by rating is handled after fetching since it's a derived value
        Sort sort = "rating".equalsIgnoreCase(filter.getSortBy())
                ? Sort.unsorted()
                : buildSort(filter.getSortBy(), filter.getSortDir(),
                    List.of("name", "email", "address"), "name");

        List<Store> stores = storeRepository.findAll(spec, sort);

        List<StoreResponse> result = new ArrayList<>();
        for (Store store : stores) {
            Double avgRating = ratingRepository.findAverageRatingForStore(store.getId());
            result.add(toStoreResponse(store, avgRating));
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

    private Specification<Store> buildStoreSpecification(StoreFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getName() != null && !filter.getName().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + filter.getName().toLowerCase(Locale.ROOT) + "%"));
            }
            if (filter.getEmail() != null && !filter.getEmail().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("email")), "%" + filter.getEmail().toLowerCase(Locale.ROOT) + "%"));
            }
            if (filter.getAddress() != null && !filter.getAddress().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("address")), "%" + filter.getAddress().toLowerCase(Locale.ROOT) + "%"));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    // ---------- Helpers ----------

    private Sort buildSort(String sortBy, String sortDir, List<String> allowedFields, String defaultField) {
        String field = (sortBy != null && allowedFields.contains(sortBy.toLowerCase(Locale.ROOT)))
                ? sortBy.toLowerCase(Locale.ROOT)
                : defaultField;

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(direction, field);
    }

    private UserResponse toUserResponse(User user, Double rating) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .address(user.getAddress())
                .role(user.getRole())
                .rating(rating)
                .build();
    }

    private StoreResponse toStoreResponse(Store store, Double avgRating) {
        return StoreResponse.builder()
                .id(store.getId())
                .name(store.getName())
                .email(store.getEmail())
                .address(store.getAddress())
                .overallRating(avgRating == null ? 0.0 : Math.round(avgRating * 10) / 10.0)
                .ownerId(store.getOwner() != null ? store.getOwner().getId() : null)
                .build();
    }
}
