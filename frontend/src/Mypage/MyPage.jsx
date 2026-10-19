import React from "react";
import { Link, useNavigate } from "react-router-dom";
import useSessionKey from "../utils/useSessionKey";
import useReadQuery from "../utils/useReadQuery";
import { getAuthSnapshot } from "../utils/authState";
import { getMyProfileApi } from "../api/profileApi";
import { clearAuthenticatedUserStorage } from "../utils/authStorage";
import { readCurrentRole } from "../Admin/AdminAccessGuard";
import MyPageIcon from "./MyPageIcon";
import "./MyPage.css";

const PROVIDERS = { LOCAL: "이메일", KAKAO: "카카오", GOOGLE: "구글" };
const GROUPS = [
  { heading: "나의 여행 기록", items: [
    { label: "지난 여행", description: "여행이 끝난 일정 다시 보기", path: "/mypage/past-trips", icon: "luggage" },
    { label: "저장한 장소", description: "모아둔 장소와 폴더", path: "/saved-places", icon: "bookmark" },
    { label: "최근 본 장소", description: "최근에 살펴본 여행지", path: "/mypage/recent-places", icon: "history" },
    { label: "작성한 리뷰", description: "내가 남긴 여행 후기", path: "/mypage/reviews", icon: "review" },
  ] },
  { heading: "고객지원", items: [
    { label: "1:1 문의", description: "문의 및 답변 내역", path: "/inquiry", icon: "message" },
  ] },
];

export default function MyPage() {
  const navigate = useNavigate();
  const account = useSessionKey();
  const credentialVersion = getAuthSnapshot().credentialVersion;
  const profile = useReadQuery(`${account}:${credentialVersion}:mypage-profile`,
    signal => getMyProfileApi({ signal }), account !== "anonymous",
    () => getAuthSnapshot().accountKey === account &&
      getAuthSnapshot().credentialVersion === credentialVersion);
  let isAdmin = false;
  try { isAdmin = readCurrentRole() === "admin"; } catch { /* unauthenticated role */ }

  const logout = () => {
    clearAuthenticatedUserStorage();
    navigate("/login", { replace: true });
  };

  return <main className="mypage-v14" aria-label="마이페이지">
    <section className="mypage-v14-profile">
      <div className="mypage-v14-avatar" aria-hidden="true"> <MyPageIcon name="avatar" /> </div>
      <div className="mypage-v14-identity">
        <h1>{profile.data?.nickname || (profile.status === "loading" ? "불러오는 중..." : "여행자")}</h1>
        <p>{profile.data?.emailAvailable ? profile.data.email :
          profile.data ? "이메일 정보 없음" : "계정 정보를 확인하는 중이에요"}</p>
        {profile.data && <small className="mypage-v14-provider">{PROVIDERS[profile.data.provider]} 로그인</small>}
      </div>
      <Link to="/mypage/profile" className="mypage-v14-profile-link" aria-label="내 정보 수정">내 정보 <MyPageIcon name="chevron" /></Link>
    </section>

    {profile.status === "error" && <div role="alert" className="mypage-v14-message">
      프로필을 불러오지 못했어요. <button type="button" onClick={profile.retry}>프로필 다시 불러오기</button>
    </div>}

    {GROUPS.map(group => <section className="mypage-v14-section" key={group.heading}>
      <h2>{group.heading}</h2>
      <nav aria-label={group.heading} className="mypage-v14-menu">
        {group.items.map(item => <Link key={item.path} to={item.path} className="mypage-v14-item">
          <span className="mypage-v14-icon" aria-hidden="true"><MyPageIcon name={item.icon} /></span>
          <span className="mypage-v14-item-text"><strong>{item.label}</strong><small>{item.description}</small></span>
          <span className="mypage-v14-chevron" aria-hidden="true"><MyPageIcon name="chevron" /></span>
        </Link>)}
        {group.heading === "고객지원" && isAdmin && <Link to="/admin" className="mypage-v14-item">
          <span className="mypage-v14-icon" aria-hidden="true"><MyPageIcon name="settings" /></span>
          <span className="mypage-v14-item-text"><strong>관리자 페이지</strong></span>
          <span className="mypage-v14-chevron" aria-hidden="true"><MyPageIcon name="chevron" /></span>
        </Link>}
      </nav>
    </section>)}

    <section className="mypage-v14-section">
      <h2>계정</h2>
      <nav aria-label="계정" className="mypage-v14-menu">
        <Link to="/mypage/profile" className="mypage-v14-item">
          <span className="mypage-v14-icon" aria-hidden="true"><MyPageIcon name="user-edit" /></span>
          <span className="mypage-v14-item-text"><strong>내 정보 수정</strong><small>닉네임과 로그인 정보</small></span>
          <span className="mypage-v14-chevron" aria-hidden="true"><MyPageIcon name="chevron" /></span>
        </Link>
        <button type="button" className="mypage-v14-item" onClick={logout}>
          <span className="mypage-v14-icon" aria-hidden="true"><MyPageIcon name="logout" /></span>
          <span className="mypage-v14-item-text"><strong>로그아웃</strong></span>
          <span className="mypage-v14-chevron" aria-hidden="true"><MyPageIcon name="chevron" /></span>
        </button>
      </nav>
    </section>
  </main>;
}
