package eu.isygoit.ui.edyra.radar.layout;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.CollapsibleNavSection;
import eu.isygoit.ui.common.layout.BaseMainLayout;

import java.util.List;

@CssImport("./styles/edyra-radar.css")
public class EdyraRadarMainLayout extends BaseMainLayout {

    @Override
    protected String getModuleKey() {
        return "edyra-radar";
    }

    @Override
    protected String getTitle() {
        return I18n.t("edyra.radar.layout.title");
    }

    @Override
    protected Component createDrawerContent() {
        // ─── Vue d'ensemble ──────────────────────────────────────────
        SideNav overview = new SideNav();
        overview.addItem(navItem(I18n.t("edyra.radar.nav.dashboard"), "edyra-radar/dashboard", VaadinIcon.HOME));
        overview.addItem(navItem(I18n.t("edyra.radar.nav.alerts"), "edyra-radar/alerts", VaadinIcon.BELL));

        // ─── Analyse prédictive ──────────────────────────────────────
        CollapsibleNavSection predictionSection = new CollapsibleNavSection(
                I18n.t("edyra.radar.section.prediction"), VaadinIcon.CHART_LINE,
                navItem(I18n.t("edyra.radar.nav.dropout.risk"), "edyra-radar/dropout-risk", VaadinIcon.CHART_LINE),
                navItem(I18n.t("edyra.radar.nav.trends"), "edyra-radar/trends", VaadinIcon.CHART),
                navItem(I18n.t("edyra.radar.nav.cohorts"), "edyra-radar/cohorts", VaadinIcon.USERS),
                navItem(I18n.t("edyra.radar.nav.models"), "edyra-radar/models", VaadinIcon.COG)
        );

        // ─── Recommandations & action ────────────────────────────────
        CollapsibleNavSection actionSection = new CollapsibleNavSection(
                I18n.t("edyra.radar.section.action"), VaadinIcon.BOLT,
                navItem(I18n.t("edyra.radar.nav.recommendations"), "edyra-radar/recommendations", VaadinIcon.PIN),
                navItem(I18n.t("edyra.radar.nav.action.plans"), "edyra-radar/action-plans", VaadinIcon.ROCKET),
                navItem(I18n.t("edyra.radar.nav.interventions"), "edyra-radar/interventions", VaadinIcon.CLIPBOARD)
        );

        // ─── Rapports & indicateurs ──────────────────────────────────
        CollapsibleNavSection reportsSection = new CollapsibleNavSection(
                I18n.t("edyra.radar.section.reports"), VaadinIcon.FILE_TEXT_O,
                navItem(I18n.t("edyra.radar.nav.reports"), "edyra-radar/reports", VaadinIcon.FILE_TREE),
                navItem(I18n.t("edyra.radar.nav.kpi"), "edyra-radar/kpi", VaadinIcon.CALC),
                navItem(I18n.t("edyra.radar.nav.benchmarks"), "edyra-radar/benchmarks", VaadinIcon.PAPERPLANE)
        );

        // ─── Paramètres ──────────────────────────────────────────────
        CollapsibleNavSection settingsSection = new CollapsibleNavSection(
                I18n.t("edyra.radar.section.settings"), VaadinIcon.COG,
                navItem(I18n.t("edyra.radar.nav.settings"), "edyra-radar/settings", VaadinIcon.SLIDERS),
                navItem(I18n.t("edyra.radar.nav.profile"), "edyra-radar/profile", VaadinIcon.USER),
                navItem(I18n.t("edyra.radar.nav.privacy"), "edyra-radar/privacy", VaadinIcon.LOCK)
        );

        // Accordéon : une section ouverte ferme les autres
        List<CollapsibleNavSection> sections = List.of(predictionSection, actionSection, reportsSection, settingsSection);
        sections.forEach(section -> section.setOtherSections(sections));
        predictionSection.expand();

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setSizeUndefined();
        layout.setWidthFull();
        layout.add(overview, predictionSection, actionSection, reportsSection, settingsSection);

        Scroller scroller = new Scroller(layout);
        scroller.setSizeFull();
        return scroller;
    }
}