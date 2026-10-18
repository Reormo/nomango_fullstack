package com.nomango.nomango.repository;

import com.nomango.nomango.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByPlaceId(Long placeId);
    long countByUserEmail(String email);

    @Query("""
            select r.place.id as placeId, count(r.id) as itemCount
            from Review r where r.place.id in :placeIds group by r.place.id
            """)
    List<PlaceCountProjection> countByPlaceIds(@Param("placeIds") List<Long> placeIds);
}