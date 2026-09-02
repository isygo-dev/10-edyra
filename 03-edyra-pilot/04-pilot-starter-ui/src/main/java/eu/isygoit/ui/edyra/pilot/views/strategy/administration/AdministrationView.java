package eu.isygoit.ui.edyra.pilot.views.strategy.administration;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.AcademicPeriodService;
import eu.isygoit.service.edyra.RegulationService;
import eu.isygoit.service.edyra.SchoolLevelService;
import eu.isygoit.service.edyra.SchoolYearService;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.academicperiod.AcademicPeriodCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.academicperiod.dialog.CreateAcademicPeriodDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.academicperiod.dialog.DeleteAcademicPeriodDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.academicperiod.dialog.UpdateAcademicPeriodDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.regulation.RegulationCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.regulation.dialog.CreateRegulationDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.regulation.dialog.DeleteRegulationDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.regulation.dialog.UpdateRegulationDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.schoolyear.dialog.CreateSchoolYearDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.schoolyear.dialog.DeleteSchoolYearDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.schoolyear.SchoolYearCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.schoolyear.dialog.UpdateSchoolYearDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.scoollevel.dialog.CreateSchoolLevelDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.scoollevel.dialog.DeleteSchoolLevelDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.scoollevel.SchoolLevelCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.scoollevel.dialog.UpdateSchoolLevelDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/administration", layout = EdyraPilotMainLayout.class)
@PageTitle("Administration")
@PermitAll
public class AdministrationView extends ManagementVerticalView {

    // Services
    private final SchoolYearService schoolYearService;
    private final SchoolLevelService schoolLevelService;
    private final AcademicPeriodService academicPeriodService;
    private final RegulationService regulationService;

    // Tabs
    private final Tabs tabs;
    private final VerticalLayout tabContent = new VerticalLayout();

    // Panels
    private final VerticalLayout generalPanel = new VerticalLayout();
    private final VerticalLayout schoolYearsPanel = new VerticalLayout();
    private final VerticalLayout levelsPanel = new VerticalLayout();
    private final VerticalLayout periodsPanel = new VerticalLayout();
    private final VerticalLayout regulationsPanel = new VerticalLayout();

    // Stats row
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    // School Years
    private final Div yearsCardsContainer = new Div();
    private final Button createYearBtn = new Button(I18n.t("school.year.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final TextField yearsSearch = new TextField();
    private final ProgressBar loadingBar = new ProgressBar();
    private List<SchoolYearDto> allYears = new ArrayList<>();
    private List<SchoolYearDto> currentYears = new ArrayList<>();

    // Levels
    private final Div levelsCardsContainer = new Div();
    private final Button createLevelBtn = new Button(I18n.t("level.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final TextField levelsSearch = new TextField();
    private List<SchoolLevelDto> allLevels = new ArrayList<>();
    private List<SchoolLevelDto> currentLevels = new ArrayList<>();

    // Periods
    private final Div periodsCardsContainer = new Div();
    private final Button createPeriodBtn = new Button(I18n.t("period.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final TextField periodsSearch = new TextField();
    private List<AcademicPeriodDto> allPeriods = new ArrayList<>();
    private List<AcademicPeriodDto> currentPeriods = new ArrayList<>();

    // Regulations
    private final Div regulationsCardsContainer = new Div();
    private final Button createRegulationBtn = new Button(I18n.t("regulation.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final TextField regulationsSearch = new TextField();
    private List<RegulationDto> allRegulations = new ArrayList<>();
    private List<RegulationDto> currentRegulations = new ArrayList<>();

    // Tab references
    private Tab generalTab;
    private Tab yearsTab;
    private Tab levelsTab;
    private Tab periodsTab;
    private Tab regulationsTab;

    @Autowired
    public AdministrationView(SchoolYearService schoolYearService,
                              SchoolLevelService schoolLevelService,
                              AcademicPeriodService academicPeriodService,
                              RegulationService regulationService) {
        this.schoolYearService = schoolYearService;
        this.schoolLevelService = schoolLevelService;
        this.academicPeriodService = academicPeriodService;
        this.regulationService = regulationService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("administration-view");

        // Header
        H2 header = new H2(I18n.t("administration.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        // Stats row
        buildStatsRow();
        add(statsContainer);

        // Build tabs
        tabs = new Tabs();
        generalTab = new Tab(I18n.t("administration.tab.general"));
        yearsTab = new Tab(I18n.t("administration.tab.school.years"));
        levelsTab = new Tab(I18n.t("administration.tab.levels"));
        periodsTab = new Tab(I18n.t("administration.tab.periods"));
        regulationsTab = new Tab(I18n.t("administration.tab.regulations"));
        tabs.add(generalTab, yearsTab, levelsTab, periodsTab, regulationsTab);
        tabs.setSelectedTab(generalTab);

        // Build panels
        buildGeneralPanel();
        buildSchoolYearsPanel();
        buildLevelsPanel();
        buildPeriodsPanel();
        buildRegulationsPanel();

        // Show initial
        tabContent.add(generalPanel);
        tabContent.setPadding(false);
        tabContent.setSpacing(false);
        tabContent.setWidthFull();

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            Tab selected = event.getSelectedTab();
            if (selected.equals(generalTab)) {
                tabContent.add(generalPanel);
            } else if (selected.equals(yearsTab)) {
                tabContent.add(schoolYearsPanel);
                loadSchoolYears();
            } else if (selected.equals(levelsTab)) {
                tabContent.add(levelsPanel);
                loadLevels();
            } else if (selected.equals(periodsTab)) {
                tabContent.add(periodsPanel);
                loadPeriods();
            } else if (selected.equals(regulationsTab)) {
                tabContent.add(regulationsPanel);
                loadRegulations();
            }
        });

        add(tabs, tabContent);

        // Initial load
        refreshAll();
    }

    // ---- Stats ----
    private void buildStatsRow() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("administration-stats");
        statsRow.setWidthFull();
        statsRow.setSpacing(true);
        statsRow.setPadding(false);
        statsRow.setJustifyContentMode(JustifyContentMode.CENTER);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
    }

    private void updateStats() {
        statsRow.removeAll();
        statsRow.add(createStatCard(I18n.t("administration.stats.years"), String.valueOf(allYears.size()), VaadinIcon.CALENDAR));
        statsRow.add(createStatCard(I18n.t("administration.stats.levels"), String.valueOf(allLevels.size()), VaadinIcon.LEVEL_UP));
        statsRow.add(createStatCard(I18n.t("administration.stats.periods"), String.valueOf(allPeriods.size()), VaadinIcon.CLOCK));
        statsRow.add(createStatCard(I18n.t("administration.stats.regulations"), String.valueOf(allRegulations.size()), VaadinIcon.LIST));
    }

    private Component createStatCard(String label, String value, VaadinIcon icon) {
        Div card = new Div();
        card.addClassName("stat-card");
        Icon iconComponent = icon.create();
        iconComponent.addClassName("stat-card-icon");
        Div valueDiv = new Div();
        valueDiv.setText(value);
        valueDiv.addClassName("stat-card-value");
        Div labelDiv = new Div();
        labelDiv.setText(label);
        labelDiv.addClassName("stat-card-label");
        VerticalLayout layout = new VerticalLayout(iconComponent, valueDiv, labelDiv);
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setAlignItems(Alignment.CENTER);
        card.add(layout);
        return card;
    }

    private void refreshAll() {
        loadSchoolYears();
        loadLevels();
        loadPeriods();
        loadRegulations();
        updateStats();
    }

    // ---- General Panel ----
    private void buildGeneralPanel() {
        generalPanel.setPadding(true);
        generalPanel.setSpacing(true);
        generalPanel.addClassName("general-settings-panel");

        H3 sectionTitle = new H3(I18n.t("administration.general.section.title"));
        sectionTitle.addClassName(LumoUtility.FontSize.LARGE);
        sectionTitle.addClassName(LumoUtility.Margin.Bottom.SMALL);

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );
        form.setWidthFull();
        form.addClassName("general-settings-form");

        // Identity
        TextField schoolName = new TextField(I18n.t("administration.field.school.name"));
        schoolName.setValue("Lycée International de Paris");
        schoolName.setRequired(true);
        schoolName.setWidthFull();

        TextField schoolShortName = new TextField(I18n.t("administration.field.school.shortname"));
        schoolShortName.setValue("LIP");
        schoolShortName.setWidthFull();

        TextField schoolType = new TextField(I18n.t("administration.field.school.type"));
        schoolType.setValue("Lycée général et technologique");
        schoolType.setWidthFull();

        // Address
        TextField address = new TextField(I18n.t("administration.field.address"));
        address.setValue("123 rue de la République, 75010 Paris");
        address.setWidthFull();

        TextField postalCode = new TextField(I18n.t("administration.field.postal.code"));
        postalCode.setValue("75010");
        postalCode.setWidthFull();

        TextField city = new TextField(I18n.t("administration.field.city"));
        city.setValue("Paris");
        city.setWidthFull();

        // Contact
        TextField phone = new TextField(I18n.t("administration.field.phone"));
        phone.setValue("+33 1 42 34 56 78");
        phone.setWidthFull();

        EmailField email = new EmailField(I18n.t("administration.field.email"));
        email.setValue("contact@lycee-international.fr");
        email.setWidthFull();

        TextField website = new TextField(I18n.t("administration.field.website"));
        website.setValue("https://www.lycee-international.fr");
        website.setWidthFull();

        // Administration
        TextField principal = new TextField(I18n.t("administration.field.principal"));
        principal.setValue("Mme. Isabelle Durand");
        principal.setWidthFull();

        TextField vicePrincipal = new TextField(I18n.t("administration.field.vice.principal"));
        vicePrincipal.setValue("M. Jean-Pierre Lefèvre");
        vicePrincipal.setWidthFull();

        // Academic info
        TextField academicLevels = new TextField(I18n.t("administration.field.academic.levels"));
        academicLevels.setValue("Collège, Lycée, BTS");
        academicLevels.setWidthFull();

        TextField studentCount = new TextField(I18n.t("administration.field.student.count"));
        studentCount.setValue("1450");
        studentCount.setWidthFull();

        // ─── Save button ────────────────────────────────────────────────
        Button saveBtn = new Button(I18n.t("administration.button.save"), VaadinIcon.CHECK.create());
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveBtn.addClassName("save-button"); // Classe pour le CSS
        saveBtn.addClickListener(e -> {
            Notification.show(I18n.t("administration.save.success"), 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });

        // Envelopper dans un Div pour aligner à droite
        Div saveWrapper = new Div(saveBtn);
        saveWrapper.addClassName("save-button-wrapper");

        // Ajout au formulaire
        form.add(schoolName, schoolShortName, schoolType);
        form.add(address, postalCode, city);
        form.add(phone, email, website);
        form.add(principal, vicePrincipal);
        form.add(academicLevels, studentCount);
        form.add(saveWrapper, 2); // occupe 2 colonnes

        generalPanel.add(sectionTitle, form);
    }

    // ---- School Years Panel ----
    private void buildSchoolYearsPanel() {
        schoolYearsPanel.setPadding(true);
        schoolYearsPanel.setSpacing(true);
        schoolYearsPanel.setWidthFull();

        // Toolbar with search on left and add button on right
        HorizontalLayout toolbar = buildToolbar(yearsSearch, createYearBtn);
        schoolYearsPanel.add(toolbar);

        yearsCardsContainer.setWidthFull();
        yearsCardsContainer.addClassName("cards-grid");
        schoolYearsPanel.add(yearsCardsContainer);

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        schoolYearsPanel.add(loadingBar);

        yearsSearch.setPlaceholder(I18n.t("school.year.search.placeholder"));
        yearsSearch.setClearButtonVisible(true);
        yearsSearch.setValueChangeMode(ValueChangeMode.LAZY);
        yearsSearch.addValueChangeListener(e -> filterYears());
        createYearBtn.addClickListener(e -> new CreateSchoolYearDialog(this, schoolYearService, this::refreshAll).open());
    }

    private void loadSchoolYears() {
        showLoading(true);
        try {
            allYears = schoolYearService.findAll();
            filterYears();
        } catch (Exception e) {
            showError(I18n.t("school.year.load.error", e.getMessage()));
        } finally {
            showLoading(false);
        }
    }

    private void filterYears() {
        String search = yearsSearch.getValue();
        currentYears = search == null || search.isEmpty() ?
                new ArrayList<>(allYears) :
                allYears.stream().filter(y -> y.getName().toLowerCase().contains(search.toLowerCase())).collect(Collectors.toList());
        renderCards(yearsCardsContainer, currentYears, year -> new SchoolYearCard(this, year, this::refreshAll));
    }

    // ---- Levels Panel ----
    private void buildLevelsPanel() {
        levelsPanel.setPadding(true);
        levelsPanel.setSpacing(true);
        levelsPanel.setWidthFull();

        HorizontalLayout toolbar = buildToolbar(levelsSearch, createLevelBtn);
        levelsPanel.add(toolbar);

        levelsCardsContainer.setWidthFull();
        levelsCardsContainer.addClassName("cards-grid");
        levelsPanel.add(levelsCardsContainer);

        levelsSearch.setPlaceholder(I18n.t("level.search.placeholder"));
        levelsSearch.setClearButtonVisible(true);
        levelsSearch.setValueChangeMode(ValueChangeMode.LAZY);
        levelsSearch.addValueChangeListener(e -> filterLevels());
        createLevelBtn.addClickListener(e -> new CreateSchoolLevelDialog(this, schoolLevelService, this::refreshAll).open());
    }

    private void loadLevels() {
        showLoading(true);
        try {
            allLevels = schoolLevelService.findAll();
            filterLevels();
        } catch (Exception e) {
            showError(I18n.t("level.load.error", e.getMessage()));
        } finally {
            showLoading(false);
        }
    }

    private void filterLevels() {
        String search = levelsSearch.getValue();
        currentLevels = search == null || search.isEmpty() ?
                new ArrayList<>(allLevels) :
                allLevels.stream().filter(l -> l.getName().toLowerCase().contains(search.toLowerCase())).collect(Collectors.toList());
        renderCards(levelsCardsContainer, currentLevels, level -> new SchoolLevelCard(this, level, this::refreshAll));
    }

    // ---- Periods Panel ----
    private void buildPeriodsPanel() {
        periodsPanel.setPadding(true);
        periodsPanel.setSpacing(true);
        periodsPanel.setWidthFull();

        HorizontalLayout toolbar = buildToolbar(periodsSearch, createPeriodBtn);
        periodsPanel.add(toolbar);

        periodsCardsContainer.setWidthFull();
        periodsCardsContainer.addClassName("cards-grid");
        periodsPanel.add(periodsCardsContainer);

        periodsSearch.setPlaceholder(I18n.t("period.search.placeholder"));
        periodsSearch.setClearButtonVisible(true);
        periodsSearch.setValueChangeMode(ValueChangeMode.LAZY);
        periodsSearch.addValueChangeListener(e -> filterPeriods());
        createPeriodBtn.addClickListener(e -> new CreateAcademicPeriodDialog(this, academicPeriodService, schoolYearService, this::refreshAll).open());
    }

    private void loadPeriods() {
        showLoading(true);
        try {
            allPeriods = academicPeriodService.findAll();
            filterPeriods();
        } catch (Exception e) {
            showError(I18n.t("period.load.error", e.getMessage()));
        } finally {
            showLoading(false);
        }
    }

    private void filterPeriods() {
        String search = periodsSearch.getValue();
        currentPeriods = search == null || search.isEmpty() ?
                new ArrayList<>(allPeriods) :
                allPeriods.stream().filter(p -> p.getName().toLowerCase().contains(search.toLowerCase())).collect(Collectors.toList());
        renderCards(periodsCardsContainer, currentPeriods, period -> new AcademicPeriodCard(this, period, this::refreshAll));
    }

    // ---- Regulations Panel ----
    private void buildRegulationsPanel() {
        regulationsPanel.setPadding(true);
        regulationsPanel.setSpacing(true);
        regulationsPanel.setWidthFull();

        HorizontalLayout toolbar = buildToolbar(regulationsSearch, createRegulationBtn);
        regulationsPanel.add(toolbar);

        regulationsCardsContainer.setWidthFull();
        regulationsCardsContainer.addClassName("cards-grid");
        regulationsPanel.add(regulationsCardsContainer);

        regulationsSearch.setPlaceholder(I18n.t("regulation.search.placeholder"));
        regulationsSearch.setClearButtonVisible(true);
        regulationsSearch.setValueChangeMode(ValueChangeMode.LAZY);
        regulationsSearch.addValueChangeListener(e -> filterRegulations());
        createRegulationBtn.addClickListener(e -> new CreateRegulationDialog(this, regulationService, this::refreshAll).open());
    }

    private void loadRegulations() {
        showLoading(true);
        try {
            allRegulations = regulationService.findAll();
            filterRegulations();
        } catch (Exception e) {
            showError(I18n.t("regulation.load.error", e.getMessage()));
        } finally {
            showLoading(false);
        }
    }

    private void filterRegulations() {
        String search = regulationsSearch.getValue();
        currentRegulations = search == null || search.isEmpty() ?
                new ArrayList<>(allRegulations) :
                allRegulations.stream().filter(r -> r.getKey().toLowerCase().contains(search.toLowerCase())).collect(Collectors.toList());
        renderCards(regulationsCardsContainer, currentRegulations, reg -> new RegulationCard(this, reg, this::refreshAll));
    }

    // ---- Helpers ----
    private HorizontalLayout buildToolbar(TextField searchField, Button addButton) {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setSpacing(true);
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");

        searchField.setWidth("220px");
        searchField.addClassName("toolbar-search");
        addButton.addClassName("toolbar-add-btn");

        HorizontalLayout left = new HorizontalLayout(searchField);
        HorizontalLayout right = new HorizontalLayout(addButton);
        toolbar.add(left, right);
        return toolbar;
    }

    private <T> void renderCards(Div container, List<T> items, java.util.function.Function<T, Component> cardFactory) {
        container.removeAll();
        if (items.isEmpty()) {
            Div empty = new Div();
            empty.addClassName(LumoUtility.TextAlignment.CENTER);
            empty.addClassName(LumoUtility.Padding.XLARGE);
            empty.add(new H4(I18n.t("common.empty.title")),
                    new Paragraph(I18n.t("common.empty.description")));
            container.add(empty);
            return;
        }
        for (T item : items) {
            container.add(cardFactory.apply(item));
        }
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        createYearBtn.setEnabled(!show);
        createLevelBtn.setEnabled(!show);
        createPeriodBtn.setEnabled(!show);
        createRegulationBtn.setEnabled(!show);
        yearsCardsContainer.setVisible(!show);
        levelsCardsContainer.setVisible(!show);
        periodsCardsContainer.setVisible(!show);
        regulationsCardsContainer.setVisible(!show);
    }

    private void showError(String message) {
        Notification.show(message, 6000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    // ---- Delegate methods for card actions ----
    public void deleteSchoolYear(SchoolYearDto year) {
        new DeleteSchoolYearDialog(this, schoolYearService, year, this::refreshAll).open();
    }
    public void openUpdateDialog(SchoolYearDto year) {
        new UpdateSchoolYearDialog(this, schoolYearService, year, this::refreshAll).open();
    }

    public void deleteLevel(SchoolLevelDto level) {
        new DeleteSchoolLevelDialog(this, schoolLevelService, level, this::refreshAll).open();
    }
    public void openLevelUpdateDialog(SchoolLevelDto level) {
        new UpdateSchoolLevelDialog(this, schoolLevelService, level, this::refreshAll).open();
    }

    public void deletePeriod(AcademicPeriodDto period) {
        new DeleteAcademicPeriodDialog(this, academicPeriodService, period, this::refreshAll).open();
    }
    public void openPeriodUpdateDialog(AcademicPeriodDto period) {
        new UpdateAcademicPeriodDialog(this, academicPeriodService, schoolYearService, period, this::refreshAll).open();
    }

    public void deleteRegulation(RegulationDto regulation) {
        new DeleteRegulationDialog(this, regulationService, regulation, this::refreshAll).open();
    }
    public void openRegulationUpdateDialog(RegulationDto regulation) {
        new UpdateRegulationDialog(this, regulationService, regulation, this::refreshAll).open();
    }
}