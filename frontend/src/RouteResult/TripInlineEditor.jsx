import React, { useEffect, useRef, useState } from "react";
import { DndContext, KeyboardSensor, PointerSensor, closestCenter, useSensor, useSensors } from "@dnd-kit/core";
import { SortableContext, arrayMove, useSortable, verticalListSortingStrategy } from "@dnd-kit/sortable";
import { CSS } from "@dnd-kit/utilities";
import { addPlaceToTripApi, getTripPlacesApi, updateTripPlaceManualOrderApi,
  updateTripPlaceMemoApi, updateTripPlaceScheduleApi } from "../api/tripApi";
import { searchPlacesApi, getFoldersApi, getFolderPlacesApi } from "../api/placeApi";
import { uncertainMutation } from "../utils/useMutationTask";
import { placeKey } from "./tripOptimizationModel";
import "./TripInlineEditor.css";

const timeLabel = raw => String(raw || "").slice(0, 5);
const initialDraft = p => ({ time: timeLabel(p?.arrivalTime), fixed: Boolean(p?.isFixed), memo: p?.memo || "" });

function SortableVisit({ place, index, open, onToggle, onPlaceDetail, children, disabled }) {
  const { attributes, listeners, setNodeRef, transform, transition, isDragging } = useSortable({
    id: "edit:" + placeKey(place), disabled,
  });
  return <article ref={setNodeRef} className={"v16-inline-visit" + (isDragging ? " is-dragging" : "")}
    style={{ transform: CSS.Transform.toString(transform), transition }}>
    <div className="v16-inline-visit-row">
      <button type="button" className="v16-inline-grip" disabled={disabled}
        aria-label={place.placeName + " 순서 이동"} {...attributes} {...listeners} title="드래그하여 방문 순서 이동">
        <svg viewBox="0 0 20 20" width="19" height="19" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true"><path d="M4 6h12M4 10h12M4 14h12"/></svg>
      </button>
      <span className="v16-detail-sequence">{index + 1}</span>
      <div className="v16-inline-visit-content">
        <button type="button" className="v16-inline-place-link" disabled={!place.placeId}
          onClick={() => onPlaceDetail(place)} aria-label={place.placeName + " 장소 상세 보기"}>
          {place.placeName}
          {place.placeId && <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true"><path d="m9 5 7 7-7 7"/></svg>}
        </button>
        <div className="v16-inline-place-meta">
          {place.isStartPoint && <span className="v16-inline-start">시작</span>}
          {place.isFixed && <span className="v16-inline-fixed">시간 고정</span>}
          {place.arrivalTime && <time>{timeLabel(place.arrivalTime)}</time>}
        </div>
        {place.memo && !open && <p className="v16-detail-memo">{place.memo}</p>}
      </div>
      <button type="button" className={"v16-inline-edit-trigger" + (open ? " is-open" : "")}
        aria-label={place.placeName + " 방문 정보 수정"} aria-expanded={open}
        onClick={() => onToggle(placeKey(place))} title="방문 정보 수정">
        <svg viewBox="0 0 24 24" width="18" height="18" stroke="currentColor" fill="none" strokeWidth="1.8" aria-hidden="true">
          <path d="M12 20h9M16.5 3.5l4 4L9 19H5v-4z"/></svg>
      </button>
    </div>
    {open && children}
  </article>;
}

export default function TripInlineEditor({ tripId, day, onRefresh, onPlaceDetail, requestAdd = false }) {
  const [editing, setEditing] = useState(null);
  const [draft, setDraft] = useState(initialDraft(null));
  const [picker, setPicker] = useState(requestAdd ? "search" : "");
  const [keyword, setKeyword] = useState("");
  const [candidates, setCandidates] = useState([]);
  const [folders, setFolders] = useState([]);
  const [folderId, setFolderId] = useState("");
  const [busy, setBusy] = useState(false);
  const [blocked, setBlocked] = useState(false);
  const [notice, setNotice] = useState("");
  const [orderDraft, setOrderDraft] = useState(null);
  const mutationLock = useRef(false);
  const searchGeneration = useRef(0);
  const places = day.places;
  const ordered = orderDraft && orderDraft.length === places.length &&
    orderDraft.every(id => places.some(p => placeKey(p) === id))
    ? orderDraft.map(id => places.find(p => placeKey(p) === id)) : places;
  const selected = places.find(p => placeKey(p) === editing);
  const sensors = useSensors(useSensor(PointerSensor, { activationConstraint: { distance: 6 } }),
    useSensor(KeyboardSensor));

  useEffect(() => {
    if (requestAdd) setPicker("search");
  }, [requestAdd]);
  useEffect(() => {
    // Keep local drag preview until the server emits the new canonical order.
    setOrderDraft(null);
  }, [places.map(p => placeKey(p) + ":" + p.visitOrder).join("|")]);

  const toggleEdit = id => {
    if (busy || blocked) return;
    if (editing === id) { setEditing(null); return; }
    const entry = places.find(p => placeKey(p) === id);
    setDraft(initialDraft(entry));
    setEditing(id);
    setPicker("");
    setNotice("");
  };
  const execute = async (operation, success, { keepEditor = false } = {}) => {
    if (mutationLock.current || blocked) return false;
    mutationLock.current = true; setBusy(true); setNotice("");
    try {
      await operation();
      await onRefresh();
      if (!keepEditor) setEditing(null);
      setNotice(success);
      return true;
    } catch (error) {
      if (uncertainMutation(error)) {
        setBlocked(true);
        setNotice("저장 결과를 확인하지 못했어요. 중복 실행하지 않고 다시 조회해 주세요.");
      } else setNotice(error?.message || "저장할 수 없어요. 다시 시도해 주세요.");
      return false;
    } finally {
      mutationLock.current = false; setBusy(false);
    }
  };
  const saveVisit = () => {
    if (!selected) return;
    if (draft.fixed && !/^(?:[01]\d|2[0-3]):[0-5]\d$/.test(draft.time)) {
      setNotice("예약 시간으로 고정하려면 방문 시각을 입력해 주세요."); return;
    }
    const changedSchedule = draft.fixed !== Boolean(selected.isFixed) ||
      (draft.time !== "" && draft.time !== timeLabel(selected.arrivalTime));
    const changedMemo = draft.memo !== (selected.memo || "");
    if (!changedSchedule && !changedMemo) { setEditing(null); return; }
    const visitId = placeKey(selected);
    void execute(async () => {
      if (changedSchedule) await updateTripPlaceScheduleApi({
        tripId, day: day.day, tripPlaceId: visitId,
        schedule: { fixed: draft.fixed, ...(draft.time ? { arrivalTime: draft.time } : {}) },
      });
      if (changedMemo) await updateTripPlaceMemoApi({
        tripId, day: day.day, tripPlaceId: visitId, memo: draft.memo,
      });
    }, "방문 정보를 저장했어요.");
  };
  const moveVisit = (source, target) => {
    if (busy || blocked || source === target) return;
    const ids = ordered.map(placeKey);
    const from = ids.indexOf(source), to = ids.indexOf(target);
    if (from < 0 || to < 0) return;
    const reordered = arrayMove(ids, from, to);
    if (reordered[0] !== ids[0] && places.find(p => placeKey(p) === reordered[0])?.isFixed) {
      setNotice("예약 시간이 고정된 장소는 하루의 시작점으로 옮길 수 없어요."); return;
    }
    setOrderDraft(reordered);
    void execute(async () => {
      await updateTripPlaceManualOrderApi({ tripId, day: day.day, tripPlaceIds: reordered });
      const server = await getTripPlacesApi(tripId);
      const result = server.filter(p => Number(p.day) === day.day)
        .sort((a, b) => a.visitOrder - b.visitOrder).map(placeKey);
      if (JSON.stringify(result) !== JSON.stringify(reordered)) {
        throw new Error("저장된 순서를 다시 확인해 주세요.");
      }
    }, "방문 순서를 변경했어요.", { keepEditor: true }).then(success => {
      if (!success) setOrderDraft(null);
    });
  };
  const search = async event => {
    event?.preventDefault();
    if (!keyword.trim()) return;
    const current = ++searchGeneration.current;
    try {
      const rows = await searchPlacesApi(keyword);
      if (current === searchGeneration.current) { setCandidates(rows); setNotice(""); }
    } catch { if (current === searchGeneration.current) setNotice("장소 검색에 실패했어요."); }
  };
  const showFolders = async () => {
    ++searchGeneration.current;
    setPicker("folder"); setCandidates([]); setFolderId("");
    try { setFolders(await getFoldersApi()); }
    catch { setNotice("저장 폴더를 불러오지 못했어요."); }
  };
  const loadFolder = async folder => {
    const current = ++searchGeneration.current;
    setFolderId(String(folder.id));
    try {
      const rows = await getFolderPlacesApi(folder.id);
      if (current === searchGeneration.current) setCandidates(rows.map(r => r.place || r).filter(r => Number(r.id) > 0));
    } catch { if (current === searchGeneration.current) setNotice("폴더 장소를 불러오지 못했어요."); }
  };
  const addPlace = item => {
    void execute(async () => {
      await addPlaceToTripApi({ tripId, day: day.day, placeId: item.id,
        visitOrder: places.length + 1 });
    }, (item.name || item.placeName) + "을(를) 추가했어요.").then(success => {
      if (success) { setPicker(""); setCandidates([]); }
    });
  };
  const openPicker = () => {
    if (busy || blocked) return;
    ++searchGeneration.current;
    setPicker(picker ? "" : "search");
    setEditing(null); setCandidates([]); setNotice("");
  };

  return <div className="v16-inline-editor">
    <DndContext sensors={sensors} collisionDetection={closestCenter}
      onDragEnd={({ active, over }) => {
        if (active?.id?.startsWith("edit:") && over?.id?.startsWith("edit:")) {
          moveVisit(active.id.slice(5), over.id.slice(5));
        }
      }}>
      <SortableContext items={ordered.map(p => "edit:" + placeKey(p))} strategy={verticalListSortingStrategy}>
        <div className="v16-detail-timeline v16-inline-timeline">
          {ordered.map((place, index) =>
            <SortableVisit key={placeKey(place)} place={place} index={index}
              open={editing === placeKey(place)} onToggle={toggleEdit}
              onPlaceDetail={onPlaceDetail} disabled={busy || blocked}>
              <div className="v16-inline-panel">
                <div className="v16-inline-panel-head">
                  <strong>방문 정보</strong>
                  <button type="button" onClick={() => setEditing(null)} aria-label="방문 정보 닫기">×</button>
                </div>
                <div className="v16-inline-fields">
                  <label className="v16-inline-clock-field">방문 시각
                    <input type="time" value={draft.time} disabled={busy || blocked}
                      onChange={event => setDraft(d => ({ ...d, time: event.target.value }))}/>
                  </label>
                  <label className="v16-inline-check">
                    <input type="checkbox" aria-label="이 시간에 꼭 방문" checked={draft.fixed} disabled={busy || blocked || place.isStartPoint}
                      onChange={event => setDraft(d => ({ ...d, fixed: event.target.checked }))}/>
                    <span>이 시간에 꼭 방문<small>예약·공연일 때만 선택</small></span>
                  </label>
                </div>
                <label className="v16-inline-memo-field">메모
                  <textarea rows={2} maxLength={500} value={draft.memo} disabled={busy || blocked}
                    placeholder="간단한 메모 (선택)" onChange={event => setDraft(d => ({ ...d, memo: event.target.value }))}/>
                </label>
                <div className="v16-inline-panel-actions">
                  <button type="button" disabled={busy || blocked} onClick={() => setEditing(null)}>취소</button>
                  <button type="button" disabled={busy || blocked} onClick={saveVisit}>{busy ? "저장 중" : "저장"}</button>
                </div>
              </div>
            </SortableVisit>)}
        </div>
      </SortableContext>
    </DndContext>
    {!places.length && <div className="v16-detail-empty"><strong>아직 추가된 장소가 없어요.</strong>
      <button type="button" onClick={openPicker}>장소 추가하기</button></div>}
    {picker && <div className="v16-inline-add-panel">
      <div className="v16-inline-add-tabs" role="group" aria-label="장소 추가 방식">
        <button type="button" aria-pressed={picker === "search"} onClick={() => {
          setPicker("search"); setCandidates([]); }}>장소 검색</button>
        <button type="button" aria-pressed={picker === "folder"} onClick={showFolders}>저장 폴더</button>
        <button type="button" onClick={openPicker} aria-label="장소 추가 닫기">×</button>
      </div>
      {picker === "search" ? <form className="v16-inline-search" onSubmit={search}>
        <input type="search" value={keyword} maxLength={100} aria-label="추가할 장소 검색"
          placeholder="장소 이름 검색" onChange={event => setKeyword(event.target.value)}/>
        <button type="submit">검색</button>
      </form> : <div className="v16-inline-folder">
        {folders.map(folder => <button type="button" key={folder.id}
          aria-pressed={folderId === String(folder.id)} onClick={() => loadFolder(folder)}>
          {folder.name}</button>)}
      </div>}
      <div className="v16-inline-search-results">
        {candidates.map(item => <div className="v16-inline-search-result" key={item.id}>
          <span>{item.name || item.placeName}</span>
          <button type="button" disabled={busy || blocked}
            onClick={() => addPlace(item)}>추가</button>
        </div>)}
      </div>
    </div>}
    {notice && <p className="v16-inline-notice" role={blocked ? "alert" : "status"}>{notice}</p>}
    {blocked && <button type="button" className="v16-inline-refresh" onClick={() => {
      setBlocked(false); setOrderDraft(null); setNotice(""); void onRefresh();
    }}>일정 다시 조회</button>}
    <button type="button" className="v16-inline-add-bottom" disabled={busy || blocked}
      onClick={openPicker}>＋ 장소 추가</button>
  </div>;
}
