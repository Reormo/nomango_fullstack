package com.nomango.nomango.repository;

import com.nomango.nomango.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByPlaceId(Long placeId);
    Page<Review> findByPlaceId(Long placeId, Pageable pageable);

    @Query("select avg(r.rating) from Review r where r.place.id = :placeId")
    Double averageRatingByPlaceId(@Param("placeId") Long placeId);
    long countByUserEmail(String email);
    boolean existsByUserIdAndPlaceId(Long userId, Long placeId);
    Page<Review> findByUserEmailOrderByIdDesc(String email, Pageable pageable);

    @Query("""
            select r.place.id as placeId, count(r.id) as itemCount
            from Review r where r.place.id in :placeIds group by r.place.id
            """)
    List<PlaceCountProjection> countByPlaceIds(@Param("placeIds") List<Long> placeIds);

    @Query("""
            select r.place.id as placeId, avg(r.rating) as averageRating
            from Review r where r.place.id in :placeIds group by r.place.id
            """)
    List<PlaceAverageRatingProjection> averageRatingsByPlaceIds(@Param("placeIds") List<Long> placeIds);
}