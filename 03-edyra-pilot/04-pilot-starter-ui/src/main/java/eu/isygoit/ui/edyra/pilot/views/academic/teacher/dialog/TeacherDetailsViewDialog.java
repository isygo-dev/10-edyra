package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import eu.isygoit.ui.common.files.OneFilesManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Read-only details dialog for {@link TeacherDto}.
 * <p>All file content (profile photo, primary document, additional files) is
 * sourced from the linked {@link StaffDto} through {@link StaffFacadeServiceApi}.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class TeacherDetailsViewDialog extends DetailsViewDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final TeacherDto dto;
    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;

    public TeacherDetailsViewDialog(TeacherDto dto,
                                    TeacherServiceApi service,
                                    StaffFacadeServiceApi staffService) {
        super(I18n.t("teacher.dialog.details.title",
                dto.getFirstName() + " " + dto.getLastName()));
        this.service = service;
        this.staffService = staffService;
        this.dto = reloadFullIfNeeded(dto, service, staffService);

        setWidth("860px");
        setMaxWidth("95%");
        setResizable(true);
        buildContent();
    }

    /* ══════════════════════════════════════════════════════════════
     * Reload — pull the full Staff so we can render its files / image
     * ══════════════════════════════════════════════════════════════ */

    private static TeacherDto reloadFullIfNeeded(TeacherDto dto,
                                                 TeacherServiceApi service,
                                                 StaffFacadeServiceApi staffService) {
        if (dto == null || dto.getId() == null || service == null) return dto;

        // 1. Reload teacher if the given instance looks partial
        TeacherDto loaded = dto;
        boolean teacherPartial = dto.getStaffRef() == null
                || dto.getStaffRef().getId() == null;
        if (teacherPartial) {
            try {
                var resp = service.findById(dto.getId());
                if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                    loaded = resp.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full teacher {}", dto.getId(), ex);
            }
        }

        // 2. Reload staff if the linked staff is partial (no files / no image)
        StaffDto staff = loaded.getStaffRef();
        if (staff != null && staff.getId() != null && staffService != null) {
            boolean staffPartial = (staff.getAdditionalFiles() == null
                    || staff.getAdditionalFiles().isEmpty())
                    && (staff.getImagePath() == null || staff.getImagePath().isBlank());
            if (staffPartial) {
                try {
                    var resp = staffService.findById(staff.getId());
                    if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                        loaded.setStaffRef(resp.getBody());
                    }
                } catch (Exception ex) {
                    log.warn("Failed to reload full staff {}", staff.getId(), ex);
                }
            }
        }
        return loaded;
    }

    /* ══════════════════════════════════════════════════════════════
     * Content
     * ══════════════════════════════════════════════════════════════ */

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();
        content.getStyle().set("gap", "18px");

        content.add(buildHeroSection());
        content.add(createSection(I18n.t("teacher.dialog.details.section.identity"), identityGrid()));
        content.add(createSection(I18n.t("teacher.dialog.details.section.professional"), professionalGrid()));

        Component single = buildSingleFileSection();
        if (single != null) content.add(single);

        content.add(buildMultiFileSection());

        add(content);
    }

    /* ══════════════════════════════════════════════════════════════
     * Hero — avatar comes from the linked Staff
     * ══════════════════════════════════════════════════════════════ */

    private Component buildHeroSection() {
        HorizontalLayout hero = new HorizontalLayout();
        hero.setWidthFull();
        hero.setAlignItems(FlexComponent.Alignment.CENTER);
        hero.setSpacing(true);
        hero.getStyle()
                .set("padding", "18px")
                .set("border-radius", "14px")
                .set("background", "linear-gradient(135deg, var(--lumo-primary-color-5pct), var(--lumo-contrast-5pct))")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("gap", "20px");

        Div avatarWrap = new Div();
        avatarWrap.getStyle()
                .set("width", "104px")
                .set("height", "104px")
                .set("border-radius", "50%")
                .set("overflow", "hidden")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("flex-shrink", "0")
                .set("background", "var(--lumo-base-color)")
                .set("border", "3px solid var(--lumo-primary-color-50pct)")
                .set("box-shadow", "0 4px 14px rgba(0,0,0,0.08)");

        String imagePath = dto.getStaffRef() != null ? dto.getStaffRef().getImagePath() : null;
        if (imagePath != null && !imagePath.isBlank()) {
            Image img = new Image(imagePath, "");
            img.setWidth("100%");
            img.setHeight("100%");
            img.getStyle().set("object-fit", "cover");
            avatarWrap.add(img);
        } else {
            Icon icon = VaadinIcon.USER.create();
            icon.setSize("48px");
            icon.getStyle().set("color", "var(--lumo-contrast-40pct)");
            avatarWrap.add(icon);
        }

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.getStyle().set("gap", "6px");
        info.setWidthFull();

        String fullName = (nz(dto.getFirstName()) + " " + nz(dto.getLastName())).trim();
        Span name = new Span(fullName);
        name.getStyle().set("font-size", "22px").set("font-weight", "600");

        HorizontalLayout chips = new HorizontalLayout();
        chips.setSpacing(true);
        chips.getStyle().set("gap", "8px");

        if (dto.getCode() != null && !dto.getCode().isBlank()) {
            Span c = new Span(dto.getCode());
            c.addClassName("status-chip");
            c.addClassName("status-chip--neutral");
            chips.add(c);
        }
        if (dto.getStatus() != null) {
            String s = dto.getStatus().name();
            Span sc = new Span(I18n.t("teacher.status." + s));
            sc.addClassName("status-chip");
            sc.addClassName("status-chip--" + s.toLowerCase());
            chips.add(sc);
        }
        if (dto.getSpecialization() != null && !dto.getSpecialization().isBlank()) {
            Span sp = new Span(dto.getSpecialization());
            sp.addClassName("status-chip");
            sp.addClassName("status-chip--info");
            chips.add(sp);
        }

        Span email = new Span(dto.getEmail() != null ? dto.getEmail() : "");
        email.getStyle().set("font-size", "13px")
                .set("color", "var(--lumo-secondary-text-color)");

        info.add(name, chips, email);

        hero.add(avatarWrap, info);
        hero.expand(info);
        return hero;
    }

    /* ══════════════════════════════════════════════════════════════
     * Grids
     * ══════════════════════════════════════════════════════════════ */

    private Div identityGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("teacher.field.code"), nz(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("teacher.field.first.name"), nz(dto.getFirstName()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("teacher.field.last.name"), nz(dto.getLastName()));
        addFieldToGrid(grid, VaadinIcon.ENVELOPE, I18n.t("teacher.field.email"), nz(dto.getEmail()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("teacher.field.phone"), nz(dto.getPhone()));
        addFieldToGrid(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("teacher.field.status"),
                dto.getStatus() != null ? I18n.t("teacher.status." + dto.getStatus().name()) : "-");
        return grid;
    }

    private Div professionalGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("teacher.field.specialization"),
                nz(dto.getSpecialization()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("teacher.field.hire.date"),
                dateTime(dto.getHireDate()));
        addFieldToGrid(grid, VaadinIcon.GRAB, I18n.t("teacher.field.qualifications"),
                joinStrings(dto.getQualifications()));
        if (dto.getStaffRef() != null) {
            addFieldToGrid(grid, VaadinIcon.USER_CARD, I18n.t("teacher.field.staff"),
                    nz(dto.getStaffRef().getCode()));
        }
        return grid;
    }

    /* ══════════════════════════════════════════════════════════════
     * Single primary document — from the linked Staff
     * ══════════════════════════════════════════════════════════════ */

    private Component buildSingleFileSection() {
        if (dto.getStaffRef() == null) return null;
        String name = dto.getStaffRef().getOriginalFileName();
        if (name == null || name.isBlank()) return null;

        VerticalLayout wrap = sectionWrapper(
                I18n.t("teacher.dialog.details.section.primary.document"),
                VaadinIcon.FILE_TEXT_O);

        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");
        row.getStyle()
                .set("padding", "10px 14px")
                .set("border-radius", "10px")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border", "1px solid var(--lumo-contrast-20pct)");

        Icon icon = LinkedFilesSupport.getFileIcon(dto.getStaffRef().getType());
        icon.addClassName("file-row__icon");

        Span fileName = new Span(name);
        fileName.addClassName("file-row__name");
        fileName.setTitle(name);

        Anchor download = new Anchor(buildDownloadResource(), "");
        download.add(VaadinIcon.DOWNLOAD.create());
        download.setTarget("_blank");
        download.addClassName("file-row__download");
        download.getElement().setAttribute("title", I18n.t("files.download.tooltip"));

        Long staffId = dto.getStaffRef().getId();
        OneFilesManager fileManager = OneFilesManager.create()
                .readOnly(true)
                .downloader((fileId, version) -> staffId == null
                        ? null : staffService.downloadFile(staffId, null))
                .build();
        fileManager.setFile(name, dto.getStaffRef().getType(), staffId);
        wrap.add(fileManager);
        return wrap;
    }

    private StreamResource buildDownloadResource() {
        final Long staffId = dto.getStaffRef() != null ? dto.getStaffRef().getId() : null;
        final String name = dto.getStaffRef() != null && dto.getStaffRef().getOriginalFileName() != null
                ? dto.getStaffRef().getOriginalFileName() : "file";

        return new StreamResource(name, () -> {
            if (staffId == null) throw new RuntimeException(I18n.t("files.download.failed"));
            ResponseEntity<Resource> resp = staffService.downloadFile(staffId, null);
            if (resp != null && resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                try {
                    return resp.getBody().getInputStream();
                } catch (Exception ex) {
                    log.error("Failed to open stream for teacher staff file {}", staffId, ex);
                    throw new RuntimeException(I18n.t("files.download.failed"));
                }
            }
            throw new RuntimeException(I18n.t("files.download.failed"));
        });
    }

    /* ══════════════════════════════════════════════════════════════
     * Additional files — read-only, downloaded from the linked Staff
     * ══════════════════════════════════════════════════════════════ */

    private Component buildMultiFileSection() {
        VerticalLayout wrap = sectionWrapper(
                I18n.t("teacher.dialog.details.section.additional.files"),
                VaadinIcon.FILE);

        final Long staffId = dto.getStaffRef() != null ? dto.getStaffRef().getId() : null;
        List<StaffLinkedFileDto> files = dto.getStaffRef() != null
                ? dto.getStaffRef().getAdditionalFiles() : null;

        AdditionalFilesManager<?> manager = AdditionalFilesManager.from(files)
                .emptyMessage(I18n.t("teacher.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> {
                    if (staffId == null) return null;
                    return staffService.download(staffId, fileId, version);
                })
                .build();

        wrap.add(manager);
        return wrap;
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private VerticalLayout sectionWrapper(String titleText, VaadinIcon icon) {
        VerticalLayout wrap = new VerticalLayout();
        wrap.setPadding(false);
        wrap.setSpacing(true);
        wrap.setWidthFull();
        wrap.getStyle()
                .set("padding", "14px 16px")
                .set("border-radius", "12px")
                .set("background", "var(--lumo-base-color)")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("gap", "10px");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.getStyle().set("color", "var(--lumo-primary-color)");

        Span title = new Span(ic, new Span(" " + titleText));
        title.getStyle()
                .set("font-weight", "600")
                .set("font-size", "14px")
                .set("display", "inline-flex")
                .set("align-items", "center");

        wrap.add(title);
        return wrap;
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String dateTime(LocalDateTime dt) {
        return dt == null ? "-" : dt.format(DATETIME_FMT);
    }

    private static String joinStrings(List<String> list) {
        return list == null || list.isEmpty() ? "-" : String.join(", ", list);
    }
}