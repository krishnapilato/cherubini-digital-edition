# 0005. One JSON source, no data leaves the device

**Status:** Accepted; recent searches on the web changed by [0017](0017-recent-searches-persist-on-the-web.md), desktop loading changed by [0018](0018-desktop-reads-the-json.md)

## The question

Looking up a word shouldn't require an account, or leave a trace somewhere else. Where do the 2,307 entries live, and what happens to what people search?

## The choice

- `data/cherubini.json` is the only source, for both editions.
- **Desktop:** the vocabulary travels inside the app and is read at startup. Recent searches are saved in the user's system preferences.
- **Web:** the vocabulary is downloaded next to the app. It stays in the browser together with the state of the page, and closing the tab erases it all.

## What it means

- There is one place to correct an entry.
- Nothing people search ever leaves their device.
- On the web, recent searches last only as long as the tab. This was later changed by [0017](0017-recent-searches-persist-on-the-web.md).
