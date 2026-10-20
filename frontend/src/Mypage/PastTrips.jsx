import React, { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import useReadQuery from "../utils/useReadQuery";
import useSessionKey from "../utils/useSessionKey";
import useTripDeletion from "../utils/useTripDeletion";
import { getAuthSnapshot } from "../utils/authState";
import { getTripsApi } from "../api/tripApi";
import TripListCard from "../components/TripListCard";
import "./MyPage.css";
import "./PastTrips.css";

// End-date classification does not prove that a planned journey took place.
export const getPastTrips = (trips, today = new Date()) => {
  const todayKey = [today.getFullYear(), String(today.getMonth()+1).padStart(2,"0"), String(today.getDate()).padStart(2,"0")].join("-");
  return trips.filter(trip => /^\d{4}-\d{2}-\d{2}$/.test(trip.endDate || "") && trip.endDate < todayKey)
    .sort((a,b) => b.endDate.localeCompare(a.endDate) || Number(b.id)-Number(a.id));
};
const formatDate = value => /^\d{4}-\d{2}-\d{2}$/.test(String(value || ""))
  ? String(value).replace(/-/g, ".") : "날짜 정보 없음";

export default function PastTrips() {
  const navigate = useNavigate();
  const account = useSessionKey();
  const [deletedIds, setDeletedIds] = useState([]);
  const query = useReadQuery(account + ":past-trips",
    signal => getTripsApi({ signal }), account !== "anonymous",
    () => getAuthSnapshot().accountKey === account);
  const { deleteTrip, pendingId, notice } = useTripDeletion(account, id => {
    setDeletedIds(previous => [...new Set([...previous, id])]);
    void query.retry();
  });
  useEffect(() => { setDeletedIds([]); }, [account]);
  const allPastTrips = useMemo(() => query.data ? getPastTrips(query.data) : [], [query.data]);
  const visibleTrips = allPastTrips.filter(trip => !deletedIds.includes(String(trip.id)));
  const byYear = visibleTrips.reduce((groups, trip) => {
    const year = String(trip.endDate).slice(0,4);
    if (!groups.has(year)) groups.set(year, []);
    groups.get(year).push(trip);
    return groups;
  }, new Map());

  const openTrip = trip => {
    navigate("/route-result?id=" + encodeURIComponent(trip.id), {
      state: { routeId: trip.id, tripId: trip.id, scheduleId: trip.id },
    });
  };

  return <main className="mypage-v14 mypage-v14-subpage v15-past-page">
    <header className="v15-past-header">
      <p className="v15-past-eyebrow">PAST TRIPS</p>
      <h1>지난 여행</h1>
      <p>예전에 계획했던 여행을 다시 꺼내 보세요.</p>
    </header>

    <nav className="v15-past-back-nav" aria-label="내 여행 일정 바로가기">
      <button type="button" onClick={() => navigate("/schedule")}>
        <span aria-hidden="true">▦</span><strong>내 여행 일정으로 돌아가기</strong>
        <span aria-hidden="true">→</span>
      </button>
    </nav>

    {query.status === "loading" && !query.data && <p className="v15-past-info" role="status">지난 여행을 불러오는 중...</p>}
    {query.status === "error" && <div role="alert" className="v15-past-info">
      지난 여행을 불러오지 못했어요. <button type="button" onClick={query.retry}>다시 조회</button>
    </div>}
    {notice && <p className="v15-past-info" role="status">{notice}</p>}

    {query.data && <section aria-label="지난 여행 목록">
      <div className="v15-past-section-heading"><h2>지난 일정</h2><span>{"총 " + visibleTrips.length + "개"}</span></div>
      {visibleTrips.length === 0 ? <div className="v15-past-empty">
        <p>표시할 지난 여행 일정이 없어요.</p>
        <button type="button" onClick={() => navigate("/schedule")}>내 여행 일정 보기</button>
      </div> : [...byYear.entries()].map(([year, trips]) => <section key={year} className="v15-past-year">
        <h3>{year + "년"}</h3>
        <div className="v15-past-cards">{trips.map(trip =>
          <TripListCard key={trip.id} past
            trip={{ ...trip, location: trip.destination || "여행지 미정",
              dday: "지난 일정", dateText: formatDate(trip.startDate) + " ~ " + formatDate(trip.endDate) }}
            onOpen={openTrip} onDelete={deleteTrip} deleting={pendingId === String(trip.id)} />)}
        </div>
      </section>)}
    </section>}


  </main>;
}
