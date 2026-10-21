import React from "react";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import TripInlineEditor from "./TripInlineEditor";
import { getTripPlacesApi, updateTripPlaceManualOrderApi,
  updateTripPlaceMemoApi, updateTripPlaceScheduleApi } from "../api/tripApi";

jest.mock("../api/tripApi", () => ({
  getTripPlacesApi: jest.fn(), updateTripPlaceManualOrderApi: jest.fn(),
  updateTripPlaceMemoApi: jest.fn(), updateTripPlaceScheduleApi: jest.fn(),
}));
const places = [
  { tripPlaceId: 1, placeId: 101, placeName: "호텔", day: 1, visitOrder: 1,
    arrivalTime: "09:00", isStartPoint: true, memo: "" },
  { tripPlaceId: 2, placeId: 102, placeName: "오사카성", day: 1, visitOrder: 2,
    arrivalTime: "10:00", isFixed: false, memo: "" },
];
const refresh = jest.fn();
const openPlace = jest.fn();
const mount = (opts = {}) => render(<TripInlineEditor tripId="12"
  day={{ day: 1, places }} onRefresh={refresh} onPlaceDetail={openPlace} {...opts}/>);
beforeEach(() => {
  jest.clearAllMocks();
  refresh.mockResolvedValue(undefined);
  updateTripPlaceScheduleApi.mockResolvedValue({ id:2 });
  updateTripPlaceMemoApi.mockResolvedValue({ id:2 });
  getTripPlacesApi.mockResolvedValue(places);
});
test("pencil opens a compact editor without route optimization or day-level time fields", () => {
  mount();
  expect(screen.queryByText("경로 최적화")).not.toBeInTheDocument();
  expect(screen.queryByLabelText("마지막 도착 시간")).not.toBeInTheDocument();
  fireEvent.click(screen.getByRole("button", { name: "오사카성 방문 정보 수정" }));
  expect(screen.getByLabelText("메모")).toHaveAttribute("rows", "2");
  expect(screen.getByLabelText("방문 시각")).toHaveValue("10:00");
  expect(screen.getByLabelText("이 시간에 꼭 방문")).not.toBeChecked();
  expect(screen.getByRole("button", { name: "오사카성 장소 상세 보기" })).toBeInTheDocument();
  fireEvent.click(screen.getByRole("button", { name: "오사카성 장소 상세 보기" }));
  expect(openPlace).toHaveBeenCalledWith(places[1]);
});
test("one compact save persists booking and memo without modifying stay or travel", async () => {
  mount();
  fireEvent.click(screen.getByRole("button", { name: "오사카성 방문 정보 수정" }));
  fireEvent.change(screen.getByLabelText("방문 시각"), { target: { value: "11:30" } });
  fireEvent.click(screen.getByLabelText("이 시간에 꼭 방문"));
  fireEvent.change(screen.getByLabelText("메모"), { target: { value: "성 산책" } });
  fireEvent.click(screen.getByRole("button", { name: "저장" }));
  await waitFor(() => expect(updateTripPlaceScheduleApi).toHaveBeenCalledWith({
    tripId:"12", day:1, tripPlaceId:"2", schedule:{ fixed:true, arrivalTime:"11:30" },
  }));
  await waitFor(() => expect(updateTripPlaceMemoApi).toHaveBeenCalledWith({
    tripId:"12", day:1, tripPlaceId:"2", memo:"성 산책",
  }));
  expect(refresh).toHaveBeenCalledTimes(1);
  expect(updateTripPlaceManualOrderApi).not.toHaveBeenCalled();
});
test("inline bottom add navigates to dedicated picker instead of opening an old panel", () => {
  const onAddPlaces = jest.fn();
  mount({ onAddPlaces });
  fireEvent.click(screen.getByRole("button", { name: "＋ 장소 추가" }));
  expect(onAddPlaces).toHaveBeenCalledTimes(1);
  expect(screen.queryByRole("searchbox", { name: "추가할 장소 검색" })).not.toBeInTheDocument();
});
