document.addEventListener("contextmenu", (event) => event.preventDefault());

const clamp = (value) => Math.min(1, Math.max(0, value));

// GSAP comes from the <script> tags before this file, so IntelliJ can't see its types. The
// typedefs describe the part the guide uses: without them, IntelliJ mistakes its methods for
// DOM methods with the same name.
/**
 * @typedef {object} Gsap
 * @property {(plugin: object) => void} registerPlugin
 * @property {(targets: object | string, vars: object) => object} to
 * @property {(targets: object | string, vars: object) => object} from
 * @property {(targets: object | string, fromVars: object, toVars: object) => object} fromTo
 * @property {(targets: object | string, vars: object) => object} set
 * @property {(target: object, property: string, vars?: object) => (value: number) => void} quickTo
 * @property {(vars?: object) => object} timeline
 * @property {{toArray: (targets: string) => HTMLElement[]}} utils
 * @property {{add: (tick: (seconds: number) => void) => void, lagSmoothing: (threshold: number) => void}} ticker
 */
/**
 * @typedef {object} ScrollTriggerStatic
 * @property {(vars: object) => object} create
 * @property {() => void} refresh
 * @property {() => void} update
 */
/**
 * @typedef {object} LenisInstance
 * @property {(event: string, listener: () => void) => void} on
 * @property {(milliseconds: number) => void} raf
 */
/** @type {{gsap?: Gsap, ScrollTrigger?: ScrollTriggerStatic, Lenis?: new (options: object) => LenisInstance}} */
const {gsap, ScrollTrigger, Lenis} = window;

