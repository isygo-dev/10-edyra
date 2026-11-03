package eu.isygoit.ui.edyra.pilot.views.analysis.admissions;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.AdmissionCampaignAnalysisServiceApi;
import eu.isygoit.dto.data.AdmissionCampaignAnalysisDto;
import eu.isygoit.dto.data.AdmissionCampaignAnalysisDto.CampaignSourceFunnel;
import eu.isygoit.dto.data.AdmissionCampaignAnalysisDto.StageMetric;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import jakarta.annotation.security.RolesAllowed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

@Slf4j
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
    private final Grid<CampaignSourceFunnel> grid = new Grid<>();

    public AdmissionCampaignView(AdmissionCampaignAnalysisServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("admission-campaign-view");

        add(new H2(I18n.t("admissions.title")));
        add(new Paragraph(I18n.t("admissions.subtitle")));
        add(new Paragraph(I18n.t("admissions.metric.definition")));
        add(buildToolbar(), population, financialNotice);
        configureGrid();
        add(grid);

        LocalDate today = LocalDate.now();
        fromDate.setValue(today.withDayOfYear(1));
        toDate.setValue(today);
        analyze();
    }

    private HorizontalLayout buildToolbar() {
        cohort.setClearButtonVisible(true);
        cohort.setWidth("16rem");
        Button analyzeButton = new Button(I18n.t("admissions.analyze"), event -> analyze());
        HorizontalLayout toolbar = new HorizontalLayout(fromDate, toDate, cohort, analyzeButton);
        toolbar.setAlignItems(Alignment.END);
        toolbar.setWidthFull();
        return toolbar;
    }

    private void configureGrid() {
        grid.addColumn(CampaignSourceFunnel::getCohort)
                .setHeader(I18n.t("admissions.column.cohort")).setAutoWidth(true);
        grid.addColumn(CampaignSourceFunnel::getSource)
                .setHeader(I18n.t("admissions.column.source")).setAutoWidth(true);
        grid.addColumn(CampaignSourceFunnel::getCampaign)
                .setHeader(I18n.t("admissions.column.campaign")).setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(CampaignSourceFunnel::getProspectCount)
                .setHeader(I18n.t("admissions.column.prospects")).setAutoWidth(true);
        for (IEnumAdmissionStage stage : IEnumAdmissionStage.values()) {
            grid.addColumn(row -> stageMetricLabel(row, stage))
                    .setHeader(I18n.t("admissions.stage." + stage.name().toLowerCase()))
                    .setAutoWidth(true);
        }
        grid.setWidthFull();
        grid.setMinHeight("300px");
    }

    private String stageMetricLabel(CampaignSourceFunnel row, IEnumAdmissionStage stage) {
        StageMetric metric = row.getStages().stream()
                .filter(item -> item.getStage() == stage)
                .findFirst()
                .orElse(null);
        if (metric == null) {
            return "0";
        }
        if (metric.getConversionFromPreviousPercent() == null) {
            return Long.toString(metric.getReachedCount());
        }
        return metric.getReachedCount() + " (" + String.format("%.1f%%",
                metric.getConversionFromPreviousPercent()) + ")";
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
            financialNotice.setText(I18n.t("admissions.financial.unavailable"));
            grid.setItems(report.getBreakdown());
        } catch (Exception e) {
            clearReport();
            log.error("Cannot load admission campaign analysis", e);
            showError(I18n.t("admissions.error.load", e.getMessage()));
        }
    }

    private void clearReport() {
        population.setText("");
        financialNotice.setText("");
        grid.setItems(List.of());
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
