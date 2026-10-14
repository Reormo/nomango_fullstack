package com.nomango.nomango.repository;

import com.nomango.nomango.entity.RecentSearch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecentSearchRepository extends JpaRepository<RecentSearch, Long> {

    Optional<RecentSearch> findByUserEmailAndNormalizedKeyword(String email, String normalizedKeyword);

    List<RecentSearch> findByUserEmailOrderBySearchedAtDescIdDesc(String email);

    Optional<RecentSearch> findByIdAndUserEmail(Long id, String email);

    long deleteByUserEmail(String email);
}
