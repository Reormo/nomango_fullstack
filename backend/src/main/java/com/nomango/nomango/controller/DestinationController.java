package com.nomango.nomango.controller;

import com.nomango.nomango.dto.DestinationResponseDto;
import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.service.DestinationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/destinations")
public class DestinationController {

    private final DestinationService destinationService;

    public DestinationController(DestinationService destinationService) {
        this.destinationService = destinationService;
    }

    @GetMapping
    public List<DestinationResponseDto> getAllDestinations() {
        return destinationService.getAllDestinations();
    }

    @GetMapping("/{code}")
    public DestinationResponseDto getDestination(@PathVariable String code) {
        return destinationService.getDestination(code);
    }

    @GetMapping("/{code}/places")
    public List<PlaceResponseDto> getDestinationPlaces(@PathVariable String code) {
        return destinationService.getDestinationPlaces(code);
    }
}
