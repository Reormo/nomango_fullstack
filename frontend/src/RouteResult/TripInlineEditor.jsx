import React, { useEffect, useRef, useState } from "react";
import { DndContext, KeyboardSensor, PointerSensor, closestCenter, useSensor, useSensors } from "@dnd-kit/core";
import { SortableContext, arrayMove, useSortable, verticalListSortingStrategy } from "@dnd-kit/sortable";
import { CSS } from "@dnd-kit/utilities";
import { createPortal } from "react-dom";
import { getTripPlacesApi, deleteTripDayPlacesApi, updateTripPlaceManualOrderApi,
  updateTripPlaceMemoApi, updateTripPlaceScheduleApi } from "../api/tripApi";
import { uncertainMutation } from "../utils/useMutationTask";
import { placeKey } from "./tripOptimizationModel";
import "./TripInlineEditor.css";

const timeLabel = raw => String(raw || "").slice(0, 5);
const addMinutes = (value, amount) => {
  const match = /^(\d{2}):(\d{2})$/.exec(value || "");
  if (!match) return addMinutes("00:00", amount);
  const total = (Number(match[1]) * 60 + Number(match[2]) + amount + 1440) % 1440;
  return String(Math.floor(total / 60)).padStart(2, "0") + ":" +
    String(total % 60).padStart(2, "0");
};
const initialDraft = p => ({ time: timeLabel(p?.arrivalTime), fixed: Boolean(p?.isFixed), memo: p?.memo || "" });


/* Custom three-segment clock with hold-to-repeat and keyboard arrow input. */
const stepClock = (value, part, direction) => {
  if (!/^([01][0-9]|2[0-3]):[0-5][0-9]$/.test(value || "")) {
    // First period/hour press: 12 AM; first minute-down: 12:01 AM.
    return part === "minute" ? "00:01" : "00:00";
  }
  if (part === "period") return addMinutes(value, 720);
  // Up moves to the preceding hour: 12 AM -> 11 PM on the next press.
  if (part === "hour") return addMinutes(value, direction === "up" ? -60 : 60);
  return addMinutes(value, direction === "up" ? -1 : 1);
};
function ClockSegment({ part, label, display, valueNow, max, disabled, onStep }) {
  const holdTimeout = useRef(null);
  const holdInterval = useRef(null);
  const longHeld = useRef(false);
  const latestStep = useRef(onStep);
  latestStep.current = onStep;
  const stop = () => {
    clearTimeout(holdTimeout.current);
    clearInterval(holdInterval.current);
    holdTimeout.current = null;
    holdInterval.current = null;
  };
  useEffect(() => () => {
    clearTimeout(holdTimeout.current);
    clearInterval(holdInterval.current);
  }, []);
  const start = direction => {
    if (holdTimeout.current || holdInterval.current) return;
    stop();
    longHeld.current = false;
    holdTimeout.current = setTimeout(() => {
      longHeld.current = true;
      latestStep.current(part, direction);
      holdInterval.current = setInterval(() => latestStep.current(part, direction), 105);
    }, 480);
  };
  const arrow = direction => <button type="button" className={"v16-inline-clock-arrow is-" + direction}
    disabled={disabled} aria-label={label + (direction === "up" ? " 위 화살표" : " 아래 화살표")}
    onPointerDown={event => {
      if (event.pointerType === "mouse" && event.button != null && event.button !== 0) return;
      start(direction);
    }}
    onPointerUp={stop} onPointerCancel={stop} onPointerLeave={stop}
    onMouseDown={event => { if (event.button === 0) start(direction); }}
    onMouseUp={stop} onMouseLeave={stop}
    onTouchStart={() => start(direction)} onTouchEnd={stop} onTouchCancel={stop}
    onClick={() => {
      if (longHeld.current) { longHeld.current = false; return; }
      latestStep.current(part, direction);
    }}>
    {direction === "up" ? "▴" : "▾"}
  </button>;
  return <span className={"v16-inline-clock-segment is-" + part}>
    {arrow("up")}
    <span className="v16-inline-clock-value" role="spinbutton" tabIndex={disabled ? -1 : 0}
      aria-label={label} aria-valuemin={0} aria-valuemax={max} aria-valuenow={valueNow}
      aria-valuetext={display === "--" ? "미정" : display} aria-disabled={disabled}
      onKeyDown={event => {
        if (disabled) return;
        if (event.key === "ArrowUp" || event.key === "ArrowDown") {
          event.preventDefault();
          onStep(part, event.key === "ArrowUp" ? "up" : "down");
        }
      }}>{display}</span>
    {arrow("down")}
  </span>;
}
function VisitClockStepper({ value, disabled, onStep }) {
  const valid = /^([01][0-9]|2[0-3]):[0-5][0-9]$/.test(value || "");
  const hour = valid ? Number(value.slice(0, 2)) : 0;
  const minute = valid ? Number(value.slice(3)) : 0;
  const step = (part, direction) => onStep(part, direction);
  return <div className="v16-inline-clock-stepper" role="group" aria-label="방문 시각">
    <ClockSegment part="period" label="오전 오후" display={valid ? (hour < 12 ? "오전" : "오후") : "--"}
      valueNow={valid ? (hour < 12 ? 0 : 1) : undefined} max={1} disabled={disabled} onStep={step}/>
    <ClockSegment part="hour" label="시" display={valid ? String(hour % 12 || 12).padStart(2,"0") : "--"}
      valueNow={valid ? (hour % 12 || 12) : undefined} max={12} disabled={disabled} onStep={step}/>
    <span className="v16-inline-clock-colon" aria-hidden="true">:</span>
    <ClockSegment part="minute" label="분" display={valid ? String(minute).padStart(2,"0") : "--"}
      valueNow={valid ? minute : undefined} max={59} disabled={disabled} onStep={step}/>
  </div>;
}

