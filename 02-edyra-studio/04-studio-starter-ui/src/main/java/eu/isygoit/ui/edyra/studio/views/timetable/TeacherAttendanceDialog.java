package eu.isygoit.ui.edyra.studio.views.timetable;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.TeacherAttendanceChangeDto;
import eu.isygoit.dto.data.TeacherAttendanceCorrectionRequestDto;
import eu.isygoit.dto.data.TeacherAttendanceEntryDto;
import eu.isygoit.dto.data.TeacherAttendanceRosterDto;
import eu.isygoit.dto.data.TeacherAttendanceSaveRequestDto;
import eu.isygoit.dto.data.TeacherAttendanceStudentDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
final class TeacherAttendanceDialog extends Dialog {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final TeacherAttendanceServiceApi attendanceService;
    private final StudentFacadeServiceApi studentService;
    private final Long slotId;
    private final LocalDate date;
    private final String classCode;
    private final String className;
    private final LocalTime lessonStart;
    private final LocalTime lessonEnd;
    private final Grid<TeacherAttendanceStudentDto> grid = new Grid<>();
    private final Map<Long, byte[]> photoCache = StudioGridColumns.newPhotoCache();
    private final Map<String, AttendanceSnapshot> originalAttendance = new HashMap<>();
    private final Map<String, String> correctionReasons = new HashMap<>();
    private final Span summary = new Span();
    private final Span correctionWindowInfo = new Span();
    private final Button saveButton = new Button(I18n.t("edyra.studio.attendance.save"));
    private List<TeacherAttendanceStudentDto> students = List.of();
    private int correctionWindowDays = 7;

    TeacherAttendanceDialog(TeacherAttendanceServiceApi attendanceService,
                            StudentFacadeServiceApi studentService,
                            TeacherLessonDto lesson, LocalDate date) {
        this.attendanceService = attendanceService;
        this.studentService = studentService;
        this.slotId = lesson.getSlotId();
        this.date = date;
        this.classCode = lesson.getClassCode();
        this.className = lesson.getClassName();
        this.lessonStart = lesson.getStartTime();
        this.lessonEnd = lesson.getEndTime();
        addClassName("studio-attendance-dialog");
        setHeaderTitle(I18n.t("edyra.studio.attendance.title"));
        setWidth("min(72rem, calc(100vw - 2rem))");

        Span lessonTitle = new Span(String.join(" · ",
                List.of(Objects.toString(lesson.getSubjectName(), ""),
                                Objects.toString(lesson.getClassName(), ""))
                        .stream().filter(StringUtils::hasText).toList()));
        Span lessonDate = new Span(LocaleAwareDateFormat.format(date));
        lessonTitle.addClassName("studio-attendance-dialog__lesson");
        lessonDate.addClassName("studio-attendance-dialog__date");
        correctionWindowInfo.addClassName("studio-attendance-dialog__correction-window");

        StudioGridColumns.photoColumn(grid, this::studentName, TeacherAttendanceStudentDto::getStudentId,
                this::downloadStudentImage, photoCache);
        grid.addColumn(student -> (Objects.toString(student.getLastName(), "") + ", "
                        + Objects.toString(student.getFirstName(), "")).trim())
                .setHeader(I18n.t("edyra.studio.attendance.student"))
                .setFlexGrow(2);
        grid.addComponentColumn(this::supportFlag)
                .setHeader(I18n.t("edyra.studio.attendance.support"))
                .setFlexGrow(0);
        grid.addComponentColumn(this::statusControls)
                .setHeader(I18n.t("edyra.studio.attendance.status"))
                .setFlexGrow(1)
                .setAutoWidth(true);
        grid.addComponentColumn(this::arrivalTimeInput)
                .setHeader(I18n.t("edyra.studio.attendance.arrival-time"))
                .setFlexGrow(0)
                .setWidth("11rem");
        grid.addComponentColumn(this::correctionReasonField)
                .setHeader(I18n.t("edyra.studio.attendance.correction-reason"))
                .setFlexGrow(1)
                .setWidth("13rem");
        grid.addComponentColumn(this::historyButton)
                .setHeader(I18n.t("edyra.studio.attendance.history"))
                .setFlexGrow(0);
        grid.setHeight("min(55vh, 30rem)");
        grid.getElement().setAttribute("aria-label", I18n.t("edyra.studio.attendance.student-roster"));

        Button everyonePresent = new Button(I18n.t("edyra.studio.attendance.everyone-present"),
                event -> markEveryonePresent());
        everyonePresent.setIcon(VaadinIcon.CHECK_CIRCLE.create());
        Button trendsButton = new Button(I18n.t("edyra.studio.attendance.trends.open"),
                event -> new TeacherAttendanceTrendDialog(attendanceService, classCode, className, date));
        trendsButton.setIcon(VaadinIcon.CHART_LINE.create());
        trendsButton.setEnabled(StringUtils.hasText(classCode));

        Button cancel = new Button(I18n.t("edyra.studio.attendance.cancel"), event -> close());
        saveButton.setIcon(VaadinIcon.CHECK.create());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(event -> confirmAndSave());

        HorizontalLayout actions = new HorizontalLayout(everyonePresent, trendsButton, summary);
        actions.setWidthFull();
        actions.setAlignItems(FlexComponent.Alignment.CENTER);
        HorizontalLayout footer = new HorizontalLayout(cancel, saveButton);
        footer.setWidthFull();
        footer.setJustifyContentMode(HorizontalLayout.JustifyContentMode.END);
        add(new VerticalLayout(lessonTitle, lessonDate, correctionWindowInfo, actions, grid, footer));
        load();
        open();
    }

