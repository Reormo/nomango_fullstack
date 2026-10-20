import React from "react";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter, Route, Routes, useLocation } from "react-router-dom";
import TripEditPage from "./TripEditPage";
import useTripResult from "./useTripResult";
import { addPlaceToTripApi, setTripStartPlaceApi, updateTripPlaceMemoApi,
  updateTripPlaceOrderApi, updateTripPlaceScheduleApi } from "../api/tripApi";
import { searchPlacesApi, getFoldersApi, getFolderPlacesApi } from "../api/placeApi";

jest.mock("./useTripResult", () => ({ __esModule: true, default: jest.fn() }));
jest.mock("../utils/useSessionKey", () => ({ __esModule: true, default: () => "account:test" }));
jest.mock("../api/tripApi", () => ({
  addPlaceToTripApi: jest.fn(), getTripPlacesApi: jest.fn(), setTripStartPlaceApi: jest.fn(),
  updateTripPlaceMemoApi: jest.fn(), updateTripPlaceOrderApi: jest.fn(), updateTripPlaceScheduleApi: jest.fn(),
}));
jest.mock("../api/placeApi", () => ({
  searchPlacesApi: jest.fn(), getFoldersApi: jest.fn(), getFolderPlacesApi: jest.fn(),
}));
const trip = { id: 12, title: "오사카 여행", startDate:"2026-11-12", endDate:"2026-11-13" };
const places = [
  { tripPlaceId: 1, day: 1, visitOrder: 1, placeName: "오사카성", placeId: 101, memo:"성 둘러보기", latitude: 34.68, longitude: 135.5 },
  { tripPlaceId: 2, day: 1, visitOrder: 2, placeName: "식당", placeId: 102, memo:"", latitude:34.67, longitude:135.5, isFixed:true, arrivalTime:"12:00" },
];
const retry = jest.fn();
const Locator = () => { const location = useLocation(); return <output>{location.pathname + location.search}</output>; };
const mount = () => render(<MemoryRouter initialEntries={["/route-edit?id=12&day=1"]}>
  <Routes><Route path="/route-edit" element={<TripEditPage/>}/>
    <Route path="/route-optimize" element={<Locator/>}/>
    <Route path="/route-result" element={<Locator/>}/></Routes>
</MemoryRouter>);
beforeEach(() => {
  window.localStorage.clear();
  jest.clearAllMocks();
  useTripResult.mockImplementation(() => ({ status:"success", trip, places, timelines:{}, retry }));
  retry.mockResolvedValue(undefined);
  searchPlacesApi.mockResolvedValue([{ id: 103, name:"도톤보리" }]);
  getFoldersApi.mockResolvedValue([]);
  getFolderPlacesApi.mockResolvedValue([]);
  addPlaceToTripApi.mockResolvedValue({ id:3,placeName:"도톤보리" });
  updateTripPlaceScheduleApi.mockResolvedValue({ id:1 });
  updateTripPlaceMemoApi.mockResolvedValue({ id:1 });
  setTripStartPlaceApi.mockResolvedValue({ id:1 });
});
afterEach(() => window.localStorage.clear());
test("editor hides stay and travel inputs and keeps booking checkbox in place edit", async () => {
  mount();
  expect(screen.getByRole("heading", {name:"일정 편집"})).toBeInTheDocument();
  expect(screen.queryByText("예상 체류 시간")).not.toBeInTheDocument();
  fireEvent.click(screen.getAllByRole("button", {name:"수정"})[0]);
  fireEvent.change(screen.getByLabelText("방문 시각"), {target:{value:"10:30"}});
  fireEvent.click(screen.getByLabelText("이 시간에 꼭 방문"));
  fireEvent.click(screen.getByRole("button",{name:"방문 시간 저장"}));
  await waitFor(() => expect(updateTripPlaceScheduleApi).toHaveBeenCalledWith({
    tripId:"12", day:1, tripPlaceId:"1", schedule:{fixed:true,arrivalTime:"10:30"},
  }));
});
test("search adds real place by owned trip API, not demo data", async () => {
  mount();
  fireEvent.click(screen.getByRole("button",{name:/장소 추가/}));
  fireEvent.change(screen.getByRole("textbox",{name:"추가할 장소 검색"}), {target:{value:"도톤보리"}});
  fireEvent.click(screen.getByRole("button",{name:"검색"}));
  expect(await screen.findByText("도톤보리")).toBeInTheDocument();
  fireEvent.click(screen.getByRole("button",{name:"추가"}));
  await waitFor(() => expect(addPlaceToTripApi).toHaveBeenCalledWith({
    tripId:"12",placeId:103,day:1,visitOrder:3,
  }));
  expect(retry).toHaveBeenCalled();
});
test("editor links to optimization with the selected day", () => {
  mount();
  fireEvent.click(screen.getByRole("button",{name:"경로 최적화"}));
  expect(screen.getByText("/route-optimize?id=12&day=1")).toBeInTheDocument();
});
test("optional departure time is browser-local and does not trigger server mutation", () => {
  mount();
  fireEvent.change(screen.getByLabelText(/출발 시간/),{target:{value:"08:30"}});
  expect(window.localStorage.length).toBeGreaterThan(0);
  expect(updateTripPlaceScheduleApi).not.toHaveBeenCalled();
});
