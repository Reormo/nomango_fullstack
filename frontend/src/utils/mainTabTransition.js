// The direction is based on the five main navigation destinations only.
// Subpages and changes to a query string are not tab transitions.
export const MAIN_TAB_ROUTES = ["/home", "/search", "/recommend", "/schedule", "/mypage"];

export default function getMainTabTransition(previousPath, nextPath) {
  const before = MAIN_TAB_ROUTES.indexOf((previousPath || "").toLowerCase());
  const after = MAIN_TAB_ROUTES.indexOf((nextPath || "").toLowerCase());
  if (before < 0 || after < 0 || before === after) return "";
  return after > before ? "route-transition--tab-from-right" : "route-transition--tab-from-left";
}
