package com.nomango.nomango.controller;

import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.service.PlaceService;
import com.nomango.nomango.service.RecentSearchService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PlaceControllerTest {

    private PlaceService placeService;
    private RecentSearchService recentSearchService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        placeService = mock(PlaceService.class);
        recentSearchService = mock(RecentSearchService.class);
        PlaceController controller = new PlaceController(placeService, recentSearchService);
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
    void 장소를_검색하고_인증된_사용자의_검색어를_기록한다() throws Exception {
        PlaceResponseDto place = PlaceResponseDto.builder()
                .id(1L)
                .region("서울")
                .name("서울 숲")
                .theme("HEALING")
                .build();
        when(placeService.searchPlaces("서울 숲")).thenReturn(List.of(place));

        mockMvc.perform(get("/api/places/search").param("keyword", "서울 숲"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("서울 숲"))
                .andExpect(jsonPath("$[0].region").value("서울"));

        verify(placeService).searchPlaces("서울 숲");
        verify(recentSearchService).recordSearch("user@example.com", "서울 숲");
    }
}
