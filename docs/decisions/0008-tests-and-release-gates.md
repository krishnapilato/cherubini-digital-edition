# 0008. Real-app tests and release gates

**Status:** Accepted

## The question

The people who use the app can't be asked to work out why it doesn't open. How do we know a version works before they get it?

## The choice

- Test the real interface, by typing and clicking as a person would: Playwright on the web, the JavaFX robot on the desktop. On the web, an error or a warning in the browser console is a failure too.
- Run every check on each push and pull request, and again before publishing.
- Open the finished Windows package once, with `--smoke-test`. If it doesn't show the vocabulary, the release stops.
- Let Dependabot propose updates every week and report security problems.

## What it means

- A package that doesn't start can't be published.
- Real screens and real printers still need a person to try them.
