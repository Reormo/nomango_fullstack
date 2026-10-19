package com.nomango.nomango.service;

import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.Review;
import com.nomango.nomango.repository.ReviewPhotoRepository;
import com.nomango.nomango.repository.ReviewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MyReviewQueryServiceTest {
    @Mock ReviewRepository reviews;
    @Mock ReviewPhotoRepository photos;
    @Mock ReviewPhotoStorage storage;
    @InjectMocks MyReviewQueryService service;

    @Test void only_authenticated_users_reviews_are_fetched_and_link_to_real_places() {
        Review review = mock(Review.class);
        Place place = mock(Place.class);
        when(review.getId()).thenReturn(73L);
        when(review.getPlace()).thenReturn(place);
        when(review.getComment()).thenReturn("여행 후기");
        when(review.getRating()).thenReturn(5.0);
        when(place.getId()).thenReturn(14L);
        when(place.getName()).thenReturn("도쿄 타워");
        when(reviews.findByUserEmailOrderByIdDesc(eq("a@example.com"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(review), PageRequest.of(0, 10), 1));
        when(photos.findByReviewIdInOrderByReviewIdAscDisplayOrderAsc(List.of(73L)))
                .thenReturn(List.of());

        var result = service.list("a@example.com", 0, 10);
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).placeId()).isEqualTo(14L);
        assertThat(result.content().get(0).placeName()).isEqualTo("도쿄 타워");
        assertThat(result.content().get(0).photos()).isEmpty();
        verify(reviews).findByUserEmailOrderByIdDesc(eq("a@example.com"),
                argThat(p -> p.getPageNumber() == 0 && p.getPageSize() == 10));
    }

    @Test void invalid_queries_fail_before_database_access() {
        assertThatThrownBy(() -> service.list(null, 0, 10)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.list("a@example.com", -1, 10)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.list("a@example.com", 0, 100)).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(reviews, photos, storage);
    }
}
