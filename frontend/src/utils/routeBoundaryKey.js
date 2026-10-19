// Search keywords/pages and destination filters update within the same route.
// Keep the boundary mounted so input, recent searches and scroll do not flash.
// A different detail id must still reset the boundary.
export default function getRouteBoundaryKey(pathname, search = "") {
  const route = pathname.toLowerCase();
  return pathname + (route === "/search" || route.startsWith("/destinations/") ? "" : search);
}