function SortableVisit({ place, index, open, onToggle, onPlaceDetail, children, disabled, deleteMode, checked, onSelect, selectionDisabled }) {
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
      <span className="v16-inline-position">
        <span className="v16-detail-sequence">{index + 1}</span>
        {place.isStartPoint && <span className="v16-inline-start">시작</span>}
      </span>
      <div className="v16-inline-visit-content">
        <button type="button" className="v16-inline-place-link" disabled={!place.placeId}
          onClick={() => onPlaceDetail(place)} aria-label={place.placeName + " 장소 상세 보기"}>
          {place.placeName}
          {place.placeId && <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true"><path d="m9 5 7 7-7 7"/></svg>}
        </button>
        <div className="v16-inline-place-meta">
          {place.isFixed && <span className="v16-inline-fixed">시간 고정</span>}
          {place.arrivalTime && <time>{timeLabel(place.arrivalTime)}</time>}
        </div>
        {place.memo && !open && <p className="v16-detail-memo">{place.memo}</p>}
      </div>
      {deleteMode ? <button type="button" className={"v16-inline-select" + (checked ? " is-selected" : "")}
        aria-label={place.placeName + (checked ? " 삭제 선택 해제" : " 삭제 선택")}
        aria-pressed={checked} disabled={selectionDisabled} onClick={() => onSelect(placeKey(place))}>
        {checked ? "✓" : ""}
      </button> : <button type="button" className={"v16-inline-edit-trigger" + (open ? " is-open" : "")}
        aria-label={place.placeName + (open ? " 수정 닫기" : " 방문 정보 수정")} aria-expanded={open}
        onClick={() => onToggle(placeKey(place))} title={open ? "수정 닫기" : "방문 정보 수정"}>
        <svg viewBox="0 0 24 24" width="18" height="18" stroke="currentColor" fill="none" strokeWidth="1.8" aria-hidden="true">
          {open ? <path d="M6 6l12 12M18 6 6 18"/> :
            <path d="M12 20h9M16.5 3.5l4 4L9 19H5v-4z"/>}
        </svg>
      </button>
      }
    </div>
    {open && !deleteMode && children}
  </article>;
}

export default function TripInlineEditor({
  tripId, day, onRefresh, onPlaceDetail, onAddPlaces, autoOpenFirst = false,
  deleteMode = false, onFinishDelete = () => {},
  externalDeleteSelection = null, onExternalDeleteSelection = null, externalDeleteBusy = false,
}) {
  const [editing, setEditing] = useState(null);
  const [draft, setDraft] = useState(initialDraft(null));
  const [busy, setBusy] = useState(false);
  const [blocked, setBlocked] = useState(false);
  const [notice, setNotice] = useState("");
  const [orderDraft, setOrderDraft] = useState(null);
  const [deleteSelected, setDeleteSelected] = useState([]);
  const [confirmDelete, setConfirmDelete] = useState(false);
  const openedFirst = useRef(null);
  const mutationLock = useRef(false);
  const places = day.places;
  const controlledDelete = Array.isArray(externalDeleteSelection) && typeof onExternalDeleteSelection === "function";
  const activeDeleteSelection = controlledDelete ? externalDeleteSelection : deleteSelected;
  const ordered = orderDraft && orderDraft.length === places.length &&
    orderDraft.every(id => places.some(p => placeKey(p) === id))
    ? orderDraft.map(id => places.find(p => placeKey(p) === id)) : places;
  const selected = places.find(p => placeKey(p) === editing);
  const sensors = useSensors(useSensor(PointerSensor, { activationConstraint: { distance: 6 } }),
    useSensor(KeyboardSensor));

  useEffect(() => {
    // Keep local drag preview until the server emits the new canonical order.
    setOrderDraft(null);
  }, [places.map(p => placeKey(p) + ":" + p.visitOrder).join("|")]);

  useEffect(() => {
    if (autoOpenFirst && !deleteMode && places.length && openedFirst.current === null) {
      const first = places[0];
      const id = placeKey(first);
      setEditing(id);
      setDraft(initialDraft(first));
      openedFirst.current = id;
    }
  }, [autoOpenFirst, deleteMode, places]);
  useEffect(() => {
    setDeleteSelected([]);
    setConfirmDelete(false);
    if (deleteMode) setEditing(null);
  }, [deleteMode]);
  const toggleDeleteSelection = id => {
    if (busy || blocked || !deleteMode) return;
    setDeleteSelected(current => current.includes(id)
      ? current.filter(item => item !== id) : [...current, id]);
  };
  const deleteSelectedPlaces = () => {
    if (!deleteMode || !deleteSelected.length || busy || blocked) return;
    const ids = deleteSelected.map(Number);
    setConfirmDelete(false);
    void execute(async () => {
      const remaining = await deleteTripDayPlacesApi({ tripId, day: day.day, tripPlaceIds: ids });
      if (remaining.some(p => ids.includes(Number(p.tripPlaceId)))) {
        throw new Error("삭제 응답을 확인하지 못했어요.");
      }
    }, "선택한 장소를 삭제했어요.").then(success => {
      if (success) {
        setDeleteSelected([]);
        setOrderDraft(null);
        onFinishDelete();
      }
    });
  };
  const toggleEdit = id => {
    if (busy || blocked || deleteMode) return;
    if (editing === id) { setEditing(null); return; }
    const entry = places.find(p => placeKey(p) === id);
    setDraft(initialDraft(entry));
    setEditing(id);
    setNotice("");
  };
  const execute = async (operation, success, { keepEditor = false } = {}) => {
    if (mutationLock.current || blocked) return false;
    mutationLock.current = true; setBusy(true); setNotice("");
    let wrote = false;
    try {
      await operation();
      wrote = true;
      await onRefresh();
      if (!keepEditor) setEditing(null);
      setNotice(success);
      return true;
    } catch (error) {
      if (wrote || uncertainMutation(error)) {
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
    const changedTime = draft.time !== timeLabel(selected.arrivalTime);
    const changedSchedule = draft.fixed !== Boolean(selected.isFixed) || changedTime;
    const changedMemo = draft.memo !== (selected.memo || "");
    if (!changedSchedule && !changedMemo) { setEditing(null); return; }
    const visitId = placeKey(selected);
    void execute(async () => {
      if (changedSchedule) await updateTripPlaceScheduleApi({
        tripId, day: day.day, tripPlaceId: visitId,
        schedule: { fixed: draft.fixed, ...(draft.time ?
          { arrivalTime: draft.time } : { clearArrivalTime: true }),
          reorderByVisitTime: changedTime },
      });
      if (changedMemo) await updateTripPlaceMemoApi({
        tripId, day: day.day, tripPlaceId: visitId, memo: draft.memo,
      });
    }, "방문 정보를 저장했어요.");
  };
  const moveVisit = (source, target) => {
    if (busy || blocked || deleteMode || source === target) return;
    const ids = ordered.map(placeKey);
    const from = ids.indexOf(source), to = ids.indexOf(target);
    if (from < 0 || to < 0) return;
    const reordered = arrayMove(ids, from, to);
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
              onPlaceDetail={onPlaceDetail} disabled={busy || blocked || deleteMode || externalDeleteBusy}
              deleteMode={deleteMode} checked={activeDeleteSelection.includes(placeKey(place))}
              selectionDisabled={busy || blocked || externalDeleteBusy}
              onSelect={controlledDelete ? onExternalDeleteSelection : toggleDeleteSelection}>
              <div className="v16-inline-panel">
<div className="v16-inline-fields">
                  <div className="v16-inline-time-group">
                    <span className="v16-inline-clock-label">방문 시각</span>
                    <VisitClockStepper value={draft.time} disabled={busy || blocked}
                      onStep={(part, direction) => setDraft(d => ({
                        ...d, time: stepClock(d.time, part, direction),
                      }))}/>
                    <div className="v16-inline-time-quick">
                      {[
                        ["-1시간", -60], ["-30분", -30], ["+30분", 30], ["+1시간", 60],
                      ].map(([label, amount]) => <button key={label} type="button"
                        disabled={busy || blocked} onClick={() =>
                          setDraft(d => ({ ...d, time:addMinutes(d.time, amount) }))}>{label}</button>)}
                      <button type="button" className="v16-inline-time-clear"
                        disabled={busy || blocked || !draft.time} onClick={() =>
                          setDraft(d => ({ ...d, time:"", fixed:false }))}>시간 지우기</button>
                    </div>
                  </div>
                  <div className="v16-inline-fixed-setting">
                    <label className="v16-inline-check">
                      <input type="checkbox" aria-label="이 시간에 꼭 방문" checked={draft.fixed}
                        disabled={busy || blocked}
                        onChange={event => setDraft(d => ({ ...d, fixed:event.target.checked }))}/>
                      <span>이 시간에 꼭 방문</span>
                    </label>
                    <span className="v16-inline-help-wrap">
                      <button type="button" aria-label="고정 방문 시간 설명" className="v16-inline-help-trigger"
                        aria-describedby={"v16-fixed-help-" + placeKey(place)}>?</button>
                      <span id={"v16-fixed-help-" + placeKey(place)} className="v16-inline-help-tooltip"
                        role="tooltip">이 시간에 꼭 방문을 체크하면 꼼꼼한 최적화에서 예약 시각을 고려해 경로를 정하는 데 도움이 돼요! 시작 장소도 고정할 수 있어요.</span>
                    </span>
                  </div>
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
      <button type="button" onClick={onAddPlaces}>장소 추가하기</button></div>}
    {notice && <p className="v16-inline-notice" role={blocked ? "alert" : "status"}>{notice}</p>}
    {blocked && <button type="button" className="v16-inline-refresh" onClick={() => {
      setBlocked(false); setOrderDraft(null); setNotice(""); void onRefresh();
    }}>일정 다시 조회</button>}
    <button type="button" className="v16-inline-add-bottom" disabled={busy || blocked || deleteMode}
      onClick={onAddPlaces}>＋ 장소 추가</button>
    {!controlledDelete && createPortal(<div className={"v16-inline-floating-delete" + (
      deleteMode && deleteSelected.length > 0 ? " is-visible" : "")}
      role="region" aria-label={day.day + "일차 선택한 장소 삭제"}
      aria-hidden={!(deleteMode && deleteSelected.length)} inert={!(deleteMode && deleteSelected.length)}>
      <button type="button" disabled={busy || blocked || !deleteSelected.length}
        aria-label={"선택한 장소 " + deleteSelected.length + "개 삭제하기"}
        onClick={() => setConfirmDelete(true)}>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"
          width="19" height="19" aria-hidden="true"><path d="M3 6h18M8 6V4h8v2M6 6l1 14h10l1-14"/></svg>
        삭제하기 <strong>{deleteSelected.length}</strong>
      </button>
    </div>, document.body)}
    {!controlledDelete && confirmDelete && createPortal(<div className="v16-inline-delete-overlay">
      <div className="v16-inline-delete-dialog" role="alertdialog" aria-modal="true"
        aria-label="선택한 일정 장소 삭제 확인" aria-describedby="v16-inline-delete-message">
        <strong>선택한 장소를 삭제할까요?</strong>
        <p id="v16-inline-delete-message">{day.day}일차에서 {deleteSelected.length}개 장소가 삭제됩니다. 장소 자체나 저장 폴더의 데이터는 삭제되지 않아요.</p>
        <div>
          <button type="button" autoFocus onClick={() => setConfirmDelete(false)}>취소</button>
          <button type="button" onClick={deleteSelectedPlaces}>삭제 확인</button>
        </div>
      </div>
    </div>, document.body)}
  </div>;
}
