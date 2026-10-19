import React, { useState } from "react";
import { Link } from "react-router-dom";
import useReadQuery from "../utils/useReadQuery";
import useSessionKey from "../utils/useSessionKey";
import { getAuthSnapshot } from "../utils/authState";
import { getMyReviewsApi } from "../api/myReviewsApi";
import "./MyPage.css";

export default function MyReviews() {
  const account = useSessionKey();
  const [page, setPage] = useState(0);
  const query = useReadQuery(`${account}:my-reviews:${page}`,
    signal => getMyReviewsApi(page, { signal }), account !== "anonymous",
    () => getAuthSnapshot().accountKey === account);
  const data = query.data;

  return <main className="mypage-v14 mypage-v14-subpage">
    <header className="mypage-v14-pagehead">
      <Link to="/mypage" aria-label="마이페이지로 돌아가기">‹</Link>
      <h1>작성한 리뷰</h1>
    </header>
    {query.status === "loading" && !data && <p role="status">작성한 리뷰를 불러오는 중...</p>}
    {query.status === "error" && <div role="alert" className="mypage-v14-message">
      {data ? "최신 리뷰를 확인하지 못했어요." : "작성한 리뷰를 불러오지 못했어요."}
      <button type="button" onClick={query.retry}>다시 조회</button>
    </div>}
    {data && <>
      <p className="mypage-v14-summary">작성한 리뷰 {data.totalElements}개</p>
      {data.totalElements === 0
        ? <div className="mypage-v14-empty">아직 작성한 리뷰가 없어요.
            <Link to="/recommend">여행지 둘러보기</Link>
          </div>
        : <ul className="mypage-v14-reviews">
          {data.content.map(review => <li key={review.id}>
            <div className="mypage-v14-review-heading">
              <Link to={`/detail?id=${encodeURIComponent(review.placeId)}`}>{review.placeName}</Link>
              <span aria-label={`별점 ${review.rating}점`}>★ {review.rating}</span>
            </div>
            <p>{review.comment}</p>
            {review.photos.length > 0 && <div className="mypage-v14-review-photos">
              {review.photos.map(url => <img key={url} src={url} alt="작성한 리뷰 첨부 사진" loading="lazy" />)}
            </div>}
          </li>)}
        </ul>}
      {data.totalPages > 1 && <nav className="mypage-v14-pager" aria-label="내 리뷰 페이지">
        <button type="button" disabled={page === 0} onClick={() => setPage(p => p - 1)}>이전</button>
        <span>{page + 1} / {data.totalPages}</span>
        <button type="button" disabled={page >= data.totalPages - 1} onClick={() => setPage(p => p + 1)}>다음</button>
      </nav>}
    </>}
  </main>;
}
