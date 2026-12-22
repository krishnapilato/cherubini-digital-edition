# 0011. Printing through the system dialog

**Status:** Accepted

## The question

The original printed straight away, but the default printer may be a virtual one, or the print service may be stopped. How do people get the right page from the right printer?

## The choice

- Always show the system print dialog, and say clearly when there is no printer.
- Lay the entries out in the app, with a heading and page numbers.
- Keep printing simple, without a background process.

## What it means

- People choose the printer themselves.
- The window doesn't respond while the system prints. For a few entries it is barely noticeable; a very large job on a slow printer could block it for a while. To be revisited if someone actually meets the problem.
