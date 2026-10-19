import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import Header from "./Header";

jest.mock("../utils/useSessionKey", () => ({ __esModule: true, default: () => "anonymous" }));

test("home shows centered logo without a redundant portrait button", () => {
  render(<MemoryRouter initialEntries={["/home"]}><Header /></MemoryRouter>);
  expect(screen.getByText("너만 오면 go")).toBeInTheDocument();
  expect(screen.queryByRole("button", { name: "마이페이지" })).not.toBeInTheDocument();
});

test("recommend has a clean header without search magnifier or old theme title", () => {
  render(<MemoryRouter initialEntries={["/recommend"]}><Header /></MemoryRouter>);
  expect(screen.getByText("너만 오면 go")).toBeInTheDocument();
  expect(screen.queryByRole("heading", { name: "추천" })).not.toBeInTheDocument();
  expect(screen.queryByRole("button", { name: "검색" })).not.toBeInTheDocument();
  expect(screen.queryByText("테마 선택")).not.toBeInTheDocument();
});
