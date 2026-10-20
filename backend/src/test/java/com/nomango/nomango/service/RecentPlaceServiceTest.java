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

import static org.junit.jupiter.api.Assertions.assertTrue;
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
    void recently_viewed_uses_the_latest_twenty_authenticated_records() {
        when(recentPlaceRepository.findByUserEmailOrderByViewedAtDesc(
                eq("member@example.com"), any(Pageable.class))).thenReturn(List.of());

        assertTrue(service.getRecentPlaces("member@example.com").isEmpty());
        verify(recentPlaceRepository).findByUserEmailOrderByViewedAtDesc(
                eq("member@example.com"),
                argThat(p -> p.getPageNumber() == 0 && p.getPageSize() == 20));
        verifyNoInteractions(userRepository, placeRepository);
    }
}
