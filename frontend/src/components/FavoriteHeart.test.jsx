import { fireEvent, render, screen } from "@testing-library/react";
import FavoriteHeart from "./FavoriteHeart";

test("heart reflects only system favorite state and does not open the folder picker", () => {
  const toggleFavorite = jest.fn();
  const saving = { isLiked: id => id === 56, toggleFavorite, favoriteBlocked: false };
  render(<FavoriteHeart place={{ id: 56, name: "장소" }} saving={saving} />);
  const button = screen.getByRole("button", { name: "장소 좋아요 해제" });
  expect(button).toHaveAttribute("aria-pressed", "true");
  expect(button.textContent).toBe("");
  expect(button.querySelector("svg")).not.toBeNull();
  fireEvent.click(button);
  expect(toggleFavorite).toHaveBeenCalledWith(expect.anything(), { id: 56, name: "장소" });
});

test("pending favorite confirmation keeps the button disabled", () => {
  render(<FavoriteHeart place={{ id: 1, name: "장소" }} saving={{
    isLiked: () => false, toggleFavorite: jest.fn(), favoriteBlocked: true,
  }} />);
  expect(screen.getByRole("button", { name: "장소 좋아요 추가" })).toBeDisabled();
});
