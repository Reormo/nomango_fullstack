import { getPastTrips } from "./PastTrips";

test("past trips are based on completed dates, sorted newest first", () => {
  const trips = [
    {id:1, endDate:"2026-10-18"}, {id:2, endDate:"2026-10-20"},
    {id:3, endDate:"2026-11-02"}, {id:4, endDate:"2026-09-11"},
    {id:5, endDate:""}, {id:6, endDate:"2026-10-19"}
  ];
  expect(getPastTrips(trips, new Date(2026,9,20)).map(x=>x.id)).toEqual([6,1,4]);
});
