package com.nomango.nomango.dto;

import java.time.LocalTime;

public class TripPlaceResponseDto {

    private Long id;
    private Long tripId;
    private Long placeId;
    private String placeName;
    private Double latitude;
    private Double longitude;
    private String address;
    private String placeType;
    private int day;
    private int visitOrder;
    private Boolean isStartPoint;
    private LocalTime arrivalTime;
    private LocalTime departureTime;
    private Integer stayDuration;
    private Boolean isFixed;
    private Boolean isNextDay;
    private String memo;

    public TripPlaceResponseDto(
            Long id,
            Long tripId,
            Long placeId,
            String placeName,
            Double latitude,
            Double longitude,
            String address,
            String placeType,
            int day,
            int visitOrder,
            Boolean isStartPoint,
            LocalTime arrivalTime,
            LocalTime departureTime,
            Integer stayDuration,
            Boolean isFixed,
            Boolean isNextDay,
            String memo
    ) {
        this.id = id;
        this.tripId = tripId;
        this.placeId = placeId;
        this.placeName = placeName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
        this.placeType = placeType;
        this.day = day;
        this.visitOrder = visitOrder;
        this.isStartPoint = isStartPoint;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.stayDuration = stayDuration;
        this.isFixed = isFixed;
        this.isNextDay = isNextDay;
        this.memo = memo;
    }

    public Long getId() {
        return id;
    }

    public Long getTripId() {
        return tripId;
    }

    public Long getPlaceId() {
        return placeId;
    }

    public String getPlaceName() {
        return placeName;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getAddress() {
        return address;
    }

    public String getPlaceType() {
        return placeType;
    }

    public int getDay() {
        return day;
    }

    public int getVisitOrder() {
        return visitOrder;
    }

    public Boolean getIsStartPoint() {
        return isStartPoint;
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public Integer getStayDuration() {
        return stayDuration;
    }

    public Boolean getIsFixed() {
        return isFixed;
    }

    public Boolean getIsNextDay() {
        return isNextDay;
    }

    public String getMemo() {
        return memo;
    }
}
