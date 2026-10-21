package com.nomango.nomango.service;

import com.nomango.nomango.dto.ReviewRequestDto;
import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.Review;
import com.nomango.nomango.repository.ReviewPhotoRepository;
import org.springframework.security.access.AccessDeniedException;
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
    @Mock ReviewPhotoRepository photos;
    @Mock ReviewPhotoStorage photoStorage;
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

    @Test
    void owner_can_edit_review_rating_and_comment_without_altering_photos() {
        User user = mock(User.class);
        Place place = mock(Place.class);
        when(user.getEmail()).thenReturn("owner@example.com");
        when(place.getId()).thenReturn(12L);
        Review review = new Review("원본", 3.0, user, place);
        when(reviews.findById(71L)).thenReturn(Optional.of(review));
        service.editOwnedReview("owner@example.com", 71L, new ReviewRequestDto("  새 내용  ", 5.0));
        org.junit.jupiter.api.Assertions.assertEquals("새 내용", review.getComment());
        org.junit.jupiter.api.Assertions.assertEquals(5.0, review.getRating());
        verifyNoInteractions(photos, photoStorage);
    }

    @Test
    void another_user_cannot_change_or_delete_owners_review() {
        User user = mock(User.class);
        when(user.getEmail()).thenReturn("owner@example.com");
        Review review = new Review("원본", 3.0, user, mock(Place.class));
        when(reviews.findById(71L)).thenReturn(Optional.of(review));
        assertThrows(AccessDeniedException.class, () ->
                service.editOwnedReview("other@example.com", 71L, new ReviewRequestDto("변경", 5.0)));
        assertThrows(AccessDeniedException.class, () -> service.deleteOwnedReview("other@example.com", 71L));
        verify(reviews, never()).delete(any());
        verifyNoInteractions(photos, photoStorage);
    }

    @Test
    void delete_owner_review_also_deletes_photo_rows() {
        User user = mock(User.class);
        when(user.getEmail()).thenReturn("owner@example.com");
        Review review = new Review("원본", 3.0, user, mock(Place.class));
        when(reviews.findById(71L)).thenReturn(Optional.of(review));
        when(photos.findByReviewIdInOrderByReviewIdAscDisplayOrderAsc(java.util.List.of(71L)))
                .thenReturn(java.util.List.of());
        service.deleteOwnedReview("owner@example.com", 71L);
        verify(photos).deleteAll(java.util.List.of());
        verify(reviews).delete(review);
    }


    @Test
    void second_review_for_same_user_and_place_is_rejected_without_inserting() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(42L);
        when(users.findByEmail("owner@example.com")).thenReturn(Optional.of(user));
        when(places.findById(1L)).thenReturn(Optional.of(mock(Place.class)));
        when(reviews.existsByUserIdAndPlaceId(42L, 1L)).thenReturn(true);

        org.springframework.web.server.ResponseStatusException error =
                assertThrows(org.springframework.web.server.ResponseStatusException.class,
                        () -> service.addReview("owner@example.com", 1L,
                                new ReviewRequestDto("중복 리뷰", 5.0)));
        org.junit.jupiter.api.Assertions.assertEquals(409, error.getStatusCode().value());
        verify(reviews, never()).save(any());
    }

    @Test
    void public_review_response_includes_the_authors_nickname() {
        User user = mock(User.class);
        when(user.getEmail()).thenReturn("owner@example.com");
        when(user.getNickname()).thenReturn("여행중인오리");
        Review review = new Review("멋진 여행", 5.0, user, mock(Place.class));
        com.nomango.nomango.dto.ReviewResponseDto dto =
                com.nomango.nomango.dto.ReviewResponseDto.fromEntity(review);
        org.junit.jupiter.api.Assertions.assertEquals("여행중인오리", dto.getNickname());
    }

}
