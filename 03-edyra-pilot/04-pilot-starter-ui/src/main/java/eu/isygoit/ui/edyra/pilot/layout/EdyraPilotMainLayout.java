package eu.isygoit.ui.edyra.pilot.layout;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.Breadcrumbs;
import eu.isygoit.ui.common.component.CollapsibleNavSection;
import eu.isygoit.ui.common.layout.BaseMainLayout;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@CssImport(value = "./styles/scss/main.scss")
public class EdyraPilotMainLayout extends BaseMainLayout implements AfterNavigationObserver {

    private static final String DASHBOARD_ROUTE = "edyra-pilot/dashboard";
    private static final List<ChildPage> CHILD_PAGES = List.of(
            new ChildPage("edyra-pilot/student-record", "edyra-pilot/students", "record.title"));
    /**
     * Menu route -> {section label or null, entry label}. Filled while the drawer is built, which happens in the
     * superclass constructor, hence no initializer here and the lazy accessors below.
     */
    private Map<String, String[]> menuTrails;
    private Breadcrumbs breadcrumbs;
    private Div contentHost;
    private Map<String, CollapsibleNavSection> sectionsByLabel;
    private String registeringSection;
    private String registeringSectionRoute;

    private Map<String, String[]> menuTrails() {
        if (menuTrails == null) {
            menuTrails = new LinkedHashMap<>();
        }
        return menuTrails;
    }

    /**
     * A section links to its first entry.
     */
    private String sectionRoute(String route) {
        if (registeringSection != null && registeringSectionRoute == null) {
            registeringSectionRoute = route;
        }
        return registeringSectionRoute;
    }

    /**
     * Builds a menu entry and records its breadcrumb trail (section label set by the caller beforehand).
     */
    private SideNavItem nav(String label, String route, VaadinIcon icon) {
        menuTrails().put(route, new String[]{registeringSection, label, sectionRoute(route)});
        return navItem(label, route, icon);
    }

    /**
     * The routed view is shown under a breadcrumb trail built from the menu (Home &gt; section &gt; page).
     */
    @Override
    public void showRouterLayoutContent(HasElement content) {
        Component view = content == null ? null : content.getElement().getComponent().orElse(null);
        if (view == null) {
            setContent(null);
            return;
        }
        if (breadcrumbs == null) {
            breadcrumbs = new Breadcrumbs();
            breadcrumbs.addClassName("pilot-breadcrumbs");
            contentHost = new Div();
            contentHost.addClassName("pilot-content-host");
        }
        contentHost.removeAll();
        contentHost.add(breadcrumbs, view);
        setContent(contentHost);
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        expandSectionOf(event.getLocation().getPath());
        if (breadcrumbs != null) {
            breadcrumbs.setItems(trailFor(event.getLocation().getPath()));
        }
    }

    /**
     * After a refresh or a deep link, opens the menu group that holds the current page.
     */
    private void expandSectionOf(String path) {
        if (sectionsByLabel == null) {
            return;
        }
        ChildPage child = CHILD_PAGES.stream()
                .filter(c -> path.equals(c.route()) || path.startsWith(c.route() + "/"))
                .findFirst().orElse(null);
        String[] entry = child != null ? menuTrails().get(child.parentRoute()) : longestMatch(path);
        if (entry != null && entry[0] != null && sectionsByLabel.get(entry[0]) != null) {
            sectionsByLabel.get(entry[0]).expand();
        }
    }

    private List<Breadcrumbs.Item> trailFor(String path) {
        Breadcrumbs.Item home = Breadcrumbs.Item.link(I18n.t("edyra.pilot.nav.dashboard"), DASHBOARD_ROUTE,
                VaadinIcon.HOME.create());

        ChildPage child = CHILD_PAGES.stream()
                .filter(c -> path.equals(c.route()) || path.startsWith(c.route() + "/"))
                .findFirst().orElse(null);
        String[] entry = child != null ? menuTrails().get(child.parentRoute()) : longestMatch(path);
        if (entry == null || path.equals(DASHBOARD_ROUTE)) {
            return List.of();   // dashboard or unknown page: no trail
        }

        List<Breadcrumbs.Item> trail = new java.util.ArrayList<>();
        trail.add(home);
        if (entry[0] != null) {
            trail.add(Breadcrumbs.Item.link(entry[0], entry[2]));
        }
        if (child != null) {
            trail.add(Breadcrumbs.Item.link(entry[1], child.parentRoute()));
            trail.add(Breadcrumbs.Item.current(I18n.t(child.labelKey())));
        } else {
            trail.add(Breadcrumbs.Item.current(entry[1]));
        }
        return trail;
    }

    private String[] longestMatch(String path) {
        return menuTrails().entrySet().stream()
                .filter(e -> path.equals(e.getKey()) || path.startsWith(e.getKey() + "/"))
                .max(java.util.Comparator.comparingInt(e -> e.getKey().length()))
                .map(Map.Entry::getValue).orElse(null);
    }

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
        registeringSection = null;
        registeringSectionRoute = null;
        registeringSection = null;
        SideNav overview = new SideNav();
        overview.addItem(nav(I18n.t("edyra.pilot.nav.dashboard"), "edyra-pilot/dashboard", VaadinIcon.HOME));
        overview.addItem(nav(I18n.t("edyra.pilot.nav.calendar"), "edyra-pilot/calendar", VaadinIcon.CALENDAR));

        // ─── Gestion académique ──────────────────────────────────────
        registeringSection = I18n.t("edyra.pilot.section.academic");
        registeringSectionRoute = null;
        registeringSection = I18n.t("edyra.pilot.section.academic");
        registeringSectionRoute = null;
        CollapsibleNavSection academicSection = new CollapsibleNavSection(
                I18n.t("edyra.pilot.section.academic"), VaadinIcon.ACADEMY_CAP,
                nav(I18n.t("edyra.pilot.nav.students"), "edyra-pilot/students", VaadinIcon.USER),
                nav(I18n.t("edyra.pilot.nav.student-location-map"), "edyra-pilot/students/location-map", VaadinIcon.MAP_MARKER),
                nav(I18n.t("edyra.pilot.nav.parents"), "edyra-pilot/parents", VaadinIcon.USER_HEART),
                nav(I18n.t("edyra.pilot.nav.classes"), "edyra-pilot/school-classes", VaadinIcon.BOOK),
                nav(I18n.t("edyra.pilot.nav.teachers"), "edyra-pilot/teachers", VaadinIcon.USER_STAR),
                nav(I18n.t("edyra.pilot.nav.subjects"), "edyra-pilot/subjects", VaadinIcon.ABACUS),
                nav(I18n.t("edyra.pilot.nav.timetables"), "edyra-pilot/timetables", VaadinIcon.CLOCK),
                nav(I18n.t("edyra.pilot.nav.rooms"), "edyra-pilot/rooms", VaadinIcon.BUILDING),
                nav(I18n.t("edyra.pilot.nav.enrollments"), "edyra-pilot/enrollments", VaadinIcon.GROUP)
        );

        // ─── Pilotage stratégique ────────────────────────────────────
        registeringSection = I18n.t("edyra.pilot.section.strategy");
        registeringSectionRoute = null;
        registeringSection = I18n.t("edyra.pilot.section.strategy");
        registeringSectionRoute = null;
        CollapsibleNavSection strategySection = new CollapsibleNavSection(
                I18n.t("edyra.pilot.section.strategy"), VaadinIcon.BULLSEYE,
                nav(I18n.t("edyra.pilot.nav.administration"), "edyra-pilot/administration", VaadinIcon.COG),
                nav(I18n.t("edyra.pilot.nav.resources"), "edyra-pilot/resources", VaadinIcon.CUBE),
                nav(I18n.t("edyra.pilot.nav.budget"), "edyra-pilot/budget", VaadinIcon.MONEY),
                nav(I18n.t("edyra.pilot.nav.staff"), "edyra-pilot/staff", VaadinIcon.USERS),
                nav(I18n.t("edyra.pilot.nav.compliance"), "edyra-pilot/compliance", VaadinIcon.SHIELD)
        );

        // ─── Analyse et décision ─────────────────────────────────────
        registeringSection = I18n.t("edyra.pilot.section.analysis");
        registeringSectionRoute = null;
        registeringSection = I18n.t("edyra.pilot.section.analysis");
        registeringSectionRoute = null;
        CollapsibleNavSection analysisSection = new CollapsibleNavSection(
                I18n.t("edyra.pilot.section.analysis"), VaadinIcon.CHART,
                nav(I18n.t("edyra.pilot.nav.reports"), "edyra-pilot/reports", VaadinIcon.FILE_TREE),
                nav(I18n.t("edyra.pilot.nav.performance"), "edyra-pilot/performance", VaadinIcon.CHART_LINE),
                nav(I18n.t("edyra.pilot.nav.projects"), "edyra-pilot/projects", VaadinIcon.ROCKET),
                nav(I18n.t("edyra.pilot.nav.kpi"), "edyra-pilot/kpi", VaadinIcon.CALC)
        );

        // ─── Communication institutionnelle ──────────────────────────
        registeringSection = I18n.t("edyra.pilot.section.communication");
        registeringSectionRoute = null;
        registeringSection = I18n.t("edyra.pilot.section.communication");
        registeringSectionRoute = null;
        CollapsibleNavSection communicationSection = new CollapsibleNavSection(
                I18n.t("edyra.pilot.section.communication"), VaadinIcon.COMMENTS,
                nav(I18n.t("edyra.pilot.nav.messages"), "edyra-pilot/messages", VaadinIcon.MEGAPHONE),
                nav(I18n.t("edyra.pilot.nav.surveys"), "edyra-pilot/surveys", VaadinIcon.CLIPBOARD_CHECK)
        );

        // ─── Paramètres ──────────────────────────────────────────────
        registeringSection = I18n.t("edyra.pilot.section.settings");
        registeringSectionRoute = null;
        registeringSection = I18n.t("edyra.pilot.section.settings");
        registeringSectionRoute = null;
        CollapsibleNavSection settingsSection = new CollapsibleNavSection(
                I18n.t("edyra.pilot.section.settings"), VaadinIcon.COG,
                nav(I18n.t("edyra.pilot.nav.settings"), "edyra-pilot/settings", VaadinIcon.SLIDERS),
                nav(I18n.t("edyra.pilot.nav.profile"), "edyra-pilot/profile", VaadinIcon.USER)
        );

        // Accordéon : une section ouverte ferme les autres
        List<CollapsibleNavSection> sections = List.of(academicSection, strategySection, analysisSection, communicationSection, settingsSection);
        sections.forEach(section -> section.setOtherSections(sections));
        academicSection.expand();

        sectionsByLabel = new LinkedHashMap<>();
        sectionsByLabel.put(I18n.t("edyra.pilot.section.academic"), academicSection);
        sectionsByLabel.put(I18n.t("edyra.pilot.section.strategy"), strategySection);
        sectionsByLabel.put(I18n.t("edyra.pilot.section.analysis"), analysisSection);
        sectionsByLabel.put(I18n.t("edyra.pilot.section.communication"), communicationSection);
        sectionsByLabel.put(I18n.t("edyra.pilot.section.settings"), settingsSection);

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

    /**
     * A page reached from a menu entry but not listed in the menu itself (e.g. the student record).
     */
    private record ChildPage(String route, String parentRoute, String labelKey) {
    }
}