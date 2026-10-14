package com.nomango.nomango.dto;

import lombok.Getter;
import java.time.LocalDate;

@Getter
public class TripRequestDto {
    private String title;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double latitude;
    private Double longitude;
}