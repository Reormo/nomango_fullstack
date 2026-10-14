package com.nomango.nomango.repository;

import com.nomango.nomango.entity.TripPlace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TripPlaceRepository extends JpaRepository<TripPlace, Long> {

    List<TripPlace> findByTripIdOrderByDayAscVisitOrderAsc(Long tripId);

    List<TripPlace> findByTripIdAndDay(Long tripId, int day);

    List<TripPlace> findByTripIdAndDayOrderByVisitOrderAsc(Long tripId, int day);
}