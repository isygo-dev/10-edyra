package eu.isygoit.ui.edyra.pilot.views.analysis.admissions;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.AdmissionCampaignAnalysisServiceApi;
import eu.isygoit.dto.data.AdmissionCampaignAnalysisDto;
import eu.isygoit.dto.data.AdmissionCampaignAnalysisDto.CampaignSourceFunnel;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.StatCard;
import eu.isygoit.ui.common.component.StatCardGrid;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotCardTable;
import jakarta.annotation.security.RolesAllowed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/admissions", layout = EdyraPilotMainLayout.class)
@RolesAllowed({"DIRECTOR", "ADMIN", "ADMISSIONS", "COMMUNICATION"})
public class AdmissionCampaignView extends VerticalLayout implements HasDynamicTitle {

    private final AdmissionCampaignAnalysisServiceApi service;
    private final DatePicker fromDate = new DatePicker(I18n.t("admissions.period.from"));
    private final DatePicker toDate = new DatePicker(I18n.t("admissions.period.to"));
    private final TextField cohort = new TextField(I18n.t("admissions.cohort"));
    private final Paragraph population = new Paragraph();
    private final Paragraph financialNotice = new Paragraph();
    private final Div cardsContainer = new Div();
    private final PilotCardTable<CampaignSourceFunnel> display =
            new PilotCardTable<>(cardsContainer, AdmissionCampaignView.class.getName());
    private final StatCard prospectsCard = new StatCard(
            VaadinIcon.GROUP, StatCard.Variant.PRIMARY, I18n.t("admissions.column.prospects"), "—");
    private final StatCard sourcesCard = new StatCard(
            VaadinIcon.LINK, StatCard.Variant.SUCCESS, I18n.t("admissions.column.source"), "—");
    private final StatCard campaignsCard = new StatCard(
            VaadinIcon.BULLETS, StatCard.Variant.NEUTRAL, I18n.t("admissions.column.campaign"), "—");
    private final StatCardGrid stats = new StatCardGrid(prospectsCard, sourcesCard, campaignsCard);
    private List<CampaignSourceFunnel> currentRows = List.of();

    public AdmissionCampaignView(AdmissionCampaignAnalysisServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("admission-campaign-view");

        Div header = new Div();
        header.addClassName("administration-header");
        H2 title = new H2(I18n.t("admissions.title"));
        Paragraph subtitle = new Paragraph(I18n.t("admissions.subtitle"));
        subtitle.addClassName("administration-subtitle");
        header.add(title, subtitle);

        LocalDate today = LocalDate.now();
        fromDate.setValue(today.withDayOfYear(1));
        toDate.setValue(today);
        display.configure(this::configureGrid, this::renderRows);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(header, stats, new Paragraph(I18n.t("admissions.metric.definition")),
                buildFilterBar(), buildResultsToolbar(), population, financialNotice,
                cardsContainer, display.grid());
        analyze();
    }

    private FilterBar buildFilterBar() {
        cohort.setClearButtonVisible(true);
        cohort.setWidth("16rem");
        fromDate.addClassName("filter-control");
        toDate.addClassName("filter-control");
        cohort.addClassName("filter-control");

        FilterBar filters = new FilterBar();
        filters.addControl(fromDate, fromDate::clear);
        filters.addControl(toDate, toDate::clear);
        filters.addControl(cohort, cohort::clear);
        filters.setOnRefresh(this::analyze);
        filters.setOnClear(() -> {
            LocalDate today = LocalDate.now();
            fromDate.setValue(today.withDayOfYear(1));
            toDate.setValue(today);
            analyze();
        });
        return filters;
    }

    private Component buildResultsToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout(display.modeSwitch());
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setJustifyContentMode(JustifyContentMode.END);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    private boolean configureGrid(Grid<CampaignSourceFunnel> grid) {
        grid.addColumn(CampaignSourceFunnel::getCohort)
                .setHeader(I18n.t("admissions.column.cohort")).setAutoWidth(true);
        grid.addColumn(CampaignSourceFunnel::getSource)
                .setHeader(I18n.t("admissions.column.source")).setAutoWidth(true);
        grid.addColumn(CampaignSourceFunnel::getCampaign)
                .setHeader(I18n.t("admissions.column.campaign")).setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(CampaignSourceFunnel::getProspectCount)
                .setHeader(I18n.t("admissions.column.prospects")).setAutoWidth(true);
        for (IEnumAdmissionStage stage : IEnumAdmissionStage.values()) {
            grid.addColumn(row -> AdmissionCampaignCard.stageMetricLabel(row, stage))
                    .setHeader(I18n.t("admissions.stage." + stage.name().toLowerCase()))
                    .setAutoWidth(true);
        }
        grid.setWidthFull();
        grid.setMinHeight("300px");
        return true;
    }

    private void renderRows() {
        display.render(currentRows, AdmissionCampaignCard::new, emptyState());
    }

    private Component emptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");
        empty.add(new Span(I18n.t("common.empty.title")));
        return empty;
    }

    private void updateStats(AdmissionCampaignAnalysisDto report) {
        List<CampaignSourceFunnel> rows = Objects.requireNonNullElse(report.getBreakdown(), List.of());
        currentRows = rows;
        prospectsCard.setValue(Long.toString(report.getPopulation()));
        Set<String> sources = rows.stream().map(CampaignSourceFunnel::getSource)
                .filter(StringUtils::hasText).collect(Collectors.toSet());
        Set<String> campaigns = rows.stream().map(CampaignSourceFunnel::getCampaign)
                .filter(StringUtils::hasText).collect(Collectors.toSet());
        sourcesCard.setValue(Integer.toString(sources.size()));
        campaignsCard.setValue(Integer.toString(campaigns.size()));
        renderRows();
    }

    private void analyze() {
        LocalDate from = fromDate.getValue();
        LocalDate to = toDate.getValue();
        if (from == null || to == null || from.isAfter(to)) {
            clearReport();
            showError(I18n.t("admissions.error.period"));
            return;
        }
        try {
            ResponseEntity<AdmissionCampaignAnalysisDto> response =
                    service.analyze(from, to, StringUtils.hasText(cohort.getValue()) ? cohort.getValue().trim() : null);
            if (response == null || !response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null) {
                throw new IllegalStateException("Admission analysis returned no data");
            }
            AdmissionCampaignAnalysisDto report = response.getBody();
            population.setText(I18n.t("admissions.population", report.getPopulation()));
            financialNotice.setText(report.isFinancialMetricsAvailable()
                    ? "" : I18n.t("admissions.financial.unavailable"));
            updateStats(report);
        } catch (Exception e) {
            clearReport();
            log.error("Cannot load admission campaign analysis", e);
            showError(I18n.t("admissions.error.load", e.getMessage()));
        }
    }

    private void clearReport() {
        population.setText("");
        financialNotice.setText("");
        currentRows = List.of();
        prospectsCard.setValue("—");
        sourcesCard.setValue("—");
        campaignsCard.setValue("—");
        renderRows();
    }

    private void showError(String message) {
        Notification.show(message, 6000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    @Override
    public String getPageTitle() {
        return I18n.t("admissions.title");
    }
}
