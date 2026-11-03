package com.nomango.nomango.service;

import com.nomango.nomango.entity.Trip;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.TripPlaceRepository;
import com.nomango.nomango.repository.TripRepository;
import com.nomango.nomango.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class TripDeletionTest {
    private final TripRepository trips = mock(TripRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final TripPlaceRepository tripPlaces = mock(TripPlaceRepository.class);
    private final TripService service = new TripService(trips, users, tripPlaces);

    private Trip trip(long id) {
        User owner = User.builder()
                .email("owner@example.com").password("encoded").nickname("owner").build();
        Trip trip = new Trip(owner, "여행 일정", "서울",
                LocalDate.of(2026, 11, 3), LocalDate.of(2026, 11, 4), null, null);
        ReflectionTestUtils.setField(trip, "id", id);
        return trip;
    }

    @Test
    void deleteRemovesOnlyOwnedVisitsBeforeParent() throws NoSuchMethodException {
        Trip owned = trip(41L);
        when(trips.findById(41L)).thenReturn(Optional.of(owned));
        when(tripPlaces.deleteAllByTripId(41L)).thenReturn(3);

        service.deleteTrip(41L, "owner@example.com");

        InOrder ordered = inOrder(tripPlaces, trips);
        ordered.verify(tripPlaces).deleteAllByTripId(41L);
        ordered.verify(trips).delete(owned);
        verify(tripPlaces, never()).deleteAll();
        verifyNoInteractions(users);
        assertThat(TripService.class.getMethod("deleteTrip", Long.class, String.class)
                .isAnnotationPresent(Transactional.class)).isTrue();
    }

    @Test
    void deletingEmptyTripStillDeletesParent() {
        Trip empty = trip(42L);
        when(trips.findById(42L)).thenReturn(Optional.of(empty));
        service.deleteTrip(42L, "owner@example.com");
        verify(tripPlaces).deleteAllByTripId(42L);
        verify(trips).delete(empty);
    }

    @Test
    void nonOwnerCannotDeleteVisitsOrTrip() {
        when(trips.findById(41L)).thenReturn(Optional.of(trip(41L)));
        assertThatThrownBy(() -> service.deleteTrip(41L, "other@example.com"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("접근 권한");
        verifyNoInteractions(tripPlaces);
        verify(trips, never()).delete(any());
    }

    @Test
    void missingTripNeverTouchesVisits() {
        when(trips.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.deleteTrip(99L, "owner@example.com"))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(tripPlaces);
        verify(trips, never()).delete(any());
    }
}
