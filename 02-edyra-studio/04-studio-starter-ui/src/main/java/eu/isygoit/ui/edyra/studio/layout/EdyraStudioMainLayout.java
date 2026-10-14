package eu.isygoit.ui.edyra.studio.layout;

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

@CssImport("./styles/edyra-studio.css")
public class EdyraStudioMainLayout extends BaseMainLayout {

    @Override
    protected String getModuleKey() {
        return "edyra-studio";
    }

    @Override
    protected String getTitle() {
        return I18n.t("edyra.studio.layout.title");
    }

    @Override
    protected Component createDrawerContent() {
        // ─── Vue d'ensemble ──────────────────────────────────────────
        SideNav overview = new SideNav();
        overview.addItem(navItem(I18n.t("edyra.studio.nav.dashboard"), "edyra-studio/dashboard", VaadinIcon.HOME));
        overview.addItem(navItem(I18n.t("edyra.studio.nav.calendar"), "edyra-studio/calendar", VaadinIcon.CALENDAR));

        // ─── Gestion pédagogique ─────────────────────────────────────
        CollapsibleNavSection teachingSection = new CollapsibleNavSection(
                I18n.t("edyra.studio.section.teaching"), VaadinIcon.BOOK,
                navItem(I18n.t("edyra.studio.nav.classes"), "edyra-studio/classes", VaadinIcon.BOOK),
                navItem(I18n.t("edyra.studio.nav.subjects"), "edyra-studio/subjects", VaadinIcon.ABACUS),
                navItem(I18n.t("edyra.studio.nav.lesson.plans"), "edyra-studio/lesson-plans", VaadinIcon.PENCIL),
                navItem(I18n.t("edyra.studio.nav.assignments"), "edyra-studio/assignments", VaadinIcon.TASKS),
                navItem(I18n.t("edyra.studio.nav.exams"), "edyra-studio/exams", VaadinIcon.DIPLOMA),
                navItem(I18n.t("edyra.studio.nav.gradebook"), "edyra-studio/gradebook", VaadinIcon.CHART),
                navItem(I18n.t("edyra.studio.nav.competencies"), "edyra-studio/competencies", VaadinIcon.ARROWS_CROSS)
        );

        // ─── Gestion des élèves ──────────────────────────────────────
        CollapsibleNavSection studentsSection = new CollapsibleNavSection(
                I18n.t("edyra.studio.section.students"), VaadinIcon.GROUP,
                navItem(I18n.t("edyra.studio.nav.students"), "edyra-studio/students", VaadinIcon.USER),
                navItem(I18n.t("edyra.studio.nav.attendance"), "edyra-studio/attendance", VaadinIcon.CHECK),
                navItem(I18n.t("edyra.studio.nav.messages"), "edyra-studio/messages", VaadinIcon.ENVELOPE)
        );

        // ─── Rapports & Analyse ──────────────────────────────────────
        CollapsibleNavSection reportsSection = new CollapsibleNavSection(
                I18n.t("edyra.studio.section.reports"), VaadinIcon.FILE_TEXT_O,
                navItem(I18n.t("edyra.studio.nav.reports"), "edyra-studio/reports", VaadinIcon.FILE_TREE),
                navItem(I18n.t("edyra.studio.nav.performance"), "edyra-studio/performance", VaadinIcon.CHART_LINE)
        );

        // ─── Paramètres ──────────────────────────────────────────────
        CollapsibleNavSection settingsSection = new CollapsibleNavSection(
                I18n.t("edyra.studio.section.settings"), VaadinIcon.COG,
                navItem(I18n.t("edyra.studio.nav.settings"), "edyra-studio/settings", VaadinIcon.COG),
                navItem(I18n.t("edyra.studio.nav.profile"), "edyra-studio/profile", VaadinIcon.USER)
        );

        // Accordéon : une section ouverte ferme les autres
        List<CollapsibleNavSection> sections = List.of(teachingSection, studentsSection, reportsSection, settingsSection);
        sections.forEach(section -> section.setOtherSections(sections));
        teachingSection.expand();

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setSizeUndefined();
        layout.setWidthFull();
        layout.add(overview, teachingSection, studentsSection, reportsSection, settingsSection);

        Scroller scroller = new Scroller(layout);
        scroller.setSizeFull();
        return scroller;
    }
}