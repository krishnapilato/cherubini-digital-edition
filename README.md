# Vocabolario Cherubini — digital edition

[![GitHub Pages deploy](https://img.shields.io/github/actions/workflow/status/krishnapilato/cherubini-digital-edition/deploy-web.yml?branch=main&label=GitHub%20Pages&logo=github)](https://github.com/krishnapilato/cherubini-digital-edition/actions/workflows/deploy-web.yml)
[![Latest release](https://img.shields.io/github/v/release/krishnapilato/cherubini-digital-edition?label=release&logo=github)](https://github.com/krishnapilato/cherubini-digital-edition/releases/latest)

![Java](https://img.shields.io/badge/dynamic/regex?url=https%3A%2F%2Fraw.githubusercontent.com%2Fkrishnapilato%2Fcherubini-digital-edition%2Fmain%2F.github%2Fworkflows%2Frelease-desktop.yml&search=jdk-%28%5B%5Cd.%5D%2B%29_windows&replace=%241&label=Java&logo=openjdk&logoColor=white&color=ED8B00)
![JavaFX](https://img.shields.io/badge/dynamic/regex?url=https%3A%2F%2Fraw.githubusercontent.com%2Fkrishnapilato%2Fcherubini-digital-edition%2Fmain%2Fdesktop%2Fpom.xml&search=%3Cjavafx%5C.version%3E%28%5B%5Cd.%5D%2B%29%3C&replace=%241&label=JavaFX&color=1565C0)
![Maven](https://img.shields.io/badge/dynamic/regex?url=https%3A%2F%2Fraw.githubusercontent.com%2Fkrishnapilato%2Fcherubini-digital-edition%2Fmain%2Fdesktop%2F.mvn%2Fwrapper%2Fmaven-wrapper.properties&search=apache-maven-%28%5B%5Cd.%5D%2B%29-bin&replace=%241&label=Maven&logo=apachemaven&logoColor=white&color=C71A36)
![Node.js](https://img.shields.io/badge/dynamic/regex?url=https%3A%2F%2Fraw.githubusercontent.com%2Fkrishnapilato%2Fcherubini-digital-edition%2Fmain%2Fweb%2F.node-version&search=%28%5B%5Cd.%5D%2B%29&replace=%241&label=Node.js&logo=nodedotjs&logoColor=white&color=5FA04E)
![React](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2Fkrishnapilato%2Fcherubini-digital-edition%2Fmain%2Fweb%2Fpackage-lock.json&query=%24.packages%5B%27node_modules%2Freact%27%5D.version&label=React&logo=react&logoColor=61DAFB&color=20232A)
![TypeScript](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2Fkrishnapilato%2Fcherubini-digital-edition%2Fmain%2Fweb%2Fpackage-lock.json&query=%24.packages%5B%27node_modules%2Ftypescript%27%5D.version&label=TypeScript&logo=typescript&logoColor=white&color=3178C6)
![Vite](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2Fkrishnapilato%2Fcherubini-digital-edition%2Fmain%2Fweb%2Fpackage-lock.json&query=%24.packages%5B%27node_modules%2Fvite%27%5D.version&label=Vite&logo=vite&logoColor=white&color=646CFF)
![GSAP](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2Fkrishnapilato%2Fcherubini-digital-edition%2Fmain%2Fweb%2Fpackage-lock.json&query=%24.packages%5B%27node_modules%2Fgsap%27%5D.version&label=GSAP&logo=gsap&logoColor=white&color=0AE448)
![Lenis](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2Fkrishnapilato%2Fcherubini-digital-edition%2Fmain%2Fweb%2Fpackage-lock.json&query=%24.packages%5B%27node_modules%2Flenis%27%5D.version&label=Lenis&color=17191A)

**What did a Milanese craftsman call the iron that holds the logs in the fireplace?** *Brandenàa*. The word sits in a nineteenth-century vocabulary, and to find it on paper you would have to know it already.

This app turns the question around: you write what you know, and it finds the word you don't.

<p align="center"><img src="docs/screenshots/tour.gif" width="100%" alt="A tour of the web edition: searching «ferro», opening an entry, moving through the occurrences, browsing by letter, choosing entries to print and opening the guide"></p>

| | |
|---|---|
| **Use it now** | [Open the web edition](https://krishnapilato.github.io/cherubini-digital-edition/): nothing to install, on a computer or a phone |
| **Keep it on your PC** | [Download the Windows edition](https://github.com/krishnapilato/cherubini-digital-edition/releases/latest): works offline, Java included |

## What is it?

The **technical entries** of the *Vocabolario milanese–italiano* by Francesco Cherubini (1839–1856): 2,307 headwords about trades, tools and materials. The interface is in Italian.

The selection comes from *Voci tecniche*, a Microsoft Access 2000 program by Stefano Pilato. This project gives it a present: a browser edition and a Windows edition that do the same things.

## Who is it for?

Anyone who meets an old word, or is looking for one: people who study dialect, restore objects, write about crafts, or remember a term their grandparents used. No account, no manual to read first, no knowledge of Milanese required.

## What can I do with it?

| I want to… | The app… |
|---|---|
| find a word I half remember | searches while you type, from the first letters, ignoring accents and capitals |
| find a tool from its description | searches inside the definitions too, up to four words together |
| be precise | looks for the exact word when *Parole contenute* is off; when it is on, `acqua` also finds «acquajo» |
| see why an entry came up | marks the found words in red; `F3` goes to the next one, even in the next entry |
| wander | opens the vocabulary by letter, or whole with `*` |
| pick up where I left off | keeps the recent searches, each removable with its X |
| take some entries with me | prints just the ones you tick |
| learn how it works | opens an animated guide from the `?` button |

<table>
  <tr>
    <th></th>
    <th width="48%">Web</th>
    <th width="48%">Desktop</th>
  </tr>
  <tr>
    <th>Home</th>
    <td><img src="docs/screenshots/web-home.png" width="100%" alt="Web edition home page: search, recent searches and letters"></td>
    <td><img src="docs/screenshots/desktop-home.png" width="100%" alt="Desktop edition home page: search, recent searches and letters"></td>
  </tr>
  <tr>
    <th>Search</th>
    <td><img src="docs/screenshots/web-search.png" width="100%" alt="Web edition: search for «ferro», 97 entries contain it in their definition; «Brandenàa» is open with the word highlighted"></td>
    <td><img src="docs/screenshots/desktop-search.png" width="100%" alt="Desktop edition: search for «ferro», 97 entries contain it in their definition; «Brandenàa» is open with the word highlighted"></td>
  </tr>
  <tr>
    <th>Print</th>
    <td><img src="docs/screenshots/web-print.png" width="100%" alt="Web edition: the print panel with three chosen entries"></td>
    <td><img src="docs/screenshots/desktop-print.png" width="100%" alt="Desktop edition: the print panel with three chosen entries"></td>
  </tr>
</table>

## Why does it look like this?

Because the words are the interesting part. The app is designed as a **research instrument**: one large search field to begin with, then the list and the entry side by side.

- **Colour has a job.** Green marks what you can act on or have chosen; red marks only the words you searched for.
- **Movement explains.** The search field travels to its new place, an entry arrives from the side you are heading to, a found word gives a small beat. Both editions share the same timing.
- **Nothing asks for attention.** Printing and help stay out of the way until you call them.

## What happens to my searches?

They stay with you. There are no accounts, no statistics and no server receiving what you type. Recent searches are remembered on your device only, and the web edition forgets the rest when you close the tab.

## Which edition should I choose?

| | Web | Windows |
|---|---|---|
| Installation | None | None: extract the zip and open *Cherubini* |
| Internet | Needed to open it | Never needed |
| Works on | Any recent browser, phones included | Windows 11 |
| Features | All | All |

**Why does Windows show a warning the first time?** The app isn't digitally signed: a certificate has a yearly cost and this project is free. Choose *Ulteriori informazioni* → *Esegui comunque*. Each release also publishes a fingerprint, to check that the file you downloaded is the original.

**And on Mac or Linux?** Use the web edition: it has the same features.

## Can I trust it?

Every change goes through the same gate before anyone sees it. Both editions must give the same answers to [the same searches](tests/search-cases.json), automated tests use the real interface as a person would, and the Windows package is opened once before it is published. If anything fails, nothing goes out.

[Lighthouse](https://developer.chrome.com/docs/lighthouse) scores of the published site, measured in October 2026:

| | Performance | Accessibility | Best practices | SEO |
|---|:-:|:-:|:-:|:-:|
| Desktop | 100 | 100 | 100 | 100 |
| Mobile | 95 | 100 | 100 | 100 |

One known limit: animations stay on even when the system asks to reduce them ([why](docs/decisions/0009-animations-always-on.md)).

## Why was it built this way?

Each important choice has a short page with the question, the answer and its price: [the decisions](docs/decisions/README.md).

## How do I work on it?

| Folder | What it holds |
|---|---|
| `data/` | The vocabulary, one file for both editions |
| `guide/` | The user guide, shared by both editions |
| `web/` | Web edition: React, TypeScript, Vite, Zustand, GSAP, Lenis |
| `desktop/` | Windows edition: Java, JavaFX, AtlantaFX |
| `tests/` | The searches both editions must answer in the same way |
| `docs/` | Decisions and images |

**Web**, with Node.js 26.15.1:

```bash
cd web
npm ci
npm run dev
```

`npm run dev` runs every check first, then opens at <http://localhost:5173/cherubini-digital-edition/>. `npm run check` runs the checks alone. The interface tests need Chrome.

**Desktop**, with Oracle JDK 27.0.1.1; Maven 3.10.3 comes with the project:

```bash
cd desktop
./mvnw javafx:run
```

`./mvnw verify` compiles, checks and tests everything, without needing a screen.

**Publishing.** A push to `main` that touches the web edition, the guide, the vocabulary or the shared searches updates the site. A `v*` tag creates the Windows release. The version is written in `desktop/pom.xml` and `web/package.json`, and the release stops if they and the tag disagree.

## Who made it?

Designed and developed by **Khova Krishna Pilato**, from the interface to the release.

It stands on the work of **Francesco Cherubini** (1789–1851), author of the vocabulary, and **Stefano Pilato**, who selected and transcribed the entries for *Voci tecniche*.

## Can I reuse it?

The software is proprietary; Cherubini's original text is in the public domain. The [license](LICENSE) has the details, with the third-party components used.
