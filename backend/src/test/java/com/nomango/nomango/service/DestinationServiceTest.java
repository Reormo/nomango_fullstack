package com.nomango.nomango.service;

import com.nomango.nomango.entity.Destination;
import com.nomango.nomango.entity.DestinationScope;
import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.PlaceCategory;
import com.nomango.nomango.repository.DestinationRepository;
import com.nomango.nomango.repository.PlaceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DestinationServiceTest {

    @Mock
    private DestinationRepository destinationRepository;
    @Mock
    private PlaceRepository placeRepository;

    private DestinationService service;

    @BeforeEach
    void setUp() {
        service = new DestinationService(destinationRepository, placeRepository);
    }

    @Test
    void 여행지_목록은_안정적인_code와_국내외_정보를_제공한다() {
        Destination destination = new Destination(
                "tokyo", "도쿄", "JP", "일본", DestinationScope.OVERSEAS
        );
        when(destinationRepository.findAllByOrderByNameAsc()).thenReturn(List.of(destination));

        var result = service.getAllDestinations();

        assertEquals(1, result.size());
        assertEquals("tokyo", result.get(0).code());
        assertEquals("JP", result.get(0).countryCode());
        assertEquals(DestinationScope.OVERSEAS, result.get(0).scope());
    }

    @Test
    void 여행지_상세와_소속_장소는_destination_관계로_조회한다() {
        Destination destination = new Destination(
                "tokyo", "도쿄", "JP", "일본", DestinationScope.OVERSEAS
        );
        Place place = new Place("도쿄", "센소지", "HEALING", "설명", "주소", 35.71, 139.79, PlaceCategory.CULTURE);
        place.setDestination(destination);
        when(destinationRepository.findByCode("tokyo")).thenReturn(Optional.of(destination));
        when(placeRepository.findByDestinationOrderByNameAsc(destination)).thenReturn(List.of(place));

        assertEquals("도쿄", service.getDestination("tokyo").name());
        var places = service.getDestinationPlaces("tokyo");
        assertEquals(1, places.size());
        assertEquals("센소지", places.get(0).getName());
        assertEquals("CULTURE", places.get(0).getPlaceCategory());
        verify(placeRepository).findByDestinationOrderByNameAsc(destination);
    }

    @Test
    void 없는_여행지는_404를_반환하고_장소를_조회하지_않는다() {
        when(destinationRepository.findByCode("missing")).thenReturn(Optional.empty());
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getDestinationPlaces("missing")
        );
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(placeRepository);
    }
}
