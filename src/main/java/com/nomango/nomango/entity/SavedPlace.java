package com.nomango.nomango.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SavedPlace {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Folder folder;

    @ManyToOne(fetch = FetchType.LAZY)
    private Place place;

    public SavedPlace(Folder folder, Place place) {
        this.folder = folder;
        this.place = place;
    }
}