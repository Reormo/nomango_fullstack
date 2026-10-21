package com.nomango.nomango.service;

import com.nomango.nomango.dto.TimelineResponseDto;
import com.nomango.nomango.dto.TripPlaceMemoRequestDto;
import com.nomango.nomango.dto.TripPlaceDeleteRequestDto;
import com.nomango.nomango.dto.TripPlaceOrderRequestDto;
import com.nomango.nomango.dto.TripPlaceResponseDto;
import com.nomango.nomango.dto.TripPlaceScheduleRequestDto;
import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.Trip;
import com.nomango.nomango.entity.TripPlace;
import com.nomango.nomango.repository.PlaceRepository;
import com.nomango.nomango.repository.TripPlaceRepository;
import com.nomango.nomango.repository.TripRepository;
import com.nomango.nomango.util.MapRoutingUtil;
import com.nomango.nomango.util.PlaceCategoryClassifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
@Transactional
public class TripPlaceService {

    private static final int DEFAULT_STAY_MINUTES = 60;
    private static final double ESTIMATED_SPEED_KMH = 40.0;

    private final TripPlaceRepository tripPlaceRepository;
    private final TripRepository tripRepository;
    private final PlaceRepository placeRepository;

    public TripPlaceService(
            TripPlaceRepository tripPlaceRepository,
            TripRepository tripRepository,
            PlaceRepository placeRepository
    ) {
        this.tripPlaceRepository = tripPlaceRepository;
        this.tripRepository = tripRepository;
        this.placeRepository = placeRepository;
    }

    public TripPlaceResponseDto addPlaceToTrip(
            Long tripId,
            Long placeId,
            int day,
            int visitOrder,
            String email
    ) {
        Trip trip = getOwnedTrip(tripId, email);
        validateDay(trip, day);

        if (visitOrder < 1) {
            throw new IllegalArgumentException("방문 순서는 1 이상이어야 합니다.");
        }

        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new IllegalArgumentException("해당 장소를 찾을 수 없습니다."));

        TripPlace tripPlace = new TripPlace();
        tripPlace.setTrip(trip);
        tripPlace.setPlace(place);
        tripPlace.setDay(day);
        tripPlace.setVisitOrder(visitOrder);
        tripPlace.setIsStartPoint(false);

