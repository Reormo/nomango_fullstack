/** A past trip means its recorded end date is strictly before today's local date.
 * It is not a claim that the user actually visited the destination.
 */
export function readTripDate(value) {
  if (typeof value !== "string") return null;
  const match = /^(\d{4})-(\d{2})-(\d{2})(?:$|T)/.exec(value);
  if (!match) return null;
  const year = Number(match[1]), month = Number(match[2]), day = Number(match[3]);
  const date = new Date(year, month - 1, day);
  if (date.getFullYear() !== year || date.getMonth() !== month - 1 || date.getDate() !== day) return null;
  return `${match[1]}-${match[2]}-${match[3]}`;
}
export function getLocalDayKey(now = new Date()) {
  const y = now.getFullYear(), m = String(now.getMonth() + 1).padStart(2, "0");
  const d = String(now.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}
export function getPastTrips(trips, now = new Date()) {
  if (!Array.isArray(trips)) throw new Error("일정 목록을 확인할 수 없습니다.");
  const today = getLocalDayKey(now);
  return trips.filter(trip => {
    const end = readTripDate(trip?.endDate || trip?.startDate);
    return end !== null && end < today && Number.isSafeInteger(Number(trip?.id)) && Number(trip.id) > 0;
  }).sort((a,b) => {
    const aEnd = readTripDate(a.endDate || a.startDate);
    const bEnd = readTripDate(b.endDate || b.startDate);
    return bEnd.localeCompare(aEnd) || Number(b.id) - Number(a.id);
  });
}
export function formatTripDate(value) {
  const normalized = readTripDate(value);
  return normalized ? normalized.replace(/-/g, ".") : "날짜 정보 없음";
}
