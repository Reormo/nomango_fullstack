import React from "react";
import { act, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import MyPage from "./MyPage";
import api from "../api/api";

let mockAccount = "account:first";
jest.mock("../utils/useSessionKey", () => ({ __esModule: true, default: () => mockAccount }));
jest.mock("../utils/authState", () => ({ getAuthSnapshot: () => ({ accountKey: mockAccount, credentialVersion: 1 }) }));
jest.mock("../api/api", () => ({ __esModule: true, default: { get: jest.fn() }, getAccessToken: () => "test-token" }));

const profile = { nickname: "서버에서 받은 이름", email: "user@example.com", emailAvailable: true, provider: "LOCAL" };
const view = () => <MemoryRouter><MyPage /></MemoryRouter>;
beforeEach(() => {
  mockAccount = "account:first"; localStorage.clear(); sessionStorage.clear(); api.get.mockReset();
  api.get.mockResolvedValue({ data: profile });
});

test("V14 uses verified profile and does not call the stats endpoint", async () => {
  localStorage.setItem("currentUser", JSON.stringify({ nickname: "오래된 이름", email: "wrong@example.com" }));
  render(view());
  expect(await screen.findByRole("heading", { name: profile.nickname + " 님" })).toBeInTheDocument();
  expect(screen.getByText(profile.email)).toBeInTheDocument();
  expect(screen.getByText("이메일 로그인")).toBeInTheDocument();
  expect(screen.queryByText("오래된 이름")).not.toBeInTheDocument();
  expect(api.get.mock.calls.map(([url]) => url)).toEqual(["/api/mypage/profile"]);
  expect(screen.queryByText("화면 설정")).not.toBeInTheDocument();
});

test("social profile hides internal email even if a stale one was cached", async () => {
  localStorage.setItem("userEmail", "kakao123@nomango.local");
  api.get.mockResolvedValue({ data: { nickname: "카카오 사용자", email: null, emailAvailable: false, provider: "KAKAO" } });
  render(view());
  expect(await screen.findByRole("heading", { name: "카카오 사용자 님" })).toBeInTheDocument();
  expect(screen.getByText("이메일 정보 없음")).toBeInTheDocument();
  expect(screen.getByText("카카오 로그인")).toBeInTheDocument();
  expect(document.body.textContent).not.toContain("nomango.local");
});

test("malformed profile is retryable without showing fabricated activity statistics", async () => {
  api.get.mockResolvedValueOnce({ data: "<html>login</html>" }).mockResolvedValueOnce({ data: profile });
  render(view());
  fireEvent.click(await screen.findByRole("button", { name: "다시 조회" }));
  expect(await screen.findByRole("heading", { name: profile.nickname + " 님" })).toBeInTheDocument();
  expect(api.get.mock.calls.map(([url]) => url)).toEqual(["/api/mypage/profile", "/api/mypage/profile"]);
});

test("late requests from the old account never replace the current profile", async () => {
  let finish;
  const oldRead = new Promise(resolve => { finish = resolve; });
  api.get.mockImplementation(() => oldRead);
  const page = render(view());
  await waitFor(() => expect(api.get).toHaveBeenCalledWith("/api/mypage/profile", expect.any(Object)));
  const oldSignal = api.get.mock.calls[0][1].signal;
  mockAccount = "account:second";
  api.get.mockResolvedValue({ data: { ...profile, nickname: "새 계정 이름" } });
  page.rerender(view());
  expect(await screen.findByRole("heading", { name: "새 계정 이름 님" })).toBeInTheDocument();
  await act(async () => finish({ data: profile }));
  expect(oldSignal.aborted).toBe(true);
  expect(screen.queryByRole("heading", { name: profile.nickname + " 님" })).not.toBeInTheDocument();
});
