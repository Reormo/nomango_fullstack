import React from "react";
import "./TripListCard.css";

function PlaneGlyph() {
  return <svg className="v15-ticket-plane" viewBox="0 0 64 64" fill="none" aria-hidden="true">
    <path d="M54 10 32 32 17 26l-6 6 17 9 9 17 6-6-6-15L59 15c3-3-2-8-5-5Z"
      fill="currentColor" />
    <path d="m32 32-9 9" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
  </svg>;
}

function TrashGlyph() {
  return <svg viewBox="0 0 24 24" width="16" height="16" fill="none" aria-hidden="true"
    stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round">
    <path d="M4 7h16M9 7V4h6v3m3 0-1 13H7L6 7m4 4v6m4-6v6" />
  </svg>;
}

// Shared flight ticket. Upcoming journeys retain a perforated plane field;
// past journeys are a single torn ticket without a detachable right-hand stub.
export default function TripListCard({ trip, onOpen, onDelete, deleting = false, featured = false, past = false }) {
  const name = trip.title || "여행 일정";
  const location = trip.location || trip.destination || "";
  const image = trip.image || trip.thumbnailUrl || trip.thumbnail || trip.imageUrl || "";
  const dateText = trip.dateText || [trip.startDate, trip.endDate].filter(Boolean).join(" ~ ");
  return <article className={"v15-trip-card" + (featured ? " is-featured" : "") + (past ? " is-past" : "")}>
    <div className="v15-ticket-paper">
      <button type="button" className="v15-trip-card-open" onClick={() => onOpen(trip)}
        aria-label={name + " 일정 보기"} disabled={deleting}>
        {image && <span className="v15-trip-photo"><img src={image} alt="" loading="lazy" /></span>}
        <span className="v15-trip-copy">
          {featured && !past && <span className="v15-trip-card-status">{trip.dday || "여행 예정"}</span>}
          <span role="heading" aria-level="3" className="v15-ticket-title">{name}</span>
          <span className="v15-trip-card-date">{dateText}</span>
          {location && <span className="v15-trip-card-location">{location}</span>}
        </span>
        {past ?
          <span className="v15-ticket-past-more" aria-hidden="true">›</span> :
          <span className="v15-ticket-flight-zone" aria-hidden="true"><PlaneGlyph /></span>}
      </button>
    </div>
    <button type="button" className="v15-trip-delete" onClick={() => onDelete?.(trip)}
      disabled={deleting} aria-label={name + " 영구 삭제"}
      title="여행 일정 영구 삭제"><TrashGlyph /></button>
  </article>;
}
