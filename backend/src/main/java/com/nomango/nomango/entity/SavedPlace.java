package com.nomango.nomango.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SavedPlace {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    void timestampOnCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    @ManyToOne(fetch = FetchType.LAZY)
    private Folder folder;

    @ManyToOne(fetch = FetchType.LAZY)
    private Place place;

    public SavedPlace(Folder folder, Place place) {
        this.folder = folder;
        this.place = place;
    }
}