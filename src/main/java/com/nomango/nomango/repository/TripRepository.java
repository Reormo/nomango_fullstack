package com.nomango.nomango.repository;

import com.nomango.nomango.entity.Trip;
import com.nomango.nomango.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {

    // 🎯 [핵심] 특정 유저(User)가 작성한 여행(Trip) 목록만 싹 다 찾아오는 메서드
    List<Trip> findByUser(User user);
    long countByUserEmail(String email);
}