import React, { useState } from "react";
import { Link } from "react-router-dom";
import { getDestinationsApi } from "../api/destinationApi";
import { requireSearchDestinations } from "../Search/destinationSearch";
import { getDestinationHero } from "../Destinations/destinationHeroPhotos";
import useReadQuery from "../utils/useReadQuery";
import "./Recommend.css";

function DestinationCard({ destination }) {
  const [imageFailed, setImageFailed] = useState(false);
  const hero = getDestinationHero(destination.code);
  const showPhoto = Boolean(hero?.src && !imageFailed);
  return <li className="recommend-destination-card">
    <Link className="recommend-destination-link"
      to={`/destinations/${encodeURIComponent(destination.code)}`}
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

  return <div className="recommend-page recommend-destination-page">
    <header className="recommend-destination-heading">
      <h1>어디로 떠나볼까요?</h1>
      <p>여행지를 선택해 주세요.</p>
    </header>
    {catalog.status === "loading" && <p role="status" className="recommend-destination-state">여행지를 불러오는 중...</p>}
    {catalog.status === "error" && <div role="alert" className="recommend-destination-state">
      여행지를 불러오지 못했어요.
      <button type="button" onClick={catalog.retry}>다시 조회</button>
    </div>}
    {catalog.status === "success" && destinations.length === 0 &&
      <p className="recommend-destination-state">선택할 수 있는 여행지가 아직 없어요.</p>}
    {destinations.length > 0 && <ul className="recommend-destination-grid">
      {destinations.map(destination => <DestinationCard key={destination.code} destination={destination} />)}
    </ul>}
  </div>;
}
