import { sourceSignature } from "./tripOptimizationModel";

// Browser-local cache until the separate server-side optimized-version storage is approved.
// Never alters saved TripPlace order/times; never interprets browser data as authenticated.
const base = (tripId, account) => {
  if (!/^\d+$/.test(String(tripId || "")) || !account || account === "anonymous") return null;
  const principal = String(account).replace(/:session:\d+$/, "");
  let hash = 2166136261;
  for (const char of principal) hash = Math.imul(hash ^ char.charCodeAt(0), 16777619);
  return `nomango:optimized:v1:${tripId}:${(hash >>> 0).toString(16)}`;
};
export function readOptimizedVersions(tripId, account, places) {
  const key = base(tripId, account);
  if (!key || typeof window === "undefined") return {};
  try {
    const parsed = JSON.parse(window.localStorage.getItem(key) || "{}");
    if (parsed?.version !== 1 || !parsed.days || typeof parsed.days !== "object") return {};
    return Object.fromEntries(Object.entries(parsed.days).filter(([day, draft]) => {
      const originals = places.filter(p => String(p.day) === String(day));
      return originals.length && Array.isArray(draft?.order) &&
        draft.order.length === originals.length &&
        new Set(draft.order.map(String)).size === originals.length &&
        draft.order.every(id => originals.some(p => String(p.tripPlaceId ?? p.id) === String(id))) &&
        typeof draft.source === "string";
    }).map(([day, draft]) => [day, { ...draft, stale: draft.source !==
      sourceSignature(places.filter(p => String(p.day) === String(day))) }]));
  } catch { return {}; }
}
export function saveOptimizedDay(tripId, account, places, day, draft) {
  const key = base(tripId, account);
  if (!key || typeof window === "undefined") return false;
  try {
    const current = JSON.parse(window.localStorage.getItem(key) || "{}");
    const days = current?.version === 1 && current.days && typeof current.days === "object" ? current.days : {};
    const originals = places.filter(p => Number(p.day) === Number(day));
    if (!originals.length || !Array.isArray(draft?.order) ||
      originals.length !== draft.order.length || new Set(draft.order.map(String)).size !== originals.length ||
      draft.order.some(id => !originals.some(p => String(p.tripPlaceId ?? p.id) === String(id)))) return false;
    const snapshot = {
      order: draft.order.map(String),
      source: sourceSignature(originals),
      rows: draft.rows.map(row => ({ ...row })),
      warnings: [...draft.warnings],
      mode: draft.mode === "careful" || draft.mode === "quick" ? draft.mode : "unknown",
      memoOverrides: Object.fromEntries(Object.entries(draft.memoOverrides || {})
        .filter(([id, memo]) => originals.some(p => String(p.tripPlaceId ?? p.id) === String(id)) &&
          typeof memo === "string")
        .map(([id, memo]) => [id, memo.slice(0, 500)])),
      manuallyEdited: draft.manuallyEdited === true,
      stayOverrides: Object.fromEntries(Object.entries(draft.stayOverrides || {})
        .filter(([id, minutes]) => originals.some(p => String(p.tripPlaceId ?? p.id) === String(id)) &&
          Number.isSafeInteger(Number(minutes)) && Number(minutes) >= 0 && Number(minutes) <= 1440)
        .map(([id, minutes]) => [id, Number(minutes)])),
      createdAt: new Date().toISOString(),
    };
    window.localStorage.setItem(key, JSON.stringify({ version: 1, days: { ...days, [day]: snapshot } }));
    return true;
  } catch { return false; }
}
