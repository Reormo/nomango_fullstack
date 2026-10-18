package com.nomango.nomango.controller;

import com.nomango.nomango.dto.PlaceEngagementDto;
import com.nomango.nomango.service.PlaceEngagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PlaceEngagementController {
    private final PlaceEngagementService service;

    // Public aggregate counts. Does not expose who liked a place.
    @GetMapping("/api/places/engagement")
    public List<PlaceEngagementDto> getEngagement(@RequestParam("ids") List<Long> ids) {
        return service.getCounts(ids);
    }
}
