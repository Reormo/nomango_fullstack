package com.nomango.nomango.controller;

import com.nomango.nomango.dto.DestinationResponseDto;
import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.entity.DestinationScope;
import com.nomango.nomango.service.DestinationService;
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

class DestinationControllerTest {

    private DestinationService destinationService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        destinationService = mock(DestinationService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                new DestinationController(destinationService)
        ).build();
    }

    @Test
    void 여행지_목록과_상세에서_국가와_국내외_정보를_확인한다() throws Exception {
        DestinationResponseDto tokyo = new DestinationResponseDto(
                1L, "tokyo", "도쿄", "JP", "일본", DestinationScope.OVERSEAS
        );
        when(destinationService.getAllDestinations()).thenReturn(List.of(tokyo));
        when(destinationService.getDestination("tokyo")).thenReturn(tokyo);

        mockMvc.perform(get("/api/destinations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("tokyo"))
                .andExpect(jsonPath("$[0].countryCode").value("JP"))
                .andExpect(jsonPath("$[0].scope").value("OVERSEAS"));

        mockMvc.perform(get("/api/destinations/tokyo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("도쿄"));
    }

    @Test
    void 여행지에_속한_장소는_기존_PlaceResponse_계약을_유지한다() throws Exception {
        PlaceResponseDto place = PlaceResponseDto.builder()
                .id(10L)
                .region("도쿄")
                .name("센소지")
                .placeCategory("CULTURE")
                .placeCategoryLabel("문화")
                .build();
        when(destinationService.getDestinationPlaces("tokyo")).thenReturn(List.of(place));

        mockMvc.perform(get("/api/destinations/tokyo/places"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].region").value("도쿄"))
                .andExpect(jsonPath("$[0].name").value("센소지"))
                .andExpect(jsonPath("$[0].placeCategoryLabel").value("문화"));
    }
}
