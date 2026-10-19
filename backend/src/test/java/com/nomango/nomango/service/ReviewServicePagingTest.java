package com.nomango.nomango.service;

import com.nomango.nomango.entity.Review;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.ReviewRepository;
import com.nomango.nomango.repository.ReviewPhotoRepository;
import com.nomango.nomango.repository.UserRepository;
import com.nomango.nomango.repository.PlaceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServicePagingTest {
    @Mock ReviewRepository reviews;
    @Mock ReviewPhotoRepository reviewPhotos;
    @Mock ReviewPhotoStorage storage;
    @Mock UserRepository users;
    @Mock PlaceRepository places;
    @InjectMocks ReviewService service;

    @Test void pages_limit_rows_and_report_total_count() {
        Review review = mock(Review.class);
        User user = mock(User.class);
        when(review.getId()).thenReturn(7L);
        when(review.getUser()).thenReturn(user);
        when(user.getEmail()).thenReturn("reviewer@example.com");
        when(review.getComment()).thenReturn("여행 후기");
        when(review.getRating()).thenReturn(4.0);
        // The second page of seven items (page size five) contains two rows.
        // PageImpl adjusts an inconsistent 'one row, total seven' fixture to six.
        Review second = mock(Review.class);
        when(second.getId()).thenReturn(8L);
        when(second.getUser()).thenReturn(user);
        when(second.getComment()).thenReturn("다음 후기");
        when(second.getRating()).thenReturn(5.0);
        when(reviews.findByPlaceId(eq(3L), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(review, second), PageRequest.of(1, 5), 7));
        when(reviews.averageRatingByPlaceId(3L)).thenReturn(4.5);
        var page = service.getReviewPage(3L, 1, 5);
        assertEquals(1, page.page());
        assertEquals(2, page.totalPages());
        assertEquals(7, page.totalElements());
        assertEquals(2, page.content().size());
        assertEquals(4.5, page.averageRating());
        assertEquals(7L, page.content().get(0).getId());
        verify(reviews).findByPlaceId(eq(3L), argThat(p -> p.getPageSize() == 5 && p.getPageNumber() == 1));
    }

    @Test void invalid_page_is_rejected_before_database_queries() {
        assertThrows(IllegalArgumentException.class, () -> service.getReviewPage(3L, -1, 5));
        assertThrows(IllegalArgumentException.class, () -> service.getReviewPage(3L, 0, 50));
        verifyNoInteractions(reviews, reviewPhotos);
    }
}
