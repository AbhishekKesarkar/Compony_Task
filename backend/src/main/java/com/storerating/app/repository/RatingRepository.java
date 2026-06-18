package com.storerating.app.repository;

import com.storerating.app.entity.Rating;
import com.storerating.app.entity.Store;
import com.storerating.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    Optional<Rating> findByUserAndStore(User user, Store store);

    Optional<Rating> findByUserIdAndStoreId(Long userId, Long storeId);

    List<Rating> findByStoreId(Long storeId);

    long countByStoreId(Long storeId);

    @Query("SELECT COALESCE(AVG(r.value), 0) FROM Rating r WHERE r.store.id = :storeId")
    Double findAverageRatingForStore(@Param("storeId") Long storeId);

    long count();
}
