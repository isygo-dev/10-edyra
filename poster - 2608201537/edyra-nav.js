/* ============================================================
   EDYRA — Barre de navigation partagée
   Injectée automatiquement dans chaque page du dossier.
   Un seul fichier à maintenir : la liste des pages ci-dessous.
   ============================================================ */
(function () {
    "use strict";

    /* ---- Registre central de toutes les pages ----
       Ordre = ordre canonique de l'écosystème (aligné sur la page
       01-Overview : VUE → STUDIO → PILOT → RADAR → SPARK → HUB).
       NB : l'ordre des cartes sur index.html (STUDIO, PILOT, VUE...)
       diffère encore de cet ordre — à harmoniser côté page d'accueil
       si cet ordre "VUE en premier" est bien la version définitive. */
    const PAGES = [
        {file: "index.html", group: "home", kind: "home", label: "Accueil", short: "Accueil", icon: "🏠", color: "gold"},
        {
            file: "01-EDYRA Education Ecosystem - Overview.html",
            group: "overview",
            kind: "overview",
            label: "Écosystème",
            short: "Vue d’ensemble",
            icon: "🌐",
            color: "gold"
        },

        {
            file: "05-EDYRA VUE - Suivi personnalisé.html",
            group: "VUE",
            kind: "presentation",
            label: "VUE",
            short: "Présentation",
            icon: "👁️",
            color: "gold"
        },
        {
            file: "05-EDYRA VUE - Navigation.html",
            group: "VUE",
            kind: "menu",
            label: "VUE",
            short: "Menu & navigation",
            icon: "👁️",
            color: "gold"
        },

        {
            file: "02-EDYRA STUDIO – Espace enseignant.html",
            group: "STUDIO",
            kind: "presentation",
            label: "STUDIO",
            short: "Présentation",
            icon: "📘",
            color: "gold"
        },
        {
            file: "02-EDYRA STUDIO - Navigation.html",
            group: "STUDIO",
            kind: "menu",
            label: "STUDIO",
            short: "Menu & navigation",
            icon: "📘",
            color: "gold"
        },

        {
            file: "03-EDYRA PILOT - Cockpit stratégique.html",
            group: "PILOT",
            kind: "presentation",
            label: "PILOT",
            short: "Présentation",
            icon: "📈",
            color: "gold"
        },
        {
            file: "03-EDYRA PILOT - Navigation.html",
            group: "PILOT",
            kind: "menu",
            label: "PILOT",
            short: "Menu & navigation",
            icon: "📈",
            color: "gold"
        },

        {
            file: "06-EDYRA RADAR - Analyse prédictive.html",
            group: "RADAR",
            kind: "presentation",
            label: "RADAR",
            short: "Présentation",
            icon: "📡",
            color: "blue"
        },
        {
            file: "06-EDYRA RADAR - Navigation.html",
            group: "RADAR",
            kind: "menu",
            label: "RADAR",
            short: "Menu & navigation",
            icon: "📡",
            color: "blue"
        },

        {
            file: "04-EDYRA SPARK - Mobilité.html",
            group: "SPARK",
            kind: "presentation",
            label: "SPARK",
            short: "Présentation",
            icon: "📱",
            color: "gold"
        },
        {
            file: "04-EDYRA SPARK - Navigation.html",
            group: "SPARK",
            kind: "menu",
            label: "SPARK",
            short: "Menu & navigation",
            icon: "📱",
            color: "gold"
        },

        {
            file: "07-EDYRA HUB - Connecteur.html",
            group: "HUB",
            kind: "presentation",
            label: "HUB",
            short: "Présentation",
            icon: "🔌",
            color: "blue"
        },
        {
            file: "07-EDYRA HUB - Navigation.html",
            group: "HUB",
            kind: "menu",
            label: "HUB",
            short: "Menu & navigation",
            icon: "🔌",
            color: "blue"
        }
    ];

    /* ---- Identifier la page courante ---- */
    const currentFile = decodeURIComponent(
        location.pathname.split("/").pop() || "index.html"
    );
    const currentIndex = PAGES.findIndex(p => p.file === currentFile);
    const href = f => encodeURI(f);
    const isTouch = typeof matchMedia === "function"
        && matchMedia("(hover: none), (pointer: coarse)").matches;

    /* ---- Styles de la barre ---- */
    const css = `
    :root { --edyra-nav-h: 60px; }
    body { padding-top: var(--edyra-nav-h) !important; }

    .edyra-nav {
        position: fixed; top: 0; left: 0; right: 0; z-index: 9999;
        height: var(--edyra-nav-h);
        display: flex; align-items: center; gap: 14px;
        padding: 0 20px;
        background: rgba(7, 11, 22, .82);
        backdrop-filter: blur(18px);
        -webkit-backdrop-filter: blur(18px);
        border-bottom: 1px solid rgba(251, 191, 36, .16);
        font-family: "Inter", system-ui, sans-serif;
        transition: box-shadow .25s ease, border-color .25s ease, background .25s ease;
    }
    .edyra-nav.scrolled {
        background: rgba(7, 11, 22, .94);
        box-shadow: 0 12px 32px rgba(0,0,0,.35);
        border-bottom-color: rgba(251, 191, 36, .22);
    }

    .edyra-nav .en-brand {
        font-size: 18px; font-weight: 800; letter-spacing: -.5px;
        color: #f8fafc; text-decoration: none; white-space: nowrap;
        display: flex; align-items: center; gap: 6px; flex-shrink: 0;
        border-radius: 8px;
    }
    .edyra-nav .en-brand b { color: #fbbf24; font-weight: 800; }
    .edyra-nav .en-brand .en-y { color: #fbbf24; }
    .edyra-nav .en-brand .en-lbl {
        font-size: 10.5px; font-weight: 700; color: #64748b;
        letter-spacing: 1.6px; margin-left: 6px; padding-top: 1px;
    }

    .edyra-nav .en-links {
        display: flex; align-items: center; gap: 2px;
        overflow-x: auto; overflow-y: visible; flex: 1;
        scrollbar-width: none; -ms-overflow-style: none;
        mask-image: linear-gradient(to right, transparent 0, #000 14px, #000 calc(100% - 14px), transparent 100%);
    }
    .edyra-nav .en-links::-webkit-scrollbar { display: none; }

    .edyra-nav .en-item { position: relative; flex-shrink: 0; }
    .edyra-nav .en-btn {
        display: inline-flex; align-items: center; gap: 6px;
        padding: 8px 13px; border-radius: 10px;
        color: #97a3b8; text-decoration: none; white-space: nowrap;
        font-size: 13px; font-weight: 600; letter-spacing: .2px;
        border: 1px solid transparent; transition: .18s ease; cursor: pointer;
        background: transparent; font-family: inherit;
    }
    .edyra-nav .en-btn:hover { color: #f8fafc; background: rgba(255,255,255,.05); }
    .edyra-nav .en-btn:focus-visible {
        outline: 2px solid #fbbf24; outline-offset: 1px;
    }
    .edyra-nav .en-item.active > .en-btn {
        color: #fbbf24; background: rgba(251,191,36,.10);
        border-color: rgba(251,191,36,.20);
    }
    .edyra-nav .en-item.blue.active > .en-btn {
        color: #5b8cff; background: rgba(91,140,255,.10);
        border-color: rgba(91,140,255,.20);
    }
    .edyra-nav .en-item.active > .en-btn::after {
        content: ""; position: absolute; left: 13px; right: 13px; bottom: -1px;
        height: 2px; border-radius: 2px; background: #fbbf24;
    }
    .edyra-nav .en-item.blue.active > .en-btn::after { background: #5b8cff; }
    .edyra-nav .en-caret { font-size: 9px; opacity: .6; transition: transform .18s ease; }
    .edyra-nav .en-item.open .en-caret { transform: rotate(180deg); }

    /* dropdown — positionné en JS (position: fixed) pour ne jamais être
       rogné par le overflow-x/scroll de .en-links */
    .edyra-nav .en-menu {
        position: fixed; min-width: 220px; padding: 7px;
        background: rgba(12, 18, 34, .98);
        border: 1px solid rgba(251,191,36,.16); border-radius: 14px;
        box-shadow: 0 24px 60px rgba(0,0,0,.55);
        opacity: 0; visibility: hidden; transform: translateY(-6px);
        transition: opacity .16s ease, transform .16s ease, visibility .16s;
        display: flex; flex-direction: column; gap: 2px; z-index: 10000;
    }
    .edyra-nav .en-item.open .en-menu {
        opacity: 1; visibility: visible; transform: translateY(0);
    }
    .edyra-nav .en-menu a {
        display: flex; align-items: center; gap: 10px;
        padding: 9px 12px; border-radius: 9px;
        color: #cbd5e1; text-decoration: none; font-size: 13px; font-weight: 500;
    }
    .edyra-nav .en-menu a:hover, .edyra-nav .en-menu a:focus-visible { background: rgba(255,255,255,.06); color: #fff; outline: none; }
    .edyra-nav .en-menu a.active { color: #fbbf24; background: rgba(251,191,36,.08); }
    .edyra-nav .en-item.blue .en-menu a.active { color: #5b8cff; background: rgba(91,140,255,.08); }
    .edyra-nav .en-menu a small { display: block; color: #64748b; font-size: 10.5px; font-weight: 500; }
    .edyra-nav .en-menu a .mi-ic { font-size: 15px; }

    .edyra-nav .en-home { margin-left: auto; flex-shrink: 0; }
    .edyra-nav .en-burger {
        display: none; margin-left: auto; flex-shrink: 0;
        width: 36px; height: 36px; border-radius: 9px; border: 1px solid transparent;
        background: transparent; color: #f8fafc; cursor: pointer;
        align-items: center; justify-content: center; font-size: 18px;
    }
    .edyra-nav .en-burger:hover { background: rgba(255,255,255,.06); }

    /* prev / next footer nav */
    .edyra-pager {
        max-width: 1360px; margin: 0 auto 40px; padding: 0 32px;
        display: flex; justify-content: space-between; gap: 16px;
        font-family: "Inter", sans-serif;
    }
    .edyra-pager a {
        flex: 1; max-width: 420px; text-decoration: none;
        display: flex; flex-direction: column; gap: 3px;
        padding: 16px 20px; border-radius: 16px;
        background: rgba(255,255,255,.03); border: 1px solid rgba(255,255,255,.08);
        transition: .2s ease;
    }
    .edyra-pager a:hover { border-color: rgba(251,191,36,.3); background: rgba(255,255,255,.055); transform: translateY(-2px); }
    .edyra-pager a.next { text-align: right; }
    .edyra-pager .pg-dir { font-size: 11px; letter-spacing: 1.5px; text-transform: uppercase; color: #64748b; font-weight: 700; }
    .edyra-pager .pg-name { font-size: 15px; font-weight: 700; color: #f8fafc; }
    .edyra-pager .pg-name span { color: #fbbf24; }

    /* ---- Mobile ---- */
    @media (max-width: 760px) {
        .edyra-nav .en-brand .en-lbl { display: none; }
        .edyra-nav .en-links {
            position: fixed; top: var(--edyra-nav-h); left: 0; right: 0;
            flex-direction: column; align-items: stretch; gap: 2px;
            max-height: calc(100vh - var(--edyra-nav-h));
            overflow-y: auto; overflow-x: hidden; mask-image: none;
            background: rgba(7, 11, 22, .98); backdrop-filter: blur(18px);
            border-bottom: 1px solid rgba(251, 191, 36, .16);
            padding: 8px 14px 18px;
            transform: translateY(-8px); opacity: 0; visibility: hidden; pointer-events: none;
            transition: transform .2s ease, opacity .2s ease, visibility .2s;
        }
        .edyra-nav.menu-open .en-links {
            transform: translateY(0); opacity: 1; visibility: visible; pointer-events: auto;
        }
        .edyra-nav .en-item { width: 100%; }
        .edyra-nav .en-btn { width: 100%; justify-content: space-between; padding: 12px 13px; }
        .edyra-nav .en-item.active > .en-btn::after { display: none; }
        .edyra-nav .en-item.active > .en-btn { border-color: rgba(251,191,36,.14); }
        /* en mobile, le sous-menu s'affiche en ligne (pas de position:fixed flottant) */
        .edyra-nav .en-menu {
            position: static !important; opacity: 1; visibility: visible; transform: none;
            display: none; box-shadow: none; border: none; background: rgba(255,255,255,.03);
            margin: 2px 0 4px 10px; padding: 4px;
        }
        .edyra-nav .en-item.open .en-menu { display: flex; }
        .edyra-nav .en-home { display: none; }
        .edyra-nav .en-burger { display: inline-flex; }
        .edyra-pager { flex-direction: column; padding: 0 16px; }
        .edyra-pager a { max-width: none; }
    }
    `;

    /* ---- Construire la barre ---- */
    // Regrouper par module (en gardant l'ordre du registre PAGES)
    const order = [];
    const groups = {};
    PAGES.forEach(p => {
        if (p.kind === "home" || p.kind === "overview") return;
        if (!groups[p.group]) {
            groups[p.group] = [];
            order.push(p.group);
        }
        groups[p.group].push(p);
    });

    const home = PAGES.find(p => p.kind === "home");
    const overview = PAGES.find(p => p.kind === "overview");
    const isActive = f => f === currentFile;

    let links = "";
    // Écosystème (overview)
    links += `<div class="en-item ${isActive(overview.file) ? "active" : ""}">
        <a class="en-btn" href="${href(overview.file)}">🌐 Écosystème</a>
    </div>`;

    // Modules avec sous-menu Présentation / Menu
    order.forEach(g => {
        const items = groups[g];
        const activeHere = items.some(i => isActive(i.file));
        const colorClass = items[0].color === "blue" ? "blue" : "";
        const sub = items.map(i =>
            `<a class="${isActive(i.file) ? "active" : ""}" href="${href(i.file)}">
                <span class="mi-ic">${i.kind === "menu" ? "🧭" : "📄"}</span>
                <span>${i.kind === "menu" ? "Menu & navigation" : "Présentation"}
                    <small>${i.file.replace(/^\d+-EDYRA /, "").replace(/\.html$/, "")}</small>
                </span>
            </a>`
        ).join("");
        links += `<div class="en-item ${colorClass} ${activeHere ? "active" : ""}" data-group="${g}">
            <button type="button" class="en-btn" aria-haspopup="true" aria-expanded="false">
                ${items[0].icon} ${g} <span class="en-caret">▼</span>
            </button>
            <div class="en-menu">${sub}</div>
        </div>`;
    });

    const bar = document.createElement("nav");
    bar.className = "edyra-nav";
    bar.setAttribute("aria-label", "Navigation EDYRA");
    bar.innerHTML = `
        <a class="en-brand" href="${href(home.file)}">ED<span class="en-y">Y</span>RA<span class="en-lbl">ECOSYSTEM</span></a>
        <div class="en-links">${links}</div>
        <a class="en-btn en-home ${isActive(home.file) ? "active" : ""}" href="${href(home.file)}" title="Accueil">🏠 Accueil</a>
        <button type="button" class="en-burger" aria-label="Ouvrir le menu" aria-expanded="false">☰</button>
    `;

    /* ---- Prev / Next ---- */
    function pager() {
        if (currentIndex < 0) return null;
        const prev = PAGES[currentIndex - 1];
        const next = PAGES[currentIndex + 1];
        if (!prev && !next) return null;
        const cell = (p, dir) => p
            ? `<a class="${dir}" href="${href(p.file)}">
                   <span class="pg-dir">${dir === "prev" ? "← Précédent" : "Suivant →"}</span>
                   <span class="pg-name">${p.icon} ${p.label} · ${p.short}</span>
               </a>`
            : `<span style="flex:1"></span>`;
        const wrap = document.createElement("div");
        wrap.className = "edyra-pager";
        wrap.innerHTML = cell(prev, "prev") + cell(next, "next");
        return wrap;
    }

    /* ---- Interactions : dropdowns cliquables (desktop + tactile), positionnés en JS ---- */
    function closeAllDropdowns(except) {
        bar.querySelectorAll(".en-item.open").forEach(item => {
            if (item === except) return;
            item.classList.remove("open");
            const btn = item.querySelector(":scope > .en-btn");
            if (btn) btn.setAttribute("aria-expanded", "false");
        });
    }

    function positionMenu(item) {
        if (window.innerWidth <= 760) return; // en mobile le menu reste inline
        const btn = item.querySelector(":scope > .en-btn");
        const menu = item.querySelector(".en-menu");
        const r = btn.getBoundingClientRect();
        menu.style.top = (r.bottom + 8) + "px";
        let left = r.left;
        const maxLeft = window.innerWidth - menu.offsetWidth - 12;
        if (left > maxLeft) left = Math.max(12, maxLeft);
        menu.style.left = left + "px";
    }

    function toggleDropdown(item) {
        const isOpen = item.classList.contains("open");
        closeAllDropdowns(isOpen ? null : item);
        item.classList.toggle("open", !isOpen);
        const btn = item.querySelector(":scope > .en-btn");
        btn.setAttribute("aria-expanded", String(!isOpen));
        if (!isOpen) positionMenu(item);
    }

    function wireDropdowns() {
        bar.querySelectorAll(".en-item[data-group]").forEach(item => {
            const btn = item.querySelector(":scope > .en-btn");
            btn.addEventListener("click", e => {
                e.stopPropagation();
                toggleDropdown(item);
            });
            // survol utile uniquement sur pointeur fin (souris) et hors mobile
            if (!isTouch) {
                item.addEventListener("mouseenter", () => {
                    if (window.innerWidth <= 760) return;
                    closeAllDropdowns(item);
                    item.classList.add("open");
                    btn.setAttribute("aria-expanded", "true");
                    positionMenu(item);
                });
                item.addEventListener("mouseleave", () => {
                    item.classList.remove("open");
                    btn.setAttribute("aria-expanded", "false");
                });
            }
        });

        document.addEventListener("click", () => closeAllDropdowns());
        document.addEventListener("keydown", e => {
            if (e.key === "Escape") closeAllDropdowns();
        });
        window.addEventListener("resize", () => closeAllDropdowns());
        window.addEventListener("scroll", () => closeAllDropdowns(), {passive: true});
    }

    function wireBurger() {
        const burger = bar.querySelector(".en-burger");
        burger.addEventListener("click", e => {
            e.stopPropagation();
            const open = bar.classList.toggle("menu-open");
            burger.setAttribute("aria-expanded", String(open));
            burger.textContent = open ? "✕" : "☰";
            if (!open) closeAllDropdowns();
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

    /* ---- Injection ---- */
    function inject() {
        const style = document.createElement("style");
        style.textContent = css;
        document.head.appendChild(style);
        document.body.insertBefore(bar, document.body.firstChild);
        const pg = pager();
        if (pg) document.body.appendChild(pg);
        wireDropdowns();
        wireBurger();
        wireScrollShadow();
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", inject);
    } else {
        inject();
    }
})();
