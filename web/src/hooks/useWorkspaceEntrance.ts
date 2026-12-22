import { useGSAP } from "@gsap/react";
import gsap from "gsap";
import { useEffect, useRef, type RefObject } from "react";
import { ENTER } from "../motion";
import { useSession } from "../store";
import type { Mode } from "./useResults";

const boxOf = (root: HTMLElement | null) => root?.querySelector("search")?.getBoundingClientRect() ?? null;

const travel = (from: DOMRect, to: DOMRect): gsap.TweenVars => ({
  x: from.left - to.left,
  y: from.top - to.top,
  ...ENTER,
});

/** Brings the cards in, while the search field travels from the start page to its place in the bar. */
export function useWorkspaceEntrance(root: RefObject<HTMLElement | null>, mode: Mode): void {
  const previousBox = useRef<DOMRect | null>(null);

  // The store notifies before React renders, while the previous view is still on the page.
  useEffect(
    () =>
      useSession.subscribe(() => {
        previousBox.current = boxOf(root.current);
      }),
    [root],
  );

  useGSAP(
    () => {
      if (mode === "lente") return;
      gsap.from(".workspace .card", { y: 16, opacity: 0, stagger: 0.08, ...ENTER });
      const box = boxOf(root.current);
      if (previousBox.current && box) gsap.from(".bar-search", travel(previousBox.current, box));
    },
    { scope: root, dependencies: [mode], revertOnUpdate: true },
  );
}
