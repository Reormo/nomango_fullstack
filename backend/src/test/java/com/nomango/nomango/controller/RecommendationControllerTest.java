package com.nomango.nomango.controller;

import com.nomango.nomango.entity.Destination;
import com.nomango.nomango.entity.DestinationScope;
import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.PlaceCategory;
import com.nomango.nomango.repository.PlaceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RecommendationControllerTest {

    private PlaceRepository placeRepository;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        placeRepository = mock(PlaceRepository.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                new RecommendationController(placeRepository)
        ).build();
    }

    @Test
    void 추천_장소_응답은_기존_JSON_계약을_유지하며_destination_객체를_노출하지_않는다()
            throws Exception {
        Place place = new Place(
                "도쿄", "센소지", "HEALING", "도쿄의 사찰",
                "Asakusa, Tokyo", 35.7148, 139.7967,
                PlaceCategory.CULTURE
        );
        place.setDestination(new Destination(
                "tokyo", "도쿄", "JP", "일본", DestinationScope.OVERSEAS
        ));
        when(placeRepository.findAll()).thenReturn(List.of(place));

        mockMvc.perform(get("/api/recommendations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("센소지"))
                .andExpect(jsonPath("$[0].region").value("도쿄"))
                .andExpect(jsonPath("$[0].placeCategory").value("CULTURE"))
                .andExpect(jsonPath("$[0].destination").doesNotExist());
    }
}
