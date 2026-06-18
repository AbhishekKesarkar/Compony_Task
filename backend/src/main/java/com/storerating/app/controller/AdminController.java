package com.storerating.app.controller;

import com.storerating.app.dto.RatingDtos.DashboardResponse;
import com.storerating.app.dto.StoreDtos.*;
import com.storerating.app.dto.UserDtos.*;
import com.storerating.app.entity.Role;
import com.storerating.app.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboard());
    }

    // ---------- Users ----------

    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createUser(request));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> listUsers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDir) {

        UserFilterRequest filter = new UserFilterRequest();
        filter.setName(name);
        filter.setEmail(email);
        filter.setAddress(address);
        filter.setRole(role);
        filter.setSortBy(sortBy);
        filter.setSortDir(sortDir);

        return ResponseEntity.ok(adminService.listUsers(filter));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUserDetails(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getUserDetails(id));
    }

    // ---------- Stores ----------

    @PostMapping("/stores")
    public ResponseEntity<StoreResponse> createStore(@Valid @RequestBody CreateStoreRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createStore(request));
    }

    @GetMapping("/stores")
    public ResponseEntity<List<StoreResponse>> listStores(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDir) {

        StoreFilterRequest filter = new StoreFilterRequest();
        filter.setName(name);
        filter.setEmail(email);
        filter.setAddress(address);
        filter.setSortBy(sortBy);
        filter.setSortDir(sortDir);

        return ResponseEntity.ok(adminService.listStores(filter));
    }
}
