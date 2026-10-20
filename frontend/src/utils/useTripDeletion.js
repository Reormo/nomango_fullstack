import { useEffect, useRef, useState } from "react";
import { deleteTripApi } from "../api/tripApi";
import { getAuthSnapshot } from "./authState";
import { uncertainMutation } from "./useMutationTask";

// Never retry a potentially completed DELETE automatically. Report uncertainty explicitly.
export default function useTripDeletion(account, onDeleted) {
  const lock = useRef(false);
  const mounted = useRef(true);
  const latest = useRef({ account, onDeleted });
  latest.current = { account, onDeleted };
  const [pendingId, setPendingId] = useState(null);
  const [notice, setNotice] = useState("");
  useEffect(() => {
    mounted.current = true;
    setNotice("");
    return () => { mounted.current = false; };
  }, [account]);

  const deleteTrip = async trip => {
    if (lock.current) return;
    const id = Number(trip.routeId || trip.id);
    if (!Number.isSafeInteger(id) || id <= 0) {
      setNotice("삭제할 여행 일정을 확인하지 못했어요.");
      return;
    }
    if (!window.confirm("'" + (trip.title || "여행 일정") +
      "' 일정을 영구 삭제할까요?\n여행 일정과 그 안에 저장된 장소가 함께 삭제될 수 있으며 복구할 수 없습니다.")) return;
    lock.current = true;
    setPendingId(String(id));
    setNotice("");
    const owner = account;
    try {
      await deleteTripApi(id);
      if (mounted.current && latest.current.account === owner && getAuthSnapshot().accountKey === owner) {
        latest.current.onDeleted(String(id));
        setNotice("여행 일정을 삭제했어요.");
      }
    } catch (error) {
      if (mounted.current && latest.current.account === owner) {
        setNotice(uncertainMutation(error)
          ? "삭제 결과를 확인할 수 없어요. 일정을 다시 조회해 주세요. 중복 삭제는 자동으로 시도하지 않습니다."
          : "여행 일정을 삭제하지 못했어요. 다시 확인해 주세요.");
      }
    } finally {
      lock.current = false;
      if (mounted.current && latest.current.account === owner) setPendingId(null);
    }
  };
  return { deleteTrip, pendingId, notice };
}
