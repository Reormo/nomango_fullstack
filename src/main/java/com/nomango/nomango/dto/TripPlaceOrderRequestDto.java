package com.nomango.nomango.dto;

import java.util.List;

public class TripPlaceOrderRequestDto {

    private List<Long> tripPlaceIds;
    private String startTime;

    public List<Long> getTripPlaceIds() {
        return tripPlaceIds;
    }

    public void setTripPlaceIds(List<Long> tripPlaceIds) {
        this.tripPlaceIds = tripPlaceIds;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
}
