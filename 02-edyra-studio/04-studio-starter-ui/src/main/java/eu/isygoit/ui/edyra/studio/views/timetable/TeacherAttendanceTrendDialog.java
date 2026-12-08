package eu.isygoit.ui.edyra.studio.views.timetable;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.dialog.NoActionDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.dto.data.RepeatedAttendanceAlertDto;
import eu.isygoit.dto.data.TeacherAttendanceFollowUpCreateDto;
import eu.isygoit.dto.data.TeacherAttendanceTrendDto;
import eu.isygoit.dto.data.TeacherStudentAttendanceTrendDto;
import eu.isygoit.dto.data.TeacherSubjectAttendanceTrendDto;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
public final class TeacherAttendanceTrendDialog extends NoActionDialog {

    private final TeacherAttendanceServiceApi attendanceService;
    private final String classCode;
    private final String className;
    private final DatePicker from = new DatePicker();
    private final DatePicker to = new DatePicker();
    private final Span metadata = new Span();
    private final Span thresholdNote = new Span();
    private final Grid<TeacherStudentAttendanceTrendDto> students = new Grid<>();
    private final Grid<SubjectRow> subjects = new Grid<>();
    private final Grid<RepeatedAttendanceAlertDto> alerts = new Grid<>();
    private final Anchor export = new Anchor();
    private TeacherAttendanceTrendDto current;

    public TeacherAttendanceTrendDialog(TeacherAttendanceServiceApi attendanceService, String classCode,
                                 String className, LocalDate selectedDate) {
        super(I18n.t("edyra.studio.attendance.trends.title", Objects.toString(className, classCode)));
        this.attendanceService = attendanceService;
        this.classCode = classCode;
        this.className = className;
        LocalDate end = selectedDate == null ? LocalDate.now() : selectedDate;
        from.setLabel(I18n.t("edyra.studio.attendance.trends.from"));
        from.setValue(end.minusDays(29));
        to.setLabel(I18n.t("edyra.studio.attendance.trends.to"));
        to.setValue(end);
        setWidth("min(76rem, calc(100vw - 2rem))");

        Button search = new Button(I18n.t("edyra.studio.attendance.trends.search"), event -> load());
        Button exportButton = new Button(I18n.t("edyra.studio.attendance.trends.export"));
        exportButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        export.add(exportButton);
        export.getElement().setAttribute("download", true);
        export.setVisible(false);

        students.addColumn(student -> String.join(" ",
                        List.of(Objects.toString(student.getFirstName(), ""),
                                Objects.toString(student.getLastName(), "")).stream()
                                .filter(StringUtils::hasText).toList()))
                .setHeader(I18n.t("edyra.studio.attendance.student")).setFlexGrow(2);
        students.addColumn(TeacherStudentAttendanceTrendDto::getStudentCode)
                .setHeader(I18n.t("edyra.studio.attendance.trends.student-code"));
        students.addColumn(TeacherStudentAttendanceTrendDto::getAbsenceCount)
                .setHeader(I18n.t("edyra.studio.attendance.trends.absences"));
        students.addColumn(TeacherStudentAttendanceTrendDto::getLateCount)
                .setHeader(I18n.t("edyra.studio.attendance.trends.lates"));
        students.addColumn(TeacherStudentAttendanceTrendDto::getExcusedCount)
                .setHeader(I18n.t("edyra.studio.attendance.trends.excused"));
        students.setHeight("15rem");

        subjects.addColumn(SubjectRow::studentCode)
                .setHeader(I18n.t("edyra.studio.attendance.trends.student-code"));
        subjects.addColumn(SubjectRow::subjectName)
                .setHeader(I18n.t("edyra.studio.attendance.trends.subject"));
        subjects.addColumn(SubjectRow::absenceCount)
                .setHeader(I18n.t("edyra.studio.attendance.trends.absences"));
        subjects.addColumn(SubjectRow::lateCount)
                .setHeader(I18n.t("edyra.studio.attendance.trends.lates"));
        subjects.addColumn(SubjectRow::excusedCount)
                .setHeader(I18n.t("edyra.studio.attendance.trends.excused"));
        subjects.setHeight("13rem");

        alerts.addColumn(RepeatedAttendanceAlertDto::getStudentCode)
                .setHeader(I18n.t("edyra.studio.attendance.trends.student-code"));
        alerts.addColumn(alert -> statusLabel(alert.getAttendanceStatus()))
                .setHeader(I18n.t("edyra.studio.attendance.status"));
        alerts.addColumn(RepeatedAttendanceAlertDto::getOccurrenceCount)
                .setHeader(I18n.t("edyra.studio.attendance.trends.occurrences"));
        alerts.addColumn(alert -> LocaleDateFormat.format(alert.getPeriodStart())
                        + " – " + LocaleDateFormat.format(alert.getPeriodEnd()))
                .setHeader(I18n.t("edyra.studio.attendance.trends.period"));
        alerts.addComponentColumn(this::referButton)
                .setHeader(I18n.t("edyra.studio.attendance.trends.referral"));
        alerts.setHeight("12rem");
        thresholdNote.addClassName("studio-attendance-trends__threshold-note");

        VerticalLayout content = new VerticalLayout(
                new HorizontalLayout(from, to, search, export),
                metadata,
                new Span(I18n.t("edyra.studio.attendance.trends.separate-statuses")),
                section(I18n.t("edyra.studio.attendance.trends.by-student"), students),
                section(I18n.t("edyra.studio.attendance.trends.by-subject"), subjects),
                section(I18n.t("edyra.studio.attendance.trends.repeated-alerts"), thresholdNote, alerts));
        content.setPadding(false);
        content.setSpacing(true);
        add(content);
        load();
        open();
    }

