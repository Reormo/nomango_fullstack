package com.nomango.nomango.dto;

import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.PlaceCategory;
import com.nomango.nomango.util.PlaceCategoryClassifier;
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
    private String placeCategory;
    private String placeCategoryLabel;

    public static PlaceResponseDto fromEntity(Place place) {
        PlaceCategory category = place.getPlaceCategory() != null
                ? place.getPlaceCategory()
                : PlaceCategoryClassifier.classify(place);

        return PlaceResponseDto.builder()
                .id(place.getId())
                .region(place.getRegion())
                .name(place.getName())
                .theme(place.getTheme())
                .description(place.getDescription())
                .address(place.getAddress())
                .latitude(place.getLatitude())
                .longitude(place.getLongitude())
                .placeCategory(category.name())
                .placeCategoryLabel(category.getLabel())
                .build();
    }
}
