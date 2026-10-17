package com.nomango.nomango.controller;

import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.entity.Place;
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
    void 전체_장소_응답에_사용자용_장소_분류를_포함한다() throws Exception {
        Place place = new Place(
                "서울",
                "서울숲 공원",
                "HEALING",
                "도심 속 대형 공원",
                "서울특별시 성동구",
                37.5443,
                127.0374,
                "ATTRACTION"
        );
        when(placeService.getAllPlaces()).thenReturn(List.of(place));

        mockMvc.perform(get("/api/places"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("서울숲 공원"))
                .andExpect(jsonPath("$[0].placeType").value("ATTRACTION"))
                .andExpect(jsonPath("$[0].placeCategory").value("NATURE"))
                .andExpect(jsonPath("$[0].placeCategoryLabel").value("자연"));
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
