# 0020. The same tools and every check, everywhere

**Status:** Accepted; changes the Node.js and JDK choice of [0016](0016-pinned-build-tools.md) and extends [0007](0007-warnings-fail-the-build.md)

## The question

A broken site or a faulty package must never be published. But CI could still use tools that had never run on the development computer, and nobody noticed a dependency that was no longer used. How can "it works here" mean "it works for everyone"?

## The choice

- CI and releases use exactly the tools of the development computer: Node.js from `web/.node-version` (now 26.15.1), Oracle JDK 27.0.1.1, Maven from the wrapper. They are raised together, by hand, to the latest version, and npm warns anyone who installs with a different Node.js.
- Packages are installed exactly as recorded in the lockfile.
- One command, `npm run check`, is the gate of the web edition: `npm run dev`, CI and the site all go through it.
- An unused or undeclared dependency stops the build. Exceptions are written down with their reason.
- Size has a limit too, about 10% above the sizes when it was set: 68 MB for the app on disk and 49 MB for its zip, and a budget for the web's JavaScript and CSS in `web/.size-limit.json`.

## What it means

- What is published is what was tested.
- Starting the development server takes about 20 seconds more.
- New versions of Node.js and the JDK don't arrive by themselves.
- If an update makes the app heavier, accepting it is a choice, not a surprise.
