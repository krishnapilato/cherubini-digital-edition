# 0002. A portable, unsigned desktop package for Windows only

**Status:** Accepted

## The question

The original needed the Access Runtime and a restart before it could be used. The new app is used by two people, both on Windows 11, and there is no Mac or Linux to try it on. The project is free, so there is no budget for signing certificates. Who should the desktop edition be for?

Packages for macOS and Linux were built at first, but nobody could really try them, and the tools that built them were the most likely part to break.

## The choice

- One portable package for Windows 10 and 11: a zip to extract, with Java inside and no installer.
- Every other system, phones included, uses the web edition, which does the same things.
- The package isn't signed. The release notes explain the warning on first launch, and `SHA256SUMS.txt` lets people check their download.

## What it means

- The one package that ships is the one people actually use.
- Windows shows a warning the first time.
- The app doesn't look for updates: people download new versions themselves.
- Nothing in the code is tied to Windows, so another system could come back with one more build.
