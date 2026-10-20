package com.nomango.nomango.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🎯 [핵심 추가] 이 여행을 누가 만들었는지 기억하는 필드 (N:1 관계)
    // FetchType.LAZY를 쓰면 불필요하게 유저 정보까지 한 번에 다 조회하지 않아 성능이 좋아짐
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String title;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double latitude;
    private Double longitude;

    // 🎯 생성자에도 User를 받도록 수정했습니다.
    public Trip(User user, String title, String destination, LocalDate startDate, LocalDate endDate, Double latitude, Double longitude) {
        this.user = user; // 주인을 맵핑
        this.title = title;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public void rename(String title) {
        this.title = title;
    }

    // [Update] 여행 정보를 수정하는 메서드
    public void update(String title, String destination, LocalDate startDate, LocalDate endDate, Double latitude, Double longitude) {
        this.title = title;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.latitude = latitude;
        this.longitude = longitude;
    }
}
