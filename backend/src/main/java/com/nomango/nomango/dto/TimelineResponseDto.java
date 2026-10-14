package com.nomango.nomango.dto;

public class TimelineResponseDto {

    private int visitOrder;
    private String placeName;
    private String placeType;

    private String arrivalTime;
    private String departureTime;
    private String arrivalDateTime;
    private String departureDateTime;
    private int arrivalDayOffset;
    private int departureDayOffset;

    private int stayMinutes;
    private int travelMinutesFromPrevious;

    public TimelineResponseDto(
            int visitOrder,
            String placeName,
            String placeType,
            String arrivalTime,
            String departureTime,
            String arrivalDateTime,
            String departureDateTime,
            int arrivalDayOffset,
            int departureDayOffset,
            int stayMinutes,
            int travelMinutesFromPrevious
    ) {
        this.visitOrder = visitOrder;
        this.placeName = placeName;
        this.placeType = placeType;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.arrivalDateTime = arrivalDateTime;
        this.departureDateTime = departureDateTime;
        this.arrivalDayOffset = arrivalDayOffset;
        this.departureDayOffset = departureDayOffset;
        this.stayMinutes = stayMinutes;
        this.travelMinutesFromPrevious = travelMinutesFromPrevious;
    }

    public int getVisitOrder() {
        return visitOrder;
    }

    public String getPlaceName() {
        return placeName;
    }

    public String getPlaceType() {
        return placeType;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public String getArrivalDateTime() {
        return arrivalDateTime;
    }

    public String getDepartureDateTime() {
        return departureDateTime;
    }

    public int getArrivalDayOffset() {
        return arrivalDayOffset;
    }

    public int getDepartureDayOffset() {
        return departureDayOffset;
    }

    public int getStayMinutes() {
        return stayMinutes;
    }

    public int getTravelMinutesFromPrevious() {
        return travelMinutesFromPrevious;
    }
}