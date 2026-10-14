package com.nomango.nomango.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "recent_search",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_recent_search_user_keyword",
                columnNames = {"user_id", "normalized_keyword"}
        )
)
public class RecentSearch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String keyword;

    @Column(name = "normalized_keyword", nullable = false, length = 100)
    private String normalizedKeyword;

    @Column(nullable = false)
    private LocalDateTime searchedAt;

    public RecentSearch(User user, String keyword, String normalizedKeyword) {
        this.user = user;
        this.normalizedKeyword = normalizedKeyword;
        refresh(keyword);
    }

    public void refresh(String keyword) {
        this.keyword = keyword;
        this.searchedAt = LocalDateTime.now();
    }
}
