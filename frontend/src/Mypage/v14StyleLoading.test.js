import { readFileSync } from "fs";
import { join } from "path";

test("V14 page styles are linked from the eager app entry, not only lazy routes", () => {
  const app = readFileSync(join(__dirname, "..", "App.js"), "utf8");
  const beforeLazyRoute = app.split("const MyPage = lazy(")[0];
  expect(beforeLazyRoute).toContain('import "./Mypage/MyPage.css";');
  expect(beforeLazyRoute).toContain('import "./Mypage/SavedPlaces.css";');
  expect(beforeLazyRoute).toContain('import "./RecentPlacesPage/RecentPlacesPage.css";');

  const myPageCss = readFileSync(join(__dirname, "MyPage.css"), "utf8");
  const savedCss = readFileSync(join(__dirname, "SavedPlaces.css"), "utf8");
  const recentCss = readFileSync(join(__dirname, "..", "RecentPlacesPage", "RecentPlacesPage.css"), "utf8");
  expect(myPageCss).toContain(".mypage-v14-menu");
  expect(savedCss).toContain(".v14-saved-folder");
  expect(recentCss).toContain(".v14-recent-list");
});
