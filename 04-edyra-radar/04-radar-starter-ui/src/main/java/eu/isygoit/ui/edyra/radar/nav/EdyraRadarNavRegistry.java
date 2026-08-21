package eu.isygoit.ui.edyra.radar.nav;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.INavRegistry;

import java.util.List;

public final class EdyraRadarNavRegistry implements INavRegistry {

    public static final List<NavTarget> ALL = List.of(
            // ─── Aperçu ──────────────────────────────────────────────
            new NavTarget("edyra.radar.nav.dashboard", "edyra-radar/dashboard", VaadinIcon.HOME, "edyra-radar"),
            new NavTarget("edyra.radar.nav.alerts", "edyra-radar/alerts", VaadinIcon.BELL, "edyra-radar"),

            // ─── Analyse prédictive ──────────────────────────────────
            new NavTarget("edyra.radar.nav.dropout.risk", "edyra-radar/dropout-risk", VaadinIcon.CHART_LINE, "edyra-radar"),
            new NavTarget("edyra.radar.nav.trends", "edyra-radar/trends", VaadinIcon.CHART, "edyra-radar"),
            new NavTarget("edyra.radar.nav.cohorts", "edyra-radar/cohorts", VaadinIcon.USERS, "edyra-radar"),
            new NavTarget("edyra.radar.nav.models", "edyra-radar/models", VaadinIcon.COG, "edyra-radar"),

            // ─── Recommandations & action ────────────────────────────
            new NavTarget("edyra.radar.nav.recommendations", "edyra-radar/recommendations", VaadinIcon.PIN, "edyra-radar"),
            new NavTarget("edyra.radar.nav.action.plans", "edyra-radar/action-plans", VaadinIcon.ROCKET, "edyra-radar"),
            new NavTarget("edyra.radar.nav.interventions", "edyra-radar/interventions", VaadinIcon.CLIPBOARD, "edyra-radar"),

            // ─── Rapports & indicateurs ──────────────────────────────
            new NavTarget("edyra.radar.nav.reports", "edyra-radar/reports", VaadinIcon.FILE_TREE, "edyra-radar"),
            new NavTarget("edyra.radar.nav.kpi", "edyra-radar/kpi", VaadinIcon.CALC, "edyra-radar"),
            new NavTarget("edyra.radar.nav.benchmarks", "edyra-radar/benchmarks", VaadinIcon.PAPERPLANE, "edyra-radar"),

            // ─── Paramètres ───────────────────────────────────────────
            new NavTarget("edyra.radar.nav.settings", "edyra-radar/settings", VaadinIcon.SLIDERS, "edyra-radar"),
            new NavTarget("edyra.radar.nav.profile", "edyra-radar/profile", VaadinIcon.USER, "edyra-radar"),
            new NavTarget("edyra.radar.nav.privacy", "edyra-radar/privacy", VaadinIcon.LOCK, "edyra-radar")
    );

    @Override
    public String moduleLabelKey(String moduleKey) {
        return "common.nav.module." + moduleKey;
    }

    @Override
    public List<NavTarget> getAll() {
        return ALL;
    }
}