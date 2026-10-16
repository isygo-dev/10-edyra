package eu.isygoit.ui.edyra.pilot.views.academic.student.record;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.student.StudentView;
import eu.isygoit.ui.edyra.pilot.views.academic.student.dialog.StudentAcademicPickers;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.function.Supplier;

/**
 * Full student record ("fiche / dossier"): every datum of the student split in section cards, read-only at first,
 * each with its own Edit button, a back arrow to the student list and a floating button that renders the record as
 * a PDF to print.
 *
 * <p>Opened from the student card with {@code navigate(StudentRecordView.class, studentId)}.
 */
@Slf4j
@RouteScope
@Route(value = StudentRecordView.ROUTE, layout = EdyraPilotMainLayout.class)
@PermitAll
public class StudentRecordView extends Div implements HasUrlParameter<Long>, HasDynamicTitle {

    public static final String ROUTE = "edyra-pilot/student-record";

    private final StudentFacadeServiceApi service;
    private final ParentFacadeServiceApi parentService;
    private final SchoolLevelServiceApi levelService;
    private final SchoolClassServiceApi classService;

    private final Div content = new Div();
    private final Div hero = new Div();
    private final Button printButton;

    private StudentDto student;
    private byte[] photo;

    @Autowired
    public StudentRecordView(StudentFacadeServiceApi service,
                             ParentFacadeServiceApi parentService,
                             SchoolLevelServiceApi levelService,
                             SchoolClassServiceApi classService) {
        this.service = service;
        this.parentService = parentService;
        this.levelService = levelService;
        this.classService = classService;

        addClassName("student-record");
        content.addClassName("student-record__content");
        hero.addClassName("record-hero");

        printButton = new Button(I18n.t("record.print"), VaadinIcon.PRINT.create());
        printButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        printButton.addClassName("record-print-fab");
        printButton.setTooltipText(I18n.t("record.print.tooltip"));
        printButton.setAriaLabel(I18n.t("record.print.tooltip"));
        printButton.addClickListener(e -> openPdf());

        add(content, printButton);
    }

    @Override
    public void setParameter(BeforeEvent event, Long id) {
        student = fetch(id);
        if (student == null) {
            printButton.setVisible(false);
            content.removeAll();
            content.add(backBar(), message(I18n.t("record.load.error")));
            return;
        }
        printButton.setVisible(true);
        photo = fetchPhoto(id);
        render();
    }

    @Override
    public String getPageTitle() {
        return student == null ? I18n.t("record.title")
                : I18n.t("record.pdf.title", StudentRecordModel.fullName(student));
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    private void render() {
        content.removeAll();
        renderHero();

        Div grid = new Div();
        grid.addClassName("record-grid");
        for (String id : StudentRecordModel.SECTION_IDS) {
            grid.add(section(id));
        }
        content.add(backBar(), hero, grid);
    }

    private Component backBar() {
        Button back = new Button(I18n.t("record.back"), VaadinIcon.ARROW_LEFT.create());
        back.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        back.addClassName("record-back");
        back.setTooltipText(I18n.t("record.back"));
        back.addClickListener(e -> UI.getCurrent().navigate(StudentView.class));
        Div bar = new Div(back);
        bar.addClassName("record-topbar");
        return bar;
    }

    private Component message(String text) {
        Span span = new Span(text);
        span.addClassName("record-message");
        return span;
    }

    private void renderHero() {
        hero.removeAll();

        Div photoWrap = new Div();
        photoWrap.addClassName("record-hero__photo-wrap");
        photoWrap.add(photoComponent());
        Button change = new Button(VaadinIcon.CAMERA.create());
        change.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        change.addClassName("record-hero__photo-change");
        change.setTooltipText(I18n.t("student.parents.photo.change"));
        change.setAriaLabel(I18n.t("student.parents.photo.change"));
        change.addClickListener(e -> new ImageCropperDialog(this::uploadPhoto).open());
        photoWrap.add(change);

        H1 name = new H1(StudentRecordModel.fullName(student));
        name.addClassName("record-hero__name");

        Div chips = new Div();
        chips.addClassName("record-hero__chips");
        if (StringUtils.hasText(student.getCode())) {
            Span code = new Span(student.getCode());
            code.addClassNames("status-chip", "status-chip--neutral");
            chips.add(code);
        }
        if (student.getStatus() != null) {
            chips.add(PilotEnumTag.of(student.getStatus(), "student.status"));
        }
        if (student.getGender() != null) {
            chips.add(PilotEnumTag.of(student.getGender(), "student.gender"));
        }
        if (StringUtils.hasText(student.getStudentCategory())) {
            Span category = new Span(StudentAcademicPickers.categoryLabel(student.getStudentCategory()));
            category.addClassNames("status-chip", "status-chip--info");
            chips.add(category);
        }

        Div facts = new Div();
        facts.addClassName("record-hero__facts");
        addFact(facts, VaadinIcon.ENVELOPE, student.getEmail());
        addFact(facts, VaadinIcon.PHONE, student.getPhone());
        addFact(facts, VaadinIcon.CALENDAR, StudentRecordModel.date(student.getEnrollmentDate()));
        if (student.getClasses() != null && !student.getClasses().isEmpty()) {
            addFact(facts, VaadinIcon.GROUP, String.join(", ", student.getClasses().stream()
                    .map(c -> StringUtils.hasText(c.getName()) ? c.getName() : c.getCode())
                    .filter(StringUtils::hasText).toList()));
        }

        Div info = new Div(name, chips, facts);
        info.addClassName("record-hero__info");
        hero.add(photoWrap, info);
    }

    private void addFact(Div facts, VaadinIcon icon, String value) {
        if (!StringUtils.hasText(value)) {
            return;
        }
        Span fact = new Span(icon.create(), new Span(value));
        fact.addClassName("record-hero__fact");
        facts.add(fact);
    }

    private Component photoComponent() {
        if (photo != null && photo.length > 0) {
            byte[] bytes = photo;
            Image image = new Image(new StreamResource("student_" + student.getId() + ".jpg",
                    () -> new ByteArrayInputStream(bytes)), StudentRecordModel.fullName(student));
            image.addClassName("record-hero__photo");
            return image;
        }
        if (StringUtils.hasText(student.getImagePath())) {
            Image image = new Image(student.getImagePath(), StudentRecordModel.fullName(student));
            image.addClassName("record-hero__photo");
            return image;
        }
        Div placeholder = new Div(VaadinIcon.USER.create());
        placeholder.addClassNames("record-hero__photo", "record-hero__photo--empty");
        return placeholder;
    }

    /* ══════════════════════════════════════════════════════════════
     * Sections
     * ══════════════════════════════════════════════════════════════ */

    private RecordSection section(String id) {
        Supplier<StudentDto> target = () -> student;
        Supplier<RecordSection.Editor> editor = switch (id) {
            case StudentRecordModel.IDENTITY -> () -> StudentRecordEditors.identity(target);
            case StudentRecordModel.CONTACT -> () -> StudentRecordEditors.contact(target);
            case StudentRecordModel.ACADEMIC ->
                    () -> StudentRecordEditors.academic(target, levelService, classService);
            case StudentRecordModel.FAMILY -> () -> StudentRecordEditors.family(target, parentService);
            case StudentRecordModel.LEARNING -> () -> StudentRecordEditors.learning(target);
            case StudentRecordModel.NOTES -> () -> StudentRecordEditors.notes(target);
            default -> () -> StudentRecordEditors.documents(target, service);
        };
        return new RecordSection(
                StudentRecordModel.section(student, id),
                // documents are listed with their download buttons by the lead block instead of plain entries
                () -> StudentRecordModel.DOCUMENTS.equals(id)
                        ? List.<StudentRecordModel.Entry>of() : StudentRecordModel.entries(student, id),
                lead(id),
                editor,
                this::save);
    }

    private Supplier<Component> lead(String id) {
        return switch (id) {
            case StudentRecordModel.FAMILY ->
                    () -> StudentRecordFamily.view(StudentRecordFamily.load(student, parentService));
            case StudentRecordModel.DOCUMENTS -> () -> StudentRecordDocuments.view(student, service);
            default -> null;
        };
    }

    /**
     * Applies the editor to the student and persists it. On failure the student is reloaded from the server so the
     * unsaved values do not linger, and the section stays in edit mode.
     */
    private boolean save(RecordSection.Editor editor) {
        if (!editor.apply()) {
            return false;
        }
        try {
            ResponseEntity<StudentDto> response = service.update(student.getId(), student);
            if (response != null && response.getStatusCode().is2xxSuccessful()) {
                StudentDto fresh = fetch(student.getId());
                if (fresh != null) {
                    student = fresh;
                }
                renderHero();
                Notification.show(I18n.t("record.saved"), 3000, Notification.Position.BOTTOM_END);
                return true;
            }
        } catch (Exception ex) {
            log.warn("Failed to update student {}", student.getId(), ex);
        }
        StudentDto fresh = fetch(student.getId());
        if (fresh != null) {
            student = fresh;
        }
        Notification error = Notification.show(I18n.t("record.save.error"), 5000, Notification.Position.BOTTOM_END);
        error.addThemeVariants(NotificationVariant.LUMO_ERROR);
        return false;
    }

    /* ══════════════════════════════════════════════════════════════
     * Photo
     * ══════════════════════════════════════════════════════════════ */

    private void uploadPhoto(MultipartFile file) {
        try {
            ResponseEntity<StudentDto> response = service.uploadImage(student.getId(), file);
            if (response != null && response.getStatusCode().is2xxSuccessful()) {
                photo = fetchPhoto(student.getId());
                if (response.getBody() != null) {
                    student.setImagePath(response.getBody().getImagePath());
                }
                renderHero();
                Notification.show(I18n.t("student.parents.photo.updated"), 3000, Notification.Position.BOTTOM_END);
                return;
            }
        } catch (Exception ex) {
            log.warn("Failed to upload the photo of student {}", student.getId(), ex);
        }
        Notification.show(I18n.t("student.parents.photo.error"), 4000, Notification.Position.BOTTOM_END);
    }

    private byte[] fetchPhoto(Long id) {
        try {
            ResponseEntity<Resource> response = service.downloadImage(id);
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                byte[] bytes = response.getBody().getContentAsByteArray();
                return bytes.length > 0 ? bytes : null;
            }
        } catch (Exception ex) {
            log.warn("Failed to download the photo of student {}", id, ex);
        }
        return null;
    }

