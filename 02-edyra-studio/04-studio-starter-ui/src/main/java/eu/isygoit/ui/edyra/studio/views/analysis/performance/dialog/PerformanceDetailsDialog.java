package eu.isygoit.ui.edyra.studio.views.analysis.performance.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.PerformanceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

import java.text.DecimalFormat;

/**
 * Read-only view of a {@link PerformanceDto}: every DTO field except {@code id}
 * (never displayed) is shown; audit fields live in their own tab.
 */
public class PerformanceDetailsDialog extends StudioDetailsDialog {

    private final PerformanceDto dto;
    private final DecimalFormat df = new DecimalFormat("#0.0");

    public PerformanceDetailsDialog(PerformanceDto dto) {
        super(I18n.t("performance.dialog.details.title", dto.getClassName() + " · " + dto.getSubjectName()));
        this.dto = dto;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private void buildContent() {
        // Academic results
        Div academicGrid = createDetailGrid();
        addFieldToGrid(academicGrid, VaadinIcon.GROUP, I18n.t("performance.filter.class"), dash(dto.getClassName()));
        addFieldToGrid(academicGrid, VaadinIcon.BOOK, I18n.t("performance.filter.subject"), dash(dto.getSubjectName()));
        addFieldToGrid(academicGrid, VaadinIcon.CALENDAR, I18n.t("performance.filter.year"), String.valueOf(dto.getYear()));
        addFieldToGrid(academicGrid, VaadinIcon.CHART, I18n.t("performance.dialog.avg"), df.format(dto.getAverageScore()));
        addFieldToGrid(academicGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("performance.dialog.passRate"), df.format(dto.getPassRate()) + "%");
        addFieldToGrid(academicGrid, VaadinIcon.SPLIT, I18n.t("performance.dialog.stdDev"), df.format(dto.getStandardDeviation()));
        addFieldToGrid(academicGrid, VaadinIcon.TROPHY, I18n.t("performance.dialog.rank"), "#" + dto.getRank());
        addTab(I18n.t("performance.dialog.section.academic"),
                createSection(I18n.t("performance.dialog.section.academic"), academicGrid));

        // Context
        Div contextGrid = createDetailGrid();
        addFieldToGrid(contextGrid, VaadinIcon.USERS, I18n.t("performance.dialog.students"), String.valueOf(dto.getStudentCount()));
        addFieldToGrid(contextGrid, VaadinIcon.TRENDING_UP, I18n.t("performance.dialog.progress"),
                (dto.getProgressRate() >= 0 ? "+" : "") + df.format(dto.getProgressRate()) + "%");
        addFieldToGrid(contextGrid, VaadinIcon.CALENDAR, I18n.t("performance.dialog.absenteeism"),
                I18n.t("performance.dialog.absenteeism.value", dto.getAbsenteeismDays()));
        addFieldToGrid(contextGrid, VaadinIcon.BOOKMARK, I18n.t("performance.dialog.satisfaction"), df.format(dto.getSatisfactionRate()) + "%");
        addFieldToGrid(contextGrid, VaadinIcon.TRENDING_UP, I18n.t("performance.dialog.previousYearAvg"),
                df.format(dto.getPreviousYearAverage()));
        addTab(I18n.t("performance.dialog.section.context"),
                createSection(I18n.t("performance.dialog.section.context"), contextGrid));

        // Comparison
        Div compareGrid = createDetailGrid();
        double gapBench = dto.getAverageScore() - dto.getBenchmark();
        addFieldToGrid(compareGrid, VaadinIcon.BAN, I18n.t("performance.dialog.benchmark"), df.format(dto.getBenchmark()) +
                " (" + (gapBench >= 0 ? "+" : "") + df.format(gapBench) + ")");
        double gapEst = dto.getAverageScore() - dto.getEstablishmentAverage();
        addFieldToGrid(compareGrid, VaadinIcon.BUILDING, I18n.t("performance.dialog.estAvg"), df.format(dto.getEstablishmentAverage()) +
                " (" + (gapEst >= 0 ? "+" : "") + df.format(gapEst) + ")");
        addFieldToGrid(compareGrid, VaadinIcon.ARROWS, I18n.t("performance.dialog.range"), dto.getLowScore() + " – " + dto.getTopScore());
        addTab(I18n.t("performance.dialog.section.comparison"),
                createSection(I18n.t("performance.dialog.section.comparison"), compareGrid));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