    private HorizontalLayout statusControls(TeacherAttendanceStudentDto student) {
        Button mark = new Button(statusLabel(student.getStatus()));
        mark.addClassName("studio-attendance-dialog__mark");
        mark.addClassName("studio-attendance-dialog__mark--" + statusKey(student.getStatus()));
        mark.setWidthFull();
        mark.getElement().setAttribute("role", "checkbox");
        mark.getElement().setAttribute("aria-checked", ariaChecked(student.getStatus()));
        mark.getElement().setAttribute("aria-label", I18n.t("edyra.studio.attendance.mark-student",
                studentName(student)));
        mark.getElement().setAttribute("aria-keyshortcuts", "P A L E");
        mark.addClickListener(event -> setStatus(student, nextStatus(student.getStatus())));
        mark.getElement().addEventListener("keydown", event -> {
            String key = event.getEventData().getString("event.key");
            if ("p".equalsIgnoreCase(key)) {
                setStatus(student, IEnumAttendanceStatus.Types.PRESENT);
            } else if ("a".equalsIgnoreCase(key)) {
                setStatus(student, IEnumAttendanceStatus.Types.ABSENT);
            } else if ("l".equalsIgnoreCase(key)) {
                setStatus(student, IEnumAttendanceStatus.Types.LATE);
            } else if ("e".equalsIgnoreCase(key)) {
                setStatus(student, IEnumAttendanceStatus.Types.EXCUSED);
            }
        }).addEventData("event.key");

        Button excused = new Button(I18n.t("edyra.studio.attendance.status.excused"),
                event -> setStatus(student, student.getStatus() == IEnumAttendanceStatus.Types.EXCUSED
                        ? null : IEnumAttendanceStatus.Types.EXCUSED));
        excused.addClassName("studio-attendance-dialog__excused");
        excused.getElement().setAttribute("aria-pressed",
                Boolean.toString(student.getStatus() == IEnumAttendanceStatus.Types.EXCUSED));

        Button clear = new Button("×", event -> setStatus(student, null));
        clear.addClassName("studio-attendance-dialog__clear");
        clear.setEnabled(student.getStatus() != null);
        clear.getElement().setAttribute("aria-label", I18n.t("edyra.studio.attendance.status.unmarked"));

        HorizontalLayout controls = new HorizontalLayout(mark, excused, clear);
        controls.setPadding(false);
        controls.setSpacing(true);
        controls.setAlignItems(FlexComponent.Alignment.CENTER);
        return controls;
    }

    private TimePicker arrivalTimeInput(TeacherAttendanceStudentDto student) {
        boolean late = student.getStatus() == IEnumAttendanceStatus.Types.LATE;
        TimePicker picker = new TimePicker();
        picker.addClassName("studio-attendance-dialog__arrival-time");
        picker.getElement().setAttribute("aria-label", I18n.t(
                "edyra.studio.attendance.arrival-time-for", studentName(student)));
        picker.setStep(Duration.ofMinutes(1));
        picker.setWidthFull();
        picker.setVisible(late);
        if (lessonStart != null && lessonEnd != null && lessonStart.isBefore(lessonEnd)) {
            picker.setMin(lessonStart);
            picker.setMax(lessonEnd);
        }
        if (late && student.getArrivalTime() == null) {
            student.setArrivalTime(defaultArrivalTime());
        }
        picker.setValue(late ? student.getArrivalTime() : null);
        picker.addValueChangeListener(event -> student.setArrivalTime(event.getValue()));
        return picker;
    }

    private TextArea correctionReasonField(TeacherAttendanceStudentDto student) {
        TextArea reason = new TextArea();
        reason.addClassName("studio-attendance-dialog__correction-reason");
        reason.setPlaceholder(I18n.t("edyra.studio.attendance.correction-reason-optional"));
        reason.setMaxLength(500);
        reason.setWidthFull();
        reason.setVisible(isCorrectionEntry(student));
        reason.setValue(correctionReasons.getOrDefault(studentKey(student), ""));
        reason.getElement().setAttribute("aria-label", I18n.t(
                "edyra.studio.attendance.correction-reason-for", studentName(student)));
        reason.addValueChangeListener(event -> correctionReasons.put(studentKey(student), event.getValue()));
        return reason;
    }

    private Button historyButton(TeacherAttendanceStudentDto student) {
        Button history = new Button(I18n.t("edyra.studio.attendance.history"));
        history.addClickListener(event -> showHistory(student));
        history.setEnabled(student.getHistory() != null && !student.getHistory().isEmpty());
        return history;
    }