    private VerticalLayout section(String title, com.vaadin.flow.component.Component... components) {
        Span heading = new Span(title);
        heading.addClassName("studio-attendance-trends__section-title");
        VerticalLayout section = new VerticalLayout(heading);
        section.setPadding(false);
        section.setSpacing(false);
        section.add(components);
        return section;
    }

    private void load() {
        if (from.getValue() == null || to.getValue() == null || to.getValue().isBefore(from.getValue())) {
            notify(I18n.t("edyra.studio.attendance.trends.invalid-period"), true);
            return;
        }
        try {
            ResponseEntity<TeacherAttendanceTrendDto> response =
                    attendanceService.getMyClassAttendanceTrends(classCode, from.getValue(), to.getValue());
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                notify(I18n.t("edyra.studio.attendance.trends.load-failed"), true);
                return;
            }
            current = response.getBody();
            students.setItems(current.getStudents() == null ? List.of() : current.getStudents());
            List<SubjectRow> subjectRows = new ArrayList<>();
            for (TeacherStudentAttendanceTrendDto student : students.getListDataView().getItems().toList()) {
                if (student.getSubjects() == null) {
                    continue;
                }
                for (TeacherSubjectAttendanceTrendDto subject : student.getSubjects()) {
                    subjectRows.add(new SubjectRow(student.getStudentCode(),
                            StringUtils.hasText(subject.getSubjectName())
                                    ? subject.getSubjectName() : I18n.t("edyra.studio.attendance.trends.unassigned"),
                            subject.getAbsenceCount(), subject.getLateCount(), subject.getExcusedCount()));
                }
            }
            subjects.setItems(subjectRows);
            List<RepeatedAttendanceAlertDto> repeated = current.getRepeatedAlerts() == null
                    ? List.of() : current.getRepeatedAlerts();
            alerts.setItems(repeated);
            thresholdNote.setText(repeated.isEmpty() ? I18n.t(
                    "edyra.studio.attendance.trends.no-repeated-alerts") : I18n.t(
                    "edyra.studio.attendance.trends.threshold-note"));
            metadata.setText(I18n.t("edyra.studio.attendance.trends.metadata",
                    LocaleDateFormat.format(current.getPeriodStart()),
                    LocaleDateFormat.format(current.getPeriodEnd()),
                    I18n.t("edyra.studio.attendance.trends.source-pilot"),
                    Objects.toString(current.getGeneratedAt(), "")));
            updateExport();
        } catch (RuntimeException exception) {
            log.error("Unable to load Pilot attendance trends for class {}", classCode, exception);
            notify(I18n.t("edyra.studio.attendance.trends.load-failed"), true);
        }
    }

    private Button referButton(RepeatedAttendanceAlertDto alert) {
        Button refer = new Button(I18n.t("edyra.studio.attendance.trends.refer"));
        refer.addClickListener(event -> openReferral(alert));
        return refer;
    }

    private void openReferral(RepeatedAttendanceAlertDto alert) {
        new ReferralDialog(alert).open();
    }

    /**
     * Refers a repeated absence / lateness pattern to a responsible person.
     */
    private final class ReferralDialog extends BaseActionDialog {

        private final RepeatedAttendanceAlertDto alert;
        private final TextField responsible = new TextField(I18n.t("edyra.studio.attendance.trends.responsible"));
        private final DatePicker dueDate = new DatePicker(I18n.t("edyra.studio.attendance.trends.due-date"));

        private ReferralDialog(RepeatedAttendanceAlertDto alert) {
            super(I18n.t("edyra.studio.attendance.trends.refer-title", alert.getStudentCode()));
            this.alert = alert;
            setOkButtonText(I18n.t("edyra.studio.attendance.trends.refer"));
            responsible.setRequired(true);
            responsible.setWidthFull();
            dueDate.setValue(LocalDate.now().plusDays(7));
            dueDate.setWidthFull();
            addContent(responsible, dueDate);
        }

        @Override
        protected boolean onOk() {
            if (!StringUtils.hasText(responsible.getValue()) || dueDate.getValue() == null) {
                append(I18n.t("edyra.studio.attendance.trends.referral-fields-required"));
                return false;
            }
            try {
                TeacherAttendanceFollowUpCreateDto request = TeacherAttendanceFollowUpCreateDto.builder()
                        .studentCode(alert.getStudentCode())
                        .attendanceStatus(alert.getAttendanceStatus())
                        .periodStart(from.getValue())
                        .periodEnd(to.getValue())
                        .responsible(responsible.getValue())
                        .dueDate(dueDate.getValue())
                        .build();
                ResponseEntity<?> response = attendanceService.createMyClassAttendanceFollowUp(classCode, request);
                if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                    append(I18n.t("edyra.studio.attendance.trends.referral-failed"));
                    return false;
                }
                append(I18n.t("edyra.studio.attendance.trends.referral-created"));
                return true;
            } catch (RuntimeException exception) {
                log.error("Unable to refer repeated attendance for student {} in class {}",
                        alert.getStudentCode(), classCode, exception);
                append(I18n.t("edyra.studio.attendance.trends.referral-failed"));
                return false;
            }
        }
    }

    private void updateExport() {
        String fileName = "attendance-trends-" + classCode + "-" + from.getValue() + "-" + to.getValue() + ".csv";
        export.setHref(new StreamResource(fileName, () ->
                new ByteArrayInputStream(csv().getBytes(StandardCharsets.UTF_8))));
        export.setVisible(true);
    }

    private String csv() {
        StringBuilder csv = new StringBuilder();
        csv.append(escape(I18n.t("edyra.studio.attendance.trends.period"))).append(',')
                .append(escape(from.getValue().toString())).append(',')
                .append(escape(to.getValue().toString())).append("\r\n");
        csv.append(escape(I18n.t("edyra.studio.attendance.trends.source"))).append(',')
                .append(escape(I18n.t("edyra.studio.attendance.trends.source-pilot"))).append("\r\n");
        csv.append(escape(I18n.t("edyra.studio.attendance.trends.generated-at"))).append(',')
                .append(escape(Objects.toString(current.getGeneratedAt(), ""))).append("\r\n\r\n");
        csv.append(escape(I18n.t("edyra.studio.attendance.trends.record-type"))).append(',')
                .append(escape(I18n.t("edyra.studio.attendance.trends.student-code"))).append(',')
                .append(escape(I18n.t("edyra.studio.attendance.trends.student-name"))).append(',')
                .append(escape(I18n.t("edyra.studio.attendance.trends.subject-code"))).append(',')
                .append(escape(I18n.t("edyra.studio.attendance.trends.subject"))).append(',')
                .append(escape(I18n.t("edyra.studio.attendance.trends.absences"))).append(',')
                .append(escape(I18n.t("edyra.studio.attendance.trends.lates"))).append(',')
                .append(escape(I18n.t("edyra.studio.attendance.trends.excused"))).append("\r\n");
        for (TeacherStudentAttendanceTrendDto student : current.getStudents()) {
            String name = String.join(" ", List.of(Objects.toString(student.getFirstName(), ""),
                            Objects.toString(student.getLastName(), "")).stream()
                    .filter(StringUtils::hasText).toList());
            csv.append(escape(I18n.t("edyra.studio.attendance.trends.student-record"))).append(',')
                    .append(escape(student.getStudentCode())).append(',')
                    .append(escape(name)).append(",,,")
                    .append(student.getAbsenceCount()).append(',')
                    .append(student.getLateCount()).append(',')
                    .append(student.getExcusedCount()).append("\r\n");
            if (student.getSubjects() == null) {
                continue;
            }
            for (TeacherSubjectAttendanceTrendDto subject : student.getSubjects()) {
                csv.append(escape(I18n.t("edyra.studio.attendance.trends.subject-record"))).append(',')
                        .append(escape(student.getStudentCode())).append(',')
                        .append(escape(name)).append(',')
                        .append(escape(subject.getSubjectCode())).append(',')
                        .append(escape(StringUtils.hasText(subject.getSubjectName())
                                ? subject.getSubjectName() : I18n.t("edyra.studio.attendance.trends.unassigned")))
                        .append(',').append(subject.getAbsenceCount()).append(',')
                        .append(subject.getLateCount()).append(',')
                        .append(subject.getExcusedCount()).append("\r\n");
            }
        }
        return csv.toString();
    }

    private static String escape(String value) {
        String safe = Objects.toString(value, "");
        int firstNonWhitespace = 0;
        while (firstNonWhitespace < safe.length() && Character.isWhitespace(safe.charAt(firstNonWhitespace))) {
            firstNonWhitespace++;
        }
        if (firstNonWhitespace < safe.length() && "=+-@".indexOf(safe.charAt(firstNonWhitespace)) >= 0) {
            safe = "'" + safe;
        }
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    private static String statusLabel(IEnumAttendanceStatus.Types status) {
        if (status == IEnumAttendanceStatus.Types.ABSENT) {
            return I18n.t("edyra.studio.attendance.status.absent");
        }
        if (status == IEnumAttendanceStatus.Types.LATE) {
            return I18n.t("edyra.studio.attendance.status.late");
        }
        return I18n.t("edyra.studio.attendance.status.excused");
    }

    private static void notify(String message, boolean error) {
        Notification notification = Notification.show(message);
        if (error) {
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private record SubjectRow(String studentCode, String subjectName, int absenceCount,
                              int lateCount, int excusedCount) {
    }

    private static final class LocaleDateFormat {
        private static String format(LocalDate date) {
            return date == null ? "" : date.toString();
        }
    }
}
