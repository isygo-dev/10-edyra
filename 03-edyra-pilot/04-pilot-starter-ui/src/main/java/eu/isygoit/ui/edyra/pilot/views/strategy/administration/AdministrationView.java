package eu.isygoit.ui.edyra.pilot.views.strategy.administration;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.*;
import eu.isygoit.dto.data.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.FloatingRefreshButton;
import eu.isygoit.ui.common.component.PageHeader;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.*;
import jakarta.annotation.security.RolesAllowed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Administration hub. Departments, Services, Sections and Annexes are tabs
 * alongside the existing General / Years / Levels / Periods / Regulations
 * tabs, keeping all administration data in the same screen.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/administration", layout = EdyraPilotMainLayout.class)
@RolesAllowed({"DIRECTOR", "ADMIN"})
public class AdministrationView extends ManagementVerticalView implements HasDynamicTitle {

    private final Tabs tabs;
    private final VerticalLayout tabContent = new VerticalLayout();

    // Panels
    private final GeneralSettingsPanel generalPanel;
    private final SchoolYearsPanel schoolYearsPanel;
    private final SchoolLevelsPanel levelsPanel;
    private final AcademicPeriodsPanel periodsPanel;
    private final RegulationsPanel regulationsPanel;
    private final DepartmentsPanel departmentsPanel;
    private final ServicesPanel servicesPanel;
    private final SchoolSectionsPanel schoolSectionsPanel;
    private final AnnexesPanel annexesPanel;                    // NEW

    // Stats row
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    // Services
    private final SchoolYearFacadeServiceApi schoolYearService;
    private final java.util.Map<String, String> schoolYearNames = new java.util.HashMap<>();

    // Tabs
    private Tab generalTab;
    private Tab yearsTab;
    private Tab levelsTab;
    private Tab periodsTab;
    private Tab regulationsTab;
    private Tab departmentsTab;
    private Tab servicesTab;
    private Tab sectionsTab;
    private Tab annexesTab;                                     // NEW

