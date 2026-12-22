# 0013. Keep only the latest release

**Status:** Accepted

## The question

Each desktop version is complete by itself. What should someone find on the download page?

## The choice

- One version, the latest. After a new release is confirmed, the previous one and its tag are deleted.
- A `v*` tag publishes a release.
- Version numbers only go up and are never reused for different code. The one exception: on 2026-11-09, 1.0.0 was reissued with the changes of [0018](0018-desktop-reads-the-json.md) and [0019](0019-view-package.md), replacing 1.0.1, so that the definitive version is a single 1.0.0.

## What it means

- There is never a doubt about which file to download.
- Old versions can't be downloaded again. Their code is still in the Git history.
