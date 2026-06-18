package com.storerating.app.controller;

import com.storerating.app.dto.RatingDtos.RatingResponse;
import com.storerating.app.dto.RatingDtos.SubmitRatingRequest;
import com.storerating.app.dto.StoreDtos.StoreFilterRequest;
import com.storerating.app.dto.StoreDtos.StoreResponse;
import com.storerating.app.security.CustomUserDetails;
import com.storerating.app.service.StoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final StoreService storeService;

    @GetMapping("/stores")
    public ResponseEntity<List<StoreResponse>> listStores(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDir) {

        StoreFilterRequest filter = new StoreFilterRequest();
        filter.setName(name);
        filter.setAddress(address);
        filter.setSortBy(sortBy);
        filter.setSortDir(sortDir);

        return ResponseEntity.ok(storeService.listStoresForUser(currentUser.getId(), filter));
    }

    @PostMapping("/stores/{storeId}/ratings")
    public ResponseEntity<RatingResponse> submitRating(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long storeId,
            @Valid @RequestBody SubmitRatingRequest request) {

        return ResponseEntity.ok(storeService.submitOrUpdateRating(currentUser.getId(), storeId, request));
    }

    @PutMapping("/stores/{storeId}/ratings")
    public ResponseEntity<RatingResponse> updateRating(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long storeId,
            @Valid @RequestBody SubmitRatingRequest request) {

        return ResponseEntity.ok(storeService.submitOrUpdateRating(currentUser.getId(), storeId, request));
    }
}
