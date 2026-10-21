import React, { useState } from "react";
import VisitClockStepper, { stepClock } from "./VisitClockStepper";
import { placeKey } from "./tripOptimizationModel";
import { editOptimizedVisit, moveOptimizedVisit, optimizedStay, optimizedTime } from "./optimizedVisitDraft";
import "./TripOptimizedEditor.css";

export default function TripOptimizedEditor({ day, draft, onSave, onPlaceDetail }) {
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(null);
  const [notice, setNotice] = useState("");
  const selected = day.places.find(p => placeKey(p) === editing);
  const open = place => {
    const id = placeKey(place);
    if (editing === id) { setEditing(null); setForm(null); return; }
    setEditing(id);
    setForm({
      time: optimizedTime(draft, place),
      stay: optimizedStay(draft, place),
      memo: draft.memoOverrides?.[id] ?? place.memo ?? "",
    });
    setNotice("");
  };
  const save = () => {
    if (!selected || !form) return;
    const next = editOptimizedVisit(draft, selected, form);
    if (!next) { setNotice("방문 시각 또는 머무르는 시간을 확인해 주세요."); return; }
    if (!onSave(day.day, next)) { setNotice("최적화안을 저장하지 못했어요. 원본 일정이 변경되었는지 확인해 주세요."); return; }
    setEditing(null); setForm(null); setNotice("최적화한 일정에만 저장했어요.");
  };
  const move = (id, direction) => {
    const next = moveOptimizedVisit(draft, id, direction);
    if (!next) return;
    if (!onSave(day.day, next)) setNotice("순서를 저장하지 못했어요. 원본 일정을 확인해 주세요.");
    else { setEditing(null); setForm(null); setNotice("최적화한 일정의 순서만 변경했어요."); }
  };
  if (!draft || draft.stale) return <div className="v16-optimized-empty" role="status">
    {draft?.stale
      ? "원본 일정이 변경되어 이 최적화안은 편집할 수 없어요. 다시 최적화해 주세요."
      : "이 일차에는 아직 최적화한 일정이 없어요. 경로 최적화에서 먼저 적용해 주세요."}
  </div>;
  return <div className="v16-optimized-editor">
    <p className="v16-optimized-note">이곳에서 변경하면 <strong>최적화한 일정에만 저장</strong>돼요.
      원본 일정은 그대로 유지돼요.</p>
    {draft.manuallyEdited && <p className="v16-optimized-adjusted" role="status">
      직접 변경한 일정이에요. 이동시간과 예약 여유는 다시 최적화하면 확인할 수 있어요.
    </p>}
    {day.places.map((place, index) => {
      const id = placeKey(place);
      const active = editing === id;
      return <article className="v16-optimized-visit" key={id}>
        <div className="v16-optimized-visit-row">
          <span className="v16-detail-sequence" aria-hidden="true">{index + 1}</span>
          <div className="v16-optimized-visit-content">
            <button className="v16-optimized-place-link" type="button"
              onClick={() => onPlaceDetail(place)}>{place.placeName}</button>
            <span className="v16-optimized-meta">
              방문 {optimizedTime(draft, place) || "미정"} · 머무르기 {optimizedStay(draft,place)}분
            </span>
          </div>
          <div className="v16-optimized-move">
            <button type="button" aria-label={place.placeName+" 위로 이동"}
              disabled={index < 2 || index >= day.places.length - 1}
              onClick={() => move(id,-1)}>↑</button>
            <button type="button" aria-label={place.placeName+" 아래로 이동"}
              disabled={index < 1 || index >= day.places.length - 2}
              onClick={() => move(id,1)}>↓</button>
          </div>
          <button className="v16-optimized-visit-edit" type="button"
            aria-expanded={active} aria-label={place.placeName+" 최적화 방문 정보 수정"}
            onClick={() => open(place)}>{active ? "닫기" : "수정"}</button>
        </div>
        {active && form && <div className="v16-optimized-form">
          <strong>최적화한 일정의 방문 정보</strong>
          <label className="v16-optimized-form-label">방문 시각</label>
          <VisitClockStepper value={form.time} onStep={(part,dir)=>setForm(old=>({
            ...old,time:stepClock(old.time,part,dir),
          }))}/>
          <button type="button" className="v16-optimized-clear"
            onClick={()=>setForm(old=>({...old,time:""}))}>시간 지우기</button>
          <label className="v16-optimized-form-label" htmlFor={"v16-optimized-stay-"+id}>
            머무르기 (분)
          </label>
          <input id={"v16-optimized-stay-"+id} type="number" inputMode="numeric"
            aria-label="최적화 머무르기 (분)" min="0" max="1440" step="1" value={form.stay}
            onChange={event=>setForm(old=>({...old,stay:event.target.value}))}/>
          <div className="v16-optimized-presets" role="group" aria-label="최적화 머무르기 빠른 선택">
            {[30,60,90,120].map(minutes=><button type="button" key={minutes}
              aria-pressed={Number(form.stay)===minutes}
              onClick={()=>setForm(old=>({...old,stay:minutes}))}>{minutes}분</button>)}
          </div>
          <label className="v16-optimized-form-label" htmlFor={"v16-optimized-memo-"+id}>메모</label>
          <textarea id={"v16-optimized-memo-"+id} aria-label="최적화 일정 메모"
            maxLength={500} rows={2} value={form.memo}
            onChange={event=>setForm(old=>({...old,memo:event.target.value}))}/>
          <div className="v16-optimized-actions">
            <button type="button" onClick={()=>{setEditing(null);setForm(null);}}>취소</button>
            <button type="button" onClick={save}>저장</button>
          </div>
        </div>}
      </article>;
    })}
    {notice && <p className="v16-optimized-feedback" role="status">{notice}</p>}
  </div>;
}
