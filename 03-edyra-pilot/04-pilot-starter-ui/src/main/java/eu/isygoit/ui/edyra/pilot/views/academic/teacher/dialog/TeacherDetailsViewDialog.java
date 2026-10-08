package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Read-only teacher and linked staff details, without composing a staff dialog.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class TeacherDetailsViewDialog extends PilotDetailsDialog {

    public TeacherDetailsViewDialog(TeacherDto teacher, TeacherServiceApi teacherService,
                                    StaffFacadeServiceApi staffService) {
        this(resolve(teacher, teacherService, staffService));
    }

    private TeacherDetailsViewDialog(Resolved resolved) {
        super(I18n.t("staff.dialog.details.title",
                resolved.staff == null ? "" : fullName(resolved.staff)));
        setWidth("920px");
        setMaxWidth("95%");
        setResizable(true);
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab("Teacher"), teacherTab(resolved.teacher));
        if (resolved.staff == null) {
            VerticalLayout content = new VerticalLayout(tabs, new Span(I18n.t("teacher.files.no.linked.staff")));
            content.setPadding(false);
            content.setWidthFull();
            add(content);
            return;
        }
        tabs.add(new Tab(I18n.t("staff.tab.identity")), identityTab(resolved.staff));
        tabs.add(new Tab(I18n.t("staff.tab.contact")), contactTab(resolved.staff));
        tabs.add(new Tab(I18n.t("staff.tab.professional")), professionalTab(resolved.staff));
        tabs.add(new Tab(I18n.t("staff.tab.contract")), contractTab(resolved.staff));
        tabs.add(new Tab(I18n.t("staff.tab.teaching")), teachingTab(resolved.staff));
        tabs.add(new Tab(I18n.t("staff.tab.files")), filesTab(resolved.staff, resolved.staffService));
        VerticalLayout content = new VerticalLayout(staffHeader(resolved.staff), tabs);
        content.setPadding(false);
        content.setSpacing(true);
        content.setWidthFull();
        add(content);
    }

    private static Component teacherTab(TeacherDto teacher) {
        FormLayout form = form();
        if (teacher == null) {
            form.add(new Span("Teacher details unavailable"));
            return form;
        }
        form.add(field("teacher.field.code", teacher.getCode()),
                enumField("teacher.field.status", teacher.getStatus(), "teacher.status"),
                field("teacher.field.first.name", teacher.getFirstName()),
                field("teacher.field.last.name", teacher.getLastName()),
                field("teacher.field.email", teacher.getEmail()),
                field("teacher.field.phone", teacher.getPhone()),
                field("teacher.field.staff", teacher.getStaff()),
                field("teacher.field.specialization", teacher.getSpecialization()),
                field("teacher.field.qualifications", join(teacher.getQualifications())),
                field("teacher.field.hire.date", teacher.getHireDate()));
        form.add(field("Created by", teacher.getCreatedBy()),
                field("Created at", teacher.getCreateDate()),
                field("Updated by", teacher.getUpdatedBy()),
                field("Updated at", teacher.getUpdateDate()));
        return form;
    }

    private static Component staffHeader(StaffDto staff) {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-hero-aeb8375");

        Div avatar = new Div();
        avatar.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-avatar-wrap-45ba542");
        if (staff.getImagePath() != null && !staff.getImagePath().isBlank()) {
            Image image = new Image(staff.getImagePath(), "");
            image.setWidth("100%");
            image.setHeight("100%");
            image.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-img-1e5126a");
            avatar.add(image);
        } else {
            Icon placeholder = VaadinIcon.USER.create();
            placeholder.setSize("48px");
            placeholder.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-icon-1a38f4e");
            avatar.add(placeholder);
        }

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-info-abaad5e");
        info.setWidthFull();
        Span name = new Span(fullName(staff));
        name.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-name-a4b1961");
        Span role = staff.getRole() == null ? new Span()
                : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(staff.getRole(), "staff.role");
        Span email = new Span(staff.getEmail() == null ? "" : staff.getEmail());
        email.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-email-c40a8b5");
        info.add(name, role, email);
        header.add(avatar, info);
        header.expand(info);
        return header;
    }

    private static Component identityTab(StaffDto staff) {
        FormLayout form = form();
        form.add(field("staff.field.code", staff.getCode()), field("staff.field.title", staff.getTitle()),
                field("staff.field.firstName", staff.getFirstName()), field("staff.field.lastName", staff.getLastName()),
                enumField("staff.field.gender", staff.getGender(), "staff.gender"),
                field("staff.field.birthDate", staff.getBirthDate()),
                field("staff.field.nationalId", staff.getNationalId()), field("staff.field.email", staff.getEmail()),
                field("staff.field.phone", staff.getPhone()));
        return form;
    }

    private static Component contactTab(StaffDto staff) {
        FormLayout form = form();
        form.add(field("staff.field.address", staff.getAddress()), field("staff.field.city", staff.getCity()),
                field("staff.field.postalCode", staff.getPostalCode()), field("staff.field.country", staff.getCountry()),
                field("staff.field.emergencyContactName", staff.getEmergencyContactName()),
                field("staff.field.emergencyContactPhone", staff.getEmergencyContactPhone()));
        return form;
    }

    private static Component professionalTab(StaffDto staff) {
        FormLayout form = form();
        form.add(enumField("staff.field.role", staff.getRole(), "staff.role"),
                enumField("staff.field.status", staff.getStatus(), "staff.status"),
                field("staff.field.staffCategory", staff.getStaffCategory()), field("staff.field.jobTitle", staff.getJobTitle()),
                field("staff.field.grade", staff.getGrade()), field("staff.field.service", staff.getService()),
                field("staff.field.site", staff.getSite()), field("staff.field.department", staff.getDepartment()),
                field("staff.field.managerId", staff.getManagerId()));
        return form;
    }

    private static Component contractTab(StaffDto staff) {
        FormLayout form = form();
        form.add(field("staff.field.hireDate", staff.getHireDate()),
                field("staff.field.probationEndDate", staff.getProbationEndDate()),
                field("staff.field.contractStartDate", staff.getContractStartDate()),
                field("staff.field.contractEndDate", staff.getContractEndDate()),
                enumField("staff.field.contractType", staff.getContractType(), "staff.contract"),
                enumField("staff.field.workload", staff.getWorkload(), "staff.workload"),
                field("staff.field.weeklyHours", staff.getWeeklyHours()), field("staff.field.fte", staff.getFte()),
                field("staff.field.workSchedule", staff.getWorkSchedule()),
                field("staff.field.remainingLeave", staff.getRemainingLeaveDays()));
        return form;
    }

    private static Component teachingTab(StaffDto staff) {
        FormLayout form = form();
        form.add(field("staff.field.mainSubject", staff.getMainSubject()),
                field("staff.field.secondarySubjects", subjects(staff.getSecondarySubjects())),
                field("staff.field.teachingLevels", levels(staff.getTeachingLevels())),
                enumTagsField("staff.field.languages", staff.getLanguages(), "language"),
                field("staff.field.certifications", join(staff.getCertifications())),
                field("staff.field.skills", join(staff.getSkills())),
                field("staff.field.qualifications", staff.getQualifications()),
                field("staff.field.trainings", join(staff.getTrainings())),
                field("staff.field.notes", staff.getNotes()));
        return form;
    }

    private static Component filesTab(StaffDto staff, StaffFacadeServiceApi service) {
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(true);
        layout.setWidthFull();

        String primaryName = staff.getOriginalFileName();
        if (primaryName != null && !primaryName.isBlank()) {
            OneFilesManager primaryFile = OneFilesManager.create()
                    .readOnly(true)
                    .downloader((fileId, version) -> service.downloadFile(staff.getId(), null))
                    .build();
            primaryFile.setFile(primaryName, staff.getType(), staff.getId());
            layout.add(primaryFile);
        }

        AdditionalFilesManager<?> additionalFiles = AdditionalFilesManager.from(staff.getAdditionalFiles())
                .emptyMessage(I18n.t("staff.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(staff.getId(), fileId, version))
                .build();
        layout.add(additionalFiles);
        return layout;
    }

    private static FormLayout form() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("700px", 2));
        return form;
    }

    private static Span field(String key, Object value) {
        Span field = new Span(I18n.t(key) + ": " + (value == null ? "" : value));
        field.setWidthFull();
        return field;
    }

    private static Component enumField(String key, Enum<?> value, String translationPrefix) {
        HorizontalLayout field = new HorizontalLayout(
                new Span(I18n.t(key) + ":"),
                value == null ? new Span("—")
                        : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(value, translationPrefix));
        field.setWidthFull();
        field.setAlignItems(FlexComponent.Alignment.CENTER);
        field.setSpacing(true);
        return field;
    }

    private static Component enumTagsField(
            String key,
            List<? extends Enum<?>> values,
            String translationPrefix) {
        HorizontalLayout field = new HorizontalLayout();
        field.setWidthFull();
        field.setAlignItems(FlexComponent.Alignment.CENTER);
        field.setSpacing(true);
        field.add(new Span(I18n.t(key) + ":"));
        if (values != null) {
            values.stream()
                    .map(value -> eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                            value, translationPrefix))
                    .forEach(field::add);
        }
        return field;
    }

    private static String subjects(List<SubjectDto> values) {
        return values == null ? "" : values.stream().map(SubjectDto::getCode).collect(Collectors.joining(", "));
    }

    private static String levels(List<SchoolLevelDto> values) {
        return values == null ? "" : values.stream().map(SchoolLevelDto::getCode).collect(Collectors.joining(", "));
    }

    private static String join(List<String> values) {
        return values == null ? "" : String.join(", ", values);
    }

    private static Resolved resolve(TeacherDto teacher, TeacherServiceApi teacherService,
                                    StaffFacadeServiceApi staffService) {
        TeacherDto resolvedTeacher = teacher;
        if (teacher != null && (teacher.getStaffRef() == null || teacher.getStaffRef().getId() == null)
                && teacher.getId() != null && teacherService != null) {
            try {
                var response = teacherService.findById(teacher.getId());
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) resolvedTeacher = response.getBody();
            } catch (Exception ex) {
                log.warn("Failed to reload teacher {}", teacher.getId(), ex);
            }
        }
        StaffDto staff = resolvedTeacher == null ? null : resolvedTeacher.getStaffRef();
        if (staff != null && staff.getId() != null && staffService != null) {
            try {
                var response = staffService.findById(staff.getId());
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) staff = response.getBody();
            } catch (Exception ex) {
                log.warn("Failed to reload staff {}", staff.getId(), ex);
            }
        }
        return new Resolved(resolvedTeacher, staff, staffService);
    }

    private static String fullName(StaffDto staff) {
        return ((staff.getFirstName() == null ? "" : staff.getFirstName()) + " "
                + (staff.getLastName() == null ? "" : staff.getLastName())).trim();
    }

    private record Resolved(TeacherDto teacher, StaffDto staff, StaffFacadeServiceApi staffService) {
    }
}
