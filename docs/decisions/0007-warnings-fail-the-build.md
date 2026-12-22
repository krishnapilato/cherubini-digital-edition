# 0007. Warnings fail the build

**Status:** Accepted; extended by [0020](0020-same-tools-and-every-check-everywhere.md)

## The question

Small untidiness piles up until nobody sees it any more. How does the code stay clean without relying on good intentions?

## The choice

A warning is an error, in both editions and in their tests.

- **Desktop:** the compiler with every warning on, and PMD with the chosen rules in `desktop/pmd-ruleset.xml`.
- **Web:** TypeScript in strict mode, ESLint with the SonarJS and accessibility rules, and Prettier for the formatting.

## What it means

- Code with a warning doesn't build, on the computer or in CI.
- Some valid ways of writing are ruled out too: PMD refuses `volatile`, so the code uses `AtomicBoolean`.
- Updating a tool can bring new remarks to settle.
