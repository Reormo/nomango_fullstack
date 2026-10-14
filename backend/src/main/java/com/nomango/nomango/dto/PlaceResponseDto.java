package com.nomango.nomango.dto;

import com.nomango.nomango.entity.Place;
import lombok.*;

@Getter
@Builder
@AllArgsConstructor
public class PlaceResponseDto {
    private Long id;
    private String region;
    private String name;
    private String theme;
    private String description;
    private String address;
    private Double latitude;
    private Double longitude;
    private String placeType;

    public static PlaceResponseDto fromEntity(Place place) {
        return PlaceResponseDto.builder()
                .id(place.getId())
                .region(place.getRegion())
                .name(place.getName())
                .theme(place.getTheme())
                .description(place.getDescription())
                .address(place.getAddress())
                .latitude(place.getLatitude())
                .longitude(place.getLongitude())
                .placeType(place.getPlaceType())
                .build();
    }
}
