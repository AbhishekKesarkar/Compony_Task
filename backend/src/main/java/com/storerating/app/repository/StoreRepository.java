package com.storerating.app.repository;

import com.storerating.app.entity.Store;
import com.storerating.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Long>, JpaSpecificationExecutor<Store> {

    boolean existsByEmail(String email);

    Optional<Store> findByOwner(User owner);

    Optional<Store> findByOwnerId(Long ownerId);
}
