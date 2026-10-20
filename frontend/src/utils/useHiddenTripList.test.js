import { readHiddenTripIds } from "./useHiddenTripList";

beforeEach(() => { localStorage.clear(); });
test("hidden IDs use the stable account principal, not its session sequence", () => {
  localStorage.setItem("nomango:v15:hidden-trip-ids:account%3Aalpha", JSON.stringify(["11", "11", "fake"]));
  expect(readHiddenTripIds("account:alpha:session:5")).toEqual(["11"]);
  expect(readHiddenTripIds("account:alpha:session:8")).toEqual(["11"]);
  expect(readHiddenTripIds("account:beta:session:1")).toEqual([]);
});
test("malformed storage yields no hidden trips", () => {
  localStorage.setItem("nomango:v15:hidden-trip-ids:account%3Aalpha", "{broken");
  expect(readHiddenTripIds("account:alpha:session:1")).toEqual([]);
});
