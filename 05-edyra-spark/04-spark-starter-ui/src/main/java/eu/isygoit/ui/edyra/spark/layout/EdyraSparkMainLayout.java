package eu.isygoit.ui.edyra.spark.layout;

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

@CssImport("./styles/edyra-spark.css")
public class EdyraSparkMainLayout extends BaseMainLayout {

    @Override
    protected String getModuleKey() {
        return "edyra-spark";
    }

    @Override
    protected String getTitle() {
        return I18n.t("edyra.spark.layout.title");
    }

    @Override
    protected Component createDrawerContent() {
        // ─── Fonctionnalités mobiles ──────────────────────────────────
        SideNav overview = new SideNav();
        overview.addItem(navItem(I18n.t("edyra.spark.nav.mobile"), "edyra-spark/mobile", VaadinIcon.MOBILE));
        overview.addItem(navItem(I18n.t("edyra.spark.nav.push.notifications"), "edyra-spark/push-notifications", VaadinIcon.BELL));
        overview.addItem(navItem(I18n.t("edyra.spark.nav.offline"), "edyra-spark/offline", VaadinIcon.CLOUD));
        overview.addItem(navItem(I18n.t("edyra.spark.nav.security"), "edyra-spark/security", VaadinIcon.LOCK));
        overview.addItem(navItem(I18n.t("edyra.spark.nav.mobile.dashboard"), "edyra-spark/mobile-dashboard", VaadinIcon.DASHBOARD));

        // ─── Acteurs et bénéfices ─────────────────────────────────────
        CollapsibleNavSection actorsSection = new CollapsibleNavSection(
                I18n.t("edyra.spark.section.actors"), VaadinIcon.USERS,
                navItem(I18n.t("edyra.spark.nav.students"), "edyra-spark/students", VaadinIcon.USER),
                navItem(I18n.t("edyra.spark.nav.parents"), "edyra-spark/parents", VaadinIcon.FAMILY),
                navItem(I18n.t("edyra.spark.nav.teachers"), "edyra-spark/teachers", VaadinIcon.USER_STAR),
                navItem(I18n.t("edyra.spark.nav.direction"), "edyra-spark/direction", VaadinIcon.BUILDING)
        );

        // ─── Cas d'usage ──────────────────────────────────────────────
        CollapsibleNavSection useCasesSection = new CollapsibleNavSection(
                I18n.t("edyra.spark.section.use.cases"), VaadinIcon.LIGHTBULB,
                navItem(I18n.t("edyra.spark.nav.field.trip"), "edyra-spark/field-trip", VaadinIcon.BUS),
                navItem(I18n.t("edyra.spark.nav.sick.student"), "edyra-spark/sick-student", VaadinIcon.HOME),
                navItem(I18n.t("edyra.spark.nav.remote.pilot"), "edyra-spark/remote-pilot", VaadinIcon.CHART_LINE),
                navItem(I18n.t("edyra.spark.nav.schedule"), "edyra-spark/schedule", VaadinIcon.CALENDAR)
        );

        // Accordéon : une section ouverte ferme les autres
        List<CollapsibleNavSection> sections = List.of(actorsSection, useCasesSection);
        sections.forEach(section -> section.setOtherSections(sections));
        actorsSection.expand();

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setSizeUndefined();
        layout.setWidthFull();
        layout.add(overview, actorsSection, useCasesSection);

        Scroller scroller = new Scroller(layout);
        scroller.setSizeFull();
        return scroller;
    }
}