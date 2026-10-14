package com.nomango.nomango.controller;

import com.nomango.nomango.dto.RecentSearchResponseDto;
import com.nomango.nomango.service.RecentSearchService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RecentSearchControllerTest {

    private RecentSearchService recentSearchService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        recentSearchService = mock(RecentSearchService.class);
        RecentSearchController controller = new RecentSearchController(recentSearchService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user@example.com", null)
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void 최근_검색어를_최신순_응답_형태로_조회한다() throws Exception {
        when(recentSearchService.getRecentSearches("user@example.com"))
                .thenReturn(List.of(new RecentSearchResponseDto(
                        1L,
                        "서울 맛집",
                        LocalDateTime.of(2026, 9, 25, 14, 30)
                )));

        mockMvc.perform(get("/api/recent-searches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].keyword").value("서울 맛집"))
                .andExpect(jsonPath("$[0].searchedAt").exists());
    }

    @Test
    void 최근_검색어를_한_건_삭제한다() throws Exception {
        mockMvc.perform(delete("/api/recent-searches/3"))
                .andExpect(status().isNoContent());

        verify(recentSearchService).deleteRecentSearch("user@example.com", 3L);
    }

    @Test
    void 최근_검색어를_모두_삭제한다() throws Exception {
        mockMvc.perform(delete("/api/recent-searches"))
                .andExpect(status().isNoContent());

        verify(recentSearchService).clearRecentSearches("user@example.com");
    }
}
