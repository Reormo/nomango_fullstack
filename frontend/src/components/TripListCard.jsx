import React from "react";
import PlacePhoto from "./PlacePhoto";
import "./TripListCard.css";

// Open and list-hide are sibling buttons: hiding cannot accidentally navigate.
export default function TripListCard({ trip, onOpen, onHide, featured = false, past = false }) {
  const name = trip.title || "여행 일정";
  const location = trip.location || trip.destination || "여행지 미정";
  const image = trip.image || trip.thumbnailUrl || trip.thumbnail || trip.imageUrl || "";
  return <article className={"v15-trip-card" + (featured ? " is-featured" : "") + (past ? " is-past" : "")}>
    <button type="button" className="v15-trip-card-open" onClick={() => onOpen(trip)}
      aria-label={name + " 일정 보기"}>
      <span className="v15-trip-photo">
        {/* No credit links nested inside this keyboard-operable open button. */}
        <PlacePhoto place={null} src={image} alt="" />
      </span>
      <span className="v15-trip-copy">
        <span className="v15-trip-card-status">{trip.dday || (past ? "지난 일정" : "여행 예정")}</span>
        <h3>{name}</h3>
        <span className="v15-trip-card-date">{trip.dateText || ((trip.startDate || "") + " ~ " + (trip.endDate || ""))}</span>
        <span className="v15-trip-card-location">{location}</span>
        {featured && <span className="v15-trip-card-continue">일정 이어서 보기 →</span>}
      </span>
      {!featured && <span className="v15-trip-chevron" aria-hidden="true">›</span>}
    </button>
    <button type="button" className="v15-trip-hide" onClick={() => onHide(trip)}
      aria-label={name + " 목록에서 삭제"} title="목록에서만 숨기기">목록에서 삭제</button>
  </article>;
}