    @Autowired
    public AdministrationView(SchoolYearFacadeServiceApi schoolYearService,
                              TimeTableConfigurationServiceApi timeTableConfigurationService,
                              InstitutionProfileServiceApi institutionProfileService,
                              SchoolLevelFacadeServiceApi schoolLevelService,
                              AcademicPeriodFacadeServiceApi academicPeriodService,
                              InstitutionFacadeServiceApi institutionService,
                              RegulationServiceApi regulationService,
                              DepartmentFacadeServiceApi departmentService,
                              ServiceFacadeServiceApi serviceService,
                              SchoolSiteServiceApi schoolSiteService,
                              SchoolSectionServiceApi schoolSectionService,
                              AnnexServiceApi annexService) {   // NEW
        this.schoolYearService = schoolYearService;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");

        // Header
        PageHeader headerBlock = new PageHeader("administration.view.title", "administration.view.subtitle");
        add(headerBlock);

        // Stats row
        buildStatsRow();
        add(statsContainer);

        // Panels
        Runnable statsUpdater = this::updateStats;

        generalPanel = new GeneralSettingsPanel(institutionService);
        schoolYearsPanel = new SchoolYearsPanel(this, schoolYearService, timeTableConfigurationService,
                institutionProfileService, statsUpdater);
        levelsPanel = new SchoolLevelsPanel(this, schoolLevelService, statsUpdater);
        periodsPanel = new AcademicPeriodsPanel(this, academicPeriodService, schoolYearService, statsUpdater);
        regulationsPanel = new RegulationsPanel(this, regulationService, statsUpdater);
        departmentsPanel = new DepartmentsPanel(this, departmentService, serviceService,
                schoolSiteService, statsUpdater);
        servicesPanel = new ServicesPanel(this, serviceService, departmentService, statsUpdater);
        schoolSectionsPanel = new SchoolSectionsPanel(this, schoolSectionService, statsUpdater);
        annexesPanel = new AnnexesPanel(this, annexService, statsUpdater);                 // NEW

        // Tabs
        tabs = new Tabs();
        tabs.addClassName("administration-tabs");
        generalTab = buildTab(VaadinIcon.COG, I18n.t("administration.tab.general"));
        yearsTab = buildTab(VaadinIcon.CALENDAR, I18n.t("administration.tab.school.years"));
        levelsTab = buildTab(VaadinIcon.LEVEL_UP, I18n.t("administration.tab.levels"));
        periodsTab = buildTab(VaadinIcon.CLOCK, I18n.t("administration.tab.periods"));
        regulationsTab = buildTab(VaadinIcon.LIST, I18n.t("administration.tab.regulations"));
        departmentsTab = buildTab(VaadinIcon.SITEMAP, I18n.t("administration.tab.departments"));
        servicesTab = buildTab(VaadinIcon.CLUSTER, I18n.t("administration.tab.services"));
        sectionsTab = buildTab(VaadinIcon.TAG, I18n.t("administration.tab.sections"));
        annexesTab = buildTab(VaadinIcon.BOOKMARK, I18n.t("administration.tab.annexes"));  // NEW
        tabs.add(generalTab, yearsTab, levelsTab, periodsTab, regulationsTab,
                departmentsTab, servicesTab, sectionsTab, annexesTab);
        tabs.setSelectedTab(generalTab);

        // Content
        tabContent.add(generalPanel);
        tabContent.setPadding(false);
        tabContent.setSpacing(false);
        tabContent.setWidthFull();
        tabContent.addClassName("administration-tab-content");

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            Tab selected = event.getSelectedTab();
            if (selected.equals(generalTab)) {
                tabContent.add(generalPanel);
            } else if (selected.equals(yearsTab)) {
                tabContent.add(schoolYearsPanel);
                schoolYearsPanel.refresh();
            } else if (selected.equals(levelsTab)) {
                tabContent.add(levelsPanel);
                levelsPanel.refresh();
            } else if (selected.equals(sectionsTab)) {
                tabContent.add(schoolSectionsPanel);
                schoolSectionsPanel.refresh();
            } else if (selected.equals(periodsTab)) {
                tabContent.add(periodsPanel);
                periodsPanel.refresh();
            } else if (selected.equals(regulationsTab)) {
                tabContent.add(regulationsPanel);
                regulationsPanel.refresh();
            } else if (selected.equals(departmentsTab)) {
                tabContent.add(departmentsPanel);
                departmentsPanel.refresh();
            } else if (selected.equals(servicesTab)) {
                tabContent.add(servicesPanel);
                servicesPanel.refresh();
            } else if (selected.equals(annexesTab)) {
                tabContent.add(annexesPanel);
                annexesPanel.refresh();
            }
        });

        add(tabs, tabContent, new FloatingRefreshButton(this::refreshActiveTab));

        refreshAll();
    }

    /**
     * Reloads the panel of the currently selected tab (all panels for the general tab).
     */
    private void refreshActiveTab() {
        Tab selected = tabs.getSelectedTab();
        if (selected == null || selected.equals(generalTab)) {
            refreshAll();
        } else if (selected.equals(yearsTab)) {
            schoolYearsPanel.refresh();
        } else if (selected.equals(levelsTab)) {
            levelsPanel.refresh();
        } else if (selected.equals(sectionsTab)) {
            schoolSectionsPanel.refresh();
        } else if (selected.equals(periodsTab)) {
            periodsPanel.refresh();
        } else if (selected.equals(regulationsTab)) {
            regulationsPanel.refresh();
        } else if (selected.equals(departmentsTab)) {
            departmentsPanel.refresh();
        } else if (selected.equals(servicesTab)) {
            servicesPanel.refresh();
        } else if (selected.equals(annexesTab)) {
            annexesPanel.refresh();
        }
    }

    private Tab buildTab(VaadinIcon icon, String label) {
        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("tab-icon");
        HorizontalLayout layout = new HorizontalLayout(iconComponent, new Span(label));
        layout.setAlignItems(Alignment.CENTER);
        layout.setSpacing(true);
        Tab tab = new Tab(layout);
        tab.getElement().setAttribute("title", label);
        return tab;
    }

    private void buildStatsRow() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("stats-grid--compact");
        statsRow.setWidthFull();
        statsRow.setSpacing(false);
        statsRow.setPadding(false);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
    }

    private void updateStats() {
        statsRow.removeAll();

        int yearsCount = schoolYearsPanel.currentItems.size();
        int levelsCount = levelsPanel.currentItems.size();
        int periodsCount = periodsPanel.currentItems.size();
        int regulationsCount = regulationsPanel.currentItems.size();
        int departmentsCount = departmentsPanel.currentItems.size();
        int servicesCount = servicesPanel.currentItems.size();
        int sectionsCount = schoolSectionsPanel.currentItems.size();
        int annexesCount = annexesPanel.currentItems.size();      // NEW

        statsRow.add(createStatCard(I18n.t("administration.stats.years"),
                String.valueOf(yearsCount), VaadinIcon.CALENDAR));
        statsRow.add(createStatCard(I18n.t("administration.stats.levels"),
                String.valueOf(levelsCount), VaadinIcon.LEVEL_UP));
        statsRow.add(createStatCard(I18n.t("administration.stats.periods"),
                String.valueOf(periodsCount), VaadinIcon.CLOCK));
        statsRow.add(createStatCard(I18n.t("administration.stats.regulations"),
                String.valueOf(regulationsCount), VaadinIcon.LIST));
        statsRow.add(createStatCard(I18n.t("administration.stats.departments"),
                String.valueOf(departmentsCount), VaadinIcon.SITEMAP));
        statsRow.add(createStatCard(I18n.t("administration.stats.services"),
                String.valueOf(servicesCount), VaadinIcon.CLUSTER));
        statsRow.add(createStatCard(I18n.t("administration.stats.sections"),
                String.valueOf(sectionsCount), VaadinIcon.TAG));
        statsRow.add(createStatCard(I18n.t("administration.stats.annexes"),
                String.valueOf(annexesCount), VaadinIcon.BOOKMARK));  // NEW
    }

    private Component createStatCard(String label, String value, VaadinIcon icon) {
        Div card = new Div();
        card.addClassName("stat-card");

        Div iconWrap = new Div(icon.create());
        iconWrap.addClassName("stat-card__icon");

        Div valueDiv = new Div();
        valueDiv.setText(value);
        valueDiv.addClassName("stat-card__value");

        Div labelDiv = new Div();
        labelDiv.setText(label);
        labelDiv.addClassName("stat-card__label");

        VerticalLayout layout = new VerticalLayout(iconWrap, valueDiv, labelDiv);
        layout.addClassName("stat-card__content");
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setAlignItems(Alignment.START);
        card.add(layout);
        return card;
    }

    private void refreshAll() {
        schoolYearsPanel.refresh();
        levelsPanel.refresh();
        periodsPanel.refresh();
        regulationsPanel.refresh();
        departmentsPanel.refresh();
        servicesPanel.refresh();
        schoolSectionsPanel.refresh();
        annexesPanel.refresh();                                    // NEW
    }

    // ──────────────────────────────────────────────────────────────
    // School year label
    // ──────────────────────────────────────────────────────────────

    public String schoolYearLabel(String code) {
        if (code == null || code.isBlank()) return "-";
        if (!schoolYearNames.containsKey(code)) reloadSchoolYearNames();
        String name = schoolYearNames.get(code);
        return name == null || name.isBlank() ? code : code + " · " + name;
    }

    private void reloadSchoolYearNames() {
        try {
            var response = schoolYearService.findAllList();
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                for (SchoolYearMinDto year : response.getBody()) {
                    schoolYearNames.put(year.getCode(), year.getName());
                }
            }
        } catch (Exception ignored) {
        }
    }

    // ──────────────────────────────────────────────────────────────
    // Delegation — School Year
    // ──────────────────────────────────────────────────────────────

    public void openDetailsDialog(SchoolYearMinDto year) {
        schoolYearsPanel.viewItem(year);
    }

    public void deleteSchoolYear(SchoolYearMinDto year) {
        schoolYearsPanel.deleteItem(year);
    }

    public void openUpdateDialog(SchoolYearMinDto year) {
        schoolYearsPanel.updateItem(year);
    }

    public void toggleActiveSchoolYear(SchoolYearMinDto year) {
        schoolYearsPanel.toggleActive(year);
    }

    // ──────────────────────────────────────────────────────────────
    // Delegation — School Level
    // ──────────────────────────────────────────────────────────────

    public void openDetailsDialog(SchoolLevelMinDto level) {
        levelsPanel.viewItem(level);
    }

    public void deleteLevel(SchoolLevelMinDto level) {
        levelsPanel.deleteItem(level);
    }

    public void openLevelUpdateDialog(SchoolLevelMinDto level) {
        levelsPanel.updateItem(level);
    }

    public void toggleActiveSchoolLevel(SchoolLevelMinDto level) {
        levelsPanel.toggleActive(level);
    }

    // ──────────────────────────────────────────────────────────────
    // Delegation — Academic Period
    // ──────────────────────────────────────────────────────────────

    public void openDetailsDialog(AcademicPeriodMinDto period) {
        periodsPanel.viewItem(period);
    }

    public void deletePeriod(AcademicPeriodMinDto period) {
        periodsPanel.deleteItem(period);
    }

    public void openPeriodUpdateDialog(AcademicPeriodMinDto period) {
        periodsPanel.updateItem(period);
    }

    public void toggleActivePeriod(AcademicPeriodMinDto period) {
        periodsPanel.toggleActive(period);
    }

    // ──────────────────────────────────────────────────────────────
    // Delegation — Regulation
    // ──────────────────────────────────────────────────────────────

    public void openDetailsDialog(RegulationMinDto regulation) {
        regulationsPanel.viewItem(regulation);
    }

    public void deleteRegulation(RegulationMinDto regulation) {
        regulationsPanel.deleteItem(regulation);
    }

    public void openRegulationUpdateDialog(RegulationMinDto regulation) {
        regulationsPanel.updateItem(regulation);
    }

    // ──────────────────────────────────────────────────────────────
    // Delegation — Department
    // ──────────────────────────────────────────────────────────────

    public void openDepartmentDetailsDialog(DepartmentMinDto d) {
        departmentsPanel.viewItem(d);
    }

    public void deleteDepartment(DepartmentMinDto d) {
        departmentsPanel.deleteItem(d);
    }

    public void openDepartmentUpdateDialog(DepartmentMinDto d) {
        departmentsPanel.updateItem(d);
    }

    public void toggleActiveDepartment(DepartmentMinDto d) {
        departmentsPanel.toggleActive(d);
    }

    // ──────────────────────────────────────────────────────────────
    // Delegation — Service
    // ──────────────────────────────────────────────────────────────

    public void openServiceDetailsDialog(ServiceMinDto s) {
        servicesPanel.viewItem(s);
    }

    public void deleteService(ServiceMinDto s) {
        servicesPanel.deleteItem(s);
    }

    public void openServiceUpdateDialog(ServiceMinDto s) {
        servicesPanel.updateItem(s);
    }

    public void toggleActiveService(ServiceMinDto s) {
        servicesPanel.toggleActive(s);
    }

    // ──────────────────────────────────────────────────────────────
    // Delegation — Section
    // ──────────────────────────────────────────────────────────────

    public void openSectionDetailsDialog(SchoolSectionMinDto s) {
        schoolSectionsPanel.viewItem(s);
    }

    public void deleteSection(SchoolSectionMinDto s) {
        schoolSectionsPanel.deleteItem(s);
    }

    public void openSectionUpdateDialog(SchoolSectionMinDto s) {
        schoolSectionsPanel.updateItem(s);
    }

    public void toggleActiveSection(SchoolSectionMinDto s) {
        schoolSectionsPanel.toggleActive(s);
    }

    // ──────────────────────────────────────────────────────────────
    // Delegation — Annex (NEW)
    // ──────────────────────────────────────────────────────────────

    public void openAnnexDetailsDialog(AnnexDto a) {
        annexesPanel.viewItem(a);
    }

    public void deleteAnnex(AnnexDto a) {
        annexesPanel.deleteItem(a);
    }

    public void openAnnexUpdateDialog(AnnexDto a) {
        annexesPanel.updateItem(a);
    }

    public void switchToServicesTab() {
        tabs.setSelectedTab(servicesTab);
    }

    @Override
    public String getPageTitle() {
        return I18n.t("administration.view.title");
    }
}