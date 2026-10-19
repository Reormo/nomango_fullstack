import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import useSessionKey from "../utils/useSessionKey";
import useReadQuery from "../utils/useReadQuery";
import { getAuthSnapshot } from "../utils/authState";
import { getMyProfileApi, updateMyNicknameApi } from "../api/profileApi";
import "./MyPage.css";

const PROVIDERS = { LOCAL: "이메일", KAKAO: "카카오", GOOGLE: "구글" };

export default function MyProfile() {
  const account = useSessionKey();
  const version = getAuthSnapshot().credentialVersion;
  const query = useReadQuery(`${account}:${version}:mypage-edit-profile`,
    signal => getMyProfileApi({ signal }), account !== "anonymous",
    () => getAuthSnapshot().accountKey === account &&
      getAuthSnapshot().credentialVersion === version);
  const profile = query.data;
  const [nickname, setNickname] = useState("");
  const [isSaving, setIsSaving] = useState(false);
  const [message, setMessage] = useState("");
  const [saved, setSaved] = useState(false);

  useEffect(() => { if (profile) setNickname(profile.nickname); }, [profile]);

  const submit = async event => {
    event.preventDefault();
    if (isSaving || !profile) return;
    const proposed = nickname.trim();
    if (proposed.length < 2 || proposed.length > 20) {
      setMessage("닉네임은 2~20자로 입력해 주세요."); setSaved(false); return;
    }
    setIsSaving(true); setMessage("");
    try {
      const updated = await updateMyNicknameApi(proposed);
      setNickname(updated.nickname);
      setSaved(true); setMessage("닉네임이 변경됐어요.");
    } catch {
      setSaved(false); setMessage("닉네임을 변경하지 못했어요. 다시 시도해 주세요.");
    } finally { setIsSaving(false); }
  };

  return <main className="mypage-v14 mypage-v14-subpage">
    <header className="mypage-v14-pagehead"><Link to="/mypage" aria-label="마이페이지로 돌아가기">‹</Link><h1>내 정보 수정</h1></header>
    {query.status === "loading" && !profile && <p role="status">프로필을 확인하는 중...</p>}
    {query.status === "error" && <div role="alert" className="mypage-v14-message">
      프로필을 불러오지 못했어요. <button type="button" onClick={query.retry}>다시 조회</button>
    </div>}
    {profile && <>
      <form className="mypage-v14-form" onSubmit={submit}>
        <label htmlFor="mypage-nickname">닉네임</label>
        <input id="mypage-nickname" value={nickname} maxLength={20}
          onChange={e => { setNickname(e.target.value); setMessage(""); setSaved(false); }} disabled={isSaving} />
        <label>로그인 방식</label><p>{PROVIDERS[profile.provider]}</p>
        <label>이메일</label><p>{profile.emailAvailable ? profile.email : "연결된 로그인 계정에서 관리해 주세요."}</p>
        {message && <p role={saved ? "status" : "alert"}>{message}</p>}
        <button type="submit" disabled={isSaving || nickname.trim() === profile.nickname}>
          {isSaving ? "저장하는 중..." : "닉네임 저장"}
        </button>
      </form>
      {profile.provider === "LOCAL" && <div className="mypage-v14-account-extra">
        <h2>비밀번호 재설정</h2>
        <p>등록한 이메일로 본인 인증 후 비밀번호를 변경할 수 있어요.</p>
        <Link to="/find-password">이메일 인증하고 비밀번호 변경하기 ›</Link>
      </div>}
    </>}
  </main>;
}
