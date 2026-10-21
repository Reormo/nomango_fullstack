package com.nomango.nomango.dto;

import java.time.LocalTime;

public class TripPlaceScheduleRequestDto {
    private Boolean fixed;
    private LocalTime arrivalTime;
    private Boolean clearArrivalTime;
    private Boolean reorderByVisitTime;
    private Integer stayDuration;
    private Boolean isNextDay;

    public Boolean getFixed() {
        return fixed;
    }

    public void setFixed(Boolean fixed) {
        this.fixed = fixed;
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public Boolean getClearArrivalTime() { return clearArrivalTime; }
    public void setClearArrivalTime(Boolean clearArrivalTime) { this.clearArrivalTime = clearArrivalTime; }
    public Boolean getReorderByVisitTime() { return reorderByVisitTime; }
    public void setReorderByVisitTime(Boolean reorderByVisitTime) { this.reorderByVisitTime = reorderByVisitTime; }

    public Integer getStayDuration() {
        return stayDuration;
    }

    public void setStayDuration(Integer stayDuration) {
        this.stayDuration = stayDuration;
    }

    public Boolean getIsNextDay() {
        return isNextDay;
    }

    public void setIsNextDay(Boolean nextDay) {
        isNextDay = nextDay;
    }
}
