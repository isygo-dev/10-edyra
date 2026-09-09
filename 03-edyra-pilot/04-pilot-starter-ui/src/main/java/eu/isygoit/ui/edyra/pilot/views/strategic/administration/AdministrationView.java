package eu.isygoit.ui.edyra.pilot.views.strategic.administration;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.SchoolYearUnifiedService;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.AcademicPeriodService;
import eu.isygoit.service.edyra.RegulationService;
import eu.isygoit.service.edyra.SchoolLevelService;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.*;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.SchoolYearDetailsViewDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/administration", layout = EdyraPilotMainLayout.class)
@PageTitle("Administration")
@PermitAll
public class AdministrationView extends ManagementVerticalView {

    private final Tabs tabs;
    private final VerticalLayout tabContent = new VerticalLayout();

    // Panels
    private final GeneralSettingsPanel generalPanel;
    private final SchoolYearsPanel schoolYearsPanel;
    private final SchoolLevelsPanel levelsPanel;
    private final AcademicPeriodsPanel periodsPanel;
    private final RegulationsPanel regulationsPanel;

    // Stats row
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    // Tab references
    private Tab generalTab;
    private Tab yearsTab;
    private Tab levelsTab;
    private Tab periodsTab;
    private Tab regulationsTab;

    private final SchoolYearUnifiedService schoolYearService;

    @Autowired
    public AdministrationView(SchoolYearUnifiedService schoolYearService,
                              SchoolLevelService schoolLevelService,
                              AcademicPeriodService academicPeriodService,
                              RegulationService regulationService) {
        this.schoolYearService = schoolYearService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        // Header
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("administration.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("administration.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // Stats row
        buildStatsRow();
        add(statsContainer);

        // --- Initialisation des panneaux ---
        // Chaque panneau a un callback pour rafraîchir les stats après son chargement
        Runnable statsUpdater = this::updateStats;

        generalPanel = new GeneralSettingsPanel();
        schoolYearsPanel = new SchoolYearsPanel(this, schoolYearService, statsUpdater);
        levelsPanel = new SchoolLevelsPanel(this, schoolLevelService, statsUpdater);
        periodsPanel = new AcademicPeriodsPanel(this, academicPeriodService, schoolYearService, statsUpdater);
        regulationsPanel = new RegulationsPanel(this, regulationService, statsUpdater);

        // --- Construction des onglets ---
        tabs = new Tabs();
        generalTab = buildTab(VaadinIcon.COG, I18n.t("administration.tab.general"));
        yearsTab = buildTab(VaadinIcon.CALENDAR, I18n.t("administration.tab.school.years"));
        levelsTab = buildTab(VaadinIcon.LEVEL_UP, I18n.t("administration.tab.levels"));
        periodsTab = buildTab(VaadinIcon.CLOCK, I18n.t("administration.tab.periods"));
        regulationsTab = buildTab(VaadinIcon.LIST, I18n.t("administration.tab.regulations"));
        tabs.add(generalTab, yearsTab, levelsTab, periodsTab, regulationsTab);
        tabs.setSelectedTab(generalTab);

        // Contenu initial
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
                schoolYearsPanel.refresh();
            } else if (selected.equals(levelsTab)) {
                tabContent.add(levelsPanel);
                levelsPanel.refresh();
            } else if (selected.equals(periodsTab)) {
                tabContent.add(periodsPanel);
                periodsPanel.refresh();
            } else if (selected.equals(regulationsTab)) {
                tabContent.add(regulationsPanel);
                regulationsPanel.refresh();
            }
        });

        add(tabs, tabContent);

        // Chargement initial : toutes les données (pour les stats) et affichage du premier onglet
        refreshAll();
        // Note : le premier onglet (général) n'a pas besoin de refresh de données
    }

    private Tab buildTab(VaadinIcon icon, String label) {
        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("tab-icon");
        HorizontalLayout layout = new HorizontalLayout(iconComponent, new Span(label));
        layout.setAlignItems(Alignment.CENTER);
        layout.setSpacing(true);
        Tab tab = new Tab(layout);
        return tab;
    }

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
        // Récupérer les tailles depuis les panneaux
        int yearsCount = schoolYearsPanel.currentItems.size();
        int levelsCount = levelsPanel.currentItems.size();
        int periodsCount = periodsPanel.currentItems.size();
        int regulationsCount = regulationsPanel.currentItems.size();

        statsRow.add(createStatCard(I18n.t("administration.stats.years"), String.valueOf(yearsCount), VaadinIcon.CALENDAR));
        statsRow.add(createStatCard(I18n.t("administration.stats.levels"), String.valueOf(levelsCount), VaadinIcon.LEVEL_UP));
        statsRow.add(createStatCard(I18n.t("administration.stats.periods"), String.valueOf(periodsCount), VaadinIcon.CLOCK));
        statsRow.add(createStatCard(I18n.t("administration.stats.regulations"), String.valueOf(regulationsCount), VaadinIcon.LIST));
    }

    private Component createStatCard(String label, String value, VaadinIcon icon) {
        Div card = new Div();
        card.addClassName("card");
        card.addClassName("card--compact");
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
        // Rafraîchir chaque panneau pour charger les données
        // Les stats seront mises à jour via les callbacks
        schoolYearsPanel.refresh();
        levelsPanel.refresh();
        periodsPanel.refresh();
        regulationsPanel.refresh();
        // Pour le panneau général, rien à charger
    }

    // --- Méthodes déléguées pour les cartes (appelées par les cartes) ---
    // Ces méthodes sont nécessaires car les cartes reçoivent une référence à AdministrationView
    // et appellent les méthodes de suppression/mise à jour.
    // Nous déléguons aux panneaux correspondants.

    public void openDetailsDialog(SchoolYearDto year) {
        new SchoolYearDetailsViewDialog(year, schoolYearService).open();
    }

    public void deleteSchoolYear(SchoolYearDto year) {
        schoolYearsPanel.deleteItem(year);
    }

    public void openUpdateDialog(SchoolYearDto year) {
        schoolYearsPanel.updateItem(year);
    }

    public void openDetailsDialog(SchoolLevelDto level) {
        new eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.SchoolLevelDetailsViewDialog(level).open();
    }

    public void deleteLevel(SchoolLevelDto level) {
        levelsPanel.deleteItem(level);
    }

    public void openLevelUpdateDialog(SchoolLevelDto level) {
        levelsPanel.updateItem(level);
    }

    public void openDetailsDialog(AcademicPeriodDto period) {
        new eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog.AcademicPeriodDetailsViewDialog(period).open();
    }

    public void deletePeriod(AcademicPeriodDto period) {
        periodsPanel.deleteItem(period);
    }

    public void openPeriodUpdateDialog(AcademicPeriodDto period) {
        periodsPanel.updateItem(period);
    }

    public void openDetailsDialog(RegulationDto regulation) {
        new eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.RegulationDetailsViewDialog(regulation).open();
    }

    public void deleteRegulation(RegulationDto regulation) {
        regulationsPanel.deleteItem(regulation);
    }

    public void openRegulationUpdateDialog(RegulationDto regulation) {
        regulationsPanel.updateItem(regulation);
    }

    public void toggleActiveSchoolYear(SchoolYearDto year) {
        schoolYearsPanel.toggleActive(year);
    }
}