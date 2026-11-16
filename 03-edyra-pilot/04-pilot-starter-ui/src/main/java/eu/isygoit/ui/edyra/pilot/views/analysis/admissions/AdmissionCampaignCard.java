package eu.isygoit.ui.edyra.pilot.views.analysis.admissions;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import eu.isygoit.dto.data.AdmissionCampaignAnalysisDto.CampaignSourceFunnel;
import eu.isygoit.dto.data.AdmissionCampaignAnalysisDto.StageMetric;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.i18n.I18n;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

import static java.util.Objects.requireNonNullElse;

public class AdmissionCampaignCard extends Div {

    public AdmissionCampaignCard(CampaignSourceFunnel row) {
        addClassName("admin-section");
        addClassName("admission-funnel-card");

        H4 title = new H4(StringUtils.hasText(row.getCampaign())
                ? row.getCampaign() : I18n.t("admissions.column.campaign"));
        Div metadata = new Div(
                new Span(I18n.t("admissions.column.cohort") + ": " + dash(row.getCohort())),
                new Span(I18n.t("admissions.column.source") + ": " + dash(row.getSource())),
                new Span(I18n.t("admissions.column.prospects") + ": " + row.getProspectCount()));
        metadata.addClassName("admission-funnel-card__metadata");

        Div stages = new Div();
        stages.addClassName("admission-funnel-card__stages");
        for (IEnumAdmissionStage.Types stage : IEnumAdmissionStage.Types.values()) {
            Div stageCard = new Div(
                    new Span(I18n.t("admissions.stage." + stage.name().toLowerCase())),
                    new Span(stageMetricLabel(row, stage)));
            stageCard.addClassName("admission-funnel-card__stage");
            stages.add(stageCard);
        }

        add(title, metadata, stages);
    }

    public static String stageMetricLabel(CampaignSourceFunnel row, IEnumAdmissionStage.Types stage) {
        StageMetric metric = requireNonNullElse(row.getStages(), List.<StageMetric>of()).stream()
                .filter(Objects::nonNull)
                .filter(item -> item.getStage() == stage)
                .findFirst()
                .orElse(null);
        if (metric == null) {
            return "—";
        }
        if (metric.getConversionFromPreviousPercent() == null) {
            return Long.toString(metric.getReachedCount());
        }
        return metric.getReachedCount() + " (" + String.format("%.1f%%",
                metric.getConversionFromPreviousPercent()) + ")";
    }

    private String dash(String value) {
        return StringUtils.hasText(value) ? value : "—";
    }
}
