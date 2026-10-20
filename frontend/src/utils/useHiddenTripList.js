import { useEffect, useState } from "react";

// V15 hides list entries in this browser; server trips and their places are untouched.
const PREFIX = "nomango:v15:hidden-trip-ids:";
const storageKey = account => PREFIX + encodeURIComponent(String(account || "anonymous").replace(/:session:\d+$/, ""));

export function readHiddenTripIds(account) {
  try {
    const saved = JSON.parse(localStorage.getItem(storageKey(account)) || "[]");
    return Array.isArray(saved)
      ? [...new Set(saved.filter(id => /^\d+$/.test(String(id))).map(String))]
      : [];
  } catch { return []; }
}

export default function useHiddenTripList(account) {
  const [hiddenIds, setHiddenIds] = useState(() => readHiddenTripIds(account));
  useEffect(() => {
    setHiddenIds(readHiddenTripIds(account));
    const refresh = event => {
      if (!event.key || event.key === storageKey(account)) setHiddenIds(readHiddenTripIds(account));
    };
    window.addEventListener("storage", refresh);
    return () => window.removeEventListener("storage", refresh);
  }, [account]);

  const changeVisibility = (id, shouldHide) => {
    const normalizedId = String(id);
    if (!/^\d+$/.test(normalizedId)) return false;
    const next = readHiddenTripIds(account).filter(value => value !== normalizedId);
    if (shouldHide) next.push(normalizedId);
    try {
      localStorage.setItem(storageKey(account), JSON.stringify(next));
      setHiddenIds(next);
      return true;
    } catch { return false; }
  };
  return {
    hiddenIds,
    isHidden: id => hiddenIds.includes(String(id)),
    hide: id => changeVisibility(id, true),
    restore: id => changeVisibility(id, false),
  };
}