if (gsap && ScrollTrigger) {
    gsap.registerPlugin(ScrollTrigger);
    document.documentElement.classList.add("js");

    if (Lenis) {
        // The animations tied to the scroll follow Lenis, on GSAP's own clock.
        const lenis = new Lenis({anchors: true, respectReducedMotion: false});
        lenis.on("scroll", ScrollTrigger.update);
        gsap.ticker.add((seconds) => lenis.raf(seconds * 1000));
        gsap.ticker.lagSmoothing(0);
    }

    gsap.to(".progress span", {scaleX: 1, ease: "none", scrollTrigger: {start: 0, end: "max", scrub: 0.3}});

    const scrubbed = (demo, apply, start = "top 85%", end = "center 80%") => {
        ScrollTrigger.create({
            trigger: demo,
            start,
            end,
            scrub: true,
            onUpdate: (self) => apply(self.progress),
            onRefresh: (self) => apply(self.progress),
        });
    };

    const switched = (demo) => {
        const target = demo.querySelector(".window");
        ScrollTrigger.create({
            trigger: demo,
            start: "center 75%",
            onUpdate: (self) => target.classList.toggle("on", self.progress > 0),
            onRefresh: (self) => target.classList.toggle("on", self.progress > 0),
        });
    };

    gsap.timeline({defaults: {ease: "power3.out"}})
        .from(".hero-inner > *", {y: 24, opacity: 0, duration: 1, stagger: 0.08})
        .from(".floater", {scale: 0.6, opacity: 0, duration: 0.9, stagger: 0.07}, 0.25);

    gsap.utils.toArray(".hero [data-speed]").forEach((element) => {
        gsap.to(element, {
            yPercent: -60 * Number(element.dataset.speed),
            ease: "none",
            scrollTrigger: {trigger: ".hero", start: "top top", end: "bottom top", scrub: 0.6},
        });
    });

    gsap.to(".hero-inner", {
        yPercent: 30,
        opacity: 0,
        ease: "none",
        scrollTrigger: {trigger: ".hero", start: "top top", end: "bottom top", scrub: 0.6},
    });

    if (matchMedia("(pointer: fine)").matches) {
        const movers = gsap.utils.toArray(".hero [data-depth]").map((element) => ({
            depth: Number(element.dataset.depth),
            x: gsap.quickTo(element, "x", {duration: 0.8, ease: "power3.out"}),
            y: gsap.quickTo(element, "y", {duration: 0.8, ease: "power3.out"}),
        }));
        document.querySelector(".hero").addEventListener("pointermove", (event) => {
            const dx = event.clientX / innerWidth - 0.5;
            const dy = event.clientY / innerHeight - 0.5;
            movers.forEach((mover) => {
                mover.x(dx * mover.depth * -18);
                mover.y(dy * mover.depth * -18);
            });
        });
    }

    gsap.utils.toArray(".chapter").forEach((chapter, index) => {
        const fromSide = index % 2 === 0 ? 40 : -40;
        gsap.from(chapter.querySelectorAll(".text > *"), {
            y: 24,
            opacity: 0,
            duration: 0.9,
            stagger: 0.08,
            ease: "power2.out",
            scrollTrigger: {trigger: chapter, start: "top 72%", toggleActions: "play none none reverse"},
        });
        const demo = chapter.querySelector(".demo");
        gsap.from(demo, {
            x: fromSide,
            rotation: index % 2 === 0 ? 2 : -2,
            opacity: 0,
            duration: 1.1,
            ease: "power2.out",
            scrollTrigger: {trigger: chapter, start: "top 68%", toggleActions: "play none none reverse"},
        });
        gsap.fromTo(demo, {yPercent: 12}, {
            yPercent: -12,
            ease: "none",
            scrollTrigger: {trigger: chapter, start: "top bottom", end: "bottom top", scrub: 0.6},
        });
    });

    document.querySelectorAll("[data-demo]").forEach((demo) => {
        const kind = demo.dataset.demo;

        if (kind === "typing") {
            const typed = demo.querySelector(".typed");
            const text = typed.dataset.text;
            const count = demo.querySelector(".count");
            const rows = [...demo.querySelectorAll(".row")];
            scrubbed(demo, (progress) => {
                typed.textContent = text.slice(0, Math.round(clamp(progress / 0.55) * text.length));
                count.textContent = String(Math.round(clamp((progress - 0.5) / 0.4) * Number(count.dataset.to)));
                rows.forEach((row, i) => row.classList.toggle("shown", progress > 0.55 + i * 0.1));
            });
        }

        if (kind === "toggle") switched(demo);

        if (kind === "occurrences") {
            const marks = [...demo.querySelectorAll("mark")];
            const index = demo.querySelector(".occ-index");
            const key = demo.querySelector(".press");
            let last = -1;
            scrubbed(demo, (progress) => {
                const current = Math.min(marks.length - 1, Math.floor(progress * marks.length));
                marks.forEach((mark, i) => mark.classList.toggle("current", i === current));
                index.textContent = String(current + 1);
                if (current !== last && last !== -1) {
                    key.classList.add("down");
                    setTimeout(() => key.classList.remove("down"), 140);
                }
                last = current;
            }, "top 75%", "bottom 35%");
        }

        if (kind === "tiles") {
            gsap.from(demo.querySelectorAll(".tile"), {
                scale: 0.7,
                opacity: 0,
                duration: 0.6,
                stagger: {each: 0.04, grid: [3, 4], from: "start"},
                ease: "power2.out",
                scrollTrigger: {trigger: demo, start: "top 75%", toggleActions: "play none none reverse"},
            });
        }

        if (kind === "position") {
            const position = demo.querySelector(".position");
            const fill = demo.querySelector(".nav-fill");
            const target = Number(position.dataset.to);
            scrubbed(demo, (progress) => {
                const value = 1 + Math.round(progress * (target - 1));
                position.textContent = String(value);
                gsap.set(fill, {scaleX: value / 224});
            });
        }

        if (kind === "chips") {
            gsap.from(demo.querySelectorAll(".chip"), {
                x: 36,
                opacity: 0,
                duration: 0.6,
                stagger: 0.09,
                ease: "power3.out",
                scrollTrigger: {trigger: demo, start: "top 75%", toggleActions: "play none none reverse"},
            });
        }

        if (kind === "print") {
            const rows = [...demo.querySelectorAll(".print-rows li")];
            const count = demo.querySelector(".print-count");
            scrubbed(demo, (progress) => {
                const checked = Math.min(rows.length, Math.floor(progress * (rows.length + 0.5)));
                rows.forEach((row, i) => row.classList.toggle("checked", i < checked));
                count.textContent = String(checked);
            });
        }
    });

    gsap.utils.toArray(".keys > .text > *, .key-card").forEach((element) => {
        gsap.from(element, {
            y: 24,
            opacity: 0,
            duration: 0.8,
            ease: "power2.out",
            scrollTrigger: {trigger: element, start: "top 88%", toggleActions: "play none none reverse"},
        });
    });

    addEventListener("load", () => ScrollTrigger.refresh());
}