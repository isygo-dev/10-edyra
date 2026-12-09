package eu.isygoit.ui.edyra.studio.views.students.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.shared.Registration;
import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.TeacherAttendanceTrendDto;
import eu.isygoit.dto.data.TeacherGuardianContactDto;
import eu.isygoit.dto.data.TeacherStudentAttendanceTrendDto;
import eu.isygoit.dto.data.TeacherStudentFileDto;
import eu.isygoit.dto.data.TeacherSubjectAttendanceTrendDto;
import eu.isygoit.edyra.feign.pilot.StudentFacadeFeignService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.students.StudentImageSupport;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
public class TeacherStudentFileDialog extends DetailsViewDialog {

    private final TeacherScheduleServiceApi scheduleService;
    private final TeacherAttendanceServiceApi attendanceService;
    private final StudentFacadeFeignService studentService;
    private final String classCode;
    private final String studentCode;
    private final DatePicker periodFrom = new DatePicker();
    private final DatePicker periodTo = new DatePicker();
    private final Div studentHeader = new Div();
    private Image studentPhoto;
    private Span studentPhotoPlaceholder;
    private final Div tabContent = new Div();
    private final Span freshness = new Span();
    private final Tab overviewTab = new Tab(I18n.t("edyra.studio.student-file.overview"));
    private final Tab attendanceTab = new Tab(I18n.t("edyra.studio.student-file.attendance"));
    private final Tab guardiansTab = new Tab(I18n.t("edyra.studio.student-file.guardians"));
    private final Tabs tabs = new Tabs(overviewTab, attendanceTab, guardiansTab);
    private final HorizontalLayout attendanceControls;
    private final Registration selectionRegistration;
    private TeacherStudentFileDto studentFile;
    private boolean notAvailable;
    private boolean studentPhotoLoadStarted;

    public TeacherStudentFileDialog(TeacherScheduleServiceApi scheduleService,
                                    TeacherAttendanceServiceApi attendanceService,
                                    String classCode, String studentCode,
                                    StudentFacadeFeignService studentService) {
        super(I18n.t("edyra.studio.student-file.title"));
        this.scheduleService = scheduleService;
        this.attendanceService = attendanceService;
        this.studentService = studentService;
        this.classCode = classCode;
        this.studentCode = studentCode;

        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_L);
        studentHeader.addClassName("studio-student-file__header");
        tabContent.setWidthFull();
        freshness.addClassName("studio-class-sheet__source");

        periodFrom.setLabel(I18n.t("edyra.studio.student-file.period-from"));
        periodFrom.setValue(LocalDate.now().minusDays(29));
        periodTo.setLabel(I18n.t("edyra.studio.student-file.period-to"));
        periodTo.setValue(LocalDate.now());
        Button refresh = new Button(I18n.t("edyra.studio.student-file.refresh"),
                event -> renderSelectedTab());
        attendanceControls = new HorizontalLayout(periodFrom, periodTo, refresh);
        attendanceControls.setAlignItems(FlexComponent.Alignment.END);
        attendanceControls.setVisible(false);

