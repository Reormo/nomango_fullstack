package com.nomango.nomango.service;

import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.PlaceCategory;
import com.nomango.nomango.entity.Review;
import com.nomango.nomango.entity.ReviewPhoto;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.ReviewPhotoRepository;
import com.nomango.nomango.repository.ReviewRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MyReviewQueryServiceTest {
    @Test
    void unconfigured_photo_public_url_never_hides_owned_text_reviews() {
        var reviews = mock(ReviewRepository.class);
        var photos = mock(ReviewPhotoRepository.class);
        var storage = mock(ReviewPhotoStorage.class);
        var place = mock(Place.class);
        when(place.getId()).thenReturn(18L);
        when(place.getName()).thenReturn("오사카성");
        when(place.getRegion()).thenReturn("오사카");
        when(place.getLatitude()).thenReturn(34.6873);
        when(place.getLongitude()).thenReturn(135.5262);
        when(place.getAddress()).thenReturn("1-1 Osakajo, Chuo Ward, Osaka");
        when(place.getPlaceCategory()).thenReturn(PlaceCategory.LANDMARK);
        Review review = new Review("정말 좋았어요", 5.0, mock(User.class), place);
        ReflectionTestUtils.setField(review, "id", 7L);
        var photo = mock(ReviewPhoto.class);
        when(photo.getReview()).thenReturn(review);
        when(photo.getObjectKey()).thenReturn("review-photos/some-key.png");
        when(reviews.findByUserEmailOrderByIdDesc("member@example.com", PageRequest.of(0,10)))
            .thenReturn(new PageImpl<>(List.of(review),PageRequest.of(0,10),1));
        when(photos.findByReviewIdInOrderByReviewIdAscDisplayOrderAsc(List.of(7L)))
            .thenReturn(List.of(photo));
        when(storage.publicUrl("review-photos/some-key.png"))
            .thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"storage unavailable"));
        var dto = new MyReviewQueryService(reviews,photos,storage)
            .list("member@example.com",0,10);
        assertEquals(1L,dto.totalElements());
        assertEquals("정말 좋았어요",dto.content().get(0).comment());
        assertTrue(dto.content().get(0).photosUnavailable());
        assertTrue(dto.content().get(0).photos().isEmpty());
        assertEquals(34.6873, dto.content().get(0).latitude());
        assertEquals(135.5262, dto.content().get(0).longitude());
        assertEquals("1-1 Osakajo, Chuo Ward, Osaka", dto.content().get(0).address());
    }
}
