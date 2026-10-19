import React from "react";
import { Link } from "react-router-dom";
import { getTripsApi } from "../api/tripApi";
import useReadQuery from "../utils/useReadQuery";
import useSessionKey from "../utils/useSessionKey";
import { getAuthSnapshot } from "../utils/authState";
import { formatTripDate, getPastTrips } from "./pastTrips";
import "./PastTrips.css";

export default function PastTrips() {
  const account = useSessionKey();
  const query = useReadQuery(`${account}:mypage:past-trips`,
    signal => getTripsApi({ signal }), account !== "anonymous",
    () => getAuthSnapshot().accountKey === account);
  const trips = query.data ? getPastTrips(query.data) : [];

  return <main className="v14-page v14-past">
    <header className="v14-page-heading">
      <span className="v14-kicker">나의 여행 기록</span>
      <h1>지난 여행</h1>
      <p>여행 종료일이 지난 일정들을 모아봤어요.</p>
    </header>
    {query.status === "loading" && !query.data && <p role="status" className="v14-state">지난 여행을 불러오는 중...</p>}
    {query.status === "error" && <div role="alert" className="v14-state">
      <p>{query.data ? "지난 여행을 새로 확인하지 못했어요. 마지막 목록을 표시합니다." : "지난 여행을 불러오지 못했어요."}</p>
      <button type="button" onClick={query.retry}>다시 조회</button>
    </div>}
    {query.status === "success" && trips.length === 0 &&
      <div className="v14-past-empty">
        <span className="v14-empty-symbol" aria-hidden="true">✈</span>
        <h2>아직 지난 여행이 없어요</h2>
        <p>여행 일정의 종료일이 지나면 이곳에서 다시 볼 수 있어요.</p>
        <Link to="/schedule">내 일정 보기</Link>
      </div>}
    {trips.length > 0 &&
      <ul className="v14-past-list">
        {trips.map(trip => <li key={trip.id}>
          <Link to={`/route-result?id=${encodeURIComponent(trip.id)}`} className="v14-past-card"
            state={{routeId:trip.id,tripId:trip.id,savedRoute:trip}}>
            <span className="v14-past-icon" aria-hidden="true">✈</span>
            <span className="v14-past-details">
              <strong>{trip.title || "이름 없는 여행"}</strong>
              {trip.destination && <span className="v14-past-destination">{trip.destination}</span>}
              <span className="v14-past-dates">{formatTripDate(trip.startDate)} ~ {formatTripDate(trip.endDate || trip.startDate)}</span>
            </span>
            <span aria-hidden="true" className="v14-chevron">›</span>
          </Link>
        </li>)}
      </ul>}
  </main>;
}
