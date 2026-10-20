package com.nomango.nomango.controller;

import com.nomango.nomango.dto.TripRequestDto;
import com.nomango.nomango.dto.TripTitleRequestDto;
import com.nomango.nomango.dto.TripResponseDto;
import com.nomango.nomango.service.TripService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.annotation.AuthenticationPrincipal; // 이거 임포트!

import java.util.List;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    // Create (생성할 때 누가 만들었는지 email 넘기기)
    @PostMapping
    public ResponseEntity<TripResponseDto> createTrip(
            @RequestBody TripRequestDto request,
            @AuthenticationPrincipal String email // 👈 토큰에서 꺼낸 유저 이메일!
    ) {
        return ResponseEntity.ok(tripService.createTrip(request, email));
    }

    // Read All (내 여행만 조회할 때 email 넘기기)
    @GetMapping
    public ResponseEntity<List<TripResponseDto>> getAllTrips(
            @AuthenticationPrincipal String email // 👈 토큰에서 꺼낸 유저 이메일!
    ) {
        return ResponseEntity.ok(tripService.getAllTrips(email));
    }
    // 특정 여행 단건 조회 (Read One)
    @GetMapping("/{id}")
    public ResponseEntity<TripResponseDto> getTrip(
            @PathVariable Long id,
            @AuthenticationPrincipal String email // 🎯 토큰에서 이메일 꺼내기
    ) {
        // 서비스로 id와 email을 함께 넘겨줍니다.
        return ResponseEntity.ok(tripService.getTrip(id, email));
    }

    // 여행 수정 (Update)
    @PutMapping("/{id}")
    public ResponseEntity<TripResponseDto> updateTrip(
            @PathVariable Long id,
            @RequestBody TripRequestDto request,
            @AuthenticationPrincipal String email // 🎯 토큰에서 이메일 꺼내기
    ) {
        // 서비스로 id, request, email을 함께 넘겨줍니다.
        return ResponseEntity.ok(tripService.updateTrip(id, request, email));
    }

    // Title-only update keeps destination, dates, and unknown coordinates intact.
    @PatchMapping("/{id}/title")
    public ResponseEntity<TripResponseDto> renameTripTitle(
            @PathVariable Long id,
            @RequestBody TripTitleRequestDto request,
            @AuthenticationPrincipal String email
    ) {
        return ResponseEntity.ok(tripService.renameTripTitle(id, request.title(), email));
    }

    // 여행 삭제 (Delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTrip(
            @PathVariable Long id,
            @AuthenticationPrincipal String email // 🎯 토큰에서 이메일 꺼내기
    ) {
        // 서비스로 id와 email을 함께 넘겨줍니다.
        tripService.deleteTrip(id, email);
        return ResponseEntity.ok("여행 일정이 성공적으로 삭제되었습니다.");
    }
}
