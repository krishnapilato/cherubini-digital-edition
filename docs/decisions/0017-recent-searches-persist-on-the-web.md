# 0017. Recent searches persist on the web

**Status:** Accepted

## The question

Recent searches exist to be found again, but on the web they vanished with the tab ([0005](0005-data-and-storage.md)), while the desktop kept them. Which behaviour is right?

## The choice

- The web remembers them too, in the browser.
- The rest, such as the open entry or the entries to print, is still forgotten when the tab closes.
- «Ricomincia da capo», on the error page, clears them as well, so a damaged value can't keep breaking the page.

## What it means

- Both editions remember the last six searches between visits.
- On a shared computer the next person sees them; each one can be removed with its X. They still never leave the browser.
