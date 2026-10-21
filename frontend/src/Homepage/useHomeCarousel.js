import { useEffect, useRef, useState } from "react";

/** Native rail scrolling, a dedicated draggable range thumb and seamless auto-loop clones. */
export default function useHomeCarousel(count, { loop = false, auto = false } = {}) {
  const ref = useRef(null);
  const pauseUntil = useRef(0);
  const changing = useRef(false);
  const scrub = useRef(false);
  const drag = useRef(null);
  const suppressNextClick = useRef(false);
  const releaseFrame = useRef(null);
  const releaseSnap = useRef(null);
  const [progress, updateProgress] = useState(0);

  const stepSize = el => {
    const items = el?.children || [];
    return items.length > 1 ? items[1].offsetLeft - items[0].offsetLeft : 0;
  };
  const groupSize = el => {
    const items = el?.children || [];
    return items.length > count ? items[count].offsetLeft - items[0].offsetLeft : 0;
  };

  const pauseAutoplay = () => { pauseUntil.current = Date.now() + 6000; };
  const sync = () => {
    const el = ref.current;
    if (!el) return;
    const span = loop && count > 1 ? groupSize(el) : 0;
    const max = span || Math.max(0, el.scrollWidth - el.clientWidth);
    // Clamp manual endpoints: modulo would flip a chosen 100% position to 0%.
    const location = span ? Math.max(0, Math.min(span, el.scrollLeft - span)) : Math.max(0, el.scrollLeft);
    const next = max > 0 ? Math.round(location / max * 100) : 0;
    updateProgress(old => old === next ? old : next);
  };

  useEffect(() => {
    const el = ref.current;
    if (!el) return;
    const frame = window.requestAnimationFrame(sync);
    window.addEventListener("resize", sync);
    return () => { window.cancelAnimationFrame(frame); window.removeEventListener("resize", sync); };
  }, [count, loop]);

  useEffect(() => {
    const el = ref.current;
    if (!el || !loop || count <= 1) return;
    const start = () => { const width = groupSize(el); if (width) el.scrollLeft = width; sync(); };
    start();
    const frame = window.requestAnimationFrame(start);
    return () => window.cancelAnimationFrame(frame);
  }, [count, loop]);

  useEffect(() => {
    const el = ref.current;
    if (!el || !auto || !loop || count <= 1) return;
    const reduce = window.matchMedia?.("(prefers-reduced-motion: reduce)");
    const id = window.setInterval(() => {
      if (document.hidden || reduce?.matches || Date.now() < pauseUntil.current || !ref.current) return;
      const step = stepSize(el);
      if (step) el.scrollBy({ left: step, behavior: "smooth" });
    }, 4000);
    return () => window.clearInterval(id);
  }, [count, loop, auto]);

  const onScroll = () => {
    const el = ref.current;
    if (!el || changing.current) return;
    // Keep the selected thumb position while scrubbing and during the interaction pause.
    if (scrub.current !== false || Date.now() < pauseUntil.current) { sync(); return; }
    if (!loop || count <= 1) { sync(); return; }
    const span = groupSize(el);
    if (!span) { sync(); return; }
    if (el.scrollLeft < span - 2 || el.scrollLeft >= span * 2 - 2) {
      changing.current = true;
      const snap = el.style.scrollSnapType;
      const scroll = el.style.scrollBehavior;
      el.style.scrollSnapType = "none";
      el.style.scrollBehavior = "auto";
      const shift = el.scrollLeft < span - 2 ? span : -span;
      el.scrollLeft += shift;
      window.requestAnimationFrame(() => {
        el.style.scrollSnapType = snap;
        el.style.scrollBehavior = scroll;
        changing.current = false;
        sync();
      });
    } else { sync(); }
  };
  const setProgress = value => {
    const el = ref.current;
    if (!el) return;
    pauseAutoplay();
    const percent = Math.max(0, Math.min(100, value));
    const span = loop && count > 1 ? groupSize(el) : 0;
    const max = span || Math.max(0, el.scrollWidth - el.clientWidth);
    el.scrollLeft = (span ? span : 0) + max * percent / 100;
    updateProgress(percent);
  };
  const beginScrub = () => {
    pauseAutoplay();
    const el = ref.current;
    if (el && scrub.current === false) {
      scrub.current = el.style.scrollSnapType || "";
      el.style.scrollSnapType = "none";
    }
  };
  const endScrub = () => {
    pauseAutoplay();
    const el = ref.current;
    if (el && scrub.current !== false) {
      el.style.scrollSnapType = typeof scrub.current === "string" ? scrub.current : "";
      scrub.current = false;
    }
  };
  const stopRelease = () => {
    if (releaseFrame.current !== null) {
      window.cancelAnimationFrame(releaseFrame.current);
      releaseFrame.current = null;
    }
    if (releaseSnap.current !== null && ref.current) {
      ref.current.style.scrollSnapType = releaseSnap.current;
      releaseSnap.current = null;
    }
  };
  useEffect(() => () => {
    if (releaseFrame.current !== null) window.cancelAnimationFrame(releaseFrame.current);
  }, []);
  const onPointerDown = event => {
    if (event.pointerType !== "mouse" || event.button !== 0) return;
    const el = ref.current;
    if (!el || el.scrollWidth <= el.clientWidth) return;
    pauseAutoplay();
    stopRelease();
    drag.current = { x: event.clientX, left: el.scrollLeft, lastX: event.clientX,
      lastAt: Date.now(), velocity: 0, snap: el.style.scrollSnapType,
      moved: false, id: event.pointerId };
    suppressNextClick.current = false;
    // Preserve native Link click until the pointer actually drags the rail.
  };
  const onPointerMove = event => {
    const dragState = drag.current, el = ref.current;
    if (!dragState || !el || event.pointerId !== dragState.id) return;
    const delta = event.clientX - dragState.x;
    if (Math.abs(delta) > 10 && !dragState.moved) {
      dragState.moved = true;
      el.setPointerCapture?.(event.pointerId);
    }
    if (!dragState.moved) return;
    el.style.scrollSnapType = "none";
    el.classList.add("is-dragging");
    el.scrollLeft = dragState.left - delta;
    const now = Date.now();
    const elapsed = now - dragState.lastAt;
    if (elapsed > 0 && elapsed < 150) {
      dragState.velocity = (dragState.lastX - event.clientX) / elapsed;
    }
    dragState.lastX = event.clientX;
    dragState.lastAt = now;
    suppressNextClick.current = true;
    event.preventDefault();
    sync();
  };
  const finishDrag = event => {
    const state = drag.current, el = ref.current;
    if (!state || !el || event.pointerId !== state.id) return;
    el.classList.remove("is-dragging");
    if (el.hasPointerCapture?.(state.id)) el.releasePointerCapture(state.id);
    drag.current = null;
    if (state.moved) {
      // Ease into the next position rather than abruptly re-enabling CSS snap.
      // Stop at the rail boundaries and honor users who disable animation.
      const reduced = window.matchMedia?.("(prefers-reduced-motion: reduce)")?.matches;
      const max = Math.max(0, el.scrollWidth - el.clientWidth);
      const start = el.scrollLeft;
      const momentum = Date.now() - state.lastAt < 140 ? state.velocity * 125 : 0;
      const end = Math.max(0, Math.min(max, start + momentum));
      if (!reduced && Math.abs(end - start) >= 1 && typeof window.requestAnimationFrame === "function") {
        releaseSnap.current = state.snap;
        const started = Date.now();
        const duration = 300;
        const advance = () => {
          if (drag.current) { releaseFrame.current = null; return; }
          const t = Math.min(1, (Date.now() - started) / duration);
          const eased = 1 - Math.pow(1 - t, 3);
          el.scrollLeft = start + (end - start) * eased;
          if (t < 1) releaseFrame.current = window.requestAnimationFrame(advance);
          else {
            releaseFrame.current = null;
            el.style.scrollSnapType = state.snap;
            releaseSnap.current = null;
            sync();
          }
        };
        releaseFrame.current = window.requestAnimationFrame(advance);
      } else {
        el.style.scrollSnapType = state.snap;
      }
      // A click from pointer-up must never open a card after a swipe.
      window.setTimeout(() => { suppressNextClick.current = false; }, 100);
    } else {
      el.style.scrollSnapType = state.snap;
    }
    sync();
  };
  const onClickCapture = event => {
    if (!suppressNextClick.current) return;
    suppressNextClick.current = false;
    event.preventDefault();
    event.stopPropagation();
  };
  return {
    railProps: {
      ref, onScroll, onPointerDown, onPointerMove, onPointerUp: finishDrag,
      onPointerCancel: finishDrag, onClickCapture,
      onDragStart: event => event.preventDefault(),
      onKeyDown: pauseAutoplay, onTouchStart: pauseAutoplay,
      onMouseEnter: pauseAutoplay,
    },
    progress, setProgress, beginScrub, endScrub, pauseAutoplay,
  };
}
