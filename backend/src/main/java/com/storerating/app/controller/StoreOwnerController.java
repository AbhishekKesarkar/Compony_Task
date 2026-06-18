package com.storerating.app.controller;

import com.storerating.app.dto.RatingDtos.StoreOwnerDashboardResponse;
import com.storerating.app.security.CustomUserDetails;
import com.storerating.app.service.StoreOwnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/store-owner")
@RequiredArgsConstructor
public class StoreOwnerController {

    private final StoreOwnerService storeOwnerService;

    @GetMapping("/dashboard")
    public ResponseEntity<StoreOwnerDashboardResponse> getDashboard(
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        return ResponseEntity.ok(storeOwnerService.getDashboard(currentUser.getId()));
    }
}
