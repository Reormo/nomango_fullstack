import React, { useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import useSessionKey from "../utils/useSessionKey";
import { dateKey, inclusiveDays, readDateDraft, saveDateDraft } from "./tripCreationDraft";
import "./TripDatePage.css";

const WEEKDAYS = ["일","월","화","수","목","금","토"];
export function makeMonthCells(year,month) {
  const first = new Date(year,month,1);
  const lastDay = new Date(year,month+1,0).getDate();
  return [...Array(first.getDay()).fill(null),
    ...Array.from({length:lastDay},(_,i)=>dateKey(new Date(year,month,i+1)))];
}

export default function TripDatePage() {
  const navigate = useNavigate();
  const account = useSessionKey();
  const [saved] = useState(() => readDateDraft(account));
  const [startDate,setStartDate] = useState(saved?.startDate || "");
  const [endDate,setEndDate] = useState(saved?.endDate || "");
  const [month,setMonth] = useState(() => {
    const date = startDate ? new Date(startDate + "T00:00:00") : new Date();
    return new Date(date.getFullYear(),date.getMonth(),1);
  });
  const [error,setError] = useState("");
  const cells = useMemo(()=>makeMonthCells(month.getFullYear(),month.getMonth()),[month]);
  const days = inclusiveDays(startDate,endDate);
  const choose = key => {
    setError("");
    if (!startDate || endDate || key < startDate) {
      setStartDate(key);setEndDate("");
    } else { setEndDate(key); }
  };
  const next = () => {
    if (!days) return;
    if (!saveDateDraft(account,{startDate,endDate})) {
      setError("선택한 날짜를 보관하지 못했어요. 브라우저 저장 공간을 확인해 주세요.");
      return;
    }
    navigate("/route-create/region");
  };
  const changeMonth = offset => setMonth(previous =>
    new Date(previous.getFullYear(),previous.getMonth()+offset,1));
  return <main className="v16-create-page">
    <header className="v16-create-heading">
      <p>NEW TRIP</p>
      <h1>언제 떠날까요?</h1>
    </header>
    <section className="v16-date-calendar" aria-label="여행 날짜 선택">
      <div className="v16-date-month">
        <button type="button" onClick={()=>changeMonth(-1)} aria-label="이전 달">‹</button>
        <h2>{month.getFullYear()}년 {month.getMonth()+1}월</h2>
        <button type="button" onClick={()=>changeMonth(1)} aria-label="다음 달">›</button>
      </div>
      <div className="v16-date-grid">
        {WEEKDAYS.map(day=><span key={day} className="v16-date-weekday">{day}</span>)}
        {cells.map((key,i)=>key ? <button type="button" key={key}
          aria-label={key} aria-pressed={key === startDate || key === endDate}
          className={["v16-date-day",key >= startDate && endDate && key <= endDate && "is-range",
            key === startDate && "is-start",key === endDate && "is-end"].filter(Boolean).join(" ")}
          onClick={()=>choose(key)}>{Number(key.slice(-2))}</button>
          : <span key={"blank-"+i} />)}
      </div>
    </section>
    {startDate && <div className="v16-date-period" role="status">
      <span>{startDate.replace(/-/g,".")} {endDate ? "— "+endDate.replace(/-/g,".") : "— 종료일 선택"}</span>
      {days > 0 && <strong>{days-1}박 {days}일</strong>}
    </div>}
    {error && <p className="v16-date-error" role="alert">{error}</p>}
    <div className="v16-date-actions">
      <button type="button" disabled={!days} onClick={next}>다음 <span aria-hidden="true">→</span></button>
    </div>
  </main>;
}