        selectionRegistration = tabs.addSelectedChangeListener(event -> renderSelectedTab());
        tabs.setSelectedTab(overviewTab);
        add(studentHeader, tabs, attendanceControls, freshness, tabContent);
        addDetachListener(event -> selectionRegistration.remove());
        addAttachListener(event -> loadStudentPhoto(event.getUI()));
        loadStudentFile();
    }

    private void loadStudentFile() {
        try {
            ResponseEntity<TeacherStudentFileDto> response =
                    scheduleService.getMyStudentFile(classCode, studentCode);
            if (response != null && response.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                renderNotAvailable();
                return;
            }
            if (response == null || !response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null) {
                notifyError(I18n.t("edyra.studio.student-file.load-failed"));
                return;
            }
            studentFile = response.getBody();
            renderStudentHeader();
            renderSelectedTab();
        } catch (FeignException.NotFound exception) {
            renderNotAvailable();
        } catch (RuntimeException exception) {
            log.error("Unable to load teacher student file for class {}", classCode, exception);
            notifyError(I18n.t("edyra.studio.student-file.load-failed"));
        }
    }

    private void renderStudentHeader() {
        studentHeader.removeAll();
        studentPhoto = new Image();
        studentPhoto.setAlt(fullName(studentFile));
        studentPhoto.addClassName("studio-student-file__photo");
        studentPhoto.setVisible(StringUtils.hasText(studentFile.getImagePath()));
        if (StringUtils.hasText(studentFile.getImagePath())) {
            studentPhoto.setSrc(studentFile.getImagePath());
        }
        studentPhotoPlaceholder = new Span(initials(fullName(studentFile)));
        studentPhotoPlaceholder.addClassName("studio-student-file__photo-placeholder");
        studentPhotoPlaceholder.setVisible(!StringUtils.hasText(studentFile.getImagePath()));
        studentHeader.add(studentPhoto, studentPhotoPlaceholder);
        H2 name = new H2(fullName(studentFile));
        name.addClassName("studio-student-file__name");
        Div identity = new Div(name, new Span(studentFile.getStudentCode()));
        Div classes = new Div();
        classes.addClassName("studio-student-file__classes");
        if (studentFile.getClasses() != null) {
            studentFile.getClasses().forEach(schoolClass ->
                    classes.add(new Span(Objects.toString(schoolClass.getName(), schoolClass.getCode()))));
        }
        studentHeader.add(identity, classes);
    }

    private void loadStudentPhoto(UI ui) {
        if (studentPhotoLoadStarted || studentFile == null) {
            return;
        }
        studentPhotoLoadStarted = true;
        ContextAwareAsync.supplyAsync(() -> {
            try {
                return StudentImageSupport.download(studentService, studentCode);
            } catch (IOException failure) {
                throw new UncheckedIOException(failure);
            }
        }).whenComplete((bytes, failure) -> ui.access(() -> {
            if (failure != null) {
                log.warn("Unable to load image for student {}", studentCode, failure);
                return;
            }
            if (!isAttached() || bytes == null || studentPhoto == null) {
                return;
            }
            studentPhoto.setSrc(new StreamResource("student-photo-" + studentCode,
                    () -> new ByteArrayInputStream(bytes)));
            studentPhoto.setVisible(true);
            studentPhotoPlaceholder.setVisible(false);
        }));
    }

    private void renderSelectedTab() {
        tabContent.removeAll();
        attendanceControls.setVisible(tabs.getSelectedTab() == attendanceTab);
        if (notAvailable) {
            freshness.setText("");
            tabContent.add(new Span(I18n.t("edyra.studio.student-file.not-available")));
            return;
        }
        if (studentFile == null) {
            return;
        }
        if (tabs.getSelectedTab() == attendanceTab) {
            renderAttendance();
        } else if (tabs.getSelectedTab() == guardiansTab) {
            renderGuardians();
        } else {
            renderOverview();
        }
    }

    private void renderOverview() {
        Span accommodation = new Span(I18n.t(studentFile.isTeacherAccommodationsFlag()
                ? "edyra.studio.student-file.accommodations-flagged"
                : "edyra.studio.student-file.accommodations-none"));
        accommodation.addClassName(studentFile.isTeacherAccommodationsFlag()
                ? "studio-student-file__flag" : "studio-student-file__status");
        tabContent.add(accommodation);
        freshness.setText(sourceWithFreshness(
                "edyra.studio.student-file.source-pilot-profile",
                "edyra.studio.student-file.source-pilot-profile-updated", studentFile.getGeneratedAt()));
    }

    private void renderGuardians() {
        List<TeacherGuardianContactDto> guardians = studentFile.getGuardians() == null
                ? List.of() : studentFile.getGuardians();
        if (guardians.isEmpty()) {
            tabContent.add(new Span(I18n.t("edyra.studio.student-file.no-guardians")));
        } else {
            VerticalLayout contacts = new VerticalLayout();
            contacts.setPadding(false);
            contacts.setSpacing(true);
            for (TeacherGuardianContactDto guardian : guardians) {
                VerticalLayout contact = new VerticalLayout();
                contact.setPadding(false);
                contact.setSpacing(false);
                contact.add(new Span(Objects.toString(guardian.getName(), "")),
                        new Span(relationshipLabel(guardian.getRelationship())));
                if (guardian.isPrimaryContact()) {
                    contact.add(new Span(I18n.t("edyra.studio.student-file.primary-contact")));
                }
                if (guardian.isEmergencyContact()) {
                    contact.add(new Span(I18n.t("edyra.studio.student-file.emergency-contact")));
                }
                if (StringUtils.hasText(guardian.getEmail())) {
                    contact.add(new Anchor("mailto:" + guardian.getEmail(), guardian.getEmail()));
                }
                if (StringUtils.hasText(guardian.getPhone())) {
                    contact.add(new Anchor("tel:" + guardian.getPhone(), guardian.getPhone()));
                }
                if (StringUtils.hasText(guardian.getAlternatePhone())) {
                    contact.add(new Anchor("tel:" + guardian.getAlternatePhone(),
                            guardian.getAlternatePhone()));
                }
                contacts.add(contact);
            }
            tabContent.add(contacts);
        }
        freshness.setText(sourceWithFreshness(
                "edyra.studio.student-file.source-pilot-profile",
                "edyra.studio.student-file.source-pilot-profile-updated", studentFile.getGeneratedAt()));
    }

    private void renderAttendance() {
        if (periodFrom.getValue() == null || periodTo.getValue() == null
                || periodTo.getValue().isBefore(periodFrom.getValue())) {
            notifyError(I18n.t("edyra.studio.student-file.invalid-period"));
            return;
        }
        try {
            ResponseEntity<TeacherAttendanceTrendDto> response =
                    attendanceService.getMyStudentAttendanceTrends(
                            classCode, studentCode, periodFrom.getValue(), periodTo.getValue());
            if (response == null || !response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null) {
                notifyError(I18n.t("edyra.studio.student-file.load-failed"));
                return;
            }
            TeacherAttendanceTrendDto trends = response.getBody();
            TeacherStudentAttendanceTrendDto student = trends.getStudents() == null
                    ? null : trends.getStudents().stream()
                    .filter(item -> Objects.equals(item.getStudentCode(), studentCode))
                    .findFirst().orElse(null);
            if (student == null) {
                tabContent.add(new Span(I18n.t("edyra.studio.student-file.no-attendance")));
            } else {
                tabContent.add(new Span(I18n.t("edyra.studio.student-file.attendance-summary",
                        student.getPresentCount(), student.getAbsenceCount(),
                        student.getLateCount(), student.getExcusedCount())));
                List<TeacherSubjectAttendanceTrendDto> subjects = student.getSubjects() == null
                        ? List.of() : student.getSubjects();
                if (student.getPresentCount() + student.getAbsenceCount()
                        + student.getLateCount() + student.getExcusedCount() == 0) {
                    tabContent.add(new Span(I18n.t("edyra.studio.student-file.no-attendance")));
                } else {
                    Grid<TeacherSubjectAttendanceTrendDto> subjectGrid = new Grid<>();
                    subjectGrid.addColumn(item -> Objects.toString(item.getSubjectName(), item.getSubjectCode()))
                            .setHeader(I18n.t("edyra.studio.student-file.subject"));
                    subjectGrid.addColumn(TeacherSubjectAttendanceTrendDto::getPresentCount)
                            .setHeader(I18n.t("edyra.studio.attendance.trends.present"));
                    subjectGrid.addColumn(TeacherSubjectAttendanceTrendDto::getAbsenceCount)
                            .setHeader(I18n.t("edyra.studio.attendance.trends.absences"));
                    subjectGrid.addColumn(TeacherSubjectAttendanceTrendDto::getLateCount)
                            .setHeader(I18n.t("edyra.studio.attendance.trends.lates"));
                    subjectGrid.addColumn(TeacherSubjectAttendanceTrendDto::getExcusedCount)
                            .setHeader(I18n.t("edyra.studio.attendance.trends.excused"));
                    subjectGrid.setItems(subjects);
                    subjectGrid.setHeight("min(30vh, 18rem)");
                    tabContent.add(subjectGrid);
                }
            }
            freshness.setText(sourceWithFreshness(
                    "edyra.studio.student-file.source-pilot-attendance",
                    "edyra.studio.student-file.source-pilot-attendance-updated", trends.getGeneratedAt()));
        } catch (FeignException.NotFound exception) {
            renderNotAvailable();
        } catch (RuntimeException exception) {
            log.error("Unable to load teacher attendance for class {}", classCode, exception);
            notifyError(I18n.t("edyra.studio.student-file.load-failed"));
        }
    }

    private void renderNotAvailable() {
        notAvailable = true;
        studentFile = null;
        studentHeader.removeAll();
        renderSelectedTab();
    }

    private static String relationshipLabel(String relationship) {
        String key = "edyra.studio.student-file.relationship."
                + (Objects.toString(relationship, "").toLowerCase(java.util.Locale.ROOT));
        return I18n.t(key);
    }

    private static String fullName(TeacherStudentFileDto student) {
        return String.join(" ", List.of(Objects.toString(student.getFirstName(), ""),
                        Objects.toString(student.getLastName(), "")).stream()
                .filter(StringUtils::hasText).toList());
    }

    private static String initials(String fullName) {
        return List.of(fullName.split("\\s+")).stream()
                .filter(StringUtils::hasText)
                .limit(2)
                .map(name -> name.substring(0, 1).toUpperCase(java.util.Locale.ROOT))
                .reduce("", String::concat);
    }

    private static String sourceWithFreshness(String sourceKey, String updatedKey, LocalDateTime generatedAt) {
        return generatedAt == null ? I18n.t(sourceKey) : I18n.t(updatedKey, generatedAt.toString());
    }

    private static void notifyError(String message) {
        Notification notification = Notification.show(message);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
