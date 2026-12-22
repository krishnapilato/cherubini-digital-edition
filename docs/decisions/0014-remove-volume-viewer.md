# 0014. Remove the volume viewer

**Status:** Accepted

## The question

An earlier version could show the scanned vocabulary from Google Books. The natural next step was searching inside the scan, but Google offers no official way to list the pages that contain a word, and the viewer alone contacted Google on every visit. Is it worth keeping?

## The choice

No. *Sfoglia il volume* is gone from both editions.

## What it means

- The app contacts no third party, in line with [0005](0005-data-and-storage.md), and the desktop works fully offline.
- The original pages can't be browsed from the app.
- If searching the pages returns, it should use an index of our own, made from the public-domain text.