    private StudentDto fetch(Long id) {
        if (id == null) {
            return null;
        }
        try {
            ResponseEntity<StudentDto> response = service.findById(id);
            if (response != null && response.getStatusCode().is2xxSuccessful()) {
                return response.getBody();
            }
        } catch (Exception ex) {
            log.warn("Cannot load student {}", id, ex);
        }
        return null;
    }

    /* ══════════════════════════════════════════════════════════════
     * Print
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Absolute URL of this record (scheme, host, port and context path of the current request), encoded in the
     * PDF QR code; a relative path when there is no request to read them from.
     */
    private String recordUrl() {
        String path = "/" + ROUTE + "/" + student.getId();
        try {
            return org.springframework.web.servlet.support.ServletUriComponentsBuilder
                    .fromCurrentContextPath().path(path).toUriString();
        } catch (Exception ex) {
            log.warn("Cannot resolve the application URL for the record QR code", ex);
            return path;
        }
    }

    private void openPdf() {
        try {
            byte[] pdf = StudentRecordPdf.build(student, photo, StudentRecordModel.all(student),
                    StudentRecordFamily.load(student, parentService), recordUrl());
            String code = StringUtils.hasText(student.getCode()) ? student.getCode() : String.valueOf(student.getId());
            StreamResource resource = new StreamResource("student-record-" + code + ".pdf",
                    () -> new ByteArrayInputStream(pdf));
            new PdfViewerDialog(I18n.t("record.pdf.title", StudentRecordModel.fullName(student)), resource, pdf).open();
        } catch (Exception ex) {
            log.error("Failed to build the PDF of student {}", student.getId(), ex);
            Notification error = Notification.show(I18n.t("record.pdf.error"), 5000, Notification.Position.BOTTOM_END);
            error.addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}
