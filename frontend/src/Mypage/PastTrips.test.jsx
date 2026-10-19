import React from "react";
import { render, screen, fireEvent } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import PastTrips from "./PastTrips";
import { getTripsApi } from "../api/tripApi";

jest.mock("../api/tripApi", () => ({ getTripsApi: jest.fn() }));
jest.mock("../utils/useSessionKey", () => ({ __esModule: true, default: () => "account:test" }));
jest.mock("../utils/authState", () => ({ getAuthSnapshot: () => ({ accountKey: "account:test" }) }));

const view = () => render(<MemoryRouter initialEntries={["/mypage/past-trips"]}>
  <Routes>
    <Route path="/mypage/past-trips" element={<PastTrips />} />
    <Route path="/route-result" element={<p>여행 상세 화면</p>} />
    <Route path="/schedule" element={<p>일정 화면</p>} />
  </Routes>
</MemoryRouter>);
beforeEach(() => jest.clearAllMocks());

test("only ended trips are displayed; destination links to existing trip detail", async () => {
  getTripsApi.mockResolvedValue([
    { id:11,title:"지난 홍콩 여행",destination:"홍콩",startDate:"2020-01-01",endDate:"2020-01-04" },
    { id:22,title:"다가올 여행",destination:"오사카",startDate:"2099-01-01",endDate:"2099-01-07" },
    { id:33,title:"날짜 미정 여행",destination:"제주" },
  ]);
  view();
  expect(await screen.findByRole("link", { name: /지난 홍콩 여행/ })).toHaveAttribute("href", "/route-result?id=11");
  expect(screen.queryByText("다가올 여행")).not.toBeInTheDocument();
  expect(screen.queryByText("날짜 미정 여행")).not.toBeInTheDocument();
  fireEvent.click(screen.getByRole("link", { name: /지난 홍콩 여행/ }));
  expect(await screen.findByText("여행 상세 화면")).toBeInTheDocument();
  expect(getTripsApi).toHaveBeenCalledTimes(1);
});

test("empty records offer a working route to upcoming schedules", async () => {
  getTripsApi.mockResolvedValue([]);
  view();
  expect(await screen.findByRole("heading", { name: "아직 지난 여행이 없어요" })).toBeInTheDocument();
  fireEvent.click(screen.getByRole("link", { name: "내 일정 보기" }));
  expect(await screen.findByText("일정 화면")).toBeInTheDocument();
});

test("past trips failure is retryable and never fabricated as an empty past history", async () => {
  getTripsApi.mockRejectedValueOnce(new Error("offline")).mockResolvedValueOnce([
    { id:71, title:"확인된 여행",startDate:"2020-02-01",endDate:"2020-02-03" },
  ]);
  view();
  fireEvent.click(await screen.findByRole("button", { name: "다시 조회" }));
  expect(await screen.findByRole("link", { name: /확인된 여행/ })).toBeInTheDocument();
  expect(getTripsApi).toHaveBeenCalledTimes(2);
});
