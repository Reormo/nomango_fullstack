import React, { useEffect, useMemo, useRef, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { DndContext, PointerSensor, KeyboardSensor, closestCenter, useSensor, useSensors } from "@dnd-kit/core";
import { SortableContext, useSortable, verticalListSortingStrategy } from "@dnd-kit/sortable";
import { CSS } from "@dnd-kit/utilities";
import useTripResult from "./useTripResult";
import useSessionKey from "../utils/useSessionKey";
import { uncertainMutation } from "../utils/useMutationTask";
import { addPlaceToTripApi, getTripPlacesApi, setTripStartPlaceApi,
  updateTripPlaceMemoApi, updateTripPlaceOrderApi, updateTripPlaceScheduleApi } from "../api/tripApi";
import { searchPlacesApi, getFoldersApi, getFolderPlacesApi } from "../api/placeApi";
import { tripDays } from "./tripDetailModel";
import { placeKey } from "./tripOptimizationModel";
import { readDayTimes, saveDayTimes } from "./tripDayTimePreferences";
import "./TripOptimizationPage.css";

const shortTime = t => String(t || "").slice(0, 5);
function DraggableVisit({ place, onOpen, open, editor }) {
  const { attributes, listeners, setNodeRef, transform, transition, isDragging } = useSortable({
    id: "edit:" + placeKey(place),
  });
  return <article ref={setNodeRef} className={"v165-place" + (isDragging ? " is-dragging" : "")}
    style={{ transform: CSS.Transform.toString(transform), transition }}>
    <div className="v165-place-line">
      <button className="v165-grip" type="button" aria-label={place.placeName + " 순서 이동"} {...attributes} {...listeners}>☰</button>
      <span className="v165-position">{place.visitOrder}</span>
      <div className="v165-place-name"><strong>{place.placeName}</strong>
        {place.memo && <small>{place.memo}</small>}
        {place.isFixed && <small>예약 시간 · {shortTime(place.arrivalTime)}</small>}
      </div>
      <button type="button" className="v165-small" aria-expanded={open} onClick={() => onOpen(open ? null : placeKey(place))}>
        {open ? "닫기" : "수정"}</button>
    </div>
    {open && editor}
  </article>;
}
export default function TripEditPage() {
  const [params] = useSearchParams();
  const id = params.get("id"), navigate = useNavigate();
  const account = useSessionKey();
  const result = useTripResult(id);
  const days = useMemo(() => tripDays(result.trip, result.places, {}), [result.trip, result.places]);
  const [day, setDay] = useState(() => Math.max(1, Number(params.get("day")) || 1));
  const [expanded, setExpanded] = useState(null);
  const [draft, setDraft] = useState({ time: "", fixed: false, memo: "" });
  const [times, setTimes] = useState({ startTime: "", endTime: "" });
  const [busy, setBusy] = useState(false);
  const [blocked, setBlocked] = useState(false);
  const [notice, setNotice] = useState("");
  const [picker, setPicker] = useState("");
  const [keyword, setKeyword] = useState("");
  const [candidates, setCandidates] = useState([]);
  const [folders, setFolders] = useState([]);
  const [folderId, setFolderId] = useState("");
  const lastSearch = useRef(0);
  const mutationLock = useRef(false);
  const sensors = useSensors(useSensor(PointerSensor, { activationConstraint: { distance: 6 } }),
    useSensor(KeyboardSensor));
  const current = days.find(d => d.day === day);
  const places = current?.places || [];
  const selected = places.find(p => placeKey(p) === expanded);
  useEffect(() => { setTimes(readDayTimes(id, account, day)); setExpanded(null); setPicker(""); setNotice(""); },
    [id, account, day]);
  useEffect(() => {
    if (!selected) return;
    setDraft({ time: shortTime(selected.arrivalTime), fixed: Boolean(selected.isFixed), memo: selected.memo || "" });
  }, [selected?.tripPlaceId, selected?.arrivalTime, selected?.isFixed, selected?.memo]);
  const editHref = "/route-result?id=" + encodeURIComponent(id || "");
  const runWrite = async (work, message) => {
    if (mutationLock.current || blocked) return;
    mutationLock.current = true; setBusy(true); setNotice("");
    try {
      await work();
      await result.retry();
      setNotice(message);
    } catch (e) {
      if (uncertainMutation(e)) {
        setBlocked(true);
        setNotice("변경 결과를 확실히 확인할 수 없어요. 중복으로 저장하지 않고 새로 조회해 주세요.");
      } else setNotice(e?.message || "저장하지 못했어요. 다시 시도해 주세요.");
    } finally { mutationLock.current = false; setBusy(false); }
  };
  const refresh = async () => {
    if (busy) return;
    setBlocked(false);
    setNotice("");
    await result.retry();
  };
  const updateDayTime = (field, value) => {
    const next = { ...times, [field]: value };
    setTimes(next);
    if (!saveDayTimes(id, account, day, next)) setNotice("시각을 이 브라우저에 보관하지 못했어요.");
  };
  const search = async e => {
    e?.preventDefault();
    if (!keyword.trim()) return;
    const searchId = ++lastSearch.current;
    setNotice("");
    try {
      const matches = await searchPlacesApi(keyword);
      if (searchId === lastSearch.current) setCandidates(matches);
    } catch { if (searchId === lastSearch.current) setNotice("장소를 검색하지 못했어요."); }
  };
  const showFolders = async () => {
    setPicker("folder"); setCandidates([]); setFolderId(""); setNotice("");
    try { setFolders(await getFoldersApi()); } catch { setNotice("저장 폴더를 불러오지 못했어요."); }
  };
  const openFolder = async folder => {
    setFolderId(String(folder.id)); setNotice("");
    try {
      const rows = await getFolderPlacesApi(folder.id);
      setCandidates(rows.map(row => row.place || row).filter(row => Number(row.id) > 0));
    } catch { setNotice("폴더의 장소를 불러오지 못했어요."); }
  };
  const add = place => runWrite(async () => {
    await addPlaceToTripApi({ tripId: id, placeId: place.id, day, visitOrder: places.length + 1 });
    setPicker("");
  }, place.name + "을(를) 추가했어요.");
  const persistOrder = (source, target) => {
    if (busy || blocked || source === target) return;
    const sourceIndex = places.findIndex(p => placeKey(p) === source);
    const targetIndex = places.findIndex(p => placeKey(p) === target);
    if (sourceIndex < 0 || targetIndex < 0) return;
    const reordered = places.map(placeKey);
    reordered.splice(sourceIndex, 1);
    reordered.splice(targetIndex, 0, source);
    if (places.some(p => p.isStartPoint) && reordered[0] !== placeKey(places.find(p => p.isStartPoint))) {
      setNotice("시작 장소는 항상 첫 번째여야 해요. 시작 장소를 변경한 다음 순서를 수정해 주세요.");
      return;
    }
    runWrite(async () => {
      await updateTripPlaceOrderApi({ tripId: id, day, tripPlaceIds: reordered, startTime: times.startTime || "09:00" });
      const actual = await getTripPlacesApi(id);
      const currentIds = actual.filter(p => Number(p.day) === day)
        .sort((a, b) => a.visitOrder - b.visitOrder).map(placeKey);
      if (JSON.stringify(currentIds) !== JSON.stringify(reordered)) throw new Error("저장된 순서가 예상과 달라요. 다시 조회해 주세요.");
    }, "방문 순서를 저장했어요.");
  };
  const onDragEnd = ({ active, over }) => {
    if (!over || !active.id.startsWith("edit:") || !over.id.startsWith("edit:")) return;
    persistOrder(active.id.slice(5), over.id.slice(5));
  };
  const saveSchedule = () => {
    if (!selected || (draft.fixed && !/^([01]\\d|2[0-3]):[0-5]\\d$/.test(draft.time))) {
      setNotice("꼭 방문할 시간을 설정할 때는 방문 시각을 입력해 주세요.");
      return;
    }
    const schedule = { fixed: draft.fixed, ...(draft.time ? { arrivalTime: draft.time } : {}) };
    runWrite(() => updateTripPlaceScheduleApi({ tripId: id, day, tripPlaceId: placeKey(selected), schedule }),
      "방문 시간 설정을 저장했어요.");
  };
  if (result.status === "loading") return <main className="v165-page"><p role="status">일정을 불러오는 중...</p></main>;
  if (result.status !== "success" || !current) return <main className="v165-page">
    <p role="alert">{result.error || "일정을 불러올 수 없어요."}</p>
    <button type="button" onClick={() => navigate("/schedule")}>여행 목록으로</button>
  </main>;
  return <main className="v165-page">
    <header className="v165-page-head">
      <button type="button" className="v165-back" onClick={() => navigate(editHref)}>←</button>
      <h1>일정 편집</h1>
    </header>
    <div className="v165-journey"><strong>{result.trip.title}</strong>
      <p>장소와 방문 시간만 정해 주세요. 이동 시간과 체류 시간은 꼼꼼한 최적화에서 조절할 수 있어요.</p>
      <div className="v165-day-tabs" role="group" aria-label="일정 편집 날짜">
        {days.map(item => <button key={item.day} type="button" aria-pressed={day === item.day}
          onClick={() => setDay(item.day)}>{item.label}<small>{item.dateLabel}</small></button>)}
      </div>
    </div>
    <div className="v165-card v165-edit-tip"><strong>효율적인 동선은 NomanGo가 찾아드려요.</strong>
      <p>장소를 먼저 추가하고 예약 시간만 표시해 보세요. 직접 지정한 일정은 최적화 전에도 보존돼요.</p>
    </div>
    <div className="v165-time-fields">
      <label>출발 시간 <small>선택</small><input type="time" value={times.startTime}
        onChange={e => updateDayTime("startTime", e.target.value)}/></label>
      <label>마지막 도착 시간 <small>선택</small><input type="time" value={times.endTime}
        onChange={e => updateDayTime("endTime", e.target.value)}/></label>
    </div>
    <div className="v165-editor-heading"><h2>{day}일차 · {places.length}곳</h2>
      <button type="button" className="v165-small" onClick={() => {
        setPicker(picker === "search" ? "" : "search");setCandidates([]);setNotice("");
      }}>＋ 장소 추가</button>
    </div>
    {picker && <section className="v165-card v165-picker">
      <div className="v165-picker-actions">
        <button type="button" aria-pressed={picker === "search"} onClick={() => {setPicker("search");setCandidates([]);}}>장소 검색</button>
        <button type="button" aria-pressed={picker === "folder"} onClick={showFolders}>저장 폴더</button>
        <button type="button" onClick={() => setPicker("")}>닫기</button>
      </div>
      {picker === "search" ? <form onSubmit={search} className="v165-search">
        <input aria-label="추가할 장소 검색" placeholder="장소 이름 검색" value={keyword}
          onChange={e => setKeyword(e.target.value)}/>
        <button type="submit">검색</button>
      </form> : <div className="v165-folder-list">
        {folders.map(folder => <button key={folder.id} aria-pressed={folderId === String(folder.id)}
          type="button" onClick={() => openFolder(folder)}>{folder.name}</button>)}
      </div>}
      {candidates.map(place => <div className="v165-candidate" key={place.id}>
        <span>{place.name || place.placeName}</span>
        <button type="button" disabled={busy || blocked} onClick={() => add(place)}>추가</button>
      </div>)}
    </section>}
    {places.length ? <DndContext sensors={sensors} collisionDetection={closestCenter} onDragEnd={onDragEnd}>
      <SortableContext items={places.map(p => "edit:" + placeKey(p))} strategy={verticalListSortingStrategy}>
        {places.map(p => <DraggableVisit key={placeKey(p)} place={p}
          open={expanded === placeKey(p)} onOpen={setExpanded} editor={
          <div className="v165-place-editor">
            {!p.isStartPoint && <button type="button" className="v165-small"
              disabled={busy || blocked} onClick={() => runWrite(() =>
                setTripStartPlaceApi({ tripId: id, day, tripPlaceId: placeKey(p) }), "시작 장소를 변경했어요.")}>
              이 장소를 시작점으로 지정
            </button>}
            {p.isStartPoint && <p className="v165-start-note">현재 시작 장소예요.</p>}
            <label className="v165-editline">방문 시각 <input type="time" value={draft.time}
              onChange={e => setDraft(prev => ({ ...prev, time: e.target.value }))}/></label>
            <label className="v165-check"><input type="checkbox" checked={draft.fixed}
              disabled={p.isStartPoint} onChange={e => setDraft(prev => ({ ...prev, fixed: e.target.checked }))}/>
              이 시간에 꼭 방문</label>
            <p>예약·공연처럼 꼭 지켜야 하는 경우에만 선택해 주세요. 일반 방문 시각은 계획 참고용이에요.</p>
            <button type="button" className="v165-small" disabled={busy || blocked}
              onClick={saveSchedule}>방문 시간 저장</button>
            <label className="v165-memo">메모<textarea maxLength={500} value={draft.memo}
              onChange={e => setDraft(prev => ({ ...prev, memo: e.target.value }))}/></label>
            <button type="button" className="v165-small" disabled={busy || blocked}
              onClick={() => runWrite(() => updateTripPlaceMemoApi({
                tripId: id, day, tripPlaceId: placeKey(p), memo: draft.memo,
              }), "메모를 저장했어요.")}>메모 저장</button>
          </div>}/>)}
      </SortableContext>
    </DndContext> : <div className="v165-card v165-empty">아직 등록된 장소가 없어요. ＋ 버튼으로 추가해 주세요.</div>}
    <p className="v165-note">☰로 같은 날짜 안에서 방문 순서를 바꿀 수 있어요. 날짜 이동과 장소 삭제는 서버 API를 추가한 뒤 연결할 예정이에요.</p>
    {notice && <p className="v165-error" role={blocked ? "alert" : "status"}>{notice}</p>}
    {blocked && <button type="button" className="v165-secondary" onClick={refresh}>저장 여부 다시 조회</button>}
    <button type="button" className="v165-primary" onClick={() =>
      navigate("/route-optimize?id=" + encodeURIComponent(id) + "&day=" + day)}>
      경로 최적화
    </button>
  </main>;
}
