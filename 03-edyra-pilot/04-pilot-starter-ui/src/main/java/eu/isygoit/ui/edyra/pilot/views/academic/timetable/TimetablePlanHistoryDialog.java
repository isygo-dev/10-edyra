package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.TimeTablePlanRunDto;
import eu.isygoit.enums.PlanRunStatus;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * History of the calculations of a school year. A run that Plan is still computing can be resumed; a finished one
 * restores its result from Plan and refreshes the generated draft timetables.
 */
@Slf4j
final class TimetablePlanHistoryDialog extends Dialog {

    private static final int HISTORY_LIMIT = 30;
    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withZone(ZoneId.systemDefault());

    private final TimeTableServiceApi timetableService;
    private final String schoolYear;
    private final Long currentRunId;
    private final Consumer<TimeTablePlanRunDto> onResume;
    private final Grid<TimeTablePlanRunDto> grid = new Grid<>();
    private final Paragraph status = new Paragraph();
    private final Button reloadButton =
            new Button(I18n.t("timetable.planning.history.reload"), VaadinIcon.REFRESH.create());

    TimetablePlanHistoryDialog(TimeTableServiceApi timetableService, String schoolYear, Long currentRunId,
                               Consumer<TimeTablePlanRunDto> onResume) {
        this.timetableService = timetableService;
        this.schoolYear = schoolYear;
        this.currentRunId = currentRunId;
        this.onResume = onResume;
        setHeaderTitle(I18n.t("timetable.planning.history.title"));
        setWidth("min(1100px, 96vw)");
        configureGrid();
        reloadButton.addClickListener(event -> load());
        Button close = new Button(I18n.t("timetable.planning.history.close"), event -> close());
        VerticalLayout content = new VerticalLayout(status, grid);
        content.setPadding(false);
        content.setSpacing(true);
        add(content);
        getFooter().add(reloadButton, close);
        load();
    }

    private static String format(LocalDateTime dateTime) {
        return dateTime == null ? "—" : DATE_TIME.format(dateTime.atZone(ZoneId.systemDefault()));
    }

    private static String duration(TimeTablePlanRunDto run) {
        if (run.getStartedAt() == null) {
            return "—";
        }
        Instant end = run.getFinishedAt() != null ? run.getFinishedAt() : Instant.now();
        long seconds = Math.max(0, Duration.between(run.getStartedAt(), end).getSeconds());
        return String.format("%d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60)
                + (run.getFinishedAt() == null ? " …" : "");
    }

    private void configureGrid() {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_COMPACT);
        grid.setAllRowsVisible(false);
        grid.setHeight("min(480px, 60vh)");
        grid.addColumn(TimeTablePlanRunDto::getId).setHeader(I18n.t("timetable.planning.history.column.run"))
                .setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(run -> format(run.getCreateDate()))
                .setHeader(I18n.t("timetable.planning.history.column.submitted")).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(run -> Objects.toString(run.getStatus(), "—"))
                .setHeader(I18n.t("timetable.planning.history.column.status")).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(TeachingPlanningSection::statusLabel)
                .setHeader(I18n.t("timetable.planning.history.column.state")).setFlexGrow(1);
        grid.addColumn(TimetablePlanHistoryDialog::duration)
                .setHeader(I18n.t("timetable.planning.history.column.duration")).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(run -> run.getAppliedAt() == null ? "—" : run.getGeneratedTimetableCount())
                .setHeader(I18n.t("timetable.planning.history.column.drafts")).setAutoWidth(true).setFlexGrow(0);
        grid.addComponentColumn(this::actions).setHeader(I18n.t("timetable.planning.history.column.actions"))
                .setAutoWidth(true).setFlexGrow(0);
    }

    private Button actions(TimeTablePlanRunDto run) {
        boolean resumable = PlanRunStatus.isResumable(run.getStatus()) && run.getAppliedAt() == null;
        // a SUCCEEDED run whose result was not applied yet is also picked up again: the status call applies it
        boolean pendingApply = PlanRunStatus.parse(run.getStatus()) == PlanRunStatus.SUCCEEDED
                && run.getAppliedAt() == null && run.getResultStatus() == null;
        boolean resume = resumable || pendingApply;
        Button action = resume
                ? new Button(I18n.t("timetable.planning.history.resume"), VaadinIcon.PLAY.create())
                : new Button(I18n.t("timetable.planning.history.open"), VaadinIcon.FOLDER_OPEN_O.create());
        action.addThemeVariants(ButtonVariant.LUMO_SMALL,
                resume ? ButtonVariant.LUMO_PRIMARY : ButtonVariant.LUMO_TERTIARY);
        if (!resume && Objects.equals(run.getId(), currentRunId)) {
            action.setEnabled(false);
        }
        action.addClickListener(event -> {
            close();
            onResume.accept(run);
        });
        return action;
    }

    private void load() {
        UI ui = getUI().orElse(UI.getCurrent());
        if (ui == null) {
            return;
        }
        reloadButton.setEnabled(false);
        status.setText(I18n.t("timetable.planning.history.loading"));
        ContextAwareAsync.supplyAsync(() -> timetableService.planHistory(schoolYear, HISTORY_LIMIT))
                .whenComplete((runs, failure) -> ui.access(() -> {
                    reloadButton.setEnabled(true);
                    if (failure != null) {
                        log.error("Failed to load the Plan run history of school year {}", schoolYear, failure);
                        status.setText(I18n.t("timetable.planning.history.error"));
                        return;
                    }
                    grid.setItems(runs == null ? java.util.List.of() : runs);
                    status.setText(runs == null || runs.isEmpty()
                            ? I18n.t("timetable.planning.history.empty") : "");
                }));
    }
}
