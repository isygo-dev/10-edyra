package eu.isygoit.ui.edyra.studio.layout;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import eu.isygoit.ui.common.component.PageHeaderBanner;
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
import eu.isygoit.ui.common.component.INavRegistry.NavTarget;
import eu.isygoit.ui.common.layout.BaseMainLayout;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.remote.ims.AccountImageService;
import eu.isygoit.remote.ims.AccountService;
import eu.isygoit.api.StaffImageServiceApi;
import eu.isygoit.ui.edyra.studio.context.AcademicContextBar;
import eu.isygoit.ui.edyra.studio.context.AcademicContextHolder;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;
import eu.isygoit.ui.edyra.studio.context.TeacherContextPanel;
import eu.isygoit.ui.edyra.studio.nav.EdyraStudioNavRegistry;
import eu.isygoit.ui.edyra.studio.nav.StudioSection;

import java.util.*;

@CssImport(value = "./styles/scss/main.scss")
public class EdyraStudioMainLayout extends BaseMainLayout implements AfterNavigationObserver {

    private static final String DASHBOARD_ROUTE = "edyra-studio/dashboard";
    private static final String STUDENTS_ROUTE = "edyra-studio/students";
    private static final String STUDENT_RECORD_ROUTE = "edyra-studio/student-record";

    /**
     * Enumerated (not String-keyed) so a locale change cannot invalidate the map.
     * <p>
     * Not a field initializer: {@link BaseMainLayout} calls {@link #createDrawerContent()}
     * from its constructor, before subclass field initializers run. The map is
     * therefore created at the start of {@code createDrawerContent()}.
     */
    private Map<StudioSection, CollapsibleNavSection> sectionsByKey;

    private Breadcrumbs breadcrumbs;
    private Div contentHost;
    private AcademicContextBar academicContextBar;
    private Div contextRow;

    // ──────────────────────────────────────────────────────────────────────
    // Registry helpers
    // ──────────────────────────────────────────────────────────────────────

    private List<NavTarget> registry() {
        return EdyraStudioNavRegistry.ALL;
    }

    private Optional<NavTarget> findByRoute(String route) {
        return registry().stream().filter(t -> t.route().equals(route)).findFirst();
    }

    /**
     * Longest registry route matching the given path (exact or prefix followed by "/").
     */
    private Optional<NavTarget> longestMatch(String path) {
        return registry().stream()
                .filter(t -> path.equals(t.route()) || path.startsWith(t.route() + "/"))
                .max(java.util.Comparator.comparingInt(t -> t.route().length()));
    }

    // ──────────────────────────────────────────────────────────────────────
    // Drawer
    // ──────────────────────────────────────────────────────────────────────

    @Override
    protected Component createDrawerContent() {
        // Created here (not as a field initializer) because BaseMainLayout calls this
        // method from its constructor, before subclass field initializers run.
        sectionsByKey = new EnumMap<>(StudioSection.class);

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setSizeUndefined();
        layout.setWidthFull();

        // Overview: flat SideNav (no section)
        SideNav overview = new SideNav();
        registry().stream()
                .filter(t -> !t.hasSection())
                .forEach(t -> overview.addItem(navItem(I18n.t(t.labelKey()), t.route(), t.icon())));
        layout.add(overview);

        // Sections: driven by StudioSection enum, populated from registry
        List<CollapsibleNavSection> allSections = new ArrayList<>();
        for (StudioSection section : StudioSection.values()) {
            CollapsibleNavSection built = buildSection(section);
            sectionsByKey.put(section, built);
            allSections.add(built);
            layout.add(built);
        }

        // Accordion behaviour + default open state (corrected by afterNavigation)
        allSections.forEach(s -> s.setOtherSections(allSections));
        if (!allSections.isEmpty()) {
            allSections.get(0).expand();
        }

        Scroller scroller = new Scroller(layout);
        scroller.setSizeFull();
        return scroller;
    }

    /**
     * Builds one collapsible section from the registry:
     * <ol>
     *   <li>top-level items whose {@code sectionKey} matches and {@code parentRoute == null}</li>
     *   <li>children grouped under their {@code parentRoute}</li>
     * </ol>
     */
    private CollapsibleNavSection buildSection(StudioSection section) {
        List<NavTarget> topLevel = registry().stream()
                .filter(t -> section.labelKey.equals(t.sectionKey()))
                .filter(t -> t.parentRoute() == null)
                .toList();

        List<SideNavItem> items = new ArrayList<>();
        for (NavTarget parent : topLevel) {
            SideNavItem sideNavItem = navItem(I18n.t(parent.labelKey()), parent.route(), parent.icon());
            registry().stream()
                    .filter(t -> section.labelKey.equals(t.sectionKey()))
                    .filter(t -> parent.route().equals(t.parentRoute()))
                    .forEach(c -> sideNavItem.addItem(navItem(I18n.t(c.labelKey()), c.route(), c.icon())));
            items.add(sideNavItem);
        }
        // section.labelKey and section.icon are public fields → no parentheses
        return new CollapsibleNavSection(I18n.t(section.labelKey), section.icon,
                items.toArray(SideNavItem[]::new));
    }

    // ──────────────────────────────────────────────────────────────────────
    // Router content + breadcrumbs
    // ──────────────────────────────────────────────────────────────────────

    @Override
    public void showRouterLayoutContent(HasElement content) {
        Component view = content == null ? null : content.getElement().getComponent().orElse(null);
        if (view == null) {
            setContent(null);
            return;
        }
        if (breadcrumbs == null) {
            breadcrumbs = new Breadcrumbs();
            contentHost = new Div();
            contentHost.addClassName("wams-content-host");
            academicContextBar = new AcademicContextBar(SpringContextUtil.getBean(AcademicContextHolder.class));
            TeacherContextPanel teacherContextPanel = new TeacherContextPanel(
                    SpringContextUtil.getBean(TeacherContextHolder.class),
                    SpringContextUtil.getBean(StaffImageServiceApi.class),
                    SpringContextUtil.getBean(AccountService.class),
                    SpringContextUtil.getBean(AccountImageService.class));
            contextRow = new Div();
            contextRow.addClassName("studio-context-row");
            contextRow.add(teacherContextPanel, academicContextBar);
        }
        // The context row was left inside the previous view: take it back before that view is dropped.
        contextRow.getElement().removeFromParent();
        academicContextBar.statusSlot().getElement().removeFromParent();
        contentHost.removeAll();
        contentHost.add(breadcrumbs, view);
        placeAcademicContext(view);
        setContent(contentHost);
    }

    /**
     * Turns the page header into the banner (icon of the page, see {@link PageHeaderBanner}), adds the "current /
     * past / upcoming" tag of the selected school year / period on its right, and puts the teacher and academic
     * context panels side by side under it. A page without a standard header gets the panels on top.
     */
    private void placeAcademicContext(Component view) {
        Element viewElement = view.getElement();
        Element header = PageHeaderBanner.decorate(view, PageHeaderBanner.iconFor(view, registry()));
        if (header != null) {
            header.appendChild(academicContextBar.statusSlot().getElement());
            viewElement.insertChild(viewElement.indexOfChild(header) + 1, contextRow.getElement());
            return;
        }
        contentHost.getElement().insertChild(contentHost.getElement().indexOfChild(viewElement),
                contextRow.getElement());
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        String path = event.getLocation().getPath();
        expandSectionOf(path);
        if (breadcrumbs != null) {
            breadcrumbs.setItems(trailFor(path));
        }
    }

