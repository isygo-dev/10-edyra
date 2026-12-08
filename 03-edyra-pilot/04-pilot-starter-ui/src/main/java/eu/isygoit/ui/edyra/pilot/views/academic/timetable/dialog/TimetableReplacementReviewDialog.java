package eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableReplacementCandidateDto;
import eu.isygoit.dto.data.TimetableReplacementDecisionDto;
import eu.isygoit.dto.data.TimetableReplacementRequestDto;
import eu.isygoit.enums.IEnumTimetableReplacementStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.TimetableView;

import java.util.List;

public class TimetableReplacementReviewDialog extends Dialog {

    private final TimeTableServiceApi timetableService;
    private final TimetableDto timetable;
    private final TimetableView parentView;
    private final Grid<TimetableReplacementRequestDto> grid = new Grid<>();

    public TimetableReplacementReviewDialog(TimeTableServiceApi timetableService,
                                            TimetableDto timetable,
                                            TimetableView parentView) {
        this.timetableService = timetableService;
        this.timetable = timetable;
        this.parentView = parentView;
        setHeaderTitle(I18n.t("timetable.replacement.review.title"));
        setWidth("900px");
        setHeight("70vh");

        grid.addColumn(TimetableReplacementRequestDto::getSlotId)
                .setHeader(I18n.t("timetable.replacement.slot"));
        grid.addColumn(request -> request.getReplacementDate() == null
                        ? I18n.t("timetable.replacement.legacy")
                        : LocaleAwareDateFormat.format(request.getReplacementDate()))
                .setHeader(I18n.t("timetable.replacement.date"));
        grid.addColumn(request -> request.getPreviousTeacher() + " / " + request.getPreviousRoom()
                        + " → " + (request.getNewTeacher() == null
                        ? I18n.t("timetable.replacement.assignment.pending")
                        : request.getNewTeacher() + " / " + request.getNewRoom()))
                .setHeader(I18n.t("timetable.replacement.candidate"));
        grid.addColumn(TimetableReplacementRequestDto::getReason)
                .setHeader(I18n.t("timetable.replacement.reason"));
        grid.addColumn(request -> request.getCoverWork() == null ? "" : request.getCoverWork())
                .setHeader(I18n.t("timetable.replacement.cover-work"));
        grid.addColumn(TimetableReplacementRequestDto::getRequestedBy)
                .setHeader(I18n.t("timetable.replacement.requested.by"));
        grid.addComponentColumn(this::actions)
                .setHeader(I18n.t("timetable.replacement.actions"));
        grid.setSizeFull();

        Button close = new Button(I18n.t("common.cancel"), event -> close());
        getFooter().add(close);
        add(new VerticalLayout(grid));
        refresh();
        open();
    }

    private HorizontalLayout actions(TimetableReplacementRequestDto request) {
        ComboBox<TimetableReplacementCandidateDto> assignment = null;
        boolean hasCandidates = true;
        if (request.getReplacementDate() != null) {
            assignment = new ComboBox<>(I18n.t("timetable.replacement.candidate"));
            assignment.setItemLabelGenerator(candidate -> candidate.getTeacherName() + " · "
                    + candidate.getRoomName());
            assignment.setRequired(true);
            assignment.setWidth("20rem");
            try {
                List<TimetableReplacementCandidateDto> candidates = timetableService.replacementCandidates(
                                timetable.getId(), request.getSlotId()).stream()
                        .filter(candidate -> !candidate.getTeacherCode()
                                .equalsIgnoreCase(request.getPreviousTeacher()))
                        .toList();
                assignment.setItems(candidates);
                hasCandidates = !candidates.isEmpty();
            } catch (Exception exception) {
                assignment.setItems(List.of());
                hasCandidates = false;
                Notification.show(I18n.t("timetable.replacement.error", exception.getMessage()),
                                5000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        }
        ComboBox<TimetableReplacementCandidateDto> selectedAssignment = assignment;
        Button approve = new Button(I18n.t("timetable.replacement.approve"),
                event -> decide(request, true, selectedAssignment));
        approve.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_SUCCESS);
        approve.setEnabled(hasCandidates);
        Button reject = new Button(I18n.t("timetable.replacement.reject"),
                event -> decide(request, false, selectedAssignment));
        reject.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_ERROR);
        HorizontalLayout actions = assignment == null
                ? new HorizontalLayout(approve, reject)
                : new HorizontalLayout(assignment, approve, reject);
        actions.setPadding(false);
        return actions;
    }

    private void decide(TimetableReplacementRequestDto request, boolean approve,
                        ComboBox<TimetableReplacementCandidateDto> assignment) {
        try {
            TimetableReplacementCandidateDto candidate = assignment == null ? null : assignment.getValue();
            if (approve && request.getReplacementDate() != null && candidate == null) {
                Notification.show(I18n.t("timetable.replacement.assignment.required"),
                                4000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_WARNING);
                return;
            }
            TimetableReplacementDecisionDto decision = TimetableReplacementDecisionDto.builder()
                    .newTeacherCode(candidate == null ? null : candidate.getTeacherCode())
                    .newRoomCode(candidate == null ? null : candidate.getRoomCode())
                    .build();
            if (approve) {
                timetableService.approveReplacement(request.getId(), decision);
            } else {
                timetableService.rejectReplacement(request.getId(), decision);
            }
            Notification.show(I18n.t(approve
                                    ? "timetable.replacement.approve.success"
                                    : "timetable.replacement.reject.success"),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refresh();
            parentView.refreshCurrentTimetable();
        } catch (Exception exception) {
            Notification.show(I18n.t("timetable.replacement.error", exception.getMessage()),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void refresh() {
        List<TimetableReplacementRequestDto> requests = timetableService.replacementRequests(timetable.getId())
                .stream()
                .filter(request -> request.getStatus()
                        == IEnumTimetableReplacementStatus.Types.PENDING_APPROVAL)
                .toList();
        grid.setItems(requests);
    }
}
