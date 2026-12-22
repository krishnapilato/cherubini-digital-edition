# 0021. One motion language for both editions

**Status:** Accepted; extends [0009](0009-animations-always-on.md)

## The question

Animations were always on, but on the desktop they were hard to notice, and on the web the list and the entry scrolled in steps. What should movement tell the person using the app?

## The choice

Where things come from and where they go.

- **The same rhythm everywhere:** half a second to arrive, three tenths to leave, on the web and on the desktop.
- **Movement follows the action:** the search field travels from the start page to the bar, an entry enters from the side people are moving to, the found word gives a small beat, buttons answer the press.
- **Scrolling glides** on the web and in the guide, with Lenis. A new list still starts at once from its top.
- **It never makes anyone wait:** a new action takes over from the movement in progress.
- On the desktop every movement lives in one class, `Motion`; on the web the timing lives in `motion.ts` and scrolling in `scroll.ts`.

React's `<ViewTransition>` was considered and left out: it doesn't fit a search that updates at every letter.

## What it means

- The two editions feel like one product.
- The rows of the desktop list change colour without a transition: JavaFX reuses them while scrolling, and a fading row sometimes kept the green of the selection.
- The web edition and the guide carry one more small library.
