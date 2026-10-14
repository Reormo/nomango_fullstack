package com.nomango.nomango.dto;

import com.nomango.nomango.entity.Trip;
import com.nomango.nomango.util.MapRoutingUtil;
import lombok.Getter;
import java.time.LocalDate;

@Getter
public class TripResponseDto { // 클래스 이름에 Dto 추가
    private Long id;
    private String title;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;

    // 7주차: 프론트엔드 지도 분기용 데이터
    private String mapType;
    private String routeUrl;

    // 생성자 이름도 클래스 이름과 똑같이 맞춰야 합니다!
    public TripResponseDto(Trip trip) {
        this.id = trip.getId();
        this.title = trip.getTitle();
        this.destination = trip.getDestination();
        this.startDate = trip.getStartDate();
        this.endDate = trip.getEndDate();

        // 엔티티에 추가된 위경도를 꺼내서 Util(계산기)에 넣어줍니다.
        double lat = trip.getLatitude();
        double lng = trip.getLongitude();

        this.mapType = MapRoutingUtil.isDomestic(lat, lng) ? "KAKAO" : "GOOGLE";
        this.routeUrl = MapRoutingUtil.getDirectionUrl(this.destination, lat, lng);
    }
}