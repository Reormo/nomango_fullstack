import { getPastTrips, readTripDate, getLocalDayKey, formatTripDate } from "./pastTrips";
test("past trips require a real end date strictly before local today", () => {
  const trips = [
    {id:1,title:"어제 여행",startDate:"2026-01-01",endDate:"2026-01-09"},
    {id:2,title:"오늘 여행",startDate:"2026-01-10",endDate:"2026-01-10"},
    {id:3,title:"미래 여행",startDate:"2026-02-01",endDate:"2026-02-05"},
    {id:4,title:"날짜 없는 일정"},
    {id:5,title:"오래된 여행",startDate:"2025-05-01",endDate:"2025-05-02"},
    {id:6,title:"잘못된 날짜",startDate:"2026-02-30",endDate:"2026-02-30"},
  ];
  expect(getPastTrips(trips,new Date(2026,0,10)).map(t=>t.id)).toEqual([1,5]);
});
test("date comparisons do not parse invalid calendar dates or fabricate a visit", () => {
  expect(readTripDate("2026-02-29")).toBeNull();
  expect(readTripDate("2024-02-29")).toBe("2024-02-29");
  expect(readTripDate("2026-10-20T10:00:00")).toBe("2026-10-20");
  expect(readTripDate("")).toBeNull();
  expect(getLocalDayKey(new Date(2026,0,2))).toBe("2026-01-02");
  expect(formatTripDate(undefined)).toBe("날짜 정보 없음");
});
test("same end date is ordered deterministically, and trip IDs must be real", () => {
  const trips=[{id:2,endDate:"2025-05-10"},{id:4,endDate:"2025-05-10"},{id:0,endDate:"2025-05-10"}];
  expect(getPastTrips(trips,new Date(2026,0,1)).map(t=>t.id)).toEqual([4,2]);
});
