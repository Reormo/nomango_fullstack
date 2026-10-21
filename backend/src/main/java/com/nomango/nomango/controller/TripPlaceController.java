package com.nomango.nomango.controller;

import com.nomango.nomango.dto.TimelineResponseDto;
import com.nomango.nomango.dto.TripPlaceMemoRequestDto;
import com.nomango.nomango.dto.TripPlaceDeleteRequestDto;
import com.nomango.nomango.dto.TripPlaceOrderRequestDto;
import com.nomango.nomango.dto.TripPlaceResponseDto;
import com.nomango.nomango.dto.TripPlaceScheduleRequestDto;
import com.nomango.nomango.service.TripPlaceService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
public class TripPlaceController {

    private final TripPlaceService tripPlaceService;

    public TripPlaceController(TripPlaceService tripPlaceService) {
        this.tripPlaceService = tripPlaceService;
    }

    @PostMapping("/{tripId}/places/{placeId}")
    public TripPlaceResponseDto addPlaceToTrip(
            @PathVariable Long tripId,
            @PathVariable Long placeId,
            @RequestParam int day,
            @RequestParam int visitOrder,
            @AuthenticationPrincipal String email
    ) {
        return tripPlaceService.addPlaceToTrip(tripId, placeId, day, visitOrder, email);
    }

    @GetMapping("/{tripId}/places")
    public List<TripPlaceResponseDto> getPlacesByTrip(
            @PathVariable Long tripId,
            @AuthenticationPrincipal String email
    ) {
        return tripPlaceService.getPlacesByTrip(tripId, email);
    }

    @GetMapping("/{tripId}/days/{day}/places")
    public List<TripPlaceResponseDto> getPlacesByTripAndDay(
            @PathVariable Long tripId,
            @PathVariable int day,
            @AuthenticationPrincipal String email
    ) {
        return tripPlaceService.getPlacesByTripAndDay(tripId, day, email);
    }

    @PostMapping("/{tripId}/days/{day}/places/{tripPlaceId}/start")
    public TripPlaceResponseDto setStartPoint(
            @PathVariable Long tripId,
            @PathVariable int day,
            @PathVariable Long tripPlaceId,
            @AuthenticationPrincipal String email
    ) {
        return tripPlaceService.setStartPoint(tripId, day, tripPlaceId, email);
    }

    @PatchMapping("/{tripId}/days/{day}/places/{tripPlaceId}/schedule")
    public TripPlaceResponseDto updateSchedule(
            @PathVariable Long tripId,
            @PathVariable int day,
            @PathVariable Long tripPlaceId,
            @RequestBody TripPlaceScheduleRequestDto request,
            @AuthenticationPrincipal String email
    ) {
        return tripPlaceService.updateSchedule(tripId, day, tripPlaceId, request, email);
    }

    @PatchMapping("/{tripId}/days/{day}/places/{tripPlaceId}/memo")
    public TripPlaceResponseDto updateMemo(
            @PathVariable Long tripId,
            @PathVariable int day,
            @PathVariable Long tripPlaceId,
            @RequestBody TripPlaceMemoRequestDto request,
            @AuthenticationPrincipal String email
    ) {
        return tripPlaceService.updateMemo(tripId, day, tripPlaceId, request, email);
    }

    @DeleteMapping("/{tripId}/days/{day}/places")
    public List<TripPlaceResponseDto> deleteDayPlaces(
            @PathVariable Long tripId,
            @PathVariable int day,
            @RequestBody TripPlaceDeleteRequestDto request,
            @AuthenticationPrincipal String email
    ) {
        return tripPlaceService.deleteDayPlaces(tripId, day, request, email);
    }

    @PatchMapping("/{tripId}/days/{day}/places/order")
    public List<TripPlaceResponseDto> updateVisitOrder(
            @PathVariable Long tripId,
            @PathVariable int day,
            @RequestBody TripPlaceOrderRequestDto request,
            @AuthenticationPrincipal String email
    ) {
        return tripPlaceService.updateVisitOrder(tripId, day, request, email);
    }

    @PatchMapping("/{tripId}/days/{day}/places/order/manual")
    public List<TripPlaceResponseDto> updateManualOrder(
            @PathVariable Long tripId,
            @PathVariable int day,
            @RequestBody TripPlaceOrderRequestDto request,
            @AuthenticationPrincipal String email
    ) {
        return tripPlaceService.updateManualOrder(tripId, day, request, email);
    }

    @PostMapping("/{tripId}/days/{day}/optimize")
    public List<TripPlaceResponseDto> optimizePlaces(
            @PathVariable Long tripId,
            @PathVariable int day,
            @RequestParam(defaultValue = "10:00") String startTime,
            @AuthenticationPrincipal String email
    ) {
        return tripPlaceService.optimizePlaces(tripId, day, startTime, email);
    }

    @GetMapping("/{tripId}/days/{day}/timeline")
    public List<TimelineResponseDto> getTimeline(
            @PathVariable Long tripId,
            @PathVariable int day,
            @RequestParam String startTime,
            @AuthenticationPrincipal String email
    ) {
        return tripPlaceService.getTimeline(tripId, day, startTime, email);
    }
}
