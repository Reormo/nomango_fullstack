import { render, screen } from "@testing-library/react";
import PlaceSavingFeedback from "./PlaceSavingFeedback";

jest.mock("../FolderSelectModal/FolderSelectModal", () => () => null);

const saving = { folders: { account: "anonymous", status: "success" },
  favoriteStatus: "success", favoriteMessage: "좋아하는 장소에 추가했어요." };

test("search suppresses confirmed favorite messages without hiding error feedback", () => {
  const { rerender } = render(<PlaceSavingFeedback saving={saving} suppressFavoriteSuccess />);
  expect(screen.queryByText("좋아하는 장소에 추가했어요.")).not.toBeInTheDocument();
  rerender(<PlaceSavingFeedback saving={{ ...saving, favoriteStatus: "error",
    favoriteMessage: "좋아요를 변경하지 못했어요." }} suppressFavoriteSuccess />);
  expect(screen.getByText("좋아요를 변경하지 못했어요.")).toBeInTheDocument();
});

test("default detail feedback still shows confirmed status", () => {
  render(<PlaceSavingFeedback saving={saving} />);
  expect(screen.getByText("좋아하는 장소에 추가했어요.")).toBeInTheDocument();
});
