package com.nomango.nomango.service;

import com.nomango.nomango.dto.TimelineResponseDto;
import com.nomango.nomango.dto.TripPlaceOrderRequestDto;
import com.nomango.nomango.dto.TripPlaceDeleteRequestDto;
import com.nomango.nomango.dto.TripPlaceResponseDto;
import com.nomango.nomango.dto.TripPlaceScheduleRequestDto;
import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.Trip;
import com.nomango.nomango.entity.TripPlace;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.PlaceRepository;
import com.nomango.nomango.repository.TripPlaceRepository;
import com.nomango.nomango.repository.TripRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TripPlaceServiceTest {

    @Mock
    private TripPlaceRepository tripPlaceRepository;

    @Mock
    private TripRepository tripRepository;

    @Mock
    private PlaceRepository placeRepository;

    private TripPlaceService tripPlaceService;
    private Trip trip;

    @BeforeEach
    void setUp() {
        tripPlaceService = new TripPlaceService(tripPlaceRepository, tripRepository, placeRepository);

        User user = User.builder()
                .email("owner@example.com")
                .password("encoded-password")
                .nickname("owner")
                .build();

        trip = new Trip(
                user,
                "테스트 여행",
                "서울",
                LocalDate.of(2026, 9, 5),
                LocalDate.of(2026, 9, 6),
                37.5665,
                126.9780
        );

        // Model a persisted trip: updateSchedule validates tripPlace.trip.id
        // against the requested tripId, not only the repository lookup.
        ReflectionTestUtils.setField(trip, "id", 1L);
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
    }

    @Test
    void 다른_사용자의_여행_타임라인은_조회할_수_없다() {
        assertThrows(
                AccessDeniedException.class,
                () -> tripPlaceService.getTimeline(1L, 1, "10:00", "intruder@example.com")
        );
    }

    @Test
    void 다음날_고정_장소는_다음날_시간으로_계산한다() {
        Place place = new Place(
                "SEOUL",
                "심야 장소",
                "NIGHT",
                "테스트",
                "서울",
                37.5665,
                126.9780,
                null
        );

        TripPlace tripPlace = tripPlace(place, 1, true, false);
        tripPlace.setArrivalTime(LocalTime.of(1, 0));
        tripPlace.setNextDay(true);
        tripPlace.setStayDuration(60);

        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1))
                .thenReturn(List.of(tripPlace));

        List<TimelineResponseDto> timeline =
                tripPlaceService.getTimeline(1L, 1, "22:00", "owner@example.com");

        assertEquals(1, timeline.size());
        assertEquals("01:00", timeline.get(0).getArrivalTime());
        assertEquals("02:00", timeline.get(0).getDepartureTime());
        assertEquals("2026-09-06T01:00", timeline.get(0).getArrivalDateTime());
        assertEquals("2026-09-06T02:00", timeline.get(0).getDepartureDateTime());
        assertEquals(1, timeline.get(0).getArrivalDayOffset());
        assertEquals(1, timeline.get(0).getDepartureDayOffset());
    }

    @Test
    void 자유_장소_체류가_자정을_넘으면_출발일차_offset을_반환한다() {
        Place place = new Place(
                "SEOUL",
                "심야 자유 장소",
                "NIGHT",
                "테스트",
                "서울",
                37.5665,
                126.9780,
                null
        );

        TripPlace tripPlace = tripPlace(place, 1, false, true);
        tripPlace.setStayDuration(90);

        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1))
                .thenReturn(List.of(tripPlace));

        List<TimelineResponseDto> timeline =
                tripPlaceService.getTimeline(1L, 1, "23:30", "owner@example.com");

        assertEquals(1, timeline.size());
        assertEquals("23:30", timeline.get(0).getArrivalTime());
        assertEquals("01:00", timeline.get(0).getDepartureTime());
        assertEquals("2026-09-05T23:30", timeline.get(0).getArrivalDateTime());
        assertEquals("2026-09-06T01:00", timeline.get(0).getDepartureDateTime());
        assertEquals(0, timeline.get(0).getArrivalDayOffset());
        assertEquals(1, timeline.get(0).getDepartureDayOffset());
    }

    @Test
    void 시작_장소가_없으면_여행_시작좌표에서_첫_장소까지_이동시간을_계산한다() {
        Place busan = new Place(
                "BUSAN",
                "부산 테스트 장소",
                "NATURE",
                "테스트",
                "부산",
                35.1796,
                129.0756,
                null
        );

        TripPlace tripPlace = tripPlace(busan, 1, false, false);
        tripPlace.setStayDuration(60);

        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1))
                .thenReturn(List.of(tripPlace));

        List<TimelineResponseDto> timeline =
                tripPlaceService.getTimeline(1L, 1, "10:00", "owner@example.com");

        assertEquals(1, timeline.size());
        assertTrue(
                timeline.get(0).getTravelMinutesFromPrevious() > 0,
                "시작 장소가 없으면 Trip의 위경도에서 첫 장소까지의 이동시간이 포함되어야 합니다."
        );
        assertNotEquals("10:00", timeline.get(0).getArrivalTime());
    }

    @Test
    void 고정_장소에_arrivalTime이_없으면_최적화를_거부한다() {
        Place place = new Place(
                "SEOUL",
                "시간 누락 장소",
                "HISTORY",
                "테스트",
                "서울",
                37.57,
                126.98,
                null
        );

        TripPlace tripPlace = tripPlace(place, 1, true, false);
        tripPlace.setArrivalTime(null);

        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1))
                .thenReturn(List.of(tripPlace));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> tripPlaceService.optimizePlaces(1L, 1, "10:00", "owner@example.com")
        );

        assertTrue(exception.getMessage().contains("arrivalTime"));
    }

    @Test
    void 변경한_방문_순서를_저장하고_방문_시간을_다시_계산한다() {
        Place firstPlace = new Place(
                "SEOUL",
                "첫 장소",
                "CAFE",
                "테스트",
                "서울",
                37.5665,
                126.9780,
                null
        );
        Place secondPlace = new Place(
                "SEOUL",
                "두 번째 장소",
                "CAFE",
                "테스트",
                "서울",
                37.5665,
                126.9780,
                null
        );

        TripPlace first = tripPlace(firstPlace, 1, false, false);
        TripPlace second = tripPlace(secondPlace, 2, false, false);
        ReflectionTestUtils.setField(first, "id", 11L);
        ReflectionTestUtils.setField(second, "id", 12L);
        first.setStayDuration(30);
        second.setStayDuration(45);

        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1))
                .thenReturn(List.of(first, second));

        TripPlaceOrderRequestDto request = new TripPlaceOrderRequestDto();
        request.setTripPlaceIds(List.of(12L, 11L));
        request.setStartTime("10:00");

        List<TripPlaceResponseDto> result =
                tripPlaceService.updateVisitOrder(1L, 1, request, "owner@example.com");

        assertEquals(List.of(12L, 11L), result.stream().map(TripPlaceResponseDto::getId).toList());
        assertEquals(1, second.getVisitOrder());
        assertEquals(LocalTime.of(10, 0), second.getArrivalTime());
        assertEquals(LocalTime.of(10, 45), second.getDepartureTime());
        assertEquals(2, first.getVisitOrder());
        assertEquals(LocalTime.of(10, 45), first.getArrivalTime());
        assertEquals(LocalTime.of(11, 15), first.getDepartureTime());
        verify(tripPlaceRepository).saveAll(List.of(second, first));
    }

    @Test
    void 변경한_순서에서도_고정_방문_시간을_유지하며_대기_시간을_반영한다() {
        Place freePlace = new Place(
                "SEOUL",
                "자유 장소",
                "CAFE",
                "테스트",
                "서울",
                37.5665,
                126.9780,
                null
        );
        Place fixedPlace = new Place(
                "SEOUL",
                "예약 장소",
                "FOOD",
                "테스트",
                "서울",
                37.5665,
                126.9780,
                null
        );

        TripPlace free = tripPlace(freePlace, 2, false, false);
        TripPlace fixed = tripPlace(fixedPlace, 1, true, false);
        ReflectionTestUtils.setField(free, "id", 21L);
        ReflectionTestUtils.setField(fixed, "id", 22L);
        free.setStayDuration(30);
        fixed.setArrivalTime(LocalTime.of(11, 0));
        fixed.setStayDuration(60);

        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1))
                .thenReturn(List.of(fixed, free));

        TripPlaceOrderRequestDto request = new TripPlaceOrderRequestDto();
        request.setTripPlaceIds(List.of(21L, 22L));
        request.setStartTime("10:00");

        tripPlaceService.updateVisitOrder(1L, 1, request, "owner@example.com");

        assertEquals(LocalTime.of(10, 0), free.getArrivalTime());
        assertEquals(LocalTime.of(10, 30), free.getDepartureTime());
        assertEquals(LocalTime.of(11, 0), fixed.getArrivalTime());
        assertEquals(LocalTime.of(12, 0), fixed.getDepartureTime());
    }

    @Test
    void 고정_방문_시간을_맞출_수_없는_순서는_저장하지_않는다() {
        Place freePlace = new Place(
                "SEOUL",
                "긴 체류 장소",
                "CAFE",
                "테스트",
                "서울",
                37.5665,
                126.9780,
                null
        );
        Place fixedPlace = new Place(
                "SEOUL",
                "빠른 예약 장소",
                "FOOD",
                "테스트",
                "서울",
                37.5665,
                126.9780,
                null
        );

        TripPlace free = tripPlace(freePlace, 2, false, false);
        TripPlace fixed = tripPlace(fixedPlace, 1, true, false);
        ReflectionTestUtils.setField(free, "id", 31L);
        ReflectionTestUtils.setField(fixed, "id", 32L);
        free.setStayDuration(90);
        fixed.setArrivalTime(LocalTime.of(10, 30));

        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1))
                .thenReturn(List.of(fixed, free));

        TripPlaceOrderRequestDto request = new TripPlaceOrderRequestDto();
        request.setTripPlaceIds(List.of(31L, 32L));
        request.setStartTime("10:00");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> tripPlaceService.updateVisitOrder(1L, 1, request, "owner@example.com")
        );

        assertTrue(exception.getMessage().contains("예약 시간까지 도착할 수 없습니다"));
        verify(tripPlaceRepository, never()).saveAll(anyList());
    }

    @Test
    void 수동_드래그로_첫_장소를_교체하면_시작점도_함께_바뀌고_방문시각은_보존된다() {
        Place hotel = new Place("SEOUL", "기존 시작", "CAFE", "테스트", "서울", 37.5665, 126.9780, null);
        Place castle = new Place("SEOUL", "새 시작", "HISTORY", "테스트", "서울", 37.5670, 126.9790, null);
        TripPlace first = tripPlace(hotel, 1, false, true);
        TripPlace second = tripPlace(castle, 2, false, false);
        ReflectionTestUtils.setField(first, "id", 81L);
        ReflectionTestUtils.setField(second, "id", 82L);
        first.setArrivalTime(LocalTime.of(9, 0));
        second.setArrivalTime(LocalTime.of(10, 30));
        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1))
                .thenReturn(List.of(first, second));

        TripPlaceOrderRequestDto request = new TripPlaceOrderRequestDto();
        request.setTripPlaceIds(List.of(82L, 81L));

        List<TripPlaceResponseDto> rows =
                tripPlaceService.updateManualOrder(1L, 1, request, "owner@example.com");

        assertEquals(List.of(82L, 81L), rows.stream().map(TripPlaceResponseDto::getId).toList());
        assertTrue(second.getIsStartPoint());
        assertFalse(first.getIsStartPoint());
        assertEquals(1, second.getVisitOrder());
        assertEquals(2, first.getVisitOrder());
        assertEquals(LocalTime.of(9, 0), first.getArrivalTime());
        assertEquals(LocalTime.of(10, 30), second.getArrivalTime());
        verify(tripPlaceRepository).saveAll(List.of(second, first));
    }

    @Test
    void 수동_순서에서_고정예약장소도_시작점으로_이동할수있다() {
        Place hotel = new Place("SEOUL", "기존 시작", "CAFE", "테스트", "서울", 37.5665, 126.9780, null);
        Place booked = new Place("SEOUL", "예약 장소", "FOOD", "테스트", "서울", 37.5670, 126.9790, null);
        TripPlace first = tripPlace(hotel, 1, false, true);
        TripPlace second = tripPlace(booked, 2, true, false);
        ReflectionTestUtils.setField(first, "id", 91L);
        ReflectionTestUtils.setField(second, "id", 92L);
        second.setArrivalTime(LocalTime.of(12, 0));
        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1))
                .thenReturn(List.of(first, second));
        TripPlaceOrderRequestDto request = new TripPlaceOrderRequestDto();
        request.setTripPlaceIds(List.of(92L, 91L));

        tripPlaceService.updateManualOrder(1L, 1, request, "owner@example.com");
        assertFalse(first.getIsStartPoint());
        assertTrue(second.getIsStartPoint());
        assertEquals(LocalTime.of(12, 0), second.getArrivalTime());
        verify(tripPlaceRepository).saveAll(List.of(second, first));
    }

    @Test
    void 일차_장소_다중삭제는_방문시간을_바꾸지않고_순서를_재정렬하며_시작점을_교체한다() {
        TripPlace first = tripPlace(new Place("SEOUL", "숙소", "STAY", "테스트", "서울", 37.5, 127.0, null), 1, false, true);
        TripPlace second = tripPlace(new Place("SEOUL", "시장", "SHOPPING", "테스트", "서울", 37.51, 127.01, null), 2, false, false);
        TripPlace third = tripPlace(new Place("SEOUL", "카페", "FOOD", "테스트", "서울", 37.52, 127.02, null), 3, false, false);
        ReflectionTestUtils.setField(first, "id", 101L);
        ReflectionTestUtils.setField(second, "id", 102L);
        ReflectionTestUtils.setField(third, "id", 103L);
        second.setArrivalTime(LocalTime.of(10, 25));
        third.setArrivalTime(LocalTime.of(12, 30));
        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1))
                .thenReturn(List.of(first, second, third));

        List<TripPlaceResponseDto> result = tripPlaceService.deleteDayPlaces(
                1L, 1, new TripPlaceDeleteRequestDto(List.of(101L, 103L)), "owner@example.com");

        assertEquals(1, result.size());
        assertEquals(102L, result.get(0).getId());
        assertTrue(second.getIsStartPoint());
        assertEquals(1, second.getVisitOrder());
        assertEquals(LocalTime.of(10, 25), second.getArrivalTime());
        assertEquals(LocalTime.of(12, 30), third.getArrivalTime());
        verify(tripPlaceRepository).deleteAll(List.of(first, third));
        verify(tripPlaceRepository).saveAll(List.of(second));
    }

    @Test
    void 다른_날짜나_여행의_항목은_선택삭제를_거부한다() {
        TripPlace first = tripPlace(new Place("SEOUL", "숙소", "STAY", "테스트", "서울", 37.5, 127.0, null), 1, false, true);
        ReflectionTestUtils.setField(first, "id", 101L);
        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1)).thenReturn(List.of(first));
        assertThrows(IllegalArgumentException.class, () -> tripPlaceService.deleteDayPlaces(
                1L, 1, new TripPlaceDeleteRequestDto(List.of(999L)), "owner@example.com"));
        verify(tripPlaceRepository, never()).deleteAll(anyList());
    }

    @Test
    void 삭제요청에_중복_id가_있으면_삭제하지_않는다() {
        assertThrows(IllegalArgumentException.class, () -> tripPlaceService.deleteDayPlaces(
                1L, 1, new TripPlaceDeleteRequestDto(List.of(101L, 101L)), "owner@example.com"));
        verify(tripPlaceRepository, never()).deleteAll(anyList());
    }

    @Test
    void 고정예약이_다음장소여도_시작점으로_지정할수있다() {
        TripPlace first = tripPlace(new Place("SEOUL", "숙소", "STAY", "테스트", "서울", 37.5, 127.0, null), 1, false, true);
        TripPlace booked = tripPlace(new Place("SEOUL", "예약 식당", "FOOD", "테스트", "서울", 37.51, 127.01, null), 2, true, false);
        ReflectionTestUtils.setField(first, "id", 101L);
        ReflectionTestUtils.setField(booked, "id", 102L);
        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1))
                .thenReturn(List.of(first, booked));
        tripPlaceService.deleteDayPlaces(1L, 1,
                new TripPlaceDeleteRequestDto(List.of(101L)), "owner@example.com");
        assertEquals(1, booked.getVisitOrder());
        assertTrue(booked.getIsStartPoint());
    }

    @Test
    void 사용자가_방문시각을_지우면_고정도_풀고_시간을_실제로_null로_저장한다() {
        TripPlace first = tripPlace(new Place("SEOUL", "숙소", "STAY", "테스트", "서울", 37.5, 127.0, null), 1, true, true);
        ReflectionTestUtils.setField(first, "id", 301L);
        first.setArrivalTime(LocalTime.of(9, 0));
        when(tripPlaceRepository.findById(301L)).thenReturn(Optional.of(first));
        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1)).thenReturn(List.of(first));

        TripPlaceScheduleRequestDto request = new TripPlaceScheduleRequestDto();
        request.setFixed(false);
        request.setClearArrivalTime(true);
        request.setReorderByVisitTime(true);
        tripPlaceService.updateSchedule(1L, 1, 301L, request, "owner@example.com");
        assertNull(first.getArrivalTime());
        assertFalse(first.isFixed());
        assertTrue(first.getIsStartPoint());
    }

    @Test
    void 시간설정이_앞선_장소가_앞으로_오고_시작점_고정도_허용한다() {
        TripPlace first = tripPlace(new Place("SEOUL", "원래 시작", "STAY", "테스트", "서울", 37.5, 127.0, null), 1, false, true);
        TripPlace second = tripPlace(new Place("SEOUL", "예약 장소", "FOOD", "테스트", "서울", 37.51, 127.01, null), 2, false, false);
        ReflectionTestUtils.setField(first, "id", 401L);
        ReflectionTestUtils.setField(second, "id", 402L);
        first.setArrivalTime(LocalTime.of(13, 0));
        when(tripPlaceRepository.findById(402L)).thenReturn(Optional.of(second));
        when(tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(1L, 1)).thenReturn(List.of(first, second));
        TripPlaceScheduleRequestDto request = new TripPlaceScheduleRequestDto();
        request.setFixed(true);
        request.setArrivalTime(LocalTime.of(9, 30));
        request.setReorderByVisitTime(true);
        tripPlaceService.updateSchedule(1L, 1, 402L, request, "owner@example.com");
        assertEquals(1, second.getVisitOrder());
        assertEquals(2, first.getVisitOrder());
        assertTrue(second.getIsStartPoint());
        assertTrue(second.isFixed());
        assertFalse(first.getIsStartPoint());
        verify(tripPlaceRepository).saveAll(List.of(second, first));
    }

    private TripPlace tripPlace(Place place, int visitOrder, boolean fixed, boolean startPoint) {
        TripPlace tripPlace = new TripPlace();
        tripPlace.setTrip(trip);
        tripPlace.setPlace(place);
        tripPlace.setDay(1);
        tripPlace.setVisitOrder(visitOrder);
        tripPlace.setFixed(fixed);
        tripPlace.setIsStartPoint(startPoint);
        return tripPlace;
    }
}