    private void showHistory(TeacherAttendanceStudentDto student) {
        Dialog historyDialog = new Dialog();
        historyDialog.setHeaderTitle(I18n.t("edyra.studio.attendance.history-title", studentName(student)));
        historyDialog.setWidth("min(48rem, calc(100vw - 2rem))");

        Grid<TeacherAttendanceChangeDto> historyGrid = new Grid<>();
        historyGrid.addColumn(change -> attendanceLabel(change.getFromStatus(), change.getFromArrivalTime())
                        + " → " + attendanceLabel(change.getToStatus(), change.getToArrivalTime()))
                .setHeader(I18n.t("edyra.studio.attendance.history-change"))
                .setFlexGrow(2);
        historyGrid.addColumn(change -> change.getChangedAt() == null
                        ? I18n.t("edyra.studio.attendance.unknown-time")
                        : change.getChangedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
                .setHeader(I18n.t("edyra.studio.attendance.history-changed-at"));
        historyGrid.addColumn(TeacherAttendanceChangeDto::getChangedBy)
                .setHeader(I18n.t("edyra.studio.attendance.history-changed-by"));
        historyGrid.addColumn(change -> Objects.toString(change.getReason(), "—"))
                .setHeader(I18n.t("edyra.studio.attendance.correction-reason"));
        historyGrid.setItems(student.getHistory());
        historyGrid.setHeight("min(45vh, 24rem)");

        Button closeHistory = new Button(I18n.t("edyra.studio.attendance.cancel"),
                event -> historyDialog.close());
        historyDialog.add(new VerticalLayout(historyGrid, closeHistory));
        historyDialog.open();
    }

    private String attendanceLabel(IEnumAttendanceStatus.Types status, LocalTime arrivalTime) {
        String label = status == null
                ? I18n.t("edyra.studio.attendance.status.unmarked") : statusLabel(status);
        return arrivalTime == null ? label : label + " · " + arrivalTime.format(TIME);
    }

    private boolean isCorrectionEntry(TeacherAttendanceStudentDto student) {
        AttendanceSnapshot original = originalAttendance.get(studentKey(student));
        boolean changed = original != null && (!Objects.equals(original.status(), student.getStatus())
                || !Objects.equals(original.arrivalTime(), student.getArrivalTime()));
        boolean outsideWindow = date.isBefore(LocalDate.now().minusDays(correctionWindowDays));
        boolean previouslyRecorded = original != null && original.status() != null;
        return changed && (previouslyRecorded || outsideWindow);
    }

    private static String studentKey(TeacherAttendanceStudentDto student) {
        return Objects.toString(student.getStudentCode(), "");
    }

    private void setStatus(TeacherAttendanceStudentDto student, IEnumAttendanceStatus.Types status) {
        student.setStatus(status);
        student.setArrivalTime(status == IEnumAttendanceStatus.Types.LATE
                ? (student.getArrivalTime() == null ? defaultArrivalTime() : student.getArrivalTime())
                : null);
        grid.getDataProvider().refreshAll();
        updateSummary();
    }

    private static IEnumAttendanceStatus.Types nextStatus(IEnumAttendanceStatus.Types status) {
        if (status == IEnumAttendanceStatus.Types.PRESENT) {
            return IEnumAttendanceStatus.Types.ABSENT;
        }
        if (status == IEnumAttendanceStatus.Types.ABSENT) {
            return IEnumAttendanceStatus.Types.LATE;
        }
        return IEnumAttendanceStatus.Types.PRESENT;
    }

    private static String statusKey(IEnumAttendanceStatus.Types status) {
        return status == null ? "unmarked" : status.name().toLowerCase();
    }

    private static String statusLabel(IEnumAttendanceStatus.Types status) {
        return I18n.t("edyra.studio.attendance.status." + statusKey(status));
    }

    private static String ariaChecked(IEnumAttendanceStatus.Types status) {
        if (status == IEnumAttendanceStatus.Types.PRESENT) {
            return "true";
        }
        if (status == IEnumAttendanceStatus.Types.LATE) {
            return "mixed";
        }
        return "false";
    }

    private LocalTime defaultArrivalTime() {
        LocalTime now = LocalTime.now().withSecond(0).withNano(0);
        if (lessonStart == null || lessonEnd == null || !lessonStart.isBefore(lessonEnd)) {
            return now;
        }
        if (now.isBefore(lessonStart)) {
            return lessonStart;
        }
        return now.isAfter(lessonEnd) ? lessonEnd : now;
    }

    private Span supportFlag(TeacherAttendanceStudentDto student) {
        if (!student.isSupportFlag()) {
            return new Span();
        }
        Span flag = new Span(I18n.t("edyra.studio.attendance.support-flag"));
        flag.addClassName("studio-attendance-dialog__support-flag");
        flag.getElement().setAttribute("title", I18n.t("edyra.studio.attendance.support-flag-tooltip"));
        flag.getElement().setAttribute("aria-label", I18n.t("edyra.studio.attendance.support-flag-tooltip"));
        return flag;
    }

    private String studentName(TeacherAttendanceStudentDto student) {
        return (Objects.toString(student.getFirstName(), "") + " "
                + Objects.toString(student.getLastName(), "")).trim();
    }

    private byte[] downloadStudentImage(Long studentId) {
        try {
            ResponseEntity<Resource> response = studentService.downloadImage(studentId);
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                return null;
            }
            return response.getBody().getContentAsByteArray();
        } catch (Exception exception) {
            log.debug("Could not load student photo for {}", studentId, exception);
            return null;
        }
    }

    private void load() {
        try {
            ResponseEntity<TeacherAttendanceRosterDto> response =
                    attendanceService.getMyLessonAttendance(slotId, date);
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("Pilot did not return the lesson attendance roster");
            }
            students = response.getBody().getStudents() == null ? List.of() : response.getBody().getStudents();
            correctionWindowDays = response.getBody().getCorrectionWindowDays();
            correctionWindowInfo.setText(I18n.t("edyra.studio.attendance.correction-window-info",
                    correctionWindowDays));
            originalAttendance.clear();
            correctionReasons.clear();
            students.forEach(student -> originalAttendance.put(studentKey(student),
                    new AttendanceSnapshot(student.getStatus(), student.getArrivalTime())));
            grid.setItems(students);
            updateSummary();
            if (response.getBody().getMarkedCount() > 0) {
                String savedAt = response.getBody().getSavedAt() == null
                        ? I18n.t("edyra.studio.attendance.unknown-time")
                        : response.getBody().getSavedAt().format(TIME);
                String recordedBy = response.getBody().isSavedByCurrentUser()
                        ? I18n.t("edyra.studio.attendance.you")
                        : Objects.toString(response.getBody().getRecordedBy(),
                                I18n.t("edyra.studio.attendance.unknown-user"));
                summary.setText(I18n.t("edyra.studio.attendance.saved-before",
                        savedAt, recordedBy, response.getBody().getMarkedCount(), students.size()));
            }
        } catch (Exception exception) {
            log.warn("Could not load attendance for slot {} on {}", slotId, date, exception);
            Notification.show(I18n.t("edyra.studio.attendance.load-error"),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            saveButton.setEnabled(false);
        }
    }

