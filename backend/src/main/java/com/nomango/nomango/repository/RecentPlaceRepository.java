package com.nomango.nomango.repository;

import com.nomango.nomango.entity.RecentPlace;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface RecentPlaceRepository extends JpaRepository<RecentPlace, Long> {
    // Keep backward-compatible finder for older service tests/callers.
    List<RecentPlace> findByUserEmailOrderByViewedAtDesc(String email, Pageable pageable);

    Optional<RecentPlace> findFirstByUserEmailAndPlaceIdOrderByViewedAtDescIdDesc(String email, Long placeId);

    // Existing databases may contain many events for the same place. Return the
    // latest event per place before applying the 20-place limit.
    @Query("""
            select r from RecentPlace r
            where r.user.email = :email
              and r.id in (
                select max(x.id) from RecentPlace x
                where x.user.email = :email group by x.place.id
              )
            order by r.viewedAt desc, r.id desc
            """)
    List<RecentPlace> findLatestDistinctPlaces(@Param("email") String email, Pageable pageable);
}
