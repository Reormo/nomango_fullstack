    package com.nomango.nomango.entity;

    import jakarta.persistence.*;
    import lombok.*;
    import java.util.ArrayList;
    import java.util.List;

    @Entity
    @Getter
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    public class Folder {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private String name;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "user_id")
        private User user;

        @OneToMany(mappedBy = "folder", cascade = CascadeType.ALL)
        private List<SavedPlace> savedPlaces = new ArrayList<>();

        public Folder(String name, User user) {
            this.name = name;
            this.user = user;
        }
    }