import React, { useState } from "react";
import { Link } from "react-router-dom";
import { getDestinationsApi } from "../api/destinationApi";
import { requireSearchDestinations } from "../Search/destinationSearch";
import { getDestinationHero } from "../Destinations/destinationHeroPhotos";
import useReadQuery from "../utils/useReadQuery";
import "./Recommend.css";

const GROUPS = [
  { key: "all", label: "전체" },
  { key: "japan", label: "일본" },
  { key: "southeast-asia", label: "동남아시아" },
  { key: "americas", label: "아메리카" },
  { key: "greater-china", label: "중화" },
  { key: "other", label: "기타" },
];
const REGION_CODES = {
  japan: ["jp"],
  "southeast-asia": ["th", "vn", "ph", "sg", "my", "id", "kh", "la", "mm", "bn", "tl"],
  americas: ["us", "ca", "mx", "br", "ar", "cl", "pe", "co"],
  "greater-china": ["cn", "hk", "tw", "mo"],
};
const getDestinationGroup = item => {
  const code = String(item.countryCode || "").trim().toLowerCase();
  return Object.keys(REGION_CODES).find(key => REGION_CODES[key].includes(code)) || "other";
};

function DestinationCard({ destination }) {
  const [imageFailed, setImageFailed] = useState(false);
  const hero = getDestinationHero(destination.code);
  const showPhoto = Boolean(hero?.src && !imageFailed);
  return <li className="recommend-destination-card">
    <Link className="recommend-destination-link"
      to={`/destinations/${encodeURIComponent(destination.code)}?from=recommend`}
      aria-label={`${destination.name} 여행지 보기`}>
      <div className="recommend-destination-photo">
        {showPhoto
          ? <img src={hero.src} alt="" loading="lazy" decoding="async"
              onError={() => setImageFailed(true)} />
          : <svg viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor"
              strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
              <path d="M12 21s7-6.5 7-12a7 7 0 1 0-14 0c0 5.5 7 12 7 12Z" />
              <circle cx="12" cy="9" r="2.5" />
            </svg>}
      </div>
      <div className="recommend-destination-info">
        <small>{destination.countryName}</small>
        <strong>{destination.name}</strong>
      </div>
    </Link>
    {showPhoto && <a className="recommend-destination-credit" href={hero.source}
      target="_blank" rel="noopener noreferrer"
      aria-label={`${destination.name} 대표 사진 출처`}>사진 출처</a>}
  </li>;
}

export default function Recommend() {
  const catalog = useReadQuery("recommend-destinations",
    async signal => requireSearchDestinations(await getDestinationsApi({ signal })));
  const destinations = catalog.data || [];
  const [scope, setScope] = useState("OVERSEAS");
  const [group, setGroup] = useState("all");
  const inScope = destinations.filter(item => item.scope === scope);
  const visible = group === "all" || scope === "DOMESTIC" ? inScope :
    inScope.filter(item => getDestinationGroup(item) === group);
  const groups = scope === "OVERSEAS" ? GROUPS.filter(item => item.key !== "other" ||
    inScope.some(destination => getDestinationGroup(destination) === "other")) : [{ key: "all", label: "전체" }];
  const chooseScope = value => { setScope(value); setGroup("all"); };

  return <div className="recommend-page recommend-destination-page">
    <header className="recommend-destination-heading"><h1>어디로 떠나볼까요?</h1></header>
    <div className="recommend-scope-tabs" role="group" aria-label="국내 해외 선택">
      <button type="button" aria-pressed={scope === "OVERSEAS"} onClick={() => chooseScope("OVERSEAS")}>해외</button>
      <button type="button" aria-pressed={scope === "DOMESTIC"} onClick={() => chooseScope("DOMESTIC")}>국내</button>
    </div>
    <div className="recommend-region-chips" role="group" aria-label="여행 지역">
      {groups.map(item => <button type="button" key={item.key}
        aria-pressed={group === item.key} onClick={() => setGroup(item.key)}>{item.label}</button>)}
    </div>
    {catalog.status === "loading" && <p role="status" className="recommend-destination-state">여행지를 불러오는 중...</p>}
    {catalog.status === "error" && <div role="alert" className="recommend-destination-state">
      여행지를 불러오지 못했어요.
      <button type="button" onClick={catalog.retry}>다시 조회</button>
    </div>}
    {catalog.status === "success" && visible.length === 0 &&
      <p className="recommend-destination-state">이 지역에 등록된 여행지가 아직 없어요.</p>}
    {visible.length > 0 && <ul className="recommend-destination-grid">
      {visible.map(destination => <DestinationCard key={destination.code} destination={destination} />)}
    </ul>}
  </div>;
}
