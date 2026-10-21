import { clockLabel, defaultStay, minutesOf, placeKey } from "./tripOptimizationModel";

const rowTypes = new Set(["start", "place", "fixed", "end"]);
export const optimizedRow = (draft, id) => (draft?.rows || []).find(row =>
  rowTypes.has(row.type) && String(row.id) === String(id));
export const optimizedStay = (draft, place) => {
  const id = placeKey(place);
  const override = draft?.stayOverrides?.[id];
  if (Number.isInteger(override) && override >= 0 && override <= 1440) return override;
  const row = optimizedRow(draft, id);
  if (row?.type !== "start" && Number.isInteger(row?.minutes) &&
    row.minutes > 0 && row.minutes <= 1440) return row.minutes;
  return defaultStay(place);
};
export const optimizedTime = (draft, place) => {
  const row = optimizedRow(draft, placeKey(place));
  if (row) return row.time == null ? "" : clockLabel(row.time);
  return place?.arrivalTime ? String(place.arrivalTime).slice(0, 5) : "";
};
export function editOptimizedVisit(draft, place, { time, stay, memo }) {
  if (!draft || !place) return null;
  const id = placeKey(place);
  const mins = Number(stay);
  if (!Number.isSafeInteger(mins) || mins < 0 || mins > 1440 ||
    (time && !/^(?:[01]\d|2[0-3]):[0-5]\d$/.test(time))) return null;
  const storedTime = time ? minutesOf(time) : null;
  const rows = [...(draft.rows || [])];
  const index = rows.findIndex(row => rowTypes.has(row.type) && String(row.id) === id);
  const current = index >= 0 ? rows[index] : {
    id, name: place.placeName,
    type: draft.order?.[0] === id ? "start" : "place",
  };
  const updated = {
    ...current, time: storedTime, end: storedTime == null ? null : storedTime + mins,
    minutes: current.type === "start" ? 0 : mins,
  };
  if (index >= 0) rows[index] = updated; else rows.push(updated);
  return {
    ...draft, rows, stayOverrides: { ...(draft.stayOverrides || {}), [id]: mins },
    memoOverrides: { ...(draft.memoOverrides || {}), [id]: String(memo || "").slice(0, 500) },
    manuallyEdited: true,
  };
}
export function moveOptimizedVisit(draft, id, direction) {
  if (!Array.isArray(draft?.order) || ![-1, 1].includes(direction)) return null;
  const order = [...draft.order.map(String)];
  const index = order.indexOf(String(id));
  const next = index + direction;
  // Keep day start/destination pinned; only reorder intermediate stops.
  if (index < 1 || index >= order.length - 1 || next < 1 || next >= order.length - 1) return null;
  [order[index], order[next]] = [order[next], order[index]];
  return { ...draft, order, manuallyEdited: true };
}
