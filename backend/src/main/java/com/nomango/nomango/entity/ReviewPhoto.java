package com.nomango.nomango.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

@Entity
@Getter
@Table(name = "review_photo", indexes = @Index(name = "idx_review_photo_review_id", columnList = "review_id"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReviewPhoto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "review_id", nullable = false)
    private Review review;

    @Column(name = "object_key", nullable = false, length = 180, unique = true)
    private String objectKey;

    @Column(name = "content_type", nullable = false, length = 32)
    private String contentType;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    public ReviewPhoto(Review review, String objectKey, String contentType, int displayOrder) {
        this.review = review;
        this.objectKey = objectKey;
        this.contentType = contentType;
        this.displayOrder = displayOrder;
    }
}
