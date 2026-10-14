package com.nomango.nomango.service;

import com.nomango.nomango.dto.RecentSearchResponseDto;
import com.nomango.nomango.entity.RecentSearch;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.RecentSearchRepository;
import com.nomango.nomango.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class RecentSearchService {

    private static final int MAX_RECENT_SEARCHES = 10;
    private static final int MAX_KEYWORD_LENGTH = 100;

    private final RecentSearchRepository recentSearchRepository;
    private final UserRepository userRepository;

    public void recordSearch(String email, String rawKeyword) {
        String keyword = normalizeKeyword(rawKeyword);
        String normalizedKeyword = keyword.toLowerCase(Locale.ROOT);
        RecentSearch recentSearch = recentSearchRepository
                .findByUserEmailAndNormalizedKeyword(email, normalizedKeyword)
                .map(existing -> {
                    existing.refresh(keyword);
                    return existing;
                })
                .orElseGet(() -> {
                    User user = userRepository.findByEmail(email)
                            .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
                    return new RecentSearch(user, keyword, normalizedKeyword);
                });
        recentSearchRepository.saveAndFlush(recentSearch);

        List<RecentSearch> searches = recentSearchRepository
                .findByUserEmailOrderBySearchedAtDescIdDesc(email);
        if (searches.size() > MAX_RECENT_SEARCHES) {
            recentSearchRepository.deleteAll(searches.subList(MAX_RECENT_SEARCHES, searches.size()));
        }
    }

    @Transactional(readOnly = true)
    public List<RecentSearchResponseDto> getRecentSearches(String email) {
        return recentSearchRepository.findByUserEmailOrderBySearchedAtDescIdDesc(email)
                .stream()
                .limit(MAX_RECENT_SEARCHES)
                .map(RecentSearchResponseDto::fromEntity)
                .toList();
    }

    public void deleteRecentSearch(String email, Long recentSearchId) {
        RecentSearch recentSearch = recentSearchRepository.findByIdAndUserEmail(recentSearchId, email)
                .orElseThrow(() -> new IllegalArgumentException("최근 검색어를 찾을 수 없습니다."));
        recentSearchRepository.delete(recentSearch);
    }

    public void clearRecentSearches(String email) {
        recentSearchRepository.deleteByUserEmail(email);
    }

    static String normalizeKeyword(String rawKeyword) {
        if (rawKeyword == null) {
            throw new IllegalArgumentException("검색어를 입력해주세요.");
        }

        String keyword = rawKeyword.trim().replaceAll("\\s+", " ");
        if (keyword.isEmpty()) {
            throw new IllegalArgumentException("검색어를 입력해주세요.");
        }
        if (keyword.length() > MAX_KEYWORD_LENGTH) {
            throw new IllegalArgumentException("검색어는 100자 이하로 입력해주세요.");
        }
        return keyword;
    }
}
