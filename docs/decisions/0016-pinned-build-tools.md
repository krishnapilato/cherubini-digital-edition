# 0016. Pinned build tools

**Status:** Accepted; Node.js and JDK changed by [0020](0020-same-tools-and-every-check-everywhere.md)

## The question

CI used whatever version of its tools was newest that day, so the same code could build today and break tomorrow. How does a finished project stay finished?

## The choice

- Fix the major version of Node.js at 26, in CI and for the site.
- Let the project bring its own Maven: the wrapper (`./mvnw`) downloads the version written in `desktop/.mvn/wrapper/maven-wrapper.properties`, on every computer.
- Keep JDK 27 from Temurin, as before.

## What it means

- Changes come from the project, not from the machines that build it.
- Moving to a new major version is a deliberate act.
- The wrapper downloads Maven, about 10 MB, the first time.
