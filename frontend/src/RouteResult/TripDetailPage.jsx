import React, { useEffect, useMemo, useRef, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import useTripResult from "./useTripResult";
import useSessionKey from "../utils/useSessionKey";
import { getAuthSnapshot } from "../utils/authState";
import { getTripByIdApi, getTripPlacesApi, optimizeTripDayApi, renameTripTitleApi } from "../api/tripApi";
import { uncertainMutation } from "../utils/useMutationTask";
import { defaultDetailView, formatTripDate, hasTripStart, mayOptimizeDay, tripDays, tripStayLabel } from "./tripDetailModel";
import "./TripDetailPage.css";

function Icon({ name }) {
  const shared = { viewBox: "0 0 24 24", width: 18, height: 18, fill: "none",
    stroke: "currentColor", strokeWidth: 1.9, strokeLinecap: "round", strokeLinejoin: "round", "aria-hidden": true };
  if (name === "list") return <svg {...shared}><path d="M8 6h12M8 12h12M8 18h12"/><path d="M3.5 6h.01M3.5 12h.01M3.5 18h.01" strokeWidth="3"/></svg>;
  if (name === "grid") return <svg {...shared}><rect x="3.5" y="3.5" width="7" height="7" rx="1.5"/><rect x="13.5" y="3.5" width="7" height="7" rx="1.5"/><rect x="3.5" y="13.5" width="7" height="7" rx="1.5"/><rect x="13.5" y="13.5" width="7" height="7" rx="1.5"/></svg>;
  if (name === "route") return <svg {...shared}><circle cx="6" cy="18" r="2"/><circle cx="18" cy="6" r="2"/><path d="M8 18h6a4 4 0 0 0 0-8h-4a4 4 0 0 1 0-8h5"/></svg>;
  if (name === "map") return <svg {...shared}><path d="m3 6 6-3 6 3 6-3v15l-6 3-6-3-6 3Z"/><path d="M9 3v15M15 6v15"/></svg>;
  if (name === "plus") return <svg {...shared}><path d="M12 5v14M5 12h14"/></svg>;
  return <svg {...shared}><path d="M12 20h9M16.5 3.5l4 4L9 19H5v-4Z"/></svg>;
}

function PlaceTimeline({ day, onEdit }) {
  const { places, timeline } = day;
  if (!places.length) return <div className="v16-detail-empty">
    <span className="v16-detail-empty-symbol" aria-hidden="true">＋</span>
    <strong>아직 추가된 장소가 없어요.</strong>
    <button type="button" onClick={onEdit}>장소 추가하기</button>
  </div>;
  return <div className="v16-detail-timeline">
    {places.map((place, index) => {
      const matching = timeline?.status === "success" ?
        timeline.items.find(item => Number(item.visitOrder) === Number(place.visitOrder)) : null;
      const time = matching?.arrivalTime || place.arrivalTime || "";
      return <article className="v16-detail-place" key={place.tripPlaceId ?? place.id}>
        <span className="v16-detail-sequence" aria-hidden="true">{index + 1}</span>
        <div className="v16-detail-place-copy">
          <div className="v16-detail-place-heading">
            <strong>{place.placeName}</strong>
            {time && <span>{String(time).slice(0, 5)}</span>}
          </div>
          {(place.address || place.placeCategoryLabel) &&
            <p>{place.address || place.placeCategoryLabel}</p>}
          {place.memo && <p className="v16-detail-memo">{place.memo}</p>}
        </div>
      </article>;
    })}
  </div>;
}

function DaySection({ value, onEdit }) {
  return <section className="v16-detail-day-card" aria-label={value.label + " 일정"}>
    <header className="v16-detail-day-heading">
      <div>
        <h3>{value.label}</h3>
        <div className="v16-detail-day-meta">
          <span>{value.dateLabel}</span><span aria-hidden="true">·</span><span>{value.places.length}곳</span>
        </div>
      </div>
      <button type="button" className="v16-detail-day-add" aria-label={value.label + "에 장소 추가"}
        title={value.label + "에 장소 추가"} onClick={() => onEdit(value.day)}><Icon name="plus"/></button>
    </header>
    {value.timeline?.status === "error" && <p className="v16-detail-timeline-warning">방문 시간은 확인되지 않았어요. 저장된 장소 순서는 그대로 표시합니다.</p>}
    <PlaceTimeline day={value} onEdit={() => onEdit(value.day)}/>
  </section>;
}

export default function TripDetailPage() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const account = useSessionKey();
  const id = params.get("id");
  const result = useTripResult(id);
  const days = useMemo(() => tripDays(result.trip, result.places, result.timelines),
    [result.trip, result.places, result.timelines]);
  const [view, setView] = useState("list");
  const [activeIndex, setActiveIndex] = useState(0);
  const [optimizingDay, setOptimizingDay] = useState(null);
  const [working, setWorking] = useState(false);
  const [unknown, setUnknown] = useState(false);
  const [notice, setNotice] = useState("");
  const [titleEditing, setTitleEditing] = useState(false);
  const [titleDraft, setTitleDraft] = useState("");
  const [titleSaving, setTitleSaving] = useState(false);
  const [titleUnknown, setTitleUnknown] = useState(false);
  const [titleNotice, setTitleNotice] = useState("");
  const titleLock = useRef(false);
  const lock = useRef(false);
  const mounted = useRef(true);
  const latest = useRef({ id, account });
  latest.current = { id, account };

  // Do not override a user's view preference after an optimization refresh.
  const dayCount = days.length;
  useEffect(() => {
    setView(defaultDetailView(dayCount));
    setActiveIndex(0);
  }, [id, account, dayCount]);
  useEffect(() => {
    mounted.current = true;
    setOptimizingDay(null);
    setUnknown(false);
    setWorking(false);
    setNotice("");
    setTitleEditing(false);
    setTitleDraft("");
    setTitleSaving(false);
    setTitleUnknown(false);
    setTitleNotice("");
    return () => { mounted.current = false; };
  }, [id, account]);

  const goNextStage = (kind, day) => {
    setNotice(kind === "map"
      ? "지도 전용 화면은 다음 단계에서 연결할 예정이에요."
      : day ? day + "일차 장소 추가는 일정 편집 페이지에서 연결할 예정이에요."
        : "일정 편집 페이지는 다음 단계에서 연결할 예정이에요.");
  };
  const startTitleEdit = () => {
    if (titleSaving || result.status !== "success") return;
    setTitleDraft(result.trip.title);
    setTitleEditing(true);
    if (!titleUnknown) setTitleNotice("");
  };
  const saveTitle = async event => {
    event.preventDefault();
    if (titleLock.current || titleUnknown || result.status !== "success") return;
    const title = titleDraft.trim();
    if (!title || title.length > 100) {
      setTitleNotice("일정명은 1~100자로 입력해 주세요.");
      return;
    }
    if (title === result.trip.title) {
      setTitleEditing(false);
      setTitleNotice("");
      return;
    }
    const tripId = id, owner = account;
    const alive = () => mounted.current && latest.current.id === tripId &&
      latest.current.account === owner && getAuthSnapshot().accountKey === owner;
    titleLock.current = true;
    setTitleSaving(true);
    setTitleNotice("");
    let updated = false;
    try {
      const saved = await renameTripTitleApi({ tripId, title });
      updated = true;
      if (!alive()) return;
      if (saved.title !== title) throw new Error("일정명 수정 응답을 확인할 수 없습니다.");
      const verified = await getTripByIdApi(tripId);
      if (!alive()) return;
      if (verified.title !== title) throw new Error("저장된 일정명을 확인할 수 없습니다.");
      setTitleEditing(false);
      setTitleNotice("일정명을 변경했어요.");
      void result.retry();
    } catch (error) {
      if (!alive()) return;
      const uncertain = updated || uncertainMutation(error);
      if (uncertain) setTitleUnknown(true);
      setTitleNotice(uncertain
        ? "일정명 변경 여부를 확인하지 못했어요. 다시 조회해 주세요."
        : "일정명을 저장하지 못했어요. 다시 시도해 주세요.");
    } finally {
      titleLock.current = false;
      if (alive()) setTitleSaving(false);
    }
  };
  const checkTitle = () => {
    if (titleSaving) return;
    setTitleEditing(false);
    setTitleUnknown(false);
    setTitleNotice("");
    void result.retry();
  };
  const performOptimization = async dayNumber => {
    if (lock.current || unknown || result.status !== "success") return;
    const target = days.find(day => day.day === dayNumber);
    if (!target || !mayOptimizeDay(result.trip, target)) return;
    if (!window.confirm(dayNumber + "일차 방문 순서를 최적화할까요?\n현재 저장된 방문 순서가 변경될 수 있습니다.")) return;
    lock.current = true;
    setWorking(true);
    setNotice("");
    const owner = account, tripId = id;
    const alive = () => mounted.current && latest.current.id === tripId &&
      latest.current.account === owner && getAuthSnapshot().accountKey === owner;
    try {
      const optimized = await optimizeTripDayApi({ tripId, day: dayNumber });
      if (!alive()) return;
      const refreshed = await getTripPlacesApi(tripId);
      if (!alive()) return;
      const actual = refreshed.filter(item => Number(item.day) === dayNumber)
        .sort((a, b) => a.visitOrder - b.visitOrder);
      const expected = [...optimized].sort((a, b) => a.visitOrder - b.visitOrder);
      if (actual.length !== expected.length ||
          actual.some((item, i) => String(item.tripPlaceId) !== String(expected[i].tripPlaceId))) {
        setUnknown(true);
        setNotice("최적화 저장 결과를 확인하지 못했어요. 일정을 다시 확인해 주세요.");
      } else {
        setNotice(dayNumber + "일차 경로를 최적화했어요.");
      }
      setOptimizingDay(null);
      void result.retry();
    } catch (error) {
      if (!alive()) return;
      const uncertain = uncertainMutation(error);
      if (uncertain) setUnknown(true);
      setNotice(uncertain
        ? "최적화 적용 여부를 확인하지 못했어요. 중복 실행하지 않고 다시 조회해 주세요."
        : "경로를 최적화하지 못했어요. 출발 장소와 고정 방문 시간을 확인해 주세요.");
    } finally {
      lock.current = false;
      if (alive()) setWorking(false);
    }
  };

  if (result.status === "loading") return <main className="v16-detail-page">
    <p className="v16-detail-query" role="status">여행 일정을 불러오는 중...</p>
  </main>;
  if (result.status !== "success" || !days.length) return <main className="v16-detail-page">
    <section className="v16-detail-problem" role="alert">
      <h1>일정을 확인할 수 없어요</h1>
      <p>{result.error || "일정 날짜를 확인하지 못했어요."}</p>
      <button type="button" onClick={() => { if (result.status === "error") void result.retry(); else navigate("/schedule"); }}>
        {result.status === "error" ? "다시 조회" : "내 여행 일정으로"}
      </button>
    </section>
  </main>;

  const eligible = days.filter(day => mayOptimizeDay(result.trip, day));
  const selected = days.find(day => day.day === optimizingDay);
  return <main className="v16-detail-page">
    <section className="v16-detail-summary">
      <p className="v16-detail-eyebrow">MY TRIP</p>
      {titleEditing ? <form className="v16-detail-title-form" onSubmit={saveTitle}>
        <input autoFocus aria-label="일정명" value={titleDraft} maxLength={100} disabled={titleSaving || titleUnknown}
          onChange={event => setTitleDraft(event.target.value)}
          onKeyDown={event => { if (event.key === "Escape" && !titleSaving) {
            setTitleEditing(false); if (!titleUnknown) setTitleNotice("");
          } }}/>
        <div className="v16-detail-title-form-actions">
          <button type="submit" disabled={titleSaving || titleUnknown}>{titleSaving ? "저장 중..." : "저장"}</button>
          <button type="button" disabled={titleSaving} onClick={() => {
            setTitleEditing(false); if (!titleUnknown) setTitleNotice("");
          }}>취소</button>
        </div>
      </form> : <h1 aria-labelledby="v16-trip-detail-title"><button type="button" className="v16-detail-title-action"
        onClick={startTitleEdit} aria-label="일정명 수정" title="일정명 수정">
        <span id="v16-trip-detail-title">{result.trip.title}</span><Icon name="edit"/>
      </button></h1>}
      {titleNotice && <p className="v16-detail-title-notice" role={titleUnknown ? "alert" : "status"}>
        {titleNotice}
        {titleUnknown && <button type="button" onClick={checkTitle}>일정 다시 조회</button>}
      </p>}
      <div className="v16-detail-meta">
        <span>{result.trip.destination || "여행지 미정"}</span>
        <span>{formatTripDate(result.trip.startDate)} ~ {formatTripDate(result.trip.endDate)}</span>
        <strong>{tripStayLabel(days.length)}</strong>
      </div>
      <div className="v16-detail-actions">
        <button type="button" className="v16-detail-action-primary" disabled={working}
          aria-expanded={optimizingDay !== null} onClick={() => {
            setOptimizingDay(v => v === null ? (eligible.find(d => d.day === activeIndex + 1)?.day || eligible[0]?.day || -1) : null);
            setNotice("");
          }}>
          <Icon name="route"/> 경로 최적화
        </button>
        <div className="v16-detail-secondary-actions">
          <button type="button" onClick={() => goNextStage("map")}><Icon name="map"/> 지도 보기</button>
          <button type="button" onClick={() => goNextStage("edit")}><Icon name="edit"/> 편집하기</button>
        </div>
      </div>
      {optimizingDay !== null && <section className="v16-detail-optimize-panel" aria-label="경로 최적화할 일차 선택">
        <strong>최적화할 날짜 선택</strong>
        {!eligible.length ? <p>최적화하려면 장소를 두 곳 이상 추가하고 출발 장소를 지정해야 해요.</p>
        : <>
          <div className="v16-detail-optimize-days">
            {days.filter(day => day.places.length > 0).map(day =>
              <button type="button" key={day.day}
                aria-pressed={optimizingDay === day.day}
                disabled={!mayOptimizeDay(result.trip, day) || working}
                onClick={() => setOptimizingDay(day.day)}>{day.label}</button>)}
          </div>
          {!hasTripStart(result.trip) && <p>여행 출발 좌표가 없으면 해당 날짜의 출발 장소 지정이 필요해요.</p>}
          <button type="button" className="v16-detail-optimize-run"
            disabled={working || unknown || !selected || !mayOptimizeDay(result.trip, selected)}
            onClick={() => performOptimization(selected.day)}>{working ? "최적화 중..." : "선택한 일차 최적화"}</button>
        </>}
      </section>}
      {notice && <p role={unknown ? "alert" : "status"} className="v16-detail-notice">
        {notice}
        {unknown && <button type="button" onClick={() => void result.retry()}>일정 다시 조회</button>}
      </p>}
    </section>
    <section className="v16-detail-schedule" aria-label="여행 일정 목록">
      <div className="v16-detail-view-toggle" role="group" aria-label="보기 방식 전환">
        <button type="button" aria-pressed={view === "list"} className={view === "list" ? "is-active" : ""}
          onClick={() => setView("list")}><Icon name="list"/> 목록형</button>
        <button type="button" aria-pressed={view === "tabs"} className={view === "tabs" ? "is-active" : ""}
          onClick={() => setView("tabs")}><Icon name="grid"/> 버튼형</button>
      </div>
      {view === "tabs" && <div className="v16-detail-day-scroller" role="group" aria-label="일차 선택">
        {days.map((day, i) => <button type="button" key={day.day}
          aria-pressed={activeIndex === i} className={activeIndex === i ? "is-selected" : ""}
          onClick={() => setActiveIndex(i)}>
          <strong>{day.label}</strong><small>{day.dateLabel}</small>
        </button>)}
      </div>}
      <div className="v16-detail-day-list">
        {(view === "list" ? days : [days[activeIndex] || days[0]]).map(day =>
          <DaySection key={day.day} value={day} onEdit={selectedDay => goNextStage("edit", selectedDay)}/>)}
      </div>
    </section>
  </main>;
}