    private void markEveryonePresent() {
        students.forEach(student -> {
            student.setStatus(IEnumAttendanceStatus.Types.PRESENT);
            student.setArrivalTime(null);
        });
        grid.getDataProvider().refreshAll();
        updateSummary();
    }

    private void updateSummary() {
        long marked = students.stream().filter(student -> student.getStatus() != null).count();
        summary.setText(I18n.t("edyra.studio.attendance.progress", marked, students.size(),
                students.size() - marked));
    }

    private void confirmAndSave() {
        if (!validateArrivalTimes()) {
            return;
        }
        long unmarked = students.stream().filter(student -> student.getStatus() == null).count();
        if (unmarked == 0) {
            save();
            return;
        }
        ConfirmDialog confirmation = new ConfirmDialog();
        confirmation.setHeader(I18n.t("edyra.studio.attendance.partial-title"));
        confirmation.setText(I18n.t("edyra.studio.attendance.partial-confirm", unmarked));
        confirmation.setConfirmText(I18n.t("edyra.studio.attendance.save"));
        confirmation.setCancelText(I18n.t("edyra.studio.attendance.cancel"));
        confirmation.setCancelable(true);
        confirmation.addConfirmListener(event -> save());
        confirmation.open();
    }

    private boolean validateArrivalTimes() {
        for (TeacherAttendanceStudentDto student : students) {
            if (student.getStatus() != IEnumAttendanceStatus.Types.LATE) {
                continue;
            }
            LocalTime arrivalTime = student.getArrivalTime();
            if (arrivalTime == null) {
                showArrivalError(I18n.t("edyra.studio.attendance.arrival-time-required"));
                return false;
            }
            if (lessonStart == null || lessonEnd == null || !lessonStart.isBefore(lessonEnd)
                    || arrivalTime.isBefore(lessonStart) || arrivalTime.isAfter(lessonEnd)) {
                showArrivalError(I18n.t("edyra.studio.attendance.arrival-time-range-error",
                        Objects.toString(lessonStart, "--:--"), Objects.toString(lessonEnd, "--:--")));
                return false;
            }
        }
        return true;
    }

    private static void showArrivalError(String message) {
        Notification.show(message, 5000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    private void save() {
        saveButton.setEnabled(false);
        try {
            List<TeacherAttendanceEntryDto> entries = students.stream()
                    .map(student -> TeacherAttendanceEntryDto.builder()
                            .studentCode(student.getStudentCode())
                            .status(student.getStatus())
                            .arrivalTime(student.getArrivalTime())
                            .reason(correctionReasons.get(studentKey(student)))
                            .build())
                    .toList();
            ResponseEntity<TeacherAttendanceRosterDto> response = attendanceService.saveMyLessonAttendance(
                    slotId, TeacherAttendanceSaveRequestDto.builder().date(date).entries(entries).build());
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("Pilot did not confirm the attendance save");
            }
            List<TeacherAttendanceCorrectionRequestDto> correctionRequests =
                    response.getBody().getCorrectionRequestsSubmitted();
            String notification = correctionRequests != null && !correctionRequests.isEmpty()
                    ? I18n.t("edyra.studio.attendance.correction-request-sent", correctionRequests.size())
                    : I18n.t("edyra.studio.attendance.saved",
                    response.getBody().getMarkedCount(), students.size());
            Notification.show(notification,
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            close();
        } catch (Exception exception) {
            log.warn("Could not save attendance for slot {} on {}", slotId, date, exception);
            Notification.show(I18n.t("edyra.studio.attendance.save-error"),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            saveButton.setText(I18n.t("edyra.studio.attendance.retry"));
            saveButton.setEnabled(true);
        }
    }

    private record AttendanceSnapshot(IEnumAttendanceStatus.Types status, LocalTime arrivalTime) {
    }

}
