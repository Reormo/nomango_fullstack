package com.nomango.nomango.service;

import com.nomango.nomango.dto.DestinationResponseDto;
import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.entity.Destination;
import com.nomango.nomango.repository.DestinationRepository;
import com.nomango.nomango.repository.PlaceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DestinationService {

    private final DestinationRepository destinationRepository;
    private final PlaceRepository placeRepository;

    public DestinationService(DestinationRepository destinationRepository, PlaceRepository placeRepository) {
        this.destinationRepository = destinationRepository;
        this.placeRepository = placeRepository;
    }

    public List<DestinationResponseDto> getAllDestinations() {
        return destinationRepository.findAllByOrderByNameAsc().stream()
                .map(DestinationResponseDto::fromEntity)
                .toList();
    }

    public DestinationResponseDto getDestination(String code) {
        return DestinationResponseDto.fromEntity(findDestination(code));
    }

    public List<PlaceResponseDto> getDestinationPlaces(String code) {
        Destination destination = findDestination(code);
        return placeRepository.findByDestinationOrderByNameAsc(destination).stream()
                .map(PlaceResponseDto::fromEntity)
                .toList();
    }

    private Destination findDestination(String code) {
        return destinationRepository.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "여행지를 찾을 수 없습니다."
                ));
    }
}
