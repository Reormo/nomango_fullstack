import React from "react";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import MyReviews from "./MyReviews";
import { getMyReviewsApi } from "../api/myReviewsApi";

jest.mock("../api/myReviewsApi", () => ({ getMyReviewsApi: jest.fn() }));
jest.mock("../utils/useSessionKey", () => ({ __esModule: true, default: () => "account:test" }));
jest.mock("../utils/authState", () => ({ getAuthSnapshot: () => ({ accountKey: "account:test" }) }));

const view = () => render(<MemoryRouter><MyReviews /></MemoryRouter>);
beforeEach(() => jest.clearAllMocks());

test("my reviews show owned review details and link back to the place", async () => {
  getMyReviewsApi.mockResolvedValue({ page: 0, totalPages: 1, totalElements: 1, content: [{
    id: 7, placeId: 18, placeName: "오사카성", comment: "좋았어요",
    rating: 5, photos: ["https://example.com/review.jpg"],
  }] });
  view();
  expect(await screen.findByText("좋았어요")).toBeInTheDocument();
  expect(screen.getByRole("link", { name: "오사카성" })).toHaveAttribute("href", "/detail?id=18");
  expect(screen.getByText("작성한 리뷰 1개")).toBeInTheDocument();
  expect(screen.getByRole("img", { name: "작성한 리뷰 첨부 사진" })).toHaveAttribute("src", "https://example.com/review.jpg");
});

test("empty, failure and retry are not disguised as a successful empty list", async () => {
  getMyReviewsApi.mockRejectedValueOnce(new Error("offline"));
  getMyReviewsApi.mockResolvedValueOnce({ page: 0, totalPages: 0, totalElements: 0, content: [] });
  view();
  fireEvent.click(await screen.findByRole("button", { name: "다시 조회" }));
  expect(await screen.findByText("아직 작성한 리뷰가 없어요.")).toBeInTheDocument();
});

test("paging changes the actual authenticated review query", async () => {
  getMyReviewsApi.mockImplementation(async page => ({
    page, totalPages: 2, totalElements: 11,
    content: [{ id: page + 1, placeId: 10 + page, placeName: "방문 장소", comment: "후기 " + page, rating: 4, photos: [] }],
  }));
  view();
  await screen.findByText("후기 0");
  fireEvent.click(screen.getByRole("button", { name: "다음" }));
  expect(await screen.findByText("후기 1")).toBeInTheDocument();
  await waitFor(() => expect(getMyReviewsApi).toHaveBeenCalledWith(1, expect.any(Object)));
});
