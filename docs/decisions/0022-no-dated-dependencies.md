# 0022. No dated dependencies

**Status:** Accepted

## The question

The desktop edition used RichTextFX to colour the found words. It brought along libraries last published in 2016, 2018 and 2021. Should a new app rest on parts nobody updates?

## The choice

No, when the platform can do the job. JavaFX can now tell where a word sits in a text, so a small class of our own, `DefinitionText`, draws the marks. RichTextFX and everything it brought are gone.

## What it means

- What remains on the desktop is maintained: JavaFX, AtlantaFX, Ikonli, Jackson.
- The text of an entry still can't be selected with the mouse on the desktop, as before. On the web it can.
- Before adding a library, look at its age and at what it brings with it.
- The package carries only what the app uses: one of the seven AtlantaFX themes, and no files meant for C developers. The zip goes from 45.0 MB in 1.0.3 to 43.7 MB in 1.0.4.
