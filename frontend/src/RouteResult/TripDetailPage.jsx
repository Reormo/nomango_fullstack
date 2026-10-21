import React, { useEffect, useMemo, useRef, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import useTripResult from "./useTripResult";
import useSessionKey from "../utils/useSessionKey";
import { getAuthSnapshot } from "../utils/authState";
import { getTripByIdApi, renameTripTitleApi } from "../api/tripApi";
import { uncertainMutation } from "../utils/useMutationTask";
import { defaultDetailView, formatTripDate, tripDays, tripStayLabel } from "./tripDetailModel";
import { readOptimizedVersions } from "./tripOptimizationVersionStore";
import { clockLabel, placeKey } from "./tripOptimizationModel";
import TripInlineEditor from "./TripInlineEditor";
import "./TripDetailPage.css";

function Icon({ name }) {
  const shared = { viewBox: "0 0 24 24", width: 18, height: 18, fill: "none",
    stroke: "currentColor", strokeWidth: 1.9, strokeLinecap: "round", strokeLinejoin: "round", "aria-hidden": true };
  if (name === "list") return <svg {...shared}><path d="M8 6h12M8 12h12M8 18h12"/><path d="M3.5 6h.01M3.5 12h.01M3.5 18h.01" strokeWidth="3"/></svg>;
  if (name === "grid") return <svg {...shared}><rect x="3.5" y="3.5" width="7" height="7" rx="1.5"/><rect x="13.5" y="3.5" width="7" height="7" rx="1.5"/><rect x="3.5" y="13.5" width="7" height="7" rx="1.5"/><rect x="13.5" y="13.5" width="7" height="7" rx="1.5"/></svg>;
  if (name === "route") return <svg {...shared}><circle cx="6" cy="18" r="2"/><circle cx="18" cy="6" r="2"/><path d="M8 18h6a4 4 0 0 0 0-8h-4a4 4 0 0 1 0-8h5"/></svg>;
  if (name === "map") return <svg {...shared}><path d="m3 6 6-3 6 3 6-3v15l-6 3-6-3-6 3Z"/><path d="M9 3v15M15 6v15"/></svg>;
  if (name === "plus") return <svg {...shared}><path d="M12 5v14M5 12h14"/></svg>;
  if (name === "check") return <svg {...shared}><path d="m5 12 4 4L19 6"/></svg>;
  if (name === "trash") return <svg {...shared}><path d="M3 6h18M8 6V4h8v2M6 6l1 14h10l1-14M10 10v6M14 10v6"/></svg>;
  if (name === "clock") return <svg {...shared}><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>;
  if (name === "star") return <svg {...shared}><path d="m12 2 3.1 6.4 7 .9-5 5 .9 7-6-3.3-6 3.3.9-7-5-5 7-.9z"/></svg>;
  return <svg {...shared}><path d="M12 20h9M16.5 3.5l4 4L9 19H5v-4Z"/></svg>;
}

function PlaceTimeline({ day, onEdit, onPlaceDetail, onReview, showTimes }) {
  const { places, timeline } = day;
  if (!places.length) return <div className="v16-detail-empty">
    <span className="v16-detail-empty-symbol" aria-hidden="true">＋</span>
    <strong>아직 추가된 장소가 없어요.</strong>
    <button type="button" onClick={onEdit}>장소 추가하기</button>
  </div>;
  return <div className={"v16-detail-timeline" + (showTimes ? "" : " is-time-hidden")}>
    {places.map((place, index) => {
      const matching = timeline?.status === "success" ?
        timeline.items.find(item => Number(item.visitOrder) === Number(place.visitOrder)) : null;
      const time = place.arrivalTime || (day.optimized ? matching?.arrivalTime : "") || "";
      return <article className="v16-detail-place" key={place.tripPlaceId ?? place.id}>
        <time className="v16-detail-time-left" aria-hidden={!showTimes} aria-label={time ? "방문 시각 " + String(time).slice(0, 5) : "방문 시각 미정"}>
          {time ? String(time).slice(0, 5) : "—"}
        </time>
        <span className="v16-detail-sequence" aria-hidden="true">{index + 1}</span>
        <div className="v16-detail-place-copy">
          <div className="v16-detail-place-heading">
            {Number(place.placeId) > 0 ?
              <button type="button" className="v16-detail-place-link"
                aria-label={place.placeName + " 장소 상세 보기"} onClick={() => onPlaceDetail(place)}>
                {place.placeName}<svg width="14" height="14" viewBox="0 0 24 24" fill="none"
                  stroke="currentColor" strokeWidth="1.8" aria-hidden="true"><path d="m9 5 7 7-7 7"/></svg>
              </button> : <strong>{place.placeName}</strong>}
            {Number(place.placeId) > 0 && <button type="button" className="v16-detail-review-link"
              aria-label={place.placeName + " 리뷰 작성"} title="리뷰 작성"
              onClick={() => onReview(place)}><Icon name="star"/><small>리뷰</small></button>}
          </div>
          {place.memo && <p className="v16-detail-memo">{place.memo}</p>}
        </div>
      </article>;
    })}
  </div>;
}

function DaySection({ value, onEdit, onPlaceDetail, onReview, editMode, tripId, onRefresh, openFirst,
  showTimes, onToggleTimes }) {
  const [deleteMode, setDeleteMode] = useState(false);
  return <section className="v16-detail-day-card" aria-label={value.label + " 일정"}>
    <header className="v16-detail-day-heading">
      <div>
        <div className="v16-detail-day-title-line">
          <h3>{value.label}</h3>
          {!editMode && <div className="v16-detail-day-time-controls">
            <button type="button" className={"v16-detail-time-toggle" + (showTimes ? " is-on" : "")}
              aria-label={value.label + " 방문 시간 " + (showTimes ? "숨기기" : "표시하기")}
              aria-pressed={showTimes} title={showTimes ? "방문 시간 숨기기" : "방문 시간 표시하기"}
              onClick={() => onToggleTimes(value.day)}><Icon name="clock"/></button>
            <span className="v16-detail-time-help-wrap">
              <button type="button" className="v16-detail-time-help-trigger"
                aria-label={value.label + " 시간 표시 도움말"} aria-describedby={"v16-time-help-" + value.day}>?</button>
              <span id={"v16-time-help-" + value.day} className="v16-detail-time-help" role="tooltip">
                시계 아이콘으로 방문 시각 표시만 바꿀 수 있어요. 실제 방문 시간은 변경되지 않아요.
              </span>
            </span>
          </div>}
        </div>
        <div className="v16-detail-day-meta">
          <span>{value.dateLabel}</span><span aria-hidden="true">·</span><span>{value.places.length}곳</span>
        </div>
      </div>
      <div className="v16-detail-day-actions">
        <button type="button" className="v16-detail-action-primary"
          onClick={() => navigate("/route-optimize?id=" + encodeURIComponent(id) +
            "&day=" + (view === "tabs" ? (activeIndex + 1) : 1))}>
          <Icon name="route"/> 경로 최적화
        </button>
        <div className="v16-detail-secondary-actions">
          <button type="button" onClick={() => goNextStage("map")}><Icon name="map"/> 지도 보기</button>
          {editMode
            ? <button type="button" className="v16-detail-finish" onClick={finishEditing}><Icon name="check"/> 편집 완료</button>
            : <button type="button" onClick={() => goNextStage("edit")}><Icon name="edit"/> 편집하기</button>}
        </div>
        {editMode && <p className="v16-detail-edit-hint">장소를 드래그해 순서를 바꾸거나, 연필 아이콘으로 방문 정보를 수정해 주세요.</p>}
      </div>

      {notice && <p role="status" className="v16-detail-notice">
        {notice}
      </p>}
    </section>
    <section className="v16-detail-schedule" aria-label="여행 일정 목록">
      <div className={"v16-detail-view-toolbar" + (hasOptimized && !editMode ? " has-optimized" : "")}>
        <div className="v16-detail-view-toggle" role="group" aria-label="보기 방식 전환">
          <button type="button" aria-label="목록형" title="목록형" aria-pressed={view === "list"}
            className={view === "list" ? "is-active" : ""} onClick={() => setView("list")}>
            <Icon name="list"/>{(!hasOptimized || editMode) && " 목록형"}</button>
          <button type="button" aria-label="버튼형" title="버튼형" aria-pressed={view === "tabs"}
            className={view === "tabs" ? "is-active" : ""} onClick={() => setView("tabs")}>
            <Icon name="grid"/>{(!hasOptimized || editMode) && " 버튼형"}</button>
        </div>
        {hasOptimized && !editMode && <div className="v16-detail-version-toggle" role="group" aria-label="일정 버전 전환">
          <button type="button" aria-pressed={version === "manual"}
            className={version === "manual" ? "is-active" : ""} onClick={() => setVersion("manual")}>
            직접 만든 일정</button>
          <button type="button" aria-pressed={version === "optimized"}
            className={version === "optimized" ? "is-active" : ""} onClick={() => setVersion("optimized")}>
            최적화한 일정</button>
        </div>}
      </div>
      {hasOptimized && !editMode && <p className="v16-detail-local-note">
        최적화한 일정은 현재 브라우저에 보관돼요. 다른 기기와 동기화되지 않아요.
      </p>}
      {view === "tabs" && <div className="v16-detail-day-scroller" role="group" aria-label="일차 선택">
        {days.map((day, i) => <button type="button" key={day.day}
          aria-pressed={activeIndex === i} className={activeIndex === i ? "is-selected" : ""}
          onClick={() => setActiveIndex(i)}>
          <strong>{day.label}</strong><small>{day.dateLabel}</small>
        </button>)}
      </div>}
      <div className="v16-detail-day-list">
        {(view === "list" ? (editMode ? days : displayDays) :
          [editMode ? (days[activeIndex] || days[0]) : (displayDays[activeIndex] || displayDays[0])])
          .map(day => <DaySection key={day.day} value={day} editMode={editMode}
            tripId={id} onRefresh={result.retry} onPlaceDetail={goPlaceDetail}
            onReview={goReview} openFirst={editMode && openFirst && day.day === editDay}
            showTimes={!hiddenTimeDays[day.day]}
            onToggleTimes={selectedDay => setHiddenTimeDays(current => ({
              ...current, [selectedDay]: !current[selectedDay],
            }))}
            onEdit={(selectedDay, add, first) => goNextStage("edit", selectedDay, add, first)}/>)}
      </div>
    </section>
  </main>;
}
