# 0009. Animations always on

**Status:** Accepted; extended by [0021](0021-one-motion-language.md)

## The question

With "animation effects" turned off in Windows, the guide looked motionless, yet its animations are part of the explanation. Should the app follow that setting?

## The choice

No. Animations always play, whatever `prefers-reduced-motion` says.

## What it means

- The guide and the interface are the same for everyone.
- People who turn animations off for comfort still see them. This is a known accessibility trade-off.
