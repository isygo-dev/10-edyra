/* ============================================================
   EDYRA — Barre de navigation partagée (top bar plate, thème clair)
   Injectée automatiquement dans chaque page du dossier.
   Un seul fichier à maintenir : la liste des pages ci-dessous.
   ============================================================ */
(function () {
    "use strict";

    /* ---- Registre central de toutes les pages ---- */
    const PAGES = [
        {file: "index.html", group: "home", kind: "home", label: "Accueil", short: "Accueil", icon: "🏠"},
        {
            file: "01-EDYRA Education Ecosystem - Overview.html",
            group: "overview",
            kind: "overview",
            label: "Écosystème",
            short: "Vue d’ensemble",
            icon: "🌐"
        },

        {
            file: "05-EDYRA VUE - Suivi personnalisé.html",
            group: "VUE",
            kind: "presentation",
            label: "VUE",
            short: "Présentation",
            icon: "👁️"
        },
        {
            file: "05-EDYRA VUE - Navigation.html",
            group: "VUE",
            kind: "menu",
            label: "VUE",
            short: "Menu & navigation",
            icon: "👁️"
        },

        {
            file: "02-EDYRA STUDIO – Espace enseignant.html",
            group: "STUDIO",
            kind: "presentation",
            label: "STUDIO",
            short: "Présentation",
            icon: "📘"
        },
        {
            file: "02-EDYRA STUDIO - Navigation.html",
            group: "STUDIO",
            kind: "menu",
            label: "STUDIO",
            short: "Menu & navigation",
            icon: "📘"
        },

        {
            file: "03-EDYRA PILOT - Cockpit stratégique.html",
            group: "PILOT",
            kind: "presentation",
            label: "PILOT",
            short: "Présentation",
            icon: "📈"
        },
        {
            file: "03-EDYRA PILOT - Navigation.html",
            group: "PILOT",
            kind: "menu",
            label: "PILOT",
            short: "Menu & navigation",
            icon: "📈"
        },

        {
            file: "06-EDYRA RADAR - Analyse prédictive.html",
            group: "RADAR",
            kind: "presentation",
            label: "RADAR",
            short: "Présentation",
            icon: "📡"
        },
        {
            file: "06-EDYRA RADAR - Navigation.html",
            group: "RADAR",
            kind: "menu",
            label: "RADAR",
            short: "Menu & navigation",
            icon: "📡"
        },

        {
            file: "04-EDYRA SPARK - Mobilité.html",
            group: "SPARK",
            kind: "presentation",
            label: "SPARK",
            short: "Présentation",
            icon: "📱"
        },
        {
            file: "04-EDYRA SPARK - Navigation.html",
            group: "SPARK",
            kind: "menu",
            label: "SPARK",
            short: "Menu & navigation",
            icon: "📱"
        },

        {
            file: "07-EDYRA HUB - Connecteur.html",
            group: "HUB",
            kind: "presentation",
            label: "HUB",
            short: "Présentation",
            icon: "🔌"
        },
        {
            file: "07-EDYRA HUB - Navigation.html",
            group: "HUB",
            kind: "menu",
            label: "HUB",
            short: "Menu & navigation",
            icon: "🔌"
        }
    ];

    const MODULE_ORDER = ["STUDIO", "PILOT", "VUE", "RADAR", "SPARK", "HUB"];

    const currentFile = decodeURIComponent(location.pathname.split("/").pop() || "index.html");
    const currentEntry = PAGES.find(p => p.file === currentFile) || null;
    const currentIndex = PAGES.findIndex(p => p.file === currentFile);
    const href = f => encodeURI(f);

    const groups = {};
    PAGES.forEach(p => {
        if (p.kind === "home" || p.kind === "overview") return;
        if (!groups[p.group]) groups[p.group] = [];
        groups[p.group].push(p);
    });
    const home = PAGES.find(p => p.kind === "home");
    const overview = PAGES.find(p => p.kind === "overview");
    const isActive = f => f === currentFile;
    const activeGroup = currentEntry ? currentEntry.group : null;

    /* ---- Styles ---- */
    const css = `
    :root {
        --edyra-nav-h: 64px;
        --edyra-ink: #0f172a;
        --edyra-muted: #64748b;
        --edyra-line: #e2e8f0;
        --edyra-blue: #2563eb;
        --edyra-blue-dark: #1d4ed8;
        --edyra-blue-soft: #eff6ff;
        --edyra-amber: #f59e0b;
    }
    body { padding-top: var(--edyra-nav-h) !important; }

    .edyra-nav {
        position: fixed; top: 0; left: 0; right: 0; z-index: 9999;
        height: var(--edyra-nav-h);
        display: flex; align-items: center; gap: 6px;
        padding: 0 24px;
        background: rgba(255, 255, 255, .88);
        backdrop-filter: blur(14px);
        -webkit-backdrop-filter: blur(14px);
        border-bottom: 1px solid var(--edyra-line);
        font-family: "Inter", system-ui, sans-serif;
        transition: box-shadow .2s ease, background .2s ease;
    }
    .edyra-nav.scrolled {
        background: rgba(255, 255, 255, .97);
        box-shadow: 0 6px 24px rgba(15, 23, 42, .07);
    }
    .edyra-nav .en-inner {
        max-width: 1360px; width: 100%; margin: 0 auto;
        display: flex; align-items: center; gap: 8px;
    }

    .edyra-nav .en-brand {
        font-size: 18px; font-weight: 800; letter-spacing: -.4px;
        color: var(--edyra-ink); text-decoration: none; white-space: nowrap;
        display: flex; align-items: center; gap: 8px; flex-shrink: 0;
        margin-right: 8px;
    }
    .edyra-nav .en-brand .en-mark {
        width: 30px; height: 30px; border-radius: 9px; flex-shrink: 0;
        background: linear-gradient(135deg, var(--edyra-blue), var(--edyra-blue-dark));
        display: flex; align-items: center; justify-content: center;
        color: #fff; font-size: 14px; font-weight: 800;
        box-shadow: 0 4px 12px rgba(37, 99, 235, .28);
    }
    .edyra-nav .en-brand .en-y { color: var(--edyra-blue); }

    .edyra-nav .en-links {
        display: flex; align-items: center; gap: 2px;
        overflow-x: auto; flex: 1;
        scrollbar-width: none; -ms-overflow-style: none;
        mask-image: linear-gradient(to right, transparent 0, #000 10px, #000 calc(100% - 10px), transparent 100%);
    }
    .edyra-nav .en-links::-webkit-scrollbar { display: none; }

    .edyra-nav .en-btn {
        display: inline-flex; align-items: center; gap: 6px;
        padding: 9px 14px; border-radius: 9px;
        color: var(--edyra-muted); text-decoration: none; white-space: nowrap;
        font-size: 14px; font-weight: 600; letter-spacing: .1px;
        transition: .15s ease; cursor: pointer;
        background: transparent; border: none; font-family: inherit;
    }
    .edyra-nav .en-btn:hover { color: var(--edyra-ink); background: #f1f5f9; }
    .edyra-nav .en-btn:focus-visible { outline: 2px solid var(--edyra-blue); outline-offset: 1px; }
    .edyra-nav .en-btn.active { color: var(--edyra-blue); background: var(--edyra-blue-soft); }

    .edyra-nav .en-right { display: flex; align-items: center; gap: 10px; margin-left: auto; flex-shrink: 0; }
    .edyra-nav .en-cta {
        display: inline-flex; align-items: center; gap: 6px;
        padding: 9px 18px; border-radius: 9px;
        background: var(--edyra-blue); color: #fff; text-decoration: none;
        font-size: 13.5px; font-weight: 700; white-space: nowrap;
        transition: .15s ease; box-shadow: 0 6px 16px rgba(37, 99, 235, .22);
    }
    .edyra-nav .en-cta:hover { background: var(--edyra-blue-dark); transform: translateY(-1px); }

    .edyra-nav .en-burger {
        display: none; flex-shrink: 0;
        width: 38px; height: 38px; border-radius: 9px; border: 1px solid var(--edyra-line);
        background: #fff; color: var(--edyra-ink); cursor: pointer;
        align-items: center; justify-content: center; font-size: 17px;
    }
    .edyra-nav .en-burger:hover { background: #f1f5f9; }

    /* ---- Sous-barre module : bascule Présentation / Menu ---- */
    .edyra-subnav {
        position: fixed; top: var(--edyra-nav-h); left: 0; right: 0; z-index: 9998;
        display: flex; justify-content: center; gap: 6px;
        padding: 10px 24px; background: #fff; border-bottom: 1px solid var(--edyra-line);
        font-family: "Inter", system-ui, sans-serif;
    }
    .edyra-subnav a {
        display: inline-flex; align-items: center; gap: 6px;
        padding: 6px 14px; border-radius: 999px; font-size: 13px; font-weight: 600;
        text-decoration: none; color: var(--edyra-muted); border: 1px solid var(--edyra-line);
        transition: .15s ease;
    }
    .edyra-subnav a:hover { color: var(--edyra-ink); border-color: #cbd5e1; }
    .edyra-subnav a.active { color: var(--edyra-blue); background: var(--edyra-blue-soft); border-color: #bfdbfe; }
    body.edyra-has-subnav { padding-top: calc(var(--edyra-nav-h) + 49px) !important; }

    /* ---- Mobile ---- */
    @media (max-width: 860px) {
        .edyra-nav .en-links {
            position: fixed; top: var(--edyra-nav-h); left: 0; right: 0;
            flex-direction: column; align-items: stretch; gap: 2px;
            max-height: calc(100vh - var(--edyra-nav-h));
            overflow-y: auto; mask-image: none;
            background: #fff; border-bottom: 1px solid var(--edyra-line);
            padding: 10px 16px 18px;
            transform: translateY(-8px); opacity: 0; visibility: hidden; pointer-events: none;
            transition: transform .2s ease, opacity .2s ease, visibility .2s;
            box-shadow: 0 12px 24px rgba(15, 23, 42, .08);
        }
        .edyra-nav.menu-open .en-links { transform: translateY(0); opacity: 1; visibility: visible; pointer-events: auto; }
        .edyra-nav .en-btn { width: 100%; justify-content: flex-start; padding: 12px 13px; }
        .edyra-nav .en-cta { display: none; }
        .edyra-nav .en-burger { display: inline-flex; }
        .edyra-subnav { overflow-x: auto; justify-content: flex-start; }
    }
    `;

    /* ---- Construire les liens plats du top bar ---- */
    let links = "";
    links += `<a class="en-btn ${isActive(overview.file) ? "active" : ""}" href="${href(overview.file)}">🌐 Écosystème</a>`;
    MODULE_ORDER.forEach(g => {
        const items = groups[g];
        if (!items) return;
        const presentation = items.find(i => i.kind === "presentation") || items[0];
        const isGroupActive = items.some(i => isActive(i.file));
        links += `<a class="en-btn ${isGroupActive ? "active" : ""}" href="${href(presentation.file)}">${items[0].icon} ${g}</a>`;
    });

    const bar = document.createElement("nav");
    bar.className = "edyra-nav";
    bar.setAttribute("aria-label", "Navigation EDYRA");
    bar.innerHTML = `
        <div class="en-inner">
            <a class="en-brand" href="${href(home.file)}">
                <span class="en-mark">E</span>ED<span class="en-y">Y</span>RA
            </a>
            <div class="en-links">${links}</div>
            <div class="en-right">
                <a class="en-btn ${isActive(home.file) ? "active" : ""}" href="${href(home.file)}">Accueil</a>
                <a class="en-cta" href="${href(overview.file)}">Découvrir l'écosystème →</a>
            </div>
            <button type="button" class="en-burger" aria-label="Ouvrir le menu" aria-expanded="false">☰</button>
        </div>
    `;

    /* ---- Sous-barre Présentation / Menu (pages de module uniquement) ---- */
    function subnav() {
        if (!activeGroup || !groups[activeGroup]) return null;
        const items = groups[activeGroup];
        const wrap = document.createElement("div");
        wrap.className = "edyra-subnav";
        wrap.innerHTML = items.map(i => {
            const label = i.kind === "menu" ? "🧭 Menu & navigation" : "📄 Présentation";
            return `<a class="${isActive(i.file) ? "active" : ""}" href="${href(i.file)}">${label}</a>`;
        }).join("");
        return wrap;
    }

    function wireBurger() {
        const burger = bar.querySelector(".en-burger");
        burger.addEventListener("click", e => {
            e.stopPropagation();
            const open = bar.classList.toggle("menu-open");
            burger.setAttribute("aria-expanded", String(open));
            burger.textContent = open ? "✕" : "☰";
        });
        document.addEventListener("click", e => {
            if (!bar.contains(e.target) && bar.classList.contains("menu-open")) {
                bar.classList.remove("menu-open");
                burger.setAttribute("aria-expanded", "false");
                burger.textContent = "☰";
            }
        });
    }

    function wireScrollShadow() {
        const onScroll = () => bar.classList.toggle("scrolled", window.scrollY > 4);
        onScroll();
        window.addEventListener("scroll", onScroll, {passive: true});
    }

    function inject() {
        const style = document.createElement("style");
        style.textContent = css;
        document.head.appendChild(style);
        document.body.insertBefore(bar, document.body.firstChild);
        const sn = subnav();
        if (sn) {
            document.body.insertBefore(sn, bar.nextSibling);
            document.body.classList.add("edyra-has-subnav");
        }
        wireBurger();
        wireScrollShadow();
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", inject);
    } else {
        inject();
    }
})();
