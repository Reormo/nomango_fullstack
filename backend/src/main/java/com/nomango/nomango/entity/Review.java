package com.nomango.nomango.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String comment;
    private Double rating; // 별점 (0.0 ~ 5.0)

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