package eu.isygoit.ui.edyra.pilot.layout;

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

@CssImport(value = "./styles/scss/main.scss")
public class EdyraPilotMainLayout extends BaseMainLayout {

    @Override
    protected String getModuleKey() {
        return "edyra-pilot";
    }

    @Override
    protected String getProfileRoute() {
        return getModuleKey() + "/profile";
    }

    @Override
    protected String getSettingsRoute() {
        return getModuleKey() + "/settings";
    }

    @Override
    protected String getTitle() {
        return I18n.t("edyra.pilot.layout.title");
    }

    @Override
    protected Component createDrawerContent() {
        // ─── Vue d'ensemble ──────────────────────────────────────────
        SideNav overview = new SideNav();
        overview.addItem(navItem(I18n.t("edyra.pilot.nav.dashboard"), "edyra-pilot/dashboard", VaadinIcon.HOME));
        overview.addItem(navItem(I18n.t("edyra.pilot.nav.calendar"), "edyra-pilot/calendar", VaadinIcon.CALENDAR));

        // ─── Gestion académique ──────────────────────────────────────
        CollapsibleNavSection academicSection = new CollapsibleNavSection(
                I18n.t("edyra.pilot.section.academic"), VaadinIcon.ACADEMY_CAP,
                navItem(I18n.t("edyra.pilot.nav.students"), "edyra-pilot/students", VaadinIcon.USER),
                navItem(I18n.t("edyra.pilot.nav.student-location-map"), "edyra-pilot/students/location-map", VaadinIcon.MAP_MARKER),
                navItem(I18n.t("edyra.pilot.nav.parents"), "edyra-pilot/parents", VaadinIcon.USER_HEART),
                navItem(I18n.t("edyra.pilot.nav.classes"), "edyra-pilot/school-classes", VaadinIcon.BOOK),
                navItem(I18n.t("edyra.pilot.nav.teachers"), "edyra-pilot/teachers", VaadinIcon.USER_STAR),
                navItem(I18n.t("edyra.pilot.nav.subjects"), "edyra-pilot/subjects", VaadinIcon.ABACUS),
                navItem(I18n.t("edyra.pilot.nav.timetables"), "edyra-pilot/timetables", VaadinIcon.CLOCK),
                navItem(I18n.t("edyra.pilot.nav.rooms"), "edyra-pilot/rooms", VaadinIcon.BUILDING),
                navItem(I18n.t("edyra.pilot.nav.enrollments"), "edyra-pilot/enrollments", VaadinIcon.GROUP)
        );

        // ─── Pilotage stratégique ────────────────────────────────────
        CollapsibleNavSection strategySection = new CollapsibleNavSection(
                I18n.t("edyra.pilot.section.strategy"), VaadinIcon.BULLSEYE,
                navItem(I18n.t("edyra.pilot.nav.administration"), "edyra-pilot/administration", VaadinIcon.COG),
                navItem(I18n.t("edyra.pilot.nav.resources"), "edyra-pilot/resources", VaadinIcon.CUBE),
                navItem(I18n.t("edyra.pilot.nav.budget"), "edyra-pilot/budget", VaadinIcon.MONEY),
                navItem(I18n.t("edyra.pilot.nav.staff"), "edyra-pilot/staff", VaadinIcon.USERS),
                navItem(I18n.t("edyra.pilot.nav.compliance"), "edyra-pilot/compliance", VaadinIcon.SHIELD)
        );

        // ─── Analyse et décision ─────────────────────────────────────
        CollapsibleNavSection analysisSection = new CollapsibleNavSection(
                I18n.t("edyra.pilot.section.analysis"), VaadinIcon.CHART,
                navItem(I18n.t("edyra.pilot.nav.reports"), "edyra-pilot/reports", VaadinIcon.FILE_TREE),
                navItem(I18n.t("edyra.pilot.nav.performance"), "edyra-pilot/performance", VaadinIcon.CHART_LINE),
                navItem(I18n.t("edyra.pilot.nav.projects"), "edyra-pilot/projects", VaadinIcon.ROCKET),
                navItem(I18n.t("edyra.pilot.nav.kpi"), "edyra-pilot/kpi", VaadinIcon.CALC)
        );

        // ─── Communication institutionnelle ──────────────────────────
        CollapsibleNavSection communicationSection = new CollapsibleNavSection(
                I18n.t("edyra.pilot.section.communication"), VaadinIcon.COMMENTS,
                navItem(I18n.t("edyra.pilot.nav.messages"), "edyra-pilot/messages", VaadinIcon.MEGAPHONE),
                navItem(I18n.t("edyra.pilot.nav.surveys"), "edyra-pilot/surveys", VaadinIcon.CLIPBOARD_CHECK)
        );

        // ─── Paramètres ──────────────────────────────────────────────
        CollapsibleNavSection settingsSection = new CollapsibleNavSection(
                I18n.t("edyra.pilot.section.settings"), VaadinIcon.COG,
                navItem(I18n.t("edyra.pilot.nav.settings"), "edyra-pilot/settings", VaadinIcon.SLIDERS),
                navItem(I18n.t("edyra.pilot.nav.profile"), "edyra-pilot/profile", VaadinIcon.USER)
        );

        // Accordéon : une section ouverte ferme les autres
        List<CollapsibleNavSection> sections = List.of(academicSection, strategySection, analysisSection, communicationSection, settingsSection);
        sections.forEach(section -> section.setOtherSections(sections));
        academicSection.expand();

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setSizeUndefined();
        layout.setWidthFull();
        layout.add(overview, academicSection, strategySection, analysisSection, communicationSection, settingsSection);

        Scroller scroller = new Scroller(layout);
        scroller.setSizeFull();
        return scroller;
    }
}