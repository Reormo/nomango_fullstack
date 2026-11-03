package com.nomango.nomango.service;

import com.nomango.nomango.dto.TripRequestDto;
import com.nomango.nomango.dto.TripResponseDto;
import com.nomango.nomango.entity.Trip;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.TripRepository;
import com.nomango.nomango.repository.TripPlaceRepository;
import com.nomango.nomango.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TripServiceCreateTest {

    @Mock
    private TripRepository tripRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TripPlaceRepository tripPlaceRepository;

    private TripService service;
    private User owner;

    @BeforeEach
    void setUp() {
        service = new TripService(tripRepository, userRepository, tripPlaceRepository);
        owner = User.builder()
                .email("owner@example.com")
                .password("encoded")
                .nickname("owner")
                .build();
    }

    @Test
    void 좌표가_없는_일정을_생성하면_정상_응답하고_실제_좌표를_임의로_넣지_않는다() {
        TripRequestDto request = new TripRequestDto();
        ReflectionTestUtils.setField(request, "title", "홍콩 여행");
        ReflectionTestUtils.setField(request, "destination", "홍콩");
        ReflectionTestUtils.setField(request, "startDate", LocalDate.of(2026, 10, 26));
        ReflectionTestUtils.setField(request, "endDate", LocalDate.of(2026, 10, 29));
        ReflectionTestUtils.setField(request, "latitude", null);
        ReflectionTestUtils.setField(request, "longitude", null);

        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
        when(tripRepository.save(any(Trip.class))).thenAnswer(invocation -> {
            Trip saved = invocation.getArgument(0);
            assertNull(saved.getLatitude());
            assertNull(saved.getLongitude());
            ReflectionTestUtils.setField(saved, "id", 77L);
            return saved;
        });

        TripResponseDto response = assertDoesNotThrow(
                () -> service.createTrip(request, "owner@example.com"));
        assertEquals(77L, response.getId());
        assertEquals("홍콩", response.getDestination());
        assertNull(response.getMapType());
        assertNull(response.getRouteUrl());
        verify(tripRepository, times(1)).save(any(Trip.class));
    }

    @Test
    void 좌표_없는_일정도_목록에서_조회할_수_있다() {
        Trip saved = new Trip(owner, "홍콩 여행", "홍콩",
                LocalDate.of(2026, 10, 26), LocalDate.of(2026, 10, 29), null, null);
        ReflectionTestUtils.setField(saved, "id", 77L);
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
        when(tripRepository.findByUser(owner)).thenReturn(List.of(saved));

        List<TripResponseDto> result = assertDoesNotThrow(
                () -> service.getAllTrips("owner@example.com"));
        assertEquals(1, result.size());
        assertEquals(77L, result.get(0).getId());
        assertNull(result.get(0).getRouteUrl());
    }
}
