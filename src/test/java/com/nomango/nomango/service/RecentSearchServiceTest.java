package com.nomango.nomango.service;

import com.nomango.nomango.dto.RecentSearchResponseDto;
import com.nomango.nomango.entity.RecentSearch;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.RecentSearchRepository;
import com.nomango.nomango.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecentSearchServiceTest {

    private static final String EMAIL = "user@example.com";

    @Mock
    private RecentSearchRepository recentSearchRepository;
    @Mock
    private UserRepository userRepository;

    private RecentSearchService recentSearchService;
    private User user;

    @BeforeEach
    void setUp() {
        recentSearchService = new RecentSearchService(recentSearchRepository, userRepository);
        user = User.builder()
                .email(EMAIL)
                .password("encoded")
                .nickname("tester")
                .build();
    }

    @Test
    void 새_검색어를_정리해서_사용자별로_저장한다() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(recentSearchRepository.findByUserEmailAndNormalizedKeyword(EMAIL, "서울 맛집"))
                .thenReturn(Optional.empty());
        when(recentSearchRepository.findByUserEmailOrderBySearchedAtDescIdDesc(EMAIL))
                .thenReturn(List.of());

        recentSearchService.recordSearch(EMAIL, "  서울   맛집  ");

        ArgumentCaptor<RecentSearch> captor = ArgumentCaptor.forClass(RecentSearch.class);
        verify(recentSearchRepository).saveAndFlush(captor.capture());
        assertEquals("서울 맛집", captor.getValue().getKeyword());
        assertEquals("서울 맛집", captor.getValue().getNormalizedKeyword());
        assertSame(user, captor.getValue().getUser());
    }

    @Test
    void 같은_검색어는_대소문자와_공백이_달라도_한_건을_최신화한다() {
        RecentSearch existing = new RecentSearch(user, "Tokyo", "tokyo");
        when(recentSearchRepository.findByUserEmailAndNormalizedKeyword(EMAIL, "tokyo"))
                .thenReturn(Optional.of(existing));
        when(recentSearchRepository.findByUserEmailOrderBySearchedAtDescIdDesc(EMAIL))
                .thenReturn(List.of(existing));

        recentSearchService.recordSearch(EMAIL, "  TOKYO ");

        verify(recentSearchRepository).saveAndFlush(existing);
        assertEquals("TOKYO", existing.getKeyword());
        verifyNoInteractions(userRepository);
        verify(recentSearchRepository, never()).deleteAll(anyList());
    }

    @Test
    void 최근_검색어는_열_개를_초과하면_오래된_항목을_삭제한다() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(recentSearchRepository.findByUserEmailAndNormalizedKeyword(EMAIL, "새 검색"))
                .thenReturn(Optional.empty());
        List<RecentSearch> searches = new ArrayList<>();
        for (int i = 0; i < 11; i++) {
            searches.add(new RecentSearch(user, "검색 " + i, "검색 " + i));
        }
        when(recentSearchRepository.findByUserEmailOrderBySearchedAtDescIdDesc(EMAIL))
                .thenReturn(searches);

        recentSearchService.recordSearch(EMAIL, "새 검색");

        verify(recentSearchRepository).deleteAll(List.of(searches.get(10)));
    }

    @Test
    void 조회할_때는_최신_열_개만_응답한다() {
        List<RecentSearch> searches = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            searches.add(new RecentSearch(user, "검색 " + i, "검색 " + i));
        }
        when(recentSearchRepository.findByUserEmailOrderBySearchedAtDescIdDesc(EMAIL))
                .thenReturn(searches);

        List<RecentSearchResponseDto> results = recentSearchService.getRecentSearches(EMAIL);

        assertEquals(10, results.size());
        assertEquals("검색 0", results.get(0).keyword());
        assertEquals("검색 9", results.get(9).keyword());
    }

    @Test
    void 다른_사용자의_최근_검색어는_삭제할_수_없다() {
        when(recentSearchRepository.findByIdAndUserEmail(1L, EMAIL)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> recentSearchService.deleteRecentSearch(EMAIL, 1L)
        );

        verify(recentSearchRepository, never()).delete(any());
    }

    @Test
    void 전체_삭제도_인증된_사용자의_검색어만_대상으로_한다() {
        recentSearchService.clearRecentSearches(EMAIL);

        verify(recentSearchRepository).deleteByUserEmail(EMAIL);
    }
}