        return toResponseDto(tripPlaceRepository.save(tripPlace));
    }

    @Transactional(readOnly = true)
    public List<TripPlaceResponseDto> getPlacesByTrip(Long tripId, String email) {
        getOwnedTrip(tripId, email);
        return tripPlaceRepository.findByTripIdOrderByDayAscVisitOrderAsc(tripId).stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TripPlaceResponseDto> getPlacesByTripAndDay(Long tripId, int day, String email) {
        Trip trip = getOwnedTrip(tripId, email);
        validateDay(trip, day);
        return tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(tripId, day).stream()
                .map(this::toResponseDto)
                .toList();
    }

    public TripPlaceResponseDto setStartPoint(Long tripId, int day, Long tripPlaceId, String email) {
        Trip trip = getOwnedTrip(tripId, email);
        validateDay(trip, day);

        List<TripPlace> tripPlaces =
                tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(tripId, day);

        if (tripPlaces.isEmpty()) {
            throw new IllegalArgumentException("해당 날짜의 장소가 없습니다.");
        }

        TripPlace selected = tripPlaces.stream()
                .filter(tp -> Objects.equals(tp.getId(), tripPlaceId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("해당 날짜에 존재하지 않는 장소입니다."));

        List<TripPlace> reordered = new ArrayList<>();
        reordered.add(selected);

        for (TripPlace tripPlace : tripPlaces) {
            boolean isSelected = Objects.equals(tripPlace.getId(), tripPlaceId);
            tripPlace.setIsStartPoint(isSelected);
            if (!isSelected) {
                reordered.add(tripPlace);
            }
        }

        for (int i = 0; i < reordered.size(); i++) {
            reordered.get(i).setVisitOrder(i + 1);
        }

        tripPlaceRepository.saveAll(reordered);
        return toResponseDto(selected);
    }

    public TripPlaceResponseDto updateSchedule(
            Long tripId,
            int day,
            Long tripPlaceId,
            TripPlaceScheduleRequestDto request,
            String email
    ) {
        Trip trip = getOwnedTrip(tripId, email);
        validateDay(trip, day);
        TripPlace tripPlace = getTripPlaceInDay(tripId, day, tripPlaceId);

        if (request.getStayDuration() != null) {
            if (request.getStayDuration() <= 0 || request.getStayDuration() > 1440) {
                throw new IllegalArgumentException("체류 시간은 1분 이상 1440분 이하로 설정해야 합니다.");
            }
            tripPlace.setStayDuration(request.getStayDuration());
        }

        if (Boolean.TRUE.equals(request.getClearArrivalTime())) {
            if (request.getArrivalTime() != null) {
                throw new IllegalArgumentException("방문 시각 입력과 삭제는 동시에 할 수 없습니다.");
            }
            tripPlace.setArrivalTime(null);
            tripPlace.setDepartureTime(null);
        } else if (request.getArrivalTime() != null) {
            tripPlace.setArrivalTime(request.getArrivalTime());
        }

        if (request.getFixed() != null) {
            tripPlace.setFixed(request.getFixed());
        }

        if (request.getIsNextDay() != null) {
            tripPlace.setNextDay(request.getIsNextDay());
        }

        if (tripPlace.isFixed() && tripPlace.getArrivalTime() == null) {
            throw new IllegalArgumentException("고정 시간 장소에는 arrivalTime이 필요합니다.");
        }

        if (!tripPlace.isFixed()) {
            if (Boolean.TRUE.equals(request.getIsNextDay())) {
                throw new IllegalArgumentException("isNextDay는 고정 시간 장소에만 설정할 수 있습니다.");
            }
            tripPlace.setNextDay(false);
        }

        if (Boolean.TRUE.equals(request.getReorderByVisitTime())) {
            List<TripPlace> candidates = new ArrayList<>(
                    tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(tripId, day));
            if (!candidates.stream().anyMatch(p -> Objects.equals(p.getId(), tripPlace.getId()))) {
                throw new IllegalArgumentException("방문 정보를 다시 확인해 주세요.");
            }
            // Stable order for equal/missing clocks, existing clocks kept as entered.
            candidates.sort(Comparator.comparing(TripPlace::getArrivalTime,
                    Comparator.nullsLast(Comparator.naturalOrder())));
            boolean hadStart = candidates.stream()
                    .anyMatch(p -> Boolean.TRUE.equals(p.getIsStartPoint()));
            for (int i = 0; i < candidates.size(); i++) {
                TripPlace p = candidates.get(i);
                p.setVisitOrder(i + 1);
                if (hadStart) p.setIsStartPoint(i == 0);
            }
            tripPlaceRepository.saveAll(candidates);
        }

        return toResponseDto(tripPlace);
    }

    public TripPlaceResponseDto updateMemo(
            Long tripId,
            int day,
            Long tripPlaceId,
            TripPlaceMemoRequestDto request,
            String email
    ) {
        Trip trip = getOwnedTrip(tripId, email);
        validateDay(trip, day);
        TripPlace tripPlace = getTripPlaceInDay(tripId, day, tripPlaceId);

        String memo = request.getMemo();
        if (memo != null && memo.length() > 500) {
            throw new IllegalArgumentException("메모는 500자 이하로 입력해야 합니다.");
        }

        tripPlace.setMemo(memo);
        return toResponseDto(tripPlace);
    }

    public List<TripPlaceResponseDto> deleteDayPlaces(
            Long tripId, int day, TripPlaceDeleteRequestDto request, String email
    ) {
        Trip trip = getOwnedTrip(tripId, email);
        validateDay(trip, day);
        if (request == null || request.tripPlaceIds() == null || request.tripPlaceIds().isEmpty()) {
            throw new IllegalArgumentException("삭제할 장소를 선택해 주세요.");
        }
        List<Long> requestedIds = request.tripPlaceIds();
        Set<Long> requested = new HashSet<>();
        for (Long placeId : requestedIds) {
            if (placeId == null || placeId <= 0 || !requested.add(placeId)) {
                throw new IllegalArgumentException("삭제 장소 ID는 중복되거나 비어 있을 수 없습니다.");
            }
        }
        List<TripPlace> current =
                tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(tripId, day);
        Set<Long> valid = current.stream().map(TripPlace::getId).collect(java.util.stream.Collectors.toSet());
        if (!valid.containsAll(requested)) {
            throw new IllegalArgumentException("해당 날짜에 없는 장소는 삭제할 수 없습니다.");
        }
        List<TripPlace> deleting = current.stream()
                .filter(place -> requested.contains(place.getId())).toList();
        List<TripPlace> remaining = current.stream()
                .filter(place -> !requested.contains(place.getId())).toList();
        boolean removedStart = deleting.stream().anyMatch(place -> Boolean.TRUE.equals(place.getIsStartPoint()));
        tripPlaceRepository.deleteAll(deleting);
        for (int i = 0; i < remaining.size(); i++) {
            TripPlace place = remaining.get(i);
            place.setVisitOrder(i + 1);
            if (removedStart) {
                // A hard reservation cannot be an implicit departure point.
                place.setIsStartPoint(i == 0);
            }
        }
        tripPlaceRepository.saveAll(remaining);
        return remaining.stream().map(this::toResponseDto).toList();
    }

    public List<TripPlaceResponseDto> updateVisitOrder(
            Long tripId,
            int day,
            TripPlaceOrderRequestDto request,
            String email
    ) {
        return reorderPlaces(tripId, day, request, email, true);
    }

    // Manual editor reordering changes neither planned visit times nor derived
    // arrival/departure fields. It keeps the original route optimization endpoint intact.
    public List<TripPlaceResponseDto> updateManualOrder(
            Long tripId,
            int day,
            TripPlaceOrderRequestDto request,
            String email
    ) {
        return reorderPlaces(tripId, day, request, email, false);
    }

    private List<TripPlaceResponseDto> reorderPlaces(
            Long tripId,
            int day,
            TripPlaceOrderRequestDto request,
            String email,
            boolean recalculateTimeline
    ) {
        Trip trip = getOwnedTrip(tripId, email);
        validateDay(trip, day);

        if (request == null) {
            throw new IllegalArgumentException("방문 순서 저장 요청이 필요합니다.");
        }

        LocalTime scheduleStart = recalculateTimeline ? parseStartTime(request.getStartTime()) : null;
        List<Long> requestedIds = request.getTripPlaceIds();
        if (requestedIds == null) {
            throw new IllegalArgumentException("tripPlaceIds가 필요합니다.");
        }

        List<TripPlace> tripPlaces =
                tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(tripId, day);

        if (tripPlaces.isEmpty()) {
            if (requestedIds.isEmpty()) {
                return List.of();
            }
            throw new IllegalArgumentException(
                    "요청한 방문 순서에 현재 일차의 모든 장소를 정확히 한 번씩 포함해야 합니다."
            );
        }

        if (requestedIds.size() != tripPlaces.size()) {
            throw new IllegalArgumentException(
                    "요청한 방문 순서에 현재 일차의 모든 장소를 정확히 한 번씩 포함해야 합니다."
            );
        }

        Map<Long, TripPlace> tripPlaceById = new HashMap<>();
        for (TripPlace tripPlace : tripPlaces) {
            tripPlaceById.put(tripPlace.getId(), tripPlace);
        }

        Set<Long> seenIds = new HashSet<>();
        List<TripPlace> ordered = new ArrayList<>(requestedIds.size());

        for (Long tripPlaceId : requestedIds) {
            if (tripPlaceId == null || !seenIds.add(tripPlaceId)) {
                throw new IllegalArgumentException("여행 장소 ID는 중복되거나 비어 있을 수 없습니다.");
            }

            TripPlace tripPlace = tripPlaceById.get(tripPlaceId);
            if (tripPlace == null) {
                throw new IllegalArgumentException(
                        "요청한 방문 순서에 현재 일차의 모든 장소를 정확히 한 번씩 포함해야 합니다."
                );
            }
            ordered.add(tripPlace);
        }

        long existingStarts = tripPlaces.stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsStartPoint()))
                .count();
        if (existingStarts > 1) {
            throw new IllegalArgumentException("하루에 시작 장소는 하나만 지정할 수 있습니다.");
        }
        // Reordering the first entry also transfers the day start point atomically.
        for (int i = 0; i < ordered.size(); i++) {
            if (existingStarts == 1) {
                ordered.get(i).setIsStartPoint(i == 0);
            }
            ordered.get(i).setVisitOrder(i + 1);
        }

        if (recalculateTimeline) {
            calculateTimelines(ordered, trip, day, scheduleStart);
        }
        tripPlaceRepository.saveAll(ordered);

        return ordered.stream()
                .map(this::toResponseDto)
                .toList();
    }

    public List<TripPlaceResponseDto> optimizePlaces(
            Long tripId,
            int day,
            String startTime,
            String email
    ) {
        Trip trip = getOwnedTrip(tripId, email);
        validateDay(trip, day);
        LocalTime scheduleStart = parseStartTime(startTime);

        List<TripPlace> tripPlaces =
                tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(tripId, day);

        if (tripPlaces.isEmpty()) {
            return List.of();
        }

        List<TripPlace> fixedPlaces = new ArrayList<>();
        List<TripPlace> freePlaces = new ArrayList<>();
        TripPlace startPoint = null;

        for (TripPlace tripPlace : tripPlaces) {
            validatePlaceCoordinates(tripPlace);

            if (Boolean.TRUE.equals(tripPlace.getIsStartPoint())) {
                if (startPoint != null) {
                    throw new IllegalArgumentException("하루에 시작 장소는 하나만 지정할 수 있습니다.");
                }
                startPoint = tripPlace;
            } else if (tripPlace.isFixed()) {
                if (tripPlace.getArrivalTime() == null) {
                    throw new IllegalArgumentException(
                            "고정 시간 장소에는 arrivalTime이 필요합니다: " + tripPlace.getPlace().getName()
                    );
                }
                fixedPlaces.add(tripPlace);
            } else {
                freePlaces.add(tripPlace);
            }
        }

        fixedPlaces.sort(Comparator.comparing(tp -> resolveFixedDateTime(trip, day, tp)));

        List<TripPlace> finalOptimizedList = new ArrayList<>();
        List<TripPlace> remainingFreePlaces = new ArrayList<>(freePlaces);
        LocalDateTime currentTime = resolveBaseDate(trip, day).atTime(scheduleStart);

        double currentLat;
        double currentLon;

        if (startPoint != null) {
            finalOptimizedList.add(startPoint);
            currentLat = startPoint.getPlace().getLatitude();
            currentLon = startPoint.getPlace().getLongitude();
            if (startPoint.isFixed()) {
                currentTime = resolveFixedDateTime(trip, day, startPoint);
            }
            currentTime = currentTime.plusMinutes(getStayMinutes(startPoint));
        } else {
            validateTripStartCoordinates(trip);
            currentLat = trip.getLatitude();
            currentLon = trip.getLongitude();
        }

        for (TripPlace fixedPlace : fixedPlaces) {
            LocalDateTime fixedArrivalTime = resolveFixedDateTime(trip, day, fixedPlace);
            double fixedLat = fixedPlace.getPlace().getLatitude();
            double fixedLon = fixedPlace.getPlace().getLongitude();

            if (currentTime.isAfter(fixedArrivalTime)) {
                throw impossibleFixedSchedule(fixedPlace);
            }

            while (!remainingFreePlaces.isEmpty()) {
                TripPlace bestFit = null;
                double minDistance = Double.MAX_VALUE;
                int bestFitDuration = 0;

                for (TripPlace freePlace : remainingFreePlaces) {
                    double freeLat = freePlace.getPlace().getLatitude();
                    double freeLon = freePlace.getPlace().getLongitude();

                    int travelToFree = calculateTravelTimeInMinutes(currentLat, currentLon, freeLat, freeLon);
                    int stayTime = getStayMinutes(freePlace);
                    int travelFromFreeToFixed = calculateTravelTimeInMinutes(freeLat, freeLon, fixedLat, fixedLon);

                    LocalDateTime estimatedArrivalAtFixed = currentTime
                            .plusMinutes(travelToFree)
                            .plusMinutes(stayTime)
                            .plusMinutes(travelFromFreeToFixed);

                    if (!estimatedArrivalAtFixed.isAfter(fixedArrivalTime)) {
                        double distance = MapRoutingUtil.calculateDistanceKm(
                                currentLat, currentLon, freeLat, freeLon
                        );
                        if (distance < minDistance) {
                            minDistance = distance;
                            bestFit = freePlace;
                            bestFitDuration = travelToFree + stayTime;
                        }
                    }
                }

                if (bestFit == null) {
                    break;
                }

                finalOptimizedList.add(bestFit);
                remainingFreePlaces.remove(bestFit);
                currentTime = currentTime.plusMinutes(bestFitDuration);
                currentLat = bestFit.getPlace().getLatitude();
                currentLon = bestFit.getPlace().getLongitude();
            }

            int travelToFixed = calculateTravelTimeInMinutes(currentLat, currentLon, fixedLat, fixedLon);
            if (currentTime.plusMinutes(travelToFixed).isAfter(fixedArrivalTime)) {
                throw impossibleFixedSchedule(fixedPlace);
            }

            finalOptimizedList.add(fixedPlace);
            currentTime = fixedArrivalTime.plusMinutes(getStayMinutes(fixedPlace));
            currentLat = fixedLat;
            currentLon = fixedLon;
        }

        if (!remainingFreePlaces.isEmpty()) {
            TripPlace lastPlace = finalOptimizedList.isEmpty()
                    ? null
                    : finalOptimizedList.get(finalOptimizedList.size() - 1);
            finalOptimizedList.addAll(runStandardTSP(lastPlace, remainingFreePlaces, trip));
        }

        for (int i = 0; i < finalOptimizedList.size(); i++) {
            finalOptimizedList.get(i).setVisitOrder(i + 1);
        }

        calculateTimelines(finalOptimizedList, trip, day, scheduleStart);

        return tripPlaceRepository.saveAll(finalOptimizedList).stream()
                .map(this::toResponseDto)
                .toList();
    }

    private List<TripPlace> runStandardTSP(TripPlace startNode, List<TripPlace> remaining, Trip trip) {
        List<TripPlace> optimized = new ArrayList<>();
        double currentLat;
        double currentLon;

        if (startNode != null) {
            currentLat = startNode.getPlace().getLatitude();
            currentLon = startNode.getPlace().getLongitude();
        } else {
            validateTripStartCoordinates(trip);
            currentLat = trip.getLatitude();
            currentLon = trip.getLongitude();
        }

        while (!remaining.isEmpty()) {
            TripPlace nearest = null;
            double minDistance = Double.MAX_VALUE;

            for (TripPlace candidate : remaining) {
                validatePlaceCoordinates(candidate);
                double distance = MapRoutingUtil.calculateDistanceKm(
                        currentLat,
                        currentLon,
                        candidate.getPlace().getLatitude(),
                        candidate.getPlace().getLongitude()
                );

                if (distance < minDistance) {
                    minDistance = distance;
                    nearest = candidate;
                }
            }

            if (nearest == null) {
                break;
            }

            optimized.add(nearest);
            remaining.remove(nearest);
            currentLat = nearest.getPlace().getLatitude();
            currentLon = nearest.getPlace().getLongitude();
        }

        return optimized;
    }

    private void calculateTimelines(
            List<TripPlace> optimizedList,
            Trip trip,
            int day,
            LocalTime scheduleStart
    ) {
        if (optimizedList.isEmpty()) {
            return;
        }

        LocalDateTime currentTime = resolveBaseDate(trip, day).atTime(scheduleStart);
        TripPlace initialPlace = optimizedList.get(0);
        if (Boolean.TRUE.equals(initialPlace.getIsStartPoint()) && initialPlace.isFixed()) {
            currentTime = resolveFixedDateTime(trip, day, initialPlace);
        }
        TripPlace previousPlace = null;

        for (TripPlace currentPlace : optimizedList) {
            validatePlaceCoordinates(currentPlace);

            int travelMinutes = calculateTravelMinutesToCurrent(trip, previousPlace, currentPlace);
            LocalDateTime predictedArrival = currentTime.plusMinutes(travelMinutes);
            LocalDateTime arrivalTime = predictedArrival;

            if (currentPlace.isFixed()) {
                LocalDateTime fixedArrival = resolveFixedDateTime(trip, day, currentPlace);
                if (predictedArrival.isAfter(fixedArrival)) {
                    throw impossibleFixedSchedule(currentPlace);
                }
                arrivalTime = fixedArrival;
            }

            LocalDateTime departureTime = arrivalTime.plusMinutes(getStayMinutes(currentPlace));
            currentPlace.setArrivalTime(arrivalTime.toLocalTime());
            currentPlace.setDepartureTime(departureTime.toLocalTime());

            currentTime = departureTime;
            previousPlace = currentPlace;
        }
    }

    @Transactional(readOnly = true)
    public List<TimelineResponseDto> getTimeline(
            Long tripId,
            int day,
            String startTime,
            String email
    ) {
        Trip trip = getOwnedTrip(tripId, email);
        validateDay(trip, day);
        LocalTime scheduleStart = parseStartTime(startTime);

        List<TripPlace> tripPlaces =
                tripPlaceRepository.findByTripIdAndDayOrderByVisitOrderAsc(tripId, day);

        if (tripPlaces.isEmpty()) {
            return List.of();
        }

        List<TimelineResponseDto> timeline = new ArrayList<>();
        LocalDate baseDate = resolveBaseDate(trip, day);
        LocalDateTime currentTime = baseDate.atTime(scheduleStart);
        TripPlace initialPlace = tripPlaces.get(0);
        if (Boolean.TRUE.equals(initialPlace.getIsStartPoint()) && initialPlace.isFixed()) {
            currentTime = resolveFixedDateTime(trip, day, initialPlace);
        }
        TripPlace previousPlace = null;

        for (TripPlace tripPlace : tripPlaces) {
            validatePlaceCoordinates(tripPlace);

            int travelMinutes = calculateTravelMinutesToCurrent(trip, previousPlace, tripPlace);
            LocalDateTime predictedArrival = currentTime.plusMinutes(travelMinutes);
            LocalDateTime arrivalTime = predictedArrival;

            if (tripPlace.isFixed()) {
                LocalDateTime fixedArrival = resolveFixedDateTime(trip, day, tripPlace);
                if (predictedArrival.isAfter(fixedArrival)) {
                    throw impossibleFixedSchedule(tripPlace);
                }
                arrivalTime = fixedArrival;
            }

            int stayMinutes = getStayMinutes(tripPlace);
            LocalDateTime departureTime = arrivalTime.plusMinutes(stayMinutes);
            int arrivalDayOffset = (int) ChronoUnit.DAYS.between(baseDate, arrivalTime.toLocalDate());
            int departureDayOffset = (int) ChronoUnit.DAYS.between(baseDate, departureTime.toLocalDate());

            timeline.add(new TimelineResponseDto(
                    tripPlace.getVisitOrder(),
                    tripPlace.getPlace().getName(),
                    PlaceCategoryClassifier.classify(tripPlace.getPlace()),
                    arrivalTime.toLocalTime().toString(),
                    departureTime.toLocalTime().toString(),
                    arrivalTime.toString(),
                    departureTime.toString(),
                    arrivalDayOffset,
                    departureDayOffset,
                    stayMinutes,
                    travelMinutes
            ));

            currentTime = departureTime;
            previousPlace = tripPlace;
        }

        return timeline;
    }

    private int calculateTravelMinutesToCurrent(
            Trip trip,
            TripPlace previousPlace,
            TripPlace currentPlace
    ) {
        if (previousPlace != null) {
            return calculateTravelTimeInMinutes(
                    previousPlace.getPlace().getLatitude(),
                    previousPlace.getPlace().getLongitude(),
                    currentPlace.getPlace().getLatitude(),
                    currentPlace.getPlace().getLongitude()
            );
        }

        if (Boolean.TRUE.equals(currentPlace.getIsStartPoint())) {
            return 0;
        }

        validateTripStartCoordinates(trip);
        return calculateTravelTimeInMinutes(
                trip.getLatitude(),
                trip.getLongitude(),
                currentPlace.getPlace().getLatitude(),
                currentPlace.getPlace().getLongitude()
        );
    }

    private int calculateTravelTimeInMinutes(double lat1, double lon1, double lat2, double lon2) {
        double distanceKm = MapRoutingUtil.calculateDistanceKm(lat1, lon1, lat2, lon2);
        return (int) Math.round((distanceKm / ESTIMATED_SPEED_KMH) * 60);
    }

    private int getStayMinutes(TripPlace tripPlace) {
        Integer stayDuration = tripPlace.getStayDuration();
        if (stayDuration == null) {
            return DEFAULT_STAY_MINUTES;
        }
        if (stayDuration <= 0) {
            throw new IllegalArgumentException(
                    "체류 시간은 1분 이상이어야 합니다: " + tripPlace.getPlace().getName()
            );
        }
        return stayDuration;
    }

    private Trip getOwnedTrip(Long tripId, String email) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("해당 여행을 찾을 수 없습니다."));

        if (email == null || !trip.getUser().getEmail().equals(email)) {
            throw new AccessDeniedException("해당 여행에 대한 접근 권한이 없습니다.");
        }

        return trip;
    }

    private TripPlace getTripPlaceInDay(Long tripId, int day, Long tripPlaceId) {
        TripPlace tripPlace = tripPlaceRepository.findById(tripPlaceId)
                .orElseThrow(() -> new IllegalArgumentException("해당 여행 장소를 찾을 수 없습니다."));

        if (!Objects.equals(tripPlace.getTrip().getId(), tripId) || tripPlace.getDay() != day) {
            throw new IllegalArgumentException("해당 날짜에 존재하지 않는 여행 장소입니다.");
        }

        return tripPlace;
    }

    private void validateDay(Trip trip, int day) {
        if (day < 1) {
            throw new IllegalArgumentException("여행 일차는 1 이상이어야 합니다.");
        }

        if (trip.getStartDate() != null && trip.getEndDate() != null) {
            long tripDays = ChronoUnit.DAYS.between(trip.getStartDate(), trip.getEndDate()) + 1;
            if (tripDays < 1) {
                throw new IllegalArgumentException("여행 종료일은 시작일보다 빠를 수 없습니다.");
            }
            if (day > tripDays) {
                throw new IllegalArgumentException("여행 기간을 벗어난 일차입니다.");
            }
        }
    }

    private LocalDate resolveBaseDate(Trip trip, int day) {
        if (trip.getStartDate() == null) {
            throw new IllegalArgumentException("타임라인 계산을 위해 여행 시작일이 필요합니다.");
        }
        return trip.getStartDate().plusDays(day - 1L);
    }

    private LocalDateTime resolveFixedDateTime(Trip trip, int day, TripPlace tripPlace) {
        if (tripPlace.getArrivalTime() == null) {
            throw new IllegalArgumentException(
                    "고정 시간 장소에는 arrivalTime이 필요합니다: " + tripPlace.getPlace().getName()
            );
        }

        LocalDate date = resolveBaseDate(trip, day);
        if (tripPlace.isNextDay()) {
            date = date.plusDays(1);
        }
        return date.atTime(tripPlace.getArrivalTime());
    }

    private LocalTime parseStartTime(String startTime) {
        if (startTime == null || startTime.isBlank()) {
            throw new IllegalArgumentException("startTime이 필요합니다. 예: 10:00");
        }

        try {
            return LocalTime.parse(startTime);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "startTime 형식이 올바르지 않습니다. HH:mm 형식을 사용해주세요."
            );
        }
    }

    private void validatePlaceCoordinates(TripPlace tripPlace) {
        Place place = tripPlace.getPlace();
        if (place == null) {
            throw new IllegalArgumentException("여행 장소에 장소 정보가 연결되어 있지 않습니다.");
        }
        validateCoordinates(place.getLatitude(), place.getLongitude(), "장소 " + place.getName());
    }

    private void validateTripStartCoordinates(Trip trip) {
        validateCoordinates(trip.getLatitude(), trip.getLongitude(), "여행 시작 좌표");
    }

    private void validateCoordinates(Double latitude, Double longitude, String label) {
        if (latitude == null || longitude == null
                || !Double.isFinite(latitude) || !Double.isFinite(longitude)
                || latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException(label + "의 위경도 값이 올바르지 않습니다.");
        }
    }

    private IllegalArgumentException impossibleFixedSchedule(TripPlace fixedPlace) {
        return new IllegalArgumentException(
                "고정 장소 '" + fixedPlace.getPlace().getName()
                        + "'의 예약 시간까지 도착할 수 없습니다. 시작 시간, 체류 시간 또는 장소 구성을 확인해주세요."
        );
    }

    private TripPlaceResponseDto toResponseDto(TripPlace tripPlace) {
        Place place = tripPlace.getPlace();
        return new TripPlaceResponseDto(
                tripPlace.getId(),
                tripPlace.getTrip().getId(),
                place.getId(),
                place.getName(),
                place.getLatitude(),
                place.getLongitude(),
                place.getAddress(),
                PlaceCategoryClassifier.classify(place),
                tripPlace.getDay(),
                tripPlace.getVisitOrder(),
                tripPlace.getIsStartPoint(),
                tripPlace.getArrivalTime(),
                tripPlace.getDepartureTime(),
                tripPlace.getStayDuration(),
                tripPlace.isFixed(),
                tripPlace.isNextDay(),
                tripPlace.getMemo()
        );
    }
}
