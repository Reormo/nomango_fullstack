
import React, { useEffect, useMemo, useRef, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import api from "../api/api";
import "./SavedPlaces.css";
import useReadQuery from "../utils/useReadQuery"; import { requireList } from "../api/responseContract"; import PlacePhoto from "../components/PlacePhoto"; import { useSavedPlaces } from "../Context/SavedPlacesContext"; import { readSavedFolderSnapshot } from "../utils/useFolderSavedPlaces";
import useSessionKey from "../utils/useSessionKey";
import { getAuthSnapshot } from "../utils/authState";
import InputDialog from "../components/InputDialog";
import useMutationTask from "../utils/useMutationTask";

import folderFilledIcon from "../img/파랑색폴더.png";


const FOLDERS_API = "/api/folders";
const EMPTY_ITEMS = [];

const BackIcon = () => (
  <svg viewBox="0 0 24 24" width="22" height="22" aria-hidden="true">
    <path
      d="M15 6L9 12L15 18"
      fill="none"
      stroke="currentColor"
      strokeWidth="2.4"
      strokeLinecap="round"
      strokeLinejoin="round"
    />
  </svg>
);

const getArrayData = requireList;

const getTextValue = (...values) => {
  for (const value of values) {
    if (value === null || value === undefined) continue;

    const text = String(value).trim();

    if (text) return text;
  }

  return "";
};

const getNumberValue = (...values) => {
  for (const value of values) {
    if (value === null || value === undefined || value === "") continue;

    const numberValue = Number(value);

    if (Number.isFinite(numberValue)) return numberValue;
  }

  return null;
};

const getFolderPlacesUrl = (folderId) => {
  return `${FOLDERS_API}/${encodeURIComponent(folderId)}/places`;
};

const getFolderPlaceDeleteUrl = (folderId, placeId) => {
  return `${FOLDERS_API}/${encodeURIComponent(
    folderId
  )}/places/${encodeURIComponent(placeId)}`;
};

const getPlaceImage = (place = {}) => getTextValue(place.image, place.imageUrl, place.thumbnail, place.thumbnailUrl, place.photoUrl);

const normalizeFolder = (folder = {}, index = 0) => {
  const id = folder.id ?? folder.folderId;
  if (id === null || id === undefined || !String(id).trim()) throw new Error("폴더 식별자 확인 실패");
  const name =
    getTextValue(folder.name, folder.folderName, folder.title) ||
    "이름 없는 폴더";

  return {
    ...folder,
    id,
    name,
    title: name,
    description: getTextValue(folder.description, folder.memo) || "나만의 여행 폴더",
    count: getNumberValue(folder.count, folder.placeCount),
    icon: folderFilledIcon,
    createdAt: folder.createdAt || folder.createdDate || "",
  };
};

const normalizeFolderPlace = (record = {}, index = 0) => {
  const place = record.place ? { ...record.place, placeId: record.placeId ?? record.place.id } : record;
  const id = place.placeId ?? place.id;
  if (id === null || id === undefined || !String(id).trim()) throw new Error("장소 식별자 확인 실패");

  const title =
    getTextValue(place.placeName, place.name, place.title) || "이름 없는 장소";

  const address =
    getTextValue(place.address, place.location, place.roadAddress, place.region) ||
    "위치 정보 없음";

  const placeCategory = getTextValue(place.placeCategory);
  const placeCategoryLabel =
    getTextValue(place.placeCategoryLabel) || "장소";

  const rating =
    getNumberValue(place.rating, place.score, place.reviewScore);

  const latitude = getNumberValue(place.latitude, place.lat, place.y);
  const longitude = getNumberValue(place.longitude, place.lng, place.lon, place.x);

  return {
    ...place,
    id,
    placeId: place.placeId ?? place.id ?? id,
    title,
    name: title,
    placeName: title,
    address,
    placeCategory,
    placeCategoryLabel,
    rating: rating === null ? null : rating % 1 === 0 ? rating.toFixed(1) : String(rating),
    image: getPlaceImage({ ...place, title, address }, index),
    latitude,
    longitude,
    lat: latitude,
    lng: longitude,
  };
};

const sortByTab = (items = [], activeSort, getName) => {
  const copiedItems = [...items];



  if (activeSort === "이름순") {
    return copiedItems.sort((a, b) => getName(a).localeCompare(getName(b), "ko"));
  }

  return copiedItems;
};

function SavedPlacesContent() {
  const navigate = useNavigate();
  const account = useSessionKey();
  const currentAccount = useRef(account); currentAccount.current = account;
  const [searchParams, setSearchParams] = useSearchParams();
  const folderIdFromUrl = searchParams.get("folderId");

  const [activeSort, setActiveSort] = useState("전체보기");
  const { syncSavedPlaces } = useSavedPlaces();
  const counts = useRef({ account, folders: [] });
  if (counts.current.account !== account) counts.current = { account, folders: [] };
  const foldersQuery = useReadQuery(account + ":folder-list", async signal => {
    const rows = getArrayData((await api.get(FOLDERS_API, { signal })).data).map(normalizeFolder);
    const results = await Promise.allSettled(rows.map(async folder => {
      if (folder.count !== null) return folder.count;
      return getArrayData((await api.get(getFolderPlacesUrl(folder.id), { signal })).data).length;
    }));
    if (signal.aborted) throw new DOMException("취소됨", "AbortError");
    return rows.map((folder, index) => ({ ...folder, count: results[index].status === "fulfilled" ? results[index].value : counts.current.folders.find(old => String(old.id) === String(folder.id))?.count ?? null, countUnknown: results[index].status === "rejected" }));
  }, account !== "anonymous", () => getAuthSnapshot().accountKey === account);
  const folders = foldersQuery.data || EMPTY_ITEMS;
  useEffect(() => { if (foldersQuery.data) counts.current = { account, folders: foldersQuery.data }; }, [account, foldersQuery.data]);
  const openedFolder = folders.find(folder => String(folder.id) === String(folderIdFromUrl)) || null;
  const placesQuery = useReadQuery(account + ":folder-places:" + folderIdFromUrl, async signal => getArrayData((await api.get(getFolderPlacesUrl(folderIdFromUrl), { signal })).data).map(normalizeFolderPlace), Boolean(folderIdFromUrl) && account !== "anonymous", () => getAuthSnapshot().accountKey === account);
  const openedFolderPlaces = placesQuery.data || EMPTY_ITEMS;
  const isLoadingFolders = foldersQuery.status === "loading" && !foldersQuery.data;
  const isLoadingPlaces = placesQuery.status === "loading" && !placesQuery.data;
  const [createOpen, setCreateOpen] = useState(false);
  const [folderName, setFolderName] = useState("");
  const [validation, setValidation] = useState("");
  const createTask = useMutationTask(account + ":create-folder");
  const removeTask = useMutationTask(account + ":remove:" + folderIdFromUrl);
  const currentFolder = useRef(folderIdFromUrl); currentFolder.current = folderIdFromUrl;
  const loadFolders = async () => { const next = await foldersQuery.read(); if (!next) throw new Error("폴더 목록 확인 실패"); return next; };
  const totalSavedCount = foldersQuery.data && folders.every(folder => folder.count !== null && !folder.countUnknown) ? folders.reduce((sum, folder) => sum + folder.count, 0) : null;
  const sortedFolders = useMemo(() => sortByTab(folders, activeSort, folder => folder.title), [folders, activeSort]);
  const sortedOpenedFolderPlaces = useMemo(() => sortByTab(openedFolderPlaces, activeSort, place => place.title), [openedFolderPlaces, activeSort]);
  const openFolder = folder => { if (folder?.id) { setActiveSort("전체보기"); setSearchParams({ folderId: String(folder.id) }); } };
  const handleCloseFolder = () => { setActiveSort("전체보기"); setSearchParams({}); };

  const handleAddFolderClick = () => { createTask.reset(); setValidation(""); setCreateOpen(true); };
  const submitFolder = async () => {
    if (createTask.blocked || createTask.status === "success") return;
    const name = folderName.trim();
    if (!name || name.length > 255) { setValidation("폴더명은 공백만 입력할 수 없으며 1~255자로 입력해주세요."); return; }
    setValidation("");
    await createTask.run(() => api.post(FOLDERS_API, { name }), loadFolders, {
      failure: "폴더 생성에 실패했어요. 입력한 이름은 유지됩니다.",
      success: "폴더가 생성됐어요.",
      refreshFailure: "폴더는 생성됐지만 목록을 새로 불러오지 못했어요.",
    });
  };
  const handlePlaceClick = (place) => {
    navigate(`/detail?id=${encodeURIComponent(place.placeId || place.id)}`, {
      state: { place },
    });
  };

  const handlePlaceMoreClick = async (event, place) => {
    event.stopPropagation();

    if (removeTask.blocked || !openedFolder?.id || !place?.placeId) return;

    const isConfirmed = window.confirm("이 폴더에서 해당 장소를 삭제할까요?");

    if (!isConfirmed) return;

    const folderId = openedFolder.id;
    const placeId = place.placeId;
    await removeTask.run(() => api.delete(getFolderPlaceDeleteUrl(folderId, placeId)), async () => {
      const places = await placesQuery.read();
      if (!Array.isArray(places) || currentAccount.current !== account || String(currentFolder.current) !== String(folderId)) throw new Error("장소 목록 확인 실패");
      await loadFolders();
      const snapshot = await readSavedFolderSnapshot();
      if (getAuthSnapshot().accountKey !== account) throw new Error("계정 변경");
      syncSavedPlaces?.(snapshot.places, snapshot.complete);
      return { confirmed: !places.some(item => String(item.placeId) === String(placeId)) };
    }, {
      failure: "이 폴더에서 장소를 제거하지 못했어요.",
      success: "이 폴더에서 장소를 제거했어요.",
      refreshFailure: "장소는 제거됐지만 최신 목록을 불러오지 못했어요.",
    });
  };
  const handleDiscoverPlacesClick = () => {
    if (!openedFolder?.id) return;

    navigate(`/search?folderId=${encodeURIComponent(openedFolder.id)}`);
  };

  return (
    <main className="v14-saved-page saved-places-page">
      <InputDialog open={createOpen} title="새 폴더 만들기" label="폴더명" value={folderName} maxLength={255}
        onChange={setFolderName} onClose={() => setCreateOpen(false)} onSubmit={submitFolder}
        busy={createTask.status === "running"} blocked={createTask.blocked || createTask.status === "success"}
        message={validation || createTask.message}
        closeLabel={createTask.status === "success" ? "닫기" : "취소"}
        onRetry={["refreshError", "unknown"].includes(createTask.status) ? createTask.retryRead : null} />

      <header className="v14-saved-heading">
        <span>나의 여행 기록</span>
        <h1>{openedFolder ? openedFolder.title : "저장한 장소"}</h1>
        <p>{openedFolder
          ? (placesQuery.data ? `${openedFolderPlaces.length}개의 장소` : "장소를 확인하는 중이에요.")
          : (totalSavedCount === null ? "저장한 장소를 확인하는 중이에요." : `저장한 장소 ${totalSavedCount}개`)}</p>
      </header>

      {foldersQuery.status === "error" && <div className="v14-saved-notice" role="alert">
        <p>폴더 목록을 불러오지 못했어요.</p>
        <button type="button" onClick={foldersQuery.retry}>폴더 목록 다시 불러오기</button>
      </div>}
      {folders.some(folder => folder.countUnknown) && <div className="v14-saved-notice" role="status">
        <p>일부 폴더의 장소 개수를 확인하지 못했어요.</p>
        <button type="button" onClick={foldersQuery.retry}>장소 개수 다시 확인</button>
      </div>}
      {folderIdFromUrl && placesQuery.status === "error" && <div className="v14-saved-notice" role="alert">
        <p>이 폴더의 장소 목록을 불러오지 못했어요.</p>
        <button type="button" onClick={placesQuery.retry}>장소 목록 다시 불러오기</button>
      </div>}
      {removeTask.message && <div className="v14-saved-notice" role="status">
        <p>{removeTask.message}</p>
        {["refreshError","unknown"].includes(removeTask.status) &&
          <button type="button" onClick={removeTask.retryRead}>최신 목록 다시 확인</button>}
      </div>}

      {openedFolder ? <>
        <button className="v14-saved-back" type="button" onClick={handleCloseFolder}>
          <BackIcon /> 폴더 목록
        </button>
        {isLoadingPlaces && <p role="status" className="v14-saved-loading">장소를 불러오는 중...</p>}
        {placesQuery.status === "success" && sortedOpenedFolderPlaces.length === 0 &&
          <p className="v14-saved-empty">이 폴더에 저장된 장소가 없습니다.</p>}
        <ul className="v14-saved-items">
          {sortedOpenedFolderPlaces.map(place => <li key={place.id}>
            <article className="v14-saved-place" role="button" tabIndex={0}
              aria-label={`${place.title} 상세 보기`}
              onClick={() => handlePlaceClick(place)}
              onKeyDown={event => {
                if (event.target === event.currentTarget && ["Enter"," "].includes(event.key)) {
                  event.preventDefault(); handlePlaceClick(place);
                }
              }}>
              <span className="place-photo-frame v14-saved-photo">
                <PlacePhoto place={place} src={place.image} alt={place.title} className="place-photo-frame-image" />
              </span>
              <span className="v14-saved-place-content">
                <small>{place.placeCategoryLabel}</small>
                <strong>{place.title}</strong>
                <span>{place.address}</span>
                {place.rating !== null && <span className="v14-saved-rating">★ {place.rating}</span>}
              </span>
              <button type="button" className="v14-saved-remove" aria-label="장소 삭제"
                disabled={removeTask.blocked} onClick={event => handlePlaceMoreClick(event,place)}>삭제</button>
            </article>
          </li>)}
        </ul>
        <button type="button" className="v14-saved-add" onClick={handleDiscoverPlacesClick}>
          + 이 폴더에 새 장소 추가
        </button>
      </> : <>
        <button type="button" className="v14-saved-add" onClick={handleAddFolderClick}>+ 새 폴더 만들기</button>
        {isLoadingFolders && <p role="status" className="v14-saved-loading">폴더를 불러오는 중...</p>}
        <ul className="v14-saved-folders">
          {sortedFolders.map(folder => <li key={folder.id}>
            <button type="button" className="v14-saved-folder" onClick={() => openFolder(folder)}>
              <span className="v14-saved-folder-icon" aria-hidden="true">
                <img src={folder.icon} alt="" />
              </span>
              <span className="v14-saved-folder-copy">
                <strong>{folder.title}</strong>
                <small>{folder.countUnknown || folder.count === null ? "개수 미확인" : `${folder.count} 장소`}</small>
              </span>
              <span aria-hidden="true" className="v14-saved-arrow">›</span>
            </button>
          </li>)}
        </ul>
        {foldersQuery.status === "success" && sortedFolders.length === 0 &&
          <p className="v14-saved-empty">아직 생성된 폴더가 없습니다.</p>}
      </>}
    </main>
  );
}

export default function SavedPlaces() {
  const account = useSessionKey();
  return <SavedPlacesContent key={account} />;
}
