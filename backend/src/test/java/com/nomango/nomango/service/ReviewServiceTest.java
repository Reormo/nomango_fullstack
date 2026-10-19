package com.nomango.nomango.service;

import com.nomango.nomango.dto.ReviewRequestDto;
import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.PlaceRepository;
import com.nomango.nomango.repository.ReviewRepository;
import com.nomango.nomango.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {
    @Mock ReviewRepository reviews;
    @Mock UserRepository users;
    @Mock PlaceRepository places;
    @InjectMocks ReviewService service;

    @Test
    void invalid_rating_and_comment_do_not_reach_the_database() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addReview("owner@example.com", 1L, new ReviewRequestDto("후기", 0.0)));
        assertThrows(IllegalArgumentException.class,
                () -> service.addReview("owner@example.com", 1L, new ReviewRequestDto("후기", 2.5)));
        assertThrows(IllegalArgumentException.class,
                () -> service.addReview("owner@example.com", 1L, new ReviewRequestDto("후기", 6.0)));
        assertThrows(IllegalArgumentException.class,
                () -> service.addReview("owner@example.com", 1L, new ReviewRequestDto("  ", 5.0)));
        assertThrows(IllegalArgumentException.class,
                () -> service.addReview("owner@example.com", 1L, new ReviewRequestDto("가".repeat(256), 5.0)));
        assertThrows(IllegalArgumentException.class,
                () -> service.addReview(null, 1L, new ReviewRequestDto("후기", 5.0)));
        verifyNoInteractions(reviews, users, places);
    }

    @Test
    void valid_review_is_trimmed_and_written_once() {
        when(users.findByEmail("owner@example.com")).thenReturn(Optional.of(mock(User.class)));
        when(places.findById(1L)).thenReturn(Optional.of(mock(Place.class)));
        service.addReview("owner@example.com", 1L, new ReviewRequestDto("  멋진 장소  ", 5.0));
        verify(reviews, times(1)).save(argThat(review ->
                "멋진 장소".equals(review.getComment()) && review.getRating() == 5.0));
    }
}
