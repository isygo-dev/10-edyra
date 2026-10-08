package eu.isygoit.ui.edyra.pilot.views.analysis.performance.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.PerformanceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PerformanceDetailsDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final PerformanceDto dto;
    private final DecimalFormat df = new DecimalFormat("#0.0");

    public PerformanceDetailsDialog(PerformanceDto dto) {
        super(I18n.t("performance.dialog.details.title", dto.getClassName() + " · " + dto.getSubjectName()));
        this.dto = dto;
        setWidth("650px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        // ─── Section Academic ──────────────────────────────────────────────
        Div academicGrid = createDetailGrid();
        addFieldToGrid(academicGrid, VaadinIcon.GROUP, I18n.t("performance.filter.class"), dto.getClassName());
        addFieldToGrid(academicGrid, VaadinIcon.BOOK, I18n.t("performance.filter.subject"), dto.getSubjectName());
        addFieldToGrid(academicGrid, VaadinIcon.CALENDAR, I18n.t("performance.filter.year"), String.valueOf(dto.getYear()));
        addFieldToGrid(academicGrid, VaadinIcon.CHART, I18n.t("performance.dialog.avg"), df.format(dto.getAverageScore()));
        addFieldToGrid(academicGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("performance.dialog.passRate"), df.format(dto.getPassRate()) + "%");
        addFieldToGrid(academicGrid, VaadinIcon.SPLIT, I18n.t("performance.dialog.stdDev"), df.format(dto.getStandardDeviation()));
        addFieldToGrid(academicGrid, VaadinIcon.TROPHY, I18n.t("performance.dialog.rank"), "#" + dto.getRank());
        addTab(I18n.t("performance.dialog.section.academic"),
                createSection(I18n.t("performance.dialog.section.academic"), academicGrid));

        // ─── Section Context ──────────────────────────────────────────────
        Div contextGrid = createDetailGrid();
        addFieldToGrid(contextGrid, VaadinIcon.USERS, I18n.t("performance.dialog.students"), String.valueOf(dto.getStudentCount()));
        addFieldToGrid(contextGrid, VaadinIcon.TRENDING_UP, I18n.t("performance.dialog.progress"),
                (dto.getProgressRate() >= 0 ? "+" : "") + df.format(dto.getProgressRate()) + "%");
        addFieldToGrid(contextGrid, VaadinIcon.CALENDAR, I18n.t("performance.dialog.absenteeism"), dto.getAbsenteeismDays() + " j");
        addFieldToGrid(contextGrid, VaadinIcon.BOOKMARK, I18n.t("performance.dialog.satisfaction"), df.format(dto.getSatisfactionRate()) + "%");
        addFieldToGrid(contextGrid, VaadinIcon.TRENDING_UP, "Previous year average",
                df.format(dto.getPreviousYearAverage()));
        addFieldToGrid(contextGrid, VaadinIcon.CALENDAR, I18n.t("common.audit.createdAt"),
                dateTime(dto.getCreateDate()));
        addFieldToGrid(contextGrid, VaadinIcon.USER, I18n.t("common.audit.createdBy"), dto.getCreatedBy());
        addFieldToGrid(contextGrid, VaadinIcon.CALENDAR, I18n.t("common.audit.updatedAt"),
                dateTime(dto.getUpdateDate()));
        addFieldToGrid(contextGrid, VaadinIcon.USER, I18n.t("common.audit.updatedBy"), dto.getUpdatedBy());
        addTab(I18n.t("performance.dialog.section.context"),
                createSection(I18n.t("performance.dialog.section.context"), contextGrid));

        // ─── Section Comparison ────────────────────────────────────────────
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
    }

    private static String dateTime(LocalDateTime value) {
        return value != null ? value.format(DATE_TIME_FORMATTER) : "-";
    }
}