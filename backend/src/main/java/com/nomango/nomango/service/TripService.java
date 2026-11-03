package com.nomango.nomango.service;

import com.nomango.nomango.dto.TripRequestDto;
import com.nomango.nomango.dto.TripResponseDto;
import com.nomango.nomango.entity.Trip;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.TripRepository;
import com.nomango.nomango.repository.TripPlaceRepository;
import com.nomango.nomango.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final TripPlaceRepository tripPlaceRepository;

    public TripService(TripRepository tripRepository, UserRepository userRepository,
                       TripPlaceRepository tripPlaceRepository) {
        this.tripRepository = tripRepository;
        this.userRepository = userRepository;
        this.tripPlaceRepository = tripPlaceRepository;
    }

    // 1. 여행 생성 (Create)
    @Transactional
    public TripResponseDto createTrip(TripRequestDto request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없습니다."));

        Trip trip = new Trip(
                user, // 🎯 주인을 맵핑!
                request.getTitle(),
                request.getDestination(),
                request.getStartDate(),
                request.getEndDate(),
                request.getLatitude(),
                request.getLongitude()
        );
        Trip savedTrip = tripRepository.save(trip);
        return new TripResponseDto(savedTrip);
    }

    // 2. 내 여행 목록 조회 (Read All)
    @Transactional(readOnly = true)
    public List<TripResponseDto> getAllTrips(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없습니다."));

        // 🎯 내 여행만 가져오기
        return tripRepository.findByUser(user).stream()
                .map(TripResponseDto::new)
                .collect(Collectors.toList());
    }

    // 3. 특정 여행 단건 조회 (Read One)
    @Transactional(readOnly = true)
    public TripResponseDto getTrip(Long id, String email) { // 👈 email 추가
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 일정이 존재하지 않습니다."));

        // 🎯 권한 체크: 이 여행의 주인이 지금 요청한 유저가 맞는지 확인
        validateTripOwner(trip, email);

        return new TripResponseDto(trip);
    }

    // 4. 여행 수정 (Update)
    @Transactional
    public TripResponseDto updateTrip(Long id, TripRequestDto request, String email) { // 👈 email 추가
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 일정이 존재하지 않습니다."));

        // 🎯 권한 체크
        validateTripOwner(trip, email);

        trip.update(
                request.getTitle(),
                request.getDestination(),
                request.getStartDate(),
                request.getEndDate(),
                request.getLatitude(),
                request.getLongitude()
        );
        return new TripResponseDto(trip);
    }

    @Transactional
    public TripResponseDto renameTripTitle(Long id, String title, String email) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 일정이 존재하지 않습니다."));
        validateTripOwner(trip, email);
        if (title == null || title.trim().isEmpty() || title.trim().length() > 100) {
            throw new IllegalArgumentException("일정명은 1~100자로 입력해주세요.");
        }
        trip.rename(title.trim());
        return new TripResponseDto(trip);
    }

    // 5. 여행 삭제 (Delete)
    @Transactional
    public void deleteTrip(Long id, String email) { // 👈 email 추가
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 일정이 존재하지 않습니다."));

        // 🎯 권한 체크
        validateTripOwner(trip, email);

        // No cascade is configured on Trip -> TripPlace. Remove only this trip's
        // linked visits before deleting the parent in the SAME transaction.
        // A failure rolls both operations back, preserving the original data.
        tripPlaceRepository.deleteAllByTripId(id);
        tripRepository.delete(trip);
    }

    // [내부 헬퍼 메서드] 소유권 검증 로직을 하나로 뺐습니다.
    private void validateTripOwner(Trip trip, String email) {
        if (!trip.getUser().getEmail().equals(email)) {
            throw new IllegalArgumentException("해당 여행에 대한 접근 권한이 없습니다.");
        }
    }
}
