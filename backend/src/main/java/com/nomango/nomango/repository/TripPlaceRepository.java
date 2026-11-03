package com.nomango.nomango.repository;

import com.nomango.nomango.entity.TripPlace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TripPlaceRepository extends JpaRepository<TripPlace, Long> {

    List<TripPlace> findByTripIdOrderByDayAscVisitOrderAsc(Long tripId);

    List<TripPlace> findByTripIdAndDay(Long tripId, int day);

    List<TripPlace> findByTripIdAndDayOrderByVisitOrderAsc(Long tripId, int day);

    // Execute before deleting the owning trip to satisfy the trip_place FK.
    // Only visit/association rows are removed; the shared place catalog is untouched.
    @Modifying
    @Query(value = "DELETE FROM trip_place WHERE trip_id = :tripId", nativeQuery = true)
    int deleteAllByTripId(@Param("tripId") Long tripId);
}