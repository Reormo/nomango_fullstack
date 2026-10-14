package com.nomango.nomango.repository;

import com.nomango.nomango.entity.RecentPlace;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecentPlaceRepository extends JpaRepository<RecentPlace, Long> {
    List<RecentPlace> findByUserEmailOrderByViewedAtDesc(String email, Pageable pageable);
}