import React from "react";
import { fireEvent, render, screen, within } from "@testing-library/react";
import { MemoryRouter, Route, Routes, useLocation } from "react-router-dom";
import TripOptimizationPage from "./TripOptimizationPage";
import useTripResult from "./useTripResult";
import { optimizeTripDayApi } from "../api/tripApi";

jest.mock("./useTripResult", () => ({ __esModule: true, default: jest.fn() }));
jest.mock("../utils/useSessionKey", () => ({ __esModule: true, default: () => "account:test" }));
jest.mock("../api/tripApi", () => ({ optimizeTripDayApi: jest.fn() }));
const trip = { id: 12, title: "오사카 여행", startDate: "2026-11-12", endDate: "2026-11-13" };
const places = [
  { tripPlaceId: 1, day: 1, visitOrder: 1, placeName: "숙소", latitude: 34.69, longitude: 135.50, isStartPoint: true, stayDuration: 60 },
  { tripPlaceId: 2, day: 1, visitOrder: 2, placeName: "오사카성", latitude: 34.685, longitude: 135.524, stayDuration: 60 },
  { tripPlaceId: 3, day: 1, visitOrder: 3, placeName: "점심 식당", latitude: 34.67, longitude: 135.50, isFixed: true, arrivalTime: "12:00", stayDuration: 60 },
  { tripPlaceId: 4, day: 1, visitOrder: 4, placeName: "도톤보리", latitude: 34.67, longitude: 135.503, stayDuration: 60 },
  { tripPlaceId: 5, day: 1, visitOrder: 5, placeName: "숙소 도착", latitude: 34.69, longitude: 135.5, stayDuration: 60 },
];
const Locator = () => { const location = useLocation(); return <output>{location.pathname + location.search}</output>; };
const mount = () => render(<MemoryRouter initialEntries={["/route-optimize?id=12&day=1"]}>
  <Routes>
    <Route path="/route-optimize" element={<TripOptimizationPage/>}/>
    <Route path="/route-result" element={<Locator/>}/>
  </Routes>
</MemoryRouter>);
beforeEach(() => {
  window.localStorage.clear();
  jest.clearAllMocks();
  useTripResult.mockImplementation(() => ({ status: "success", trip, places, timelines: {}, account: "account:test" }));
});
afterEach(() => window.localStorage.clear());

test("quick and careful modes do not call the mutating POST API", () => {
  mount();
  expect(screen.getByRole("button", { name: /빠르게 정렬/ })).toHaveAttribute("aria-pressed", "true");
  fireEvent.click(screen.getByRole("button", { name: /꼼꼼한 최적화/ }));
  expect(screen.getByText("시간 기준 구간")).toBeInTheDocument();
  expect(screen.getByRole("region", { name: "구간 1" })).toBeInTheDocument();
  expect(screen.getByRole("heading", { name: "구간 A" })).toBeInTheDocument();
  expect(screen.getByRole("button", { name: "오사카성 드래그하여 순서 또는 구간 이동" })).toBeInTheDocument();
  expect(optimizeTripDayApi).not.toHaveBeenCalled();
});
test("stay time edit and travel input lead to detailed After and simple Before switch", () => {
  mount();
  fireEvent.click(screen.getByRole("button", { name: /꼼꼼한 최적화/ }));
  fireEvent.click(screen.getAllByRole("button", { name: "수정" })[0]);
  expect(screen.getByText(/기본 60분/)).toBeInTheDocument();
  fireEvent.click(screen.getByRole("button", { name: "90분" }));
  expect(screen.getByText("예상 체류 90분")).toBeInTheDocument();
  fireEvent.click(screen.getAllByRole("button", { name: "이동 시간 수정" })[0]);
  expect(screen.getByText(/현재 방문 순서에 해당하는 이동 시간/)).toBeInTheDocument();
  const input = screen.getAllByRole("spinbutton").find(e => /이동 시간/.test(e.getAttribute("aria-label")));
  fireEvent.change(input, { target: { value: "34" } }); fireEvent.blur(input);
  fireEvent.click(screen.getByRole("button", { name: "상세 일정 미리보기 →" }));
  expect(screen.getByRole("heading", { name: "최적화한 상세 시간표" })).toBeInTheDocument();
  expect(screen.getAllByText(/이동 \d+분/).length).toBeGreaterThan(0);
  fireEvent.click(screen.getByRole("button", { name: "Before · 직접 만든 일정" }));
  expect(screen.getByRole("heading", { name: "직접 만든 일정" })).toBeInTheDocument();
  expect(screen.queryByRole("heading", { name: "최적화한 상세 시간표" })).not.toBeInTheDocument();
  expect(optimizeTripDayApi).not.toHaveBeenCalled();
});
test("applies only to browser-local optimized version, never writes original trip", () => {
  mount();
  fireEvent.click(screen.getByRole("button", { name: "상세 일정 미리보기 →" }));
  fireEvent.click(screen.getByRole("button", { name: "최적화안 적용" }));
  expect(screen.getByText("/route-result?id=12")).toBeInTheDocument();
  expect(optimizeTripDayApi).not.toHaveBeenCalled();
});
test("missing coordinates block estimation instead of synthesizing a location", () => {
  useTripResult.mockImplementation(() => ({ status: "success", trip,
    places: places.map(p => p.tripPlaceId === 2 ? { ...p, longitude: null } : p), timelines: {}, account:"account:test" }));
  mount();
  expect(screen.getByText(/좌표가 없는 장소/)).toBeInTheDocument();
  expect(screen.getByRole("button", { name: "상세 일정 미리보기 →" })).toBeDisabled();
});
