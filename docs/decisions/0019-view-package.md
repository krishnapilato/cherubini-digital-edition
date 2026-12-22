# 0019. The window's pieces live in their own package

**Status:** Accepted

## The question

One class of over 800 lines directed the window and also built every part of it. Where would you look to change just one part?

## The choice

- `MainController` only directs: which page is shown, what the list holds, which entry is open.
- Each visible piece is a class of its own in `com.cherubinivocabulary.view`: the entry, the list rows, the letters, the recent searches, the print panel, the messages.
- The pieces receive what they need from the controller and don't know about each other.

## What it means

- The name of a piece on screen leads to its file.
- The split only moved code: the app behaves as before.
- Some methods became public so the new package can use them, but nothing outside the app sees them.
