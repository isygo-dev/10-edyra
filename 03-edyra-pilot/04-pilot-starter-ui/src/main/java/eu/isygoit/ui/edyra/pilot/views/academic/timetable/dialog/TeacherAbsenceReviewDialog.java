package eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.ui.common.dialog.NoActionDialog;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import eu.isygoit.api.TeacherAbsenceServiceApi;
import eu.isygoit.dto.data.TeacherAbsenceDecisionDto;
import eu.isygoit.dto.data.TeacherAbsenceRequestDto;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Slf4j
public class TeacherAbsenceReviewDialog extends NoActionDialog {

    private final TeacherAbsenceServiceApi service;
    private final Grid<TeacherAbsenceRequestDto> grid = new Grid<>();
    private final TextArea detail = new TextArea();
    private final TextArea reviewComment = new TextArea(I18n.t("teacher.absence.review.comment"));

    public TeacherAbsenceReviewDialog(TeacherAbsenceServiceApi service) {
        super(I18n.t("teacher.absence.review.title"));
        this.service = service;
        setWidth("min(1100px, 96vw)");
        setMaxHeight("90vh");
        build();
        load();
        open();
    }

    private void build() {
        grid.addColumn(TeacherAbsenceRequestDto::getTeacherCode)
                .setHeader(I18n.t("teacher.absence.teacher")).setAutoWidth(true);
        grid.addColumn(item -> LocaleAwareDateFormat.format(item.getDateFrom()) + " – " + LocaleAwareDateFormat.format(item.getDateUntil()))
                .setHeader(I18n.t("teacher.absence.dates")).setAutoWidth(true);
        grid.addColumn(item -> item.getCategory() == null ? "" :
                        I18n.t("teacher.absence.category." + item.getCategory().name()))
                .setHeader(I18n.t("teacher.absence.category")).setAutoWidth(true);
        grid.addColumn(item -> item.getAffectedLessons() == null ? 0 : item.getAffectedLessons().size())
                .setHeader(I18n.t("teacher.absence.affected-count")).setAutoWidth(true);
        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.addSelectionListener(event -> showDetails(event.getFirstSelectedItem().orElse(null)));
        grid.setAllRowsVisible(true);
        grid.addThemeVariants(com.vaadin.flow.component.grid.GridVariant.LUMO_ROW_STRIPES, com.vaadin.flow.component.grid.GridVariant.LUMO_NO_BORDER);
        grid.addClassName("management-grid");

        detail.setReadOnly(true);
        detail.setWidthFull();
        detail.setLabel(I18n.t("teacher.absence.review.details"));
        reviewComment.setMaxLength(500);
        reviewComment.setWidthFull();
        Button approve = new Button(I18n.t("teacher.absence.review.approve"), event -> decide(true));
        approve.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button reject = new Button(I18n.t("teacher.absence.review.reject"), event -> decide(false));
        reject.addThemeVariants(ButtonVariant.LUMO_ERROR);
        HorizontalLayout actions = new HorizontalLayout(approve, reject);
        actions.setJustifyContentMode(com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode.END);
        actions.setWidthFull();
        VerticalLayout content = new VerticalLayout(grid, detail, reviewComment, actions);
        content.setPadding(false);
        content.setWidthFull();
        add(content);
    }

    private void load() {
        try {
            ResponseEntity<List<TeacherAbsenceRequestDto>> response = service.pending();
            grid.setItems(response.getBody() == null ? List.of() : response.getBody());
        } catch (RuntimeException exception) {
            log.error("Unable to load pending teacher absence requests", exception);
            notify(I18n.t("teacher.absence.error"), true);
        }
    }

    private void showDetails(TeacherAbsenceRequestDto request) {
        if (request == null) {
            detail.clear();
            return;
        }
        String affected = request.getAffectedLessons() == null ? I18n.t("teacher.absence.no-lessons")
                : request.getAffectedLessons().stream()
                .map(item -> item.getDate() + " " + item.getLesson().getStartTime()
                        + " " + item.getLesson().getClassName() + " / " + item.getLesson().getSubjectName())
                .reduce((first, second) -> first + "\n" + second)
                .orElse(I18n.t("teacher.absence.no-lessons"));
        detail.setValue(I18n.t("teacher.absence.review.note") + ": "
                + safe(request.getNote()) + "\n"
                + I18n.t("teacher.absence.review.cover-work") + ": "
                + safe(request.getCoverWork()) + "\n"
                + I18n.t("teacher.absence.review.affected") + ":\n" + affected);
    }

    private void decide(boolean approve) {
        TeacherAbsenceRequestDto selected = grid.asSingleSelect().getValue();
        if (selected == null) {
            notify(I18n.t("teacher.absence.review.select"), true);
            return;
        }
        try {
            if (approve) {
                service.approve(selected.getId());
            } else {
                service.reject(selected.getId(), TeacherAbsenceDecisionDto.builder()
                        .comment(reviewComment.getValue()).build());
            }
            grid.asSingleSelect().clear();
            reviewComment.clear();
            load();
            notify(I18n.t(approve ? "teacher.absence.review.approved" : "teacher.absence.review.rejected"),
                    false);
        } catch (RuntimeException exception) {
            log.error("Unable to review teacher absence request {}", selected.getId(), exception);
            notify(I18n.t("teacher.absence.error"), true);
        }
    }

    private static String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private void notify(String message, boolean error) {
        Notification notification = Notification.show(message, 4000, Notification.Position.BOTTOM_END);
        notification.addThemeVariants(error ? NotificationVariant.LUMO_ERROR : NotificationVariant.LUMO_SUCCESS);
    }
}
