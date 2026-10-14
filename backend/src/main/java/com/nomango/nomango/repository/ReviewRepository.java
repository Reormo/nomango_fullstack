package com.nomango.nomango.repository;

import com.nomango.nomango.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByPlaceId(Long placeId);
    long countByUserEmail(String email);
}