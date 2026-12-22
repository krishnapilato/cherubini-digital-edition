import { elementScroll, type Virtualizer } from "@tanstack/react-virtual";
import gsap from "gsap";
import Lenis from "lenis";

/** Smooths the wheel in every scrolling pane. Without lenis.css, which would undo the full-height layout. */
export function startSmoothScroll(): void {
  const lenis = new Lenis({ allowNestedScroll: "smooth", naiveDimensions: true, respectReducedMotion: false });
  gsap.ticker.add((seconds) => lenis.raf(seconds * 1000));
}

/** Ends the wheel's inertia before the app moves a pane itself. */
export function settle(pane: Element): void {
  Lenis.get(pane)?.reset();
}

type ScrollOptions = Parameters<typeof elementScroll>[1];
type List = Virtualizer<HTMLDivElement, Element>;

/** How the virtual list scrolls: a jump ends the wheel's inertia, a correction lets it go on. */
export function scrollList(offset: number, options: ScrollOptions, list: List): void {
  const pane = list.scrollElement;
  if (!pane) return;
  if (options.adjustments) {
    correct(pane, options.adjustments);
    return;
  }
  settle(pane);
  elementScroll(offset, options, list);
}

// From where the pane really is: the offset known to the list is a frame behind the inertia.
function correct(pane: HTMLElement, adjustment: number): void {
  const lenis = Lenis.get(pane);
  const inertia = lenis ? lenis.targetScroll - lenis.animatedScroll : 0;
  pane.scrollTop += adjustment;
  if (!lenis) return;
  lenis.reset();
  if (inertia !== 0) lenis.scrollTo(pane.scrollTop + inertia, { programmatic: false, lerp: lenis.options.lerp });
}
