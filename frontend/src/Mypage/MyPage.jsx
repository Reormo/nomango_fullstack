import React from "react";
import { Link, useNavigate } from "react-router-dom";
import useReadQuery from "../utils/useReadQuery";
import useSessionKey from "../utils/useSessionKey";
import { getAuthSnapshot } from "../utils/authState";
import { getMyProfileApi } from "../api/profileApi";
import { readCurrentRole } from "../Admin/AdminAccessGuard";
import { clearAuthenticatedUserStorage } from "../utils/authStorage";
import "./MyPage.css";

function MenuIcon({ type }) {
  const common = { fill: "none", stroke: "currentColor", strokeWidth: 1.8, strokeLinecap: "round", strokeLinejoin: "round" };
  const paths = {
    plane: <><path d="M21 3 10 14M21 3l-6 18-4-7-7-4 17-7Z" /></>,
    bookmark: <path d="M6 4h12v17l-6-4-6 4V4Z" />,
    recent: <><path d="M3 12a9 9 0 1 0 3-6.7L3 8"/><path d="M3 3v5h5M12 7v5l3 2" /></>,
    inquiry: <><path d="M4 5h16v12H8l-4 4V5Z"/><path d="M8 10h8M8 13h5"/></>,
    account: <><circle cx="12" cy="8" r="4"/><path d="M4 21c1-5 4-7 8-7s7 2 8 7"/></>,
    exit: <><path d="M9 4H4v16h5M14 7l5 5-5 5M19 12H8"/></>,
  };
  return <svg viewBox="0 0 24 24" width="22" height="22" aria-hidden="true" {...common}>{paths[type] || paths.account}</svg>;
}

function MenuLink({ to, label, hint, icon }) {
  return <Link to={to} className="v14-menu-link">
    <span className="v14-menu-icon"><MenuIcon type={icon} /></span>
    <span className="v14-menu-copy"><strong>{label}</strong>{hint && <small>{hint}</small>}</span>
    <span className="v14-menu-chevron" aria-hidden="true">›</span>
  </Link>;
}

export default function MyPage() {
  const navigate = useNavigate();
  const account = useSessionKey();
  const credentialVersion = getAuthSnapshot().credentialVersion;
  const profile = useReadQuery(`${account}:${credentialVersion}:mypage-profile`,
    signal => getMyProfileApi({ signal }), account !== "anonymous",
    () => getAuthSnapshot().accountKey === account &&
      getAuthSnapshot().credentialVersion === credentialVersion);
  const person = profile.data;
  let isAdmin = false;
  try { isAdmin = readCurrentRole() === "admin"; } catch { /* Keep admin links hidden for unknown roles. */ }

  const signOut = () => {
    clearAuthenticatedUserStorage();
    navigate("/login", { replace: true });
  };

  return <main className="v14-mypage">
    <header className="v14-profile">
      <div className="v14-avatar" aria-hidden="true"><MenuIcon type="account" /></div>
      <div className="v14-profile-copy">
        <span className="v14-profile-kicker">마이페이지</span>
        <h1>{profile.status === "loading" && !person ? "불러오는 중..." : person?.nickname || "여행자"} 님</h1>
        <p>{person?.emailAvailable ? person.email : "이메일 정보 없음"}</p>
        {person?.provider && <small className="v14-provider">
          {({LOCAL:"이메일",KAKAO:"카카오",GOOGLE:"구글"})[person.provider] || "외부"} 로그인
        </small>}
      </div>
    </header>
    {profile.status === "error" && <div className="v14-profile-alert" role="alert">
      프로필을 불러오지 못했어요.
      <button type="button" onClick={profile.retry}>다시 조회</button>
    </div>}

    <section className="v14-menu-section" aria-labelledby="v14-records">
      <h2 id="v14-records">나의 여행 기록</h2>
      <nav aria-label="나의 여행 기록">
        <MenuLink to="/mypage/past-trips" icon="plane" label="지난 여행" hint="종료된 여행 일정을 다시 보기" />
        <MenuLink to="/saved-places" icon="bookmark" label="저장한 장소" hint="내 장소와 폴더 보기" />
        <MenuLink to="/mypage/recent-places" icon="recent" label="최근 본 장소" hint="최근 둘러본 장소" />
      </nav>
    </section>

    <section className="v14-menu-section" aria-labelledby="v14-support">
      <h2 id="v14-support">고객지원</h2>
      <nav aria-label="고객지원">
        <MenuLink to="/inquiry" icon="inquiry" label="1:1 문의 및 문의 내역" />
        {isAdmin && <MenuLink to="/admin" icon="account" label="관리자 페이지" />}
      </nav>
    </section>

    <section className="v14-menu-section" aria-labelledby="v14-account">
      <h2 id="v14-account">계정</h2>
      <button type="button" className="v14-menu-link v14-signout" onClick={signOut}>
        <span className="v14-menu-icon"><MenuIcon type="exit" /></span>
        <span className="v14-menu-copy"><strong>로그아웃</strong></span>
        <span className="v14-menu-chevron" aria-hidden="true">›</span>
      </button>
    </section>
  </main>;
}
