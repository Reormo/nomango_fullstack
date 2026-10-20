package com.nomango.nomango.service;

import com.nomango.nomango.repository.RecentPlaceRepository;
import com.nomango.nomango.repository.PlaceRepository;
import com.nomango.nomango.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.RecentPlace;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecentPlaceServiceTest {
    @Mock RecentPlaceRepository recentPlaceRepository;
    @Mock UserRepository userRepository;
    @Mock PlaceRepository placeRepository;
    @InjectMocks RecentPlaceService service;

    @Test
    void recently_viewed_uses_the_latest_twenty_distinct_places() {
        when(recentPlaceRepository.findLatestDistinctPlaces(
                eq("member@example.com"), any(Pageable.class))).thenReturn(List.of());

        assertTrue(service.getRecentPlaces("member@example.com").isEmpty());
        verify(recentPlaceRepository).findLatestDistinctPlaces(
                eq("member@example.com"),
                argThat(p -> p.getPageNumber() == 0 && p.getPageSize() == 20));
        verify(recentPlaceRepository, never()).findByUserEmailOrderByViewedAtDesc(
                eq("member@example.com"), any(Pageable.class));
        verifyNoInteractions(userRepository, placeRepository);
    }

    @Test
    void authenticated_place_detail_visit_is_persisted() {
        var user = mock(User.class);
        var place = mock(Place.class);
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(user));
        when(placeRepository.findById(7L)).thenReturn(Optional.of(place));
        service.addRecentPlace("member@example.com", 7L);
        verify(recentPlaceRepository).save(argThat(event -> event.getUser() == user && event.getPlace() == place));
    }

    @Test
    void anonymous_or_invalid_visits_never_write_data() {
        assertThrows(IllegalArgumentException.class, () -> service.addRecentPlace(null, 7L));
        assertThrows(IllegalArgumentException.class, () -> service.addRecentPlace("member@example.com", -1L));
        verifyNoInteractions(recentPlaceRepository, userRepository, placeRepository);
    }

}
