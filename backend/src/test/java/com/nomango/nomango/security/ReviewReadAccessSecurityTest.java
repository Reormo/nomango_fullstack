package com.nomango.nomango.security;

import com.nomango.nomango.controller.ReviewController;
import com.nomango.nomango.dto.ReviewPageDto;
import com.nomango.nomango.repository.UserRepository;
import com.nomango.nomango.service.ReviewService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Public review reads must remain accessible without relaxing review writes. */
@WebMvcTest(ReviewController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "app.cors.allowed-origins=http://localhost:3000")
class ReviewReadAccessSecurityTest {
    @Autowired MockMvc mockMvc;
    @MockBean JwtProvider jwtProvider;
    @MockBean UserRepository userRepository;
    @MockBean ReviewService reviewService;

    @Test
    void guestCanReadPagedReviewsWithoutJwt() throws Exception {
        when(reviewService.getReviewPage(489L, 0, 5))
                .thenReturn(new ReviewPageDto(List.of(), 0, 0, 0L, null));

        mockMvc.perform(get("/api/places/489/reviews/paged")
                        .queryParam("page", "0").queryParam("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void guestCanReadLegacyReviewsWithoutJwt() throws Exception {
        when(reviewService.getReviews(489L)).thenReturn(List.of());

        mockMvc.perform(get("/api/places/489/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void guestCannotWriteReviewWithoutJwt() throws Exception {
        mockMvc.perform(post("/api/places/489/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"test\",\"rating\":5}"))
                .andExpect(status().isForbidden());
    }
}
