import React from "react";
import { Link, useNavigate } from "react-router-dom";
import useReadQuery from "../utils/useReadQuery";
import useSessionKey from "../utils/useSessionKey";
import { getAuthSnapshot } from "../utils/authState";
import { getTripsApi } from "../api/tripApi";
import "./MyPage.css";

export const getPastTrips = (trips, today = new Date()) => {
  const todayKey = [today.getFullYear(), String(today.getMonth()+1).padStart(2,"0"), String(today.getDate()).padStart(2,"0")].join("-");
  return trips.filter(trip => /^\d{4}-\d{2}-\d{2}$/.test(trip.endDate || "") && trip.endDate < todayKey)
    .sort((a,b) => b.endDate.localeCompare(a.endDate) || Number(b.id)-Number(a.id));
};

export default function PastTrips() {
  const navigate = useNavigate();
  const account = useSessionKey();
  const query = useReadQuery(account + ":past-trips",
    signal => getTripsApi({ signal }), account !== "anonymous",
    () => getAuthSnapshot().accountKey === account);
  const trips = query.data ? getPastTrips(query.data) : null;
  return <main className="mypage-v14 mypage-v14-subpage">
    <header className="mypage-v14-pagehead">
      <Link to="/mypage" aria-label="마이페이지로 돌아가기">‹</Link><h1>지난 여행</h1>
    </header>
    <p className="mypage-v14-past-intro">지난 여행 일정을 다시 꺼내 보세요.</p>
    {query.status === "loading" && !trips && <p role="status">지난 여행을 불러오는 중...</p>}
    {query.status === "error" && <div role="alert" className="mypage-v14-message">
      지난 여행을 불러오지 못했어요. <button type="button" onClick={query.retry}>다시 조회</button>
    </div>}
    {trips && <>{trips.length === 0
      ? <div className="mypage-v14-empty"><p>아직 지난 여행 일정이 없어요.</p><Link to="/schedule">일정 둘러보기</Link></div>
      : <ul className="mypage-v14-past-list">{trips.map(trip =>
        <li key={trip.id}>
          <button type="button" onClick={() => navigate("/route-result", {
            state: { routeId: trip.id, tripId: trip.id, scheduleId: trip.id }
          })}>
            <span className="mypage-v14-past-place">{trip.destination || "여행지 미정"}</span>
            <strong>{trip.title || "여행 일정"}</strong>
            <span className="mypage-v14-past-dates">{trip.startDate} ~ {trip.endDate}</span>
            <span className="mypage-v14-past-arrow" aria-hidden="true">›</span>
          </button>
        </li>)}</ul>}</>}
  </main>;
}
