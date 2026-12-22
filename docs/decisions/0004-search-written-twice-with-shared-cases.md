# 0004. Search written twice, with shared cases

**Status:** Accepted

## The question

The two editions are written in different languages, so they can't share the search itself. How can the same question always get the same answer?

## The choice

- Both follow the same rules: up to four words, all of which must be there; accents and capitals ignored; contained words by default, exact words on request.
- The expected answers live in one file, `tests/search-cases.json`, that both editions are tested against, real searches on the vocabulary included.
- A word made only of accents is skipped, because it would match every space in the text.

## What it means

- If the editions disagree, the tests fail. This has already found real bugs, such as the handling of non-breaking spaces.
- Changing a rule means changing both searches and the shared file.
