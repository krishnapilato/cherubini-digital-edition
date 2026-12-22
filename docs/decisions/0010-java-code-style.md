# 0010. Java code style

**Status:** Accepted

## The question

The person who opens this code in a few years should understand it without effort. What should it look like? One idea was to use only interfaces and records, another to adopt the preview features of Java.

## The choice

- Compact and predictable: `var` for local variables, one-line `if`s for single statements, `import module java.base;` at the top. Test sources don't import `javafx.*` modules, because IntelliJ compiles them on the classpath.
- Each kind of type has one job: records carry data (`Lemma`, `Search.Query`), final classes offer services (`Help`, `Vocabulary`, `History`).
- No preview features: they tie the code to a single JDK and need special handling at every step.
- Comments only for reasons the code can't show.

## What it means

- New Java features arrive once they are final.
- Clear names do the work that comments would do.
