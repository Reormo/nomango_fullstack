package com.nomango.nomango.dto;

import com.nomango.nomango.entity.Trip;
import com.nomango.nomango.util.MapRoutingUtil;
import lombok.Getter;
import java.time.LocalDate;

@Getter
public class TripResponseDto {
    private Long id;
    private String title;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    // Additive owned-trip fields: required to safely detect whether an origin exists.
    private Double latitude;
    private Double longitude;

    // A trip may be created before any actual place/starting point is chosen.
    // Null here means a map provider/direction cannot be determined yet.
    private String mapType;
    private String routeUrl;

    public TripResponseDto(Trip trip) {
        this.id = trip.getId();
        this.title = trip.getTitle();
        this.destination = trip.getDestination();
        this.startDate = trip.getStartDate();
        this.endDate = trip.getEndDate();
        this.latitude = trip.getLatitude();
        this.longitude = trip.getLongitude();

        Double lat = trip.getLatitude();
        Double lng = trip.getLongitude();
        if (lat == null || lng == null) {
            // Do not unbox null coordinates or invent a false map location.
            this.mapType = null;
            this.routeUrl = null;
        } else {
            this.mapType = MapRoutingUtil.isDomestic(lat, lng) ? "KAKAO" : "GOOGLE";
            this.routeUrl = MapRoutingUtil.getDirectionUrl(this.destination, lat, lng);
        }
    }
}
