import { useGSAP } from "@gsap/react";
import gsap from "gsap";
import { useEffect, useRef, type RefObject } from "react";
import { ENTER } from "../motion";
import { settle } from "../scroll";

interface OpenEntry {
  readonly id: number | undefined;
  readonly index: number;
  readonly occurrence: number;
}

const SLIDE = 20;
// Still readable at the start, for when an arrow key is held down.
const FADED = 0.3;

const isWithin = (inner: DOMRect, outer: DOMRect) => inner.top >= outer.top && inner.bottom <= outer.bottom;

/** Slides a new entry in from the side it comes from and keeps the current occurrence in view. */
export function useEntryMotion(pane: RefObject<HTMLElement | null>, { id, index, occurrence }: OpenEntry): void {
  const previousIndex = useRef(index);

  useGSAP(
    () => {
      const x = index < previousIndex.current ? -SLIDE : SLIDE;
      previousIndex.current = index;
      if (!pane.current) return;
      settle(pane.current);
      pane.current.scrollTo({ top: 0 });
      gsap.from(".reading-content", { x, opacity: FADED, ...ENTER, duration: 0.35 });
    },
    { scope: pane, dependencies: [id], revertOnUpdate: true },
  );

  useGSAP(
    () => {
      const hit = pane.current?.querySelector(".hit.current");
      if (hit) gsap.from(hit, { scale: 1.25, ...ENTER });
    },
    { scope: pane, dependencies: [occurrence, id], revertOnUpdate: true },
  );

  // A plain effect: useGSAP would revert the scroll position at every occurrence.
  useEffect(() => {
    const hit = pane.current?.querySelector(".hit.current");
    if (!pane.current || !hit) return;
    const paneBox = pane.current.getBoundingClientRect();
    const hitBox = hit.getBoundingClientRect();
    if (isWithin(hitBox, paneBox)) return;
    settle(pane.current);
    const scrollTop = pane.current.scrollTop + hitBox.top - paneBox.top - paneBox.height / 3;
    const scroll = gsap.to(pane.current, { scrollTop, ...ENTER });
    return () => {
      scroll.kill();
    };
  }, [pane, occurrence, id]);
}
