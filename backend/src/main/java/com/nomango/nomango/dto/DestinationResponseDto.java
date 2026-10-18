package com.nomango.nomango.dto;

import com.nomango.nomango.entity.Destination;
import com.nomango.nomango.entity.DestinationScope;

public record DestinationResponseDto(
        Long id,
        String code,
        String name,
        String countryCode,
        String countryName,
        DestinationScope scope
) {
    public static DestinationResponseDto fromEntity(Destination destination) {
        return new DestinationResponseDto(
                destination.getId(),
                destination.getCode(),
                destination.getName(),
                destination.getCountryCode(),
                destination.getCountryName(),
                destination.getScope()
        );
    }
}
