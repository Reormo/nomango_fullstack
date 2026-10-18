import React, { useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { getDestinationApi, getDestinationPlacesApi } from "../api/destinationApi";
import { requireSearchPlaces } from "../Search/searchCatalog";
import { getPlaceCategoryLabel } from "../utils/placeCategory";
import { getPlacePhoto } from "../data/placePhotos";
import { getDestinationHero } from "./destinationHeroPhotos";
import PlacePhoto from "../components/PlacePhoto";
import usePlaceSaving from "../utils/usePlaceSaving";
import { PlaceSaveModal } from "../components/PlaceSavingFeedback";
import FavoriteHeart from "../components/FavoriteHeart";
import QuickTripAddModal from "./QuickTripAddModal";
import useReadQuery from "../utils/useReadQuery";
import useSessionKey from "../utils/useSessionKey";
import { getAuthSnapshot } from "../utils/authState";
import "./DestinationExplore.css";

const CATEGORIES = ["LANDMARK", "CULTURE", "NATURE", "FOOD", "SHOPPING", "EXPERIENCE", "STAY"];
const PAGE_SIZE = 12;
const VALID_CODE = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;

function ExploreContent({ destination, places }) {
  const navigate = useNavigate();
  const saving = usePlaceSaving();
  const [category, setCategory] = useState("ALL");
  const [keyword, setKeyword] = useState("");
  const [visibleCount, setVisibleCount] = useState(PAGE_SIZE);
  const [heroFailed, setHeroFailed] = useState(false);
  const [quickAddPlace, setQuickAddPlace] = useState(null);
  const hero = getDestinationHero(destination.code);
  const availableCategories = CATEGORIES.filter(key => places.some(place => place.placeCategory === key));
  const selectedCategory = availableCategories.includes(category) ? category : "ALL";
  const searchText = keyword.trim().toLocaleLowerCase();
  const filtered = places.filter(place =>
    (selectedCategory === "ALL" || place.placeCategory === selectedCategory) &&
    (!searchText || [place.name, place.address].some(value =>
      String(value || "").toLocaleLowerCase().includes(searchText)))
  );
  const shown = filtered.slice(0, visibleCount);
  const selectCategory = next => {
    setCategory(next);
    setVisibleCount(PAGE_SIZE);
  };
  const changeKeyword = value => {
    setKeyword(value);
    setVisibleCount(PAGE_SIZE);
  };
  const resetFilters = () => {
    setCategory("ALL");
    changeKeyword("");
  };

  return <>
    <header className="destination-explore-hero">
      <div className="destination-hero-media">
        {hero && !heroFailed && <img src={hero.src} alt={`${destination.name} 도시 전경`}
          loading="eager" decoding="async" onError={() => setHeroFailed(true)} />}
      </div>
      <Link className="destination-explore-back destination-hero-back" to="/search">← 검색으로 돌아가기</Link>
      <div className="destination-hero-copy">
        <p className="destination-explore-country">{destination.countryName}</p>
        <h1>{destination.name}</h1>
        <p>어디부터 둘러볼까요?</p>
      </div>
      {hero && !heroFailed && <a className="destination-hero-credit" href={hero.source}
        target="_blank" rel="noreferrer noopener" title={`${hero.author} · ${hero.license} (가로 크롭 표시)`}>
        사진: {hero.author} · {hero.license}
      </a>}
    </header>

    <section className="destination-explore-section destination-discovery" aria-labelledby="destination-category-title">
      <h2 id="destination-category-title">어떤 장소를 찾으세요?</h2>
      <label className="destination-place-search">
        <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
          <circle cx="10.5" cy="10.5" r="6.5" fill="none" stroke="currentColor" strokeWidth="2" />
          <path d="m15.5 15.5 5 5" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
        </svg>
        <span className="destination-visually-hidden">이 여행지 안에서 장소 찾기</span>
        <input type="search" value={keyword} onChange={event => changeKeyword(event.target.value)}
          placeholder={`${destination.name}에서 장소 이름 또는 주소 검색`} maxLength={100} />
      </label>
      <div className="destination-category-chips" role="group" aria-label="장소 카테고리">
        <button type="button" aria-pressed={selectedCategory === "ALL"} onClick={() => selectCategory("ALL")}>전체</button>
        {availableCategories.map(key => <button type="button" key={key} aria-pressed={selectedCategory === key}
          onClick={() => selectCategory(key)}>{getPlaceCategoryLabel(key)}</button>)}
      </div>
    </section>

    <section className="destination-explore-section destination-results" aria-label="장소 탐색 결과">
      {["error", "unknown", "refreshError"].includes(saving.favoriteStatus) && <div role="alert">
        <p>{saving.favoriteMessage}</p>
        {["unknown", "refreshError"].includes(saving.favoriteStatus) &&
          <button type="button" onClick={saving.retryFavoriteRead}>좋아요 상태 다시 확인</button>}
      </div>}
      {(keyword.trim() || selectedCategory !== "ALL") && <p className="destination-result-summary" role="status">검색 결과 {filtered.length}곳</p>}
      {filtered.length === 0 ? <div className="destination-explore-empty">
        <p>{places.length === 0 ? "등록된 장소가 없습니다." : "조건에 맞는 장소가 없어요."}</p>
        {(keyword || selectedCategory !== "ALL") && <button type="button" onClick={resetFilters}>조건 초기화</button>}
      </div> : <ul className="destination-place-grid">{shown.map(place => <li key={place.id}>
        <article className="destination-place-card">
          <div className="destination-place-photo"><PlacePhoto place={place} src={getPlacePhoto(place.name).image} alt={place.name} /></div>
          <div className="destination-place-body">
            <div className="destination-place-topline">
              <span className="destination-place-kind">{place.region} · {place.placeCategoryLabel || getPlaceCategoryLabel(place.placeCategory)}</span>
              <FavoriteHeart place={place} saving={saving} />
            </div>
            <h3>{place.name}</h3>
            <div className="destination-place-actions">
              <button type="button" className="destination-place-folder"
                onClick={event => saving.openFolderPicker(event, place)}
                disabled={saving.blocked || (saving.folders.account !== "anonymous" && saving.folders.status === "loading")}
                aria-label={`${place.name} 폴더에 저장`}>
                <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M3 7.5a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><path d="M15.5 11v6M12.5 14h6"/></svg>
                폴더 저장
              </button>
              <span className="destination-action-separator" aria-hidden="true" />
              <button type="button" className="destination-place-schedule"
                onClick={() => setQuickAddPlace(place)} aria-label={`${place.name} 일정에 추가`}>
                <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false"><rect x="4" y="5" width="16" height="16" rx="2" /><path d="M8 3v4M16 3v4M4 10h16M12 13v5M9.5 15.5h5" /></svg>
                일정 추가
              </button>
              <button type="button" className="destination-place-detail"
                onClick={() => navigate(`/detail?id=${encodeURIComponent(place.id)}&source=destination`,
                  { state: { place, source: "destination" } })}
                aria-label={`${place.name} 상세 보기`}>상세 보기 <span aria-hidden="true">→</span></button>
            </div>
          </div>
        </article>
      </li>)}</ul>}
      {filtered.length > visibleCount && <button type="button" className="destination-load-more"
        onClick={() => setVisibleCount(count => count + PAGE_SIZE)}>
        장소 더 보기 ({Math.min(visibleCount, filtered.length)}/{filtered.length})
      </button>}
    </section>
    <PlaceSaveModal saving={saving} />
    <QuickTripAddModal place={quickAddPlace} onClose={() => setQuickAddPlace(null)} />
  </>;
}

export default function DestinationExplore() {
  const { code = "" } = useParams();
  const account = useSessionKey();
  const validCode = VALID_CODE.test(code);
  const destinationQuery = useReadQuery(`${account}:destination:${code}`, async signal => {
    const [destination, response] = await Promise.all([
      getDestinationApi(code, { signal }),
      getDestinationPlacesApi(code, { signal }),
    ]);
    const places = requireSearchPlaces(response);
    if (!destination || destination.code !== code || typeof destination.name !== "string" || !destination.name.trim() ||
        typeof destination.countryName !== "string" || !["DOMESTIC", "OVERSEAS"].includes(destination.scope) ||
        places.some(place => place.region !== destination.name)) {
      throw new Error("여행지와 장소 응답의 연결을 확인할 수 없습니다.");
    }
    return { destination, places };
  }, validCode, () => getAuthSnapshot().accountKey === account);
  const { status, data, retry } = destinationQuery;

  return <div className="destination-explore-page">
    {(!validCode || status !== "success") && <Link className="destination-explore-back" to="/search">← 검색으로 돌아가기</Link>}
    {!validCode && <p role="alert">올바르지 않은 여행지 주소입니다.</p>}
    {validCode && status === "loading" && <p role="status">여행지 정보를 불러오는 중...</p>}
    {validCode && status === "error" && <div role="alert">
      <p>여행지 정보를 확인하지 못했어요. 다시 시도해 주세요.</p>
      <button type="button" onClick={retry}>다시 조회</button>
    </div>}
    {validCode && status === "success" && data && <ExploreContent key={code} destination={data.destination} places={data.places} />}
  </div>;
}
