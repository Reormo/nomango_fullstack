import React, { useEffect, useMemo, useRef, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { createPortal } from "react-dom";
import { getTripByIdApi, getTripPlacesApi, addPlaceToTripApi } from "../api/tripApi";
import { getDestinationsApi, getDestinationPlacesApi } from "../api/destinationApi";
import { getFoldersApi, getFolderPlacesApi } from "../api/placeApi";
import { getPlaceEngagementApi } from "../api/placeEngagementApi";
import { getAuthSnapshot } from "../utils/authState";
import useSessionKey from "../utils/useSessionKey";
import { uncertainMutation } from "../utils/useMutationTask";
import { getPlacePhoto } from "../data/placePhotos";
import PlacePhoto from "../components/PlacePhoto";
import { tripDays } from "./tripDetailModel";
import { PLACE_CATEGORIES, placeIdOf, destinationForTrip, normalizeFolderPlace,
  classifySources, belongsToDestination, filterPlaceList, togglePlaceSelection,
  pickerReturnPath } from "./tripPlacePickerModel";
import "./TripPlacePickerPage.css";

function useStableKey(tripId, account) {
  return useMemo(() => {
    if (!/^\d+$/.test(String(tripId || "")) || !account || account === "anonymous") return null;
    // Account-specific browser session draft, never a shared localStorage catalog.
    return "nomango:place-picker:v3:" + tripId + ":" + encodeURIComponent(account);
  }, [tripId, account]);
}
function readDraft(key) {
  if (!key || typeof sessionStorage === "undefined") return null;
  try {
    const parsed = JSON.parse(sessionStorage.getItem(key) || "null");
    return parsed && parsed.version === 3 && Array.isArray(parsed.selection) ? parsed : null;
  } catch { return null; }
}
function writeDraft(key, draft) {
  if (!key || typeof sessionStorage === "undefined") return;
  try { sessionStorage.setItem(key, JSON.stringify({ version: 3, ...draft })); }
  catch { /* The current mounted selection still works without session persistence. */ }
}
function SearchIcon() {
  return <svg width="18" height="18" viewBox="0 0 24 24" aria-hidden="true" stroke="currentColor"
    fill="none" strokeWidth="1.8"><circle cx="10.7" cy="10.7" r="7"/><path d="m16 16 5 5"/></svg>;
}
function PlaceItem({ place, engagement, selected, already, onToggle, onDetail }) {
  const count = engagement?.likeCount;
  const reviews = engagement?.reviewCount;
  const ratingLabel = reviews === 0 ? "0.0" :
    Number.isFinite(engagement?.averageRating) ? engagement.averageRating.toFixed(1) : "—";
  return <li className="v166-place-row">
    <span className="v166-place-image">
      <PlacePhoto place={place} src={place.imageUrl || place.thumbnailUrl ||
        getPlacePhoto(place.name).image} alt={place.name}/>
      <button type="button" className="v166-photo-detail" aria-label={place.name + " 사진으로 상세 보기"}
        onClick={() => onDetail(place)}/>
    </span>
    <button type="button" className="v166-place-detail" aria-label={place.name + " 상세 보기"}
      onClick={() => onDetail(place)}>
      <span className="v166-place-body"><strong>{place.name}</strong>
        <span className="v166-place-counts">
          {Number.isSafeInteger(count) && <span className="v166-like-count" aria-label={"좋아요 " + count + "개"}>♥ {count.toLocaleString("ko-KR")}</span>}
          {Number.isSafeInteger(reviews) && <span className="v166-rating-count"
            aria-label={"평점 " + ratingLabel + ", 리뷰 " + reviews + "개"}>
            ★ {ratingLabel}({reviews.toLocaleString("ko-KR")})
          </span>}
        </span>
      </span>
    </button>
    <button type="button" className={"v166-pick-action" + (already && !selected ? " is-already" : "")}
      disabled={already && !selected} aria-pressed={selected}
      aria-label={selected ? place.name + " 선택 해제" : already ? place.name + " 이미 추가됨" : place.name + " 선택"}
      onClick={() => onToggle(place.id)}>
      <span className="v166-pick-symbol" aria-hidden="true">
        <span className="v166-pick-plus">+</span>
        <svg className="v166-pick-check" viewBox="0 0 24 24" width="21" height="21"
          fill="none" stroke="currentColor" strokeWidth="2.6" strokeLinecap="round"
          strokeLinejoin="round"><path d="m4 12 5 5L20 6"/></svg>
        {already && !selected && <span className="v166-pick-already">✓</span>}
      </span>
    </button>
  </li>;
}
export default function TripPlacePickerPage() {
  const [params] = useSearchParams();
  const tripId = params.get("id");
  const initialDay = Number(params.get("day")) || 1;
  const navigate = useNavigate();
  const account = useSessionKey();
  const storageKey = useStableKey(tripId, account);
  const [restoreKey, setRestoreKey] = useState(null);
  const [trip, setTrip] = useState(null);
  const [tripPlaces, setTripPlaces] = useState([]);
  const [catalog, setCatalog] = useState([]);
  const [destination, setDestination] = useState(null);
  const [sources, setSources] = useState([]);
  const [status, setStatus] = useState("loading");
  const [engagement, setEngagement] = useState({});
  const [engagementError, setEngagementError] = useState(false);
  const [error, setError] = useState("");
  const [day, setDay] = useState(initialDay);
  const [source, setSource] = useState("all");
  const [category, setCategory] = useState("ALL");
  const [query, setQuery] = useState("");
  const [selection, setSelection] = useState([]);
  const [saving, setSaving] = useState(false);
  const [blocked, setBlocked] = useState(false);
  const busy = useRef(false);
  const owner = useRef({ account, tripId });
  owner.current = { account, tripId };
  const alive = () => getAuthSnapshot().accountKey === account &&
    owner.current.account === account && String(owner.current.tripId) === String(tripId);
  const days = useMemo(() => tripDays(trip, tripPlaces, {}), [trip, tripPlaces]);
  const actualDay = days.length ? (days.some(d => d.day === day) ? day : days[0].day) : day;
  const known = useMemo(() => new Map(catalog.map(place => [placeIdOf(place), place])), [catalog]);
  // Every folder is read to rank its matching destination records, rather than
  // pretending the optional folder-wide count is the region count.
  const currentSource = sources.find(item => item.id === source);
  const regional = query.trim() || source === "all" ? catalog : (currentSource?.places || []);
  const visible = useMemo(() => filterPlaceList(regional, category, query), [regional, category, query]);
  const addedIds = useMemo(() => new Set(tripPlaces.filter(p => Number(p.day) === actualDay)
    .map(p => Number(p.placeId)).filter(Number.isSafeInteger)), [tripPlaces, actualDay]);
  const selectedIds = selection.filter(id =>
    (catalog.some(p => p.id === id) || sources.some(item => item.places.some(p => p.id === id))));
  const pendingIds = selectedIds.filter(id => !addedIds.has(id));
  const allKnown = useMemo(() => {
    const values = new Map(catalog.map(p => [placeIdOf(p), p]));
    sources.forEach(item => item.places.forEach(p => values.set(placeIdOf(p), p)));
    return values;
  }, [catalog, sources]);
  useEffect(() => {
    const initial = readDraft(storageKey);
    setDay(initial && Number.isSafeInteger(initial.day) ? initial.day : initialDay);
    setSource(initial?.source || "all");
    setCategory(initial?.category || "ALL");
    setQuery(initial?.query || "");
    setSelection(initial?.selection || []);
    setRestoreKey(storageKey);
  }, [storageKey, initialDay]);
  useEffect(() => {
    if (restoreKey !== storageKey) return;
    writeDraft(storageKey, { day: actualDay, source, category, query, selection });
  }, [storageKey, restoreKey, actualDay, source, category, query, selection]);

  const load = async () => {
    if (!alive()) return;
    setStatus("loading");setError("");
    try {
      const [tripValue, tripVisits, destinationRows, folders] = await Promise.all([
        getTripByIdApi(tripId), getTripPlacesApi(tripId), getDestinationsApi(), getFoldersApi(),
      ]);
      if (!alive()) return;
      const matched = destinationForTrip(destinationRows, tripValue.destination);
      if (!matched) throw new Error("이 여행의 지역 목록을 찾지 못했어요. 여행지를 확인해 주세요.");
      const [regionRows, ...folderContents] = await Promise.all([
        getDestinationPlacesApi(matched.code),
        ...folders.map(folder => getFolderPlacesApi(folder.id)),
      ]);
      if (!alive()) return;
      const places = regionRows.map(normalizeFolderPlace).filter(Boolean);
      const regionIds = new Set(places.map(p => p.id));
      const byFolder = Object.fromEntries(folders.map((f, i) => [String(f.id), folderContents[i]]));
      const scoped = classifySources(folders, byFolder, matched, regionIds);
      const regionalCatalog = places.filter(p => belongsToDestination(p, matched, regionIds));
      setTrip(tripValue);
      setTripPlaces(tripVisits);
      setDestination(matched);
      setCatalog(regionalCatalog);
      setSources(scoped);
      setSource(prev => prev === "all" || scoped.some(s => s.id === prev) ? prev : "all");
      setStatus("success");
    } catch (e) {
      if (alive()) {setError(e?.message || "장소 목록을 불러오지 못했어요.");setStatus("error");}
    }
  };
  useEffect(() => {
    if (!storageKey) return;
    void load();
    // New authenticated trip/account loads own records; no cross-account fallback.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [storageKey]);

  useEffect(() => {
    if (status !== "success" || !visible.length) { setEngagement({});setEngagementError(false);return; }
    let cancelled = false;
    // Only visible IDs; engagement API batches requests at 100 per batch.
    const ids = [...new Set(visible.map(p => p.id))];
    setEngagementError(false);
    getPlaceEngagementApi(ids).then(rows => {
      if (!cancelled && alive()) setEngagement(Object.fromEntries(rows.map(r => [r.placeId, r])));
    }).catch(() => { if (!cancelled && alive()) {setEngagement({});setEngagementError(true);} });
    return () => { cancelled = true; };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [status, visible.map(p => p.id).join(","), account, tripId]);

  const pick = id => {
    if (saving || blocked || !allKnown.has(id) || (addedIds.has(id) && !selection.includes(id))) return;
    setSelection(current => togglePlaceSelection(current, id));
  };
  const openPlace = place => {
    navigate("/detail?id=" + encodeURIComponent(place.id), {
      state: { from: "/route-add-places?id=" + encodeURIComponent(tripId) + "&day=" + actualDay,
        place: { ...place, id: place.id, placeId: place.id } },
    });
  };
  const submit = async () => {
    if (busy.current || blocked || !pendingIds.length || !alive()) return;
    busy.current = true;setSaving(true);setError("");
    let completed = 0;
    try {
      const latest = await getTripPlacesApi(tripId);
      if (!alive()) return;
      let next = latest.filter(p => Number(p.day) === actualDay).reduce((max, p) => Math.max(max, Number(p.visitOrder)), 0) + 1;
      const existing = new Set(latest.filter(p => Number(p.day) === actualDay).map(p => Number(p.placeId)));
      for (const id of pendingIds) {
        if (!alive()) return;
        if (existing.has(id)) {
          setSelection(current => current.filter(x => x !== id));
          continue;
        }
        try {
          await addPlaceToTripApi({ tripId, placeId: id, day: actualDay, visitOrder: next });
        } catch (e) {
          if (uncertainMutation(e)) {
            setBlocked(true);setError(completed + "개 추가 후 저장 결과를 확인할 수 없어요. 중복 추가를 막기 위해 중단했어요. 일정에서 저장 여부를 확인해 주세요.");
          } else setError(completed + "개를 추가했지만 나머지는 저장하지 못했어요. " + (e?.message || ""));
          return;
        }
        completed++;
        next++;
        existing.add(id);
        setSelection(current => current.filter(x => x !== id));
      }
      if (alive()) navigate(pickerReturnPath(tripId, actualDay), { replace: true });
    } catch (e) {
      if (alive()) setError("저장 전에 일정을 확인하지 못했어요. " + (e?.message || ""));
    } finally {
      busy.current = false;
      if (alive()) setSaving(false);
    }
  };
  if (!/^[1-9]\d*$/.test(String(tripId || ""))) return <main className="v166-page"><p role="alert">유효한 여행 ID가 필요해요.</p></main>;
  return <main className={"v166-page" + (selectedIds.length ? " has-selection" : "")}>

    {status === "loading" && <p role="status" className="v166-message">여행 장소를 불러오는 중...</p>}
    {status === "error" && <div role="alert" className="v166-message">{error}
      <button type="button" onClick={() => void load()}>다시 조회</button>
    </div>}
    {status === "success" && <>
      <section className="v166-days" aria-label="추가 날짜 선택">
        <div className="v166-days-head"><h2>어느 날에 추가할까요?</h2>
          <span>{trip?.destination || ""} 여행</span>
        </div>
        <div className="v166-day-strip">
          {days.map(item => <button type="button" key={item.day}
            className={actualDay === item.day ? "is-active" : ""} aria-pressed={actualDay === item.day}
            disabled={saving || blocked} onClick={() => {setDay(item.day);setError("");}}>
            <strong>{item.label}</strong><small>{item.dateLabel}</small>
          </button>)}
        </div>
      </section>
      <div className="v166-search-wrap">
        <SearchIcon/>
        <input type="search" aria-label={destination.name + " 장소 검색"} value={query}
          onChange={e => setQuery(e.target.value)}
          placeholder={destination.name + "에서 장소 검색"} maxLength={100}/>
        {query && <button type="button" aria-label="검색어 지우기" onClick={() => setQuery("")}>×</button>}
      </div>
      <div className="v166-category-strip" role="group" aria-label="장소 분류">
        {PLACE_CATEGORIES.map(item => <button key={item.key} type="button"
          className={category === item.key ? "is-active" : ""} aria-pressed={category === item.key}
          onClick={() => setCategory(item.key)}>{item.label}</button>)}
      </div>
      <section className="v166-collection">
        <h2>내 장소에서 찾기</h2>
        <div className="v166-source-strip" role="group" aria-label="내 장소 목록">
          <button type="button" className={source === "all" ? "is-selected" : ""}
            aria-pressed={source === "all"} onClick={() => { setSource("all"); setQuery(""); }}>전체</button>
          {sources.map(item => <button type="button" key={item.id}
            className={(source === item.id ? "is-selected " : "") + (item.id.startsWith("folder:") && item.count === 0 ? "is-unrelated" : "")}
            aria-pressed={source === item.id} onClick={() => {setSource(item.id);setQuery("");}}>
            {item.name}</button>)}
        </div>
        <p className="v166-caption">{query ? destination.name + " 지역의 검색 결과" :
          (source === "all" ? "전체 장소" : currentSource?.name || "내 장소") + " · " + visible.length + "곳"}</p>
      </section>
      {engagementError && <p className="v166-subtle" role="status">좋아요·리뷰 정보를 불러오지 못했어요.</p>}
      {visible.length ? <ul className="v166-results" aria-label="장소 목록">
        {visible.map(place => <PlaceItem key={place.id} place={place}
          engagement={engagement[place.id]} selected={selectedIds.includes(place.id)}
          already={addedIds.has(place.id)} onToggle={pick} onDetail={openPlace}/>)}
      </ul> : <div className="v166-no-results">
        {query ? "해당 지역에서 검색된 장소가 없어요." :
          source === "all" ? destination.name + "에 등록된 장소가 없어요." :
          source === "hotel" ? destination.name + "에 저장한 숙소가 없어요. 숙박 분류에서 장소를 검색해 보세요." :
          source === "favorites" ? destination.name + "에서 좋아하는 장소가 아직 없어요." :
          "이 폴더에 " + destination.name + " 장소가 없어요."}
      </div>}
      {createPortal(<div className={"v166-cart-dock" + (selectedIds.length ? " is-visible" : "")}
        aria-label="선택한 장소 장바구니" aria-hidden={!selectedIds.length} inert={!selectedIds.length}>
        {selectedIds.length > 0 && <div className="v166-cart-info">
          <strong>선택한 장소 {selectedIds.length}곳 · {actualDay}일차에 추가</strong>
          {selectedIds.length !== pendingIds.length && <p className="v166-cart-hint">
            현재 일차에 이미 있는 {selectedIds.length - pendingIds.length}곳은 중복 추가하지 않아요.
          </p>}
          <div className="v166-cart-chips">
            {selectedIds.map(id => <button type="button" key={id}
              onClick={() => pick(id)} aria-label={(allKnown.get(id)?.name || id) + " 선택 해제"}>
              {allKnown.get(id)?.name || "장소 " + id} <span aria-hidden="true">×</span>
            </button>)}
          </div>
        </div>}
        {error && <p role="alert" className="v166-save-error">{error}</p>}
        {blocked ? <button type="button" className="v166-confirm" onClick={() =>
          navigate(pickerReturnPath(tripId, actualDay))}>일정에서 저장 여부 확인</button> :
          <button type="button" className="v166-confirm" disabled={!pendingIds.length || saving}
            onClick={() => void submit()}>
            {saving ? "추가하는 중..." : pendingIds.length ?
              actualDay + "일차에 " + pendingIds.length + "개 장소 담기" : "선택한 장소가 이미 이 날짜에 있어요"}
          </button>}
      </div>, document.body)}
    </>}
  </main>;
}
