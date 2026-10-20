import React from "react";
import { fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { MemoryRouter, Route, Routes, useLocation } from "react-router-dom";
import TripDetailPage from "./TripDetailPage";
import useTripResult from "./useTripResult";
import { getTripPlacesApi, optimizeTripDayApi } from "../api/tripApi";
jest.mock("./useTripResult", () => ({ __esModule: true, default: jest.fn() }));
jest.mock("../utils/useSessionKey", () => ({ __esModule: true, default: () => "account:test" }));
jest.mock("../utils/authState", () => ({ getAuthSnapshot: () => ({ accountKey: "account:test" }) }));
jest.mock("../api/tripApi", () => ({ getTripPlacesApi: jest.fn(), optimizeTripDayApi: jest.fn() }));

const shortTrip = { id: 12, title: "오사카 여행", destination: "오사카",
  startDate: "2026-11-12", endDate: "2026-11-15", latitude: null, longitude: null };
const places = [
  { tripPlaceId: 1, id: 1, day: 1, visitOrder: 1, placeName: "오사카성", address: "일본 오사카", memo: "" },
  { tripPlaceId: 2, id: 2, day: 1, visitOrder: 2, placeName: "도톤보리", address: "난바", memo: "야경 보기" },
];
let reload;
const data = (trip = shortTrip, entries = places, timelines = {}) => ({
  status: "success", trip, places: entries, timelines, retry: reload,
});
const Locator = () => { const location = useLocation(); return <output>{location.pathname + location.search}</output>; };
const mount = () => render(<MemoryRouter initialEntries={["/route-result?id=12"]}><Routes>
  <Route path="/route-result" element={<><TripDetailPage/><Locator/></>}/>
</Routes></MemoryRouter>);
beforeEach(() => {
  jest.clearAllMocks();
  reload = jest.fn();
  useTripResult.mockImplementation(() => data());
});

test("approved detail has only list/button view switch, no redundant heading or day count", () => {
  mount();
  expect(screen.getByRole("heading", { name: "오사카 여행" })).toBeInTheDocument();
  expect(screen.getByRole("button", { name: "목록형" })).toHaveAttribute("aria-pressed", "true");
  expect(screen.getByRole("button", { name: "버튼형" })).toHaveAttribute("aria-pressed", "false");
  expect(screen.queryByText("일정 보기")).not.toBeInTheDocument();
  expect(screen.queryByText("4일")).not.toBeInTheDocument();
  expect(screen.getByText("3박 4일")).toBeInTheDocument();
  expect(screen.getByRole("button", { name: "경로 최적화" })).toBeInTheDocument();
  expect(screen.getByRole("button", { name: "지도 보기" })).toBeInTheDocument();
  expect(screen.getByRole("button", { name: "편집하기" })).toBeInTheDocument();
  expect(screen.getAllByRole("heading", { name: /일차/ })).toHaveLength(4);
  expect(screen.getByText("도톤보리")).toBeInTheDocument();
});
test("button mode allows choosing days and displays no other day", () => {
  mount();
  fireEvent.click(screen.getByRole("button", { name: "버튼형" }));
  const tabs = screen.getByRole("group", { name: "일차 선택" });
  expect(within(tabs).getAllByRole("button")).toHaveLength(4);
  fireEvent.click(within(tabs).getByRole("button", { name: "2일차 11.13" }));
  expect(screen.getByRole("region", { name: "2일차 일정" })).toBeInTheDocument();
  expect(screen.queryByRole("region", { name: "1일차 일정" })).not.toBeInTheDocument();
  expect(screen.getByText("아직 추가된 장소가 없어요.")).toBeInTheDocument();
});
test("long trip defaults to horizontal day button navigation, and user can switch to full list", () => {
  useTripResult.mockImplementation(() => data({ ...shortTrip,
    startDate: "2026-11-01", endDate: "2026-11-15" }, []));
  mount();
  expect(screen.getByRole("button", { name: "버튼형" })).toHaveAttribute("aria-pressed", "true");
  expect(within(screen.getByRole("group", { name: "일차 선택" })).getAllByRole("button")).toHaveLength(15);
  expect(screen.getAllByRole("heading", { name: /일차/ })).toHaveLength(1);
  fireEvent.click(screen.getByRole("button", { name: "목록형" }));
  expect(screen.getAllByRole("heading", { name: /일차/ })).toHaveLength(15);
});
test("new empty trip does not invent map/place data, but keeps CTA visible", () => {
  useTripResult.mockImplementation(() => data(shortTrip, []));
  mount();
  expect(screen.getAllByText("아직 추가된 장소가 없어요.")).toHaveLength(4);
  expect(screen.queryByRole("img", { name: /지도/ })).not.toBeInTheDocument();
  fireEvent.click(screen.getByRole("button", { name: "경로 최적화" }));
  expect(screen.getByText(/장소를 두 곳 이상 추가하고/)).toBeInTheDocument();
  expect(optimizeTripDayApi).not.toHaveBeenCalled();
});
test("optimization requires a confirmation and validates saved server place order", async () => {
  const trip = { ...shortTrip, latitude: 34.7, longitude: 135.5 };
  useTripResult.mockImplementation(() => data(trip));
  optimizeTripDayApi.mockResolvedValue(places);
  getTripPlacesApi.mockResolvedValue(places);
  const confirm = jest.spyOn(window, "confirm").mockReturnValue(true);
  try {
    mount();
    fireEvent.click(screen.getByRole("button", { name: "경로 최적화" }));
    fireEvent.click(screen.getByRole("button", { name: "선택한 일차 최적화" }));
    await waitFor(() => expect(optimizeTripDayApi).toHaveBeenCalledTimes(1));
    expect(optimizeTripDayApi).toHaveBeenCalledWith({ tripId: "12", day: 1 });
    await waitFor(() => expect(reload).toHaveBeenCalledTimes(1));
    expect(screen.getByText("1일차 경로를 최적화했어요.")).toBeInTheDocument();
  } finally { confirm.mockRestore(); }
});
test("uncertain optimization never retries the POST automatically", async () => {
  const trip = { ...shortTrip, latitude: 34.7, longitude: 135.5 };
  useTripResult.mockImplementation(() => data(trip));
  optimizeTripDayApi.mockRejectedValueOnce({ response: { status: 500 } });
  const confirm = jest.spyOn(window, "confirm").mockReturnValue(true);
  try {
    mount();
    fireEvent.click(screen.getByRole("button", { name: "경로 최적화" }));
    fireEvent.click(screen.getByRole("button", { name: "선택한 일차 최적화" }));
    expect(await screen.findByText(/최적화 적용 여부를 확인하지 못했어요/)).toBeInTheDocument();
    expect(optimizeTripDayApi).toHaveBeenCalledTimes(1);
    fireEvent.click(screen.getByRole("button", { name: "일정 다시 조회" }));
    expect(reload).toHaveBeenCalledTimes(1);
    expect(optimizeTripDayApi).toHaveBeenCalledTimes(1);
  } finally { confirm.mockRestore(); }
});
test("missing trip id does not reveal fake content", () => {
  useTripResult.mockImplementation(() => ({ status:"invalid", error:"유효한 일정 ID가 필요합니다.", places: [], trip:null, timelines:{} }));
  mount();
  expect(screen.getByRole("heading", { name:"일정을 확인할 수 없어요" })).toBeInTheDocument();
  expect(screen.queryByRole("button",{name:"경로 최적화"})).not.toBeInTheDocument();
});
