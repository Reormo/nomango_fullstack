// A destination's filters and expanded list are the same page, not new route entries.
// Other routes retain their existing query-based error-boundary reset behavior.
export default function getRouteBoundaryKey(pathname, search = "") {
  return pathname + (pathname.toLowerCase().startsWith("/destinations/") ? "" : search);
}
