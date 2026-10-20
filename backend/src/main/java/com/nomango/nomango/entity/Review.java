package com.nomango.nomango.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String comment;
    private Double rating; // 별점 (0.0 ~ 5.0)

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    void timestampOnCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id")
    private Place place;

    public void changeContent(String comment, Double rating) {
        this.comment = comment;
        this.rating = rating;
    }

    public Review(String comment, Double rating, User user, Place place) {
        this.comment = comment;
        this.rating = rating;
        this.user = user;
        this.place = place;
    }
}