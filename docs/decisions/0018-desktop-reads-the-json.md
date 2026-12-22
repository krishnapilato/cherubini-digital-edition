# 0018. The desktop edition reads the JSON directly

**Status:** Accepted

## The question

The desktop turned the vocabulary into a SQLite database, copied it to a temporary file at every start, read it all and deleted it. The search already worked in memory. What was the database for?

## The choice

Nothing, so it's gone. The app carries `data/cherubini.json` as it is and reads it at startup, one entry after another, with a small streaming parser (`jackson-core`).

## What it means

- No temporary file, no native library and no extra build step.
- The app starts a little sooner, about 0.15 s, with the same memory as before: about 2.8 MB for the entries.
- Both editions read the same file in the same way.
