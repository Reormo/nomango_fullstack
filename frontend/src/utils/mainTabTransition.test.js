import getMainTabTransition from "./mainTabTransition";

test("main tab navigation animates in the correct direction", () => {
  expect(getMainTabTransition("/home", "/search")).toBe("route-transition--tab-from-right");
  expect(getMainTabTransition("/search", "/mypage")).toBe("route-transition--tab-from-right");
  expect(getMainTabTransition("/mypage", "/recommend")).toBe("route-transition--tab-from-left");
  expect(getMainTabTransition("/schedule", "/home")).toBe("route-transition--tab-from-left");
});

test("queries and nested screens do not become main tab transitions", () => {
  expect(getMainTabTransition("/search", "/search")).toBe("");
  expect(getMainTabTransition(null, "/home")).toBe("");
  expect(getMainTabTransition("/detail", "/search")).toBe("");
  expect(getMainTabTransition("/search", "/destinations/tokyo")).toBe("");
  expect(getMainTabTransition("/route-result", "/schedule")).toBe("");
});