    /**
     * Expands the section holding the current page, and — when the page is a
     * sub-item — expands its parent {@link SideNavItem} so the active child
     * is visible without an extra click.
     *
     * <p>Note: {@link SideNavItem#setExpanded(boolean)} requires Vaadin 24.0+.
     * On older versions, replace with
     * {@code item.getElement().setAttribute("expanded", "")}.
     */
    private void expandSectionOf(String path) {
        if (sectionsByKey == null) {
            return; // defensive: shouldn't happen once createDrawerContent() has run
        }
        Optional<NavTarget> entryOpt = longestMatch(path);
        if (entryOpt.isEmpty()) {
            return;
        }
        NavTarget entry = entryOpt.get();

        Optional<StudioSection> sectionOpt = StudioSection.fromKey(entry.sectionKey());
        sectionOpt.map(sectionsByKey::get).ifPresent(CollapsibleNavSection::expand);

        if (entry.parentRoute() != null) {
            sectionOpt.map(sectionsByKey::get).ifPresent(section ->
                    section.getAllNavItems().stream()
                            .filter(item -> entry.parentRoute().equals(item.getPath()))
                            .findFirst()
                            .ifPresent(item -> item.setExpanded(true)));
        }
    }

    /**
     * Builds a breadcrumb from the registry:
     * {@code Home > Section > (parents…) > current}.
     * The student-record special case is preserved.
     */
    private List<Breadcrumbs.Item> trailFor(String path) {
        Breadcrumbs.Item home = Breadcrumbs.Item.link(
                I18n.t("edyra.studio.nav.dashboard"), DASHBOARD_ROUTE, VaadinIcon.HOME.create());

        // Special case: student-record is not in the registry (dynamic child of students)
        boolean isStudentRecord = path.equals(STUDENT_RECORD_ROUTE)
                || path.startsWith(STUDENT_RECORD_ROUTE + "/");
        if (isStudentRecord) {
            NavTarget students = findByRoute(STUDENTS_ROUTE).orElse(null);
            if (students == null) {
                return List.of();
            }
            List<Breadcrumbs.Item> trail = new ArrayList<>();
            trail.add(home);
            StudioSection.fromKey(students.sectionKey()).ifPresent(s ->
                    s.firstRoute(registry())
                            .ifPresentOrElse(
                                    r -> trail.add(Breadcrumbs.Item.link(I18n.t(s.labelKey), r)),
                                    () -> trail.add(Breadcrumbs.Item.current(I18n.t(s.labelKey)))));
            trail.add(Breadcrumbs.Item.link(I18n.t(students.labelKey()), students.route()));
            trail.add(Breadcrumbs.Item.current(I18n.t("record.title")));
            return trail;
        }

        if (path.equals(DASHBOARD_ROUTE)) {
            return List.of();
        }

        Optional<NavTarget> entryOpt = longestMatch(path);
        if (entryOpt.isEmpty()) {
            return List.of();
        }
        NavTarget entry = entryOpt.get();

        List<Breadcrumbs.Item> trail = new ArrayList<>();
        trail.add(home);

        // Section link (or plain label if it has no first route — should not happen with current data)
        StudioSection.fromKey(entry.sectionKey()).ifPresent(s ->
                s.firstRoute(registry()).ifPresentOrElse(
                        r -> trail.add(Breadcrumbs.Item.link(I18n.t(s.labelKey), r)),
                        () -> trail.add(Breadcrumbs.Item.current(I18n.t(s.labelKey)))));

        // Parent chain (walk up parentRoute — single level today, loop keeps it future-proof)
        List<NavTarget> chain = new ArrayList<>();
        NavTarget current = entry;
        while (current.parentRoute() != null) {
            Optional<NavTarget> parent = findByRoute(current.parentRoute());
            if (parent.isEmpty()) {
                break;
            }
            chain.add(0, parent.get());
            current = parent.get();
        }
        for (NavTarget t : chain) {
            trail.add(Breadcrumbs.Item.link(I18n.t(t.labelKey()), t.route()));
        }

        trail.add(Breadcrumbs.Item.current(I18n.t(entry.labelKey())));
        return trail;
    }

    // ──────────────────────────────────────────────────────────────────────
    // BaseMainLayout overrides
    // ──────────────────────────────────────────────────────────────────────

    @Override
    protected String getModuleKey() {
        return "edyra-studio";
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
        return I18n.t("edyra.studio.layout.title");
    }
}