import getRouteBoundaryKey from "./routeBoundaryKey";

test("destination filter and load-more updates keep the same route boundary", () => {
  const base = getRouteBoundaryKey("/destinations/hong-kong", "");
  expect(getRouteBoundaryKey("/destinations/hong-kong", "?shown=24")).toBe(base);
  expect(getRouteBoundaryKey("/destinations/hong-kong", "?q=park&category=NATURE&shown=36")).toBe(base);
  expect(getRouteBoundaryKey("/destinations/tokyo", "?shown=24")).not.toBe(base);
});

test("non-destination routes still reset when a query changes", () => {
  expect(getRouteBoundaryKey("/search", "?keyword=park")).not.toBe(getRouteBoundaryKey("/search", "?keyword=hotel"));
  expect(getRouteBoundaryKey("/detail", "?id=1")).not.toBe(getRouteBoundaryKey("/detail", "?id=2"));
});
