package eu.isygoit.ui.edyra.spark.nav;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.INavRegistry;

import java.util.List;

public final class EdyraSparkNavRegistry implements INavRegistry {

    public static final List<NavTarget> ALL = List.of(
            // ─── Fonctionnalités mobiles ─────────────────────────────
            new NavTarget("edyra.spark.nav.mobile", "edyra-spark/mobile", VaadinIcon.MOBILE, "edyra-spark"),
            new NavTarget("edyra.spark.nav.push.notifications", "edyra-spark/push-notifications", VaadinIcon.BELL, "edyra-spark"),
            new NavTarget("edyra.spark.nav.offline", "edyra-spark/offline", VaadinIcon.CLOUD, "edyra-spark"),
            new NavTarget("edyra.spark.nav.security", "edyra-spark/security", VaadinIcon.LOCK, "edyra-spark"),
            new NavTarget("edyra.spark.nav.mobile.dashboard", "edyra-spark/mobile-dashboard", VaadinIcon.DASHBOARD, "edyra-spark"),

            // ─── Acteurs et bénéfices ─────────────────────────────────
            new NavTarget("edyra.spark.nav.students", "edyra-spark/students", VaadinIcon.USER, "edyra-spark"),
            new NavTarget("edyra.spark.nav.parents", "edyra-spark/parents", VaadinIcon.FAMILY, "edyra-spark"),
            new NavTarget("edyra.spark.nav.teachers", "edyra-spark/teachers", VaadinIcon.USER_STAR, "edyra-spark"),
            new NavTarget("edyra.spark.nav.direction", "edyra-spark/direction", VaadinIcon.BUILDING, "edyra-spark"),

            // ─── Cas d'usage ──────────────────────────────────────────
            new NavTarget("edyra.spark.nav.field.trip", "edyra-spark/field-trip", VaadinIcon.BUS, "edyra-spark"),
            new NavTarget("edyra.spark.nav.sick.student", "edyra-spark/sick-student", VaadinIcon.HOME, "edyra-spark"),
            new NavTarget("edyra.spark.nav.remote.pilot", "edyra-spark/remote-pilot", VaadinIcon.CHART_LINE, "edyra-spark"),
            new NavTarget("edyra.spark.nav.schedule", "edyra-spark/schedule", VaadinIcon.CALENDAR, "edyra-spark")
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