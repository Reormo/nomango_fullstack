import { useEffect, useRef, useState } from "react";

/** Native rail scrolling, a dedicated draggable range thumb and seamless auto-loop clones. */
export default function useHomeCarousel(count, { loop = false, auto = false } = {}) {
  const ref = useRef(null);
  const pauseUntil = useRef(0);
  const changing = useRef(false);
  const scrub = useRef(false);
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
  return {
    railProps: {
      ref, onScroll,
      onKeyDown: pauseAutoplay, onTouchStart: pauseAutoplay,
      onMouseEnter: pauseAutoplay,
    },
    progress, setProgress, beginScrub, endScrub, pauseAutoplay,
  };
}
