package com.nomango.nomango.service;

import com.nomango.nomango.dto.TripResponseDto;
import com.nomango.nomango.entity.Trip;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.TripRepository;
import com.nomango.nomango.repository.TripPlaceRepository;
import com.nomango.nomango.repository.UserRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class TripTitleUpdateTest {
    private final TripRepository tripRepository = mock(TripRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final TripPlaceRepository tripPlaceRepository = mock(TripPlaceRepository.class);
    private final TripService service = new TripService(tripRepository, userRepository, tripPlaceRepository);

    private Trip fixture() {
        User owner = mock(User.class);
        when(owner.getEmail()).thenReturn("owner@example.com");
        return new Trip(owner, "기존 이름", "오사카",
                LocalDate.of(2026, 11, 12), LocalDate.of(2026, 11, 15), null, null);
    }
    @Test
    void titleOnlyRenamePreservesRegionDatesAndNullCoordinates() {
        Trip trip = fixture();
        when(tripRepository.findById(12L)).thenReturn(Optional.of(trip));
        TripResponseDto result = service.renameTripTitle(12L, "  새 이름  ", "owner@example.com");
        assertThat(result.getTitle()).isEqualTo("새 이름");
        assertThat(result.getDestination()).isEqualTo("오사카");
        assertThat(result.getStartDate()).isEqualTo(LocalDate.of(2026, 11, 12));
        assertThat(result.getEndDate()).isEqualTo(LocalDate.of(2026, 11, 15));
        assertThat(result.getLatitude()).isNull();
        assertThat(result.getLongitude()).isNull();
        assertThat(result.getMapType()).isNull();
        assertThat(result.getRouteUrl()).isNull();
        verifyNoInteractions(userRepository);
    }
    @Test
    void nonOwnerCannotRename() {
        Trip trip = fixture();
        when(tripRepository.findById(12L)).thenReturn(Optional.of(trip));
        assertThatThrownBy(() -> service.renameTripTitle(12L, "변경", "other@example.com"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("접근 권한");
        assertThat(trip.getTitle()).isEqualTo("기존 이름");
    }
    @Test
    void invalidTitlesDoNotChangeTrip() {
        Trip trip = fixture();
        when(tripRepository.findById(12L)).thenReturn(Optional.of(trip));
        assertThatThrownBy(() -> service.renameTripTitle(12L, " ", "owner@example.com"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.renameTripTitle(12L, "가".repeat(101), "owner@example.com"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(trip.getTitle()).isEqualTo("기존 이름");
    }
}
