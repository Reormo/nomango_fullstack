import React from "react";
import { fireEvent, render, screen } from "@testing-library/react";
import { MemoryRouter, Routes, Route, useLocation } from "react-router-dom";
import TripDatePage,{ makeMonthCells } from "./TripDatePage";
import { inclusiveDays,readDateDraft,saveDateDraft } from "./tripCreationDraft";
jest.mock("../utils/useSessionKey",()=>({__esModule:true,default:()=>"account:test:session:1"}));
const Landing = () => { const loc=useLocation();return <p>이동한 경로: {loc.pathname}</p>; };
const mount = () => render(<MemoryRouter initialEntries={["/route-create"]}><Routes>
  <Route path="/route-create" element={<TripDatePage/>}/>
  <Route path="/route-create/region" element={<Landing/>}/>
</Routes></MemoryRouter>);
beforeEach(()=>sessionStorage.clear());
afterEach(()=>jest.useRealTimers());

test("date draft enforces valid ISO days and account isolation",()=>{
  expect(inclusiveDays("2026-11-12","2026-11-15")).toBe(4);
  expect(inclusiveDays("2026-11-15","2026-11-12")).toBe(0);
  expect(saveDateDraft("account:one",{startDate:"2026-11-12",endDate:"2026-11-15"})).toBe(true);
  expect(readDateDraft("account:one")).toEqual({startDate:"2026-11-12",endDate:"2026-11-15"});
  expect(readDateDraft("account:two")).toBeNull();
  expect(saveDateDraft("account:one",{startDate:"2026-02-30",endDate:"2026-03-01"})).toBe(false);
});
test("calendar correctly inserts leading blank days",()=>{
  expect(makeMonthCells(2026,10).slice(0,7)).toEqual(["2026-11-01","2026-11-02","2026-11-03","2026-11-04","2026-11-05","2026-11-06","2026-11-07"]);
});
test("date selection requires end day and preserves range when continuing",()=>{
  jest.useFakeTimers().setSystemTime(new Date(2026, 9, 21, 12));
  mount();
  const next=screen.getByRole("button",{name:"다음"});
  expect(next).toBeDisabled();
  fireEvent.click(screen.getByRole("button",{name:"2026-10-25"}));
  expect(next).toBeDisabled();
  fireEvent.click(screen.getByRole("button",{name:"2026-10-27"}));
  expect(screen.getByText("2박 3일")).toBeInTheDocument();
  fireEvent.click(next);
  expect(screen.getByText("이동한 경로: /route-create/region")).toBeInTheDocument();
  expect(readDateDraft("account:test:session:1")).toEqual({startDate:"2026-10-25",endDate:"2026-10-27"});
  jest.useRealTimers();
});
