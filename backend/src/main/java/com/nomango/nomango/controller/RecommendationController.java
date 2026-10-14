package com.nomango.nomango.controller;

import com.nomango.nomango.entity.Place;
import com.nomango.nomango.repository.PlaceRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final PlaceRepository placeRepository;

    public RecommendationController(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    @GetMapping
    public List<Place> getRecommendations(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String theme
    ) {
        if (region != null && theme != null) {
            return placeRepository.findByRegionAndTheme(region, theme);
        }

        if (region != null) {
            return placeRepository.findByRegion(region);
        }

        if (theme != null) {
            return placeRepository.findByTheme(theme);
        }

        return placeRepository.findAll();
    }
}