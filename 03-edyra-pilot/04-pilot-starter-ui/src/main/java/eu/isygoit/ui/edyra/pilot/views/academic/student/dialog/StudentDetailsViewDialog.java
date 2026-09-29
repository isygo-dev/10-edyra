package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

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
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentParentLinkDto;
import eu.isygoit.enums.IEnumParentSelection;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class StudentDetailsViewDialog extends DetailsViewDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final StudentDto dto;
    private final StudentFacadeServiceApi service;

    public StudentDetailsViewDialog(StudentDto dto, StudentFacadeServiceApi service) {
        super(I18n.t("student.dialog.details.title",
                dto.getFirstName() + " " + dto.getLastName()));
        this.service = service;
        this.dto = reloadFullIfNeeded(dto, service);

        setWidth("860px");
        setMaxWidth("95%");
        setResizable(true);
        buildContent();
    }

    private static StudentDto reloadFullIfNeeded(StudentDto dto, StudentFacadeServiceApi service) {
        if (dto == null || dto.getId() == null || service == null) return dto;
        boolean needsReload = (dto.getAdditionalFiles() == null || dto.getAdditionalFiles().isEmpty())
                && (dto.getImagePath() == null || dto.getImagePath().isBlank())
                && (dto.getParents() == null || dto.getParents().isEmpty());
        if (!needsReload) return dto;
        try {
            var response = service.findById(dto.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception ex) {
            log.warn("Failed to reload full student {}", dto.getId(), ex);
        }
        return dto;
    }

    /* ══════════════════════════════════════════════════════════════
     * Content
     * ══════════════════════════════════════════════════════════════ */

    private static <E extends Enum<E>> String joinEnum(List<E> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream().map(Enum::name).collect(Collectors.joining(", "));
    }

    /* ══════════════════════════════════════════════════════════════
     * Hero
     * ══════════════════════════════════════════════════════════════ */

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();
        content.getStyle().set("gap", "18px");

        content.add(buildHeroSection());

        /* Identity */
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("student.field.title"), nz(dto.getTitle()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("student.field.first.name"), nz(dto.getFirstName()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("student.field.last.name"), nz(dto.getLastName()));
        addFieldToGrid(idGrid, VaadinIcon.USER_CARD, I18n.t("student.field.gender"),
                dto.getGender() != null ? I18n.t("gender." + dto.getGender().name()) : "-");
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("student.field.birth.date"),
                dto.getBirthDate() != null ? dto.getBirthDate().format(DATE_FMT) : "-");
        addFieldToGrid(idGrid, VaadinIcon.MAP_MARKER, I18n.t("student.field.birth.place"), nz(dto.getBirthPlace()));
        addFieldToGrid(idGrid, VaadinIcon.CREDIT_CARD, I18n.t("student.field.national.id"), nz(dto.getNationalId()));
        addFieldToGrid(idGrid, VaadinIcon.FLAG, I18n.t("student.field.nationality"), nz(dto.getNationality()));
        content.add(createSection(I18n.t("student.dialog.details.section.identity"), idGrid));

        /* Contact */
        Div contactGrid = createDetailGrid();
        addFieldToGrid(contactGrid, VaadinIcon.ENVELOPE, I18n.t("student.field.email"), nz(dto.getEmail()));
        addFieldToGrid(contactGrid, VaadinIcon.PHONE, I18n.t("student.field.phone"), nz(dto.getPhone()));
        addFieldToGrid(contactGrid, VaadinIcon.HOME, I18n.t("student.field.address"), nz(dto.getAddress()));
        addFieldToGrid(contactGrid, VaadinIcon.BUILDING, I18n.t("student.field.city"), nz(dto.getCity()));
        addFieldToGrid(contactGrid, VaadinIcon.MAP_MARKER, I18n.t("student.field.postal.code"), nz(dto.getPostalCode()));
        addFieldToGrid(contactGrid, VaadinIcon.FLAG, I18n.t("student.field.country"), nz(dto.getCountry()));
        content.add(createSection(I18n.t("student.dialog.details.section.contact"), contactGrid));

        /* Academic */
        Div acadGrid = createDetailGrid();
        addFieldToGrid(acadGrid, VaadinIcon.ARCHIVE, I18n.t("student.field.category"), nz(dto.getStudentCategory()));
        addFieldToGrid(acadGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("student.field.status"),
                dto.getStatus() != null ? I18n.t("student.status." + dto.getStatus().name()) : "-");
        addFieldToGrid(acadGrid, VaadinIcon.DATE_INPUT, I18n.t("student.field.enrollment.date"),
                dto.getEnrollmentDate() != null ? dto.getEnrollmentDate().format(DATE_FMT) : "-");
        addFieldToGrid(acadGrid, VaadinIcon.TAG, I18n.t("student.field.admission.number"), nz(dto.getAdmissionNumber()));
        addFieldToGrid(acadGrid, VaadinIcon.TAG, I18n.t("student.field.registration.number"), nz(dto.getRegistrationNumber()));
        addFieldToGrid(acadGrid, VaadinIcon.BUILDING, I18n.t("student.field.previous.school"), nz(dto.getPreviousSchool()));
        addFieldToGrid(acadGrid, VaadinIcon.GRID, I18n.t("student.field.previous.class"), nz(dto.getPreviousClass()));
        addFieldToGrid(acadGrid, VaadinIcon.LEVEL_UP, I18n.t("student.field.levels"), levels(dto.getLevels()));
        addFieldToGrid(acadGrid, VaadinIcon.GRID, I18n.t("student.field.classes"), classes(dto.getClasses()));
        content.add(createSection(I18n.t("student.dialog.details.section.academic"), acadGrid));

        /* Parents */
        content.add(buildParentsSection());

        /* Learning & medical */
        Div learnGrid = createDetailGrid();
        addFieldToGrid(learnGrid, VaadinIcon.FLAG, I18n.t("student.field.languages"),
                joinEnum(dto.getLanguages()));
        addFieldToGrid(learnGrid, VaadinIcon.INFO_CIRCLE, I18n.t("student.field.has.special.needs"),
                yesNo(dto.getHasSpecialNeeds()));
        addFieldToGrid(learnGrid, VaadinIcon.NOTEBOOK, I18n.t("student.field.special.needs.description"),
                nz(dto.getSpecialNeedsDescription()));
        addFieldToGrid(learnGrid, VaadinIcon.STAR, I18n.t("student.field.has.scholarship"),
                yesNo(dto.getHasScholarship()));
        addFieldToGrid(learnGrid, VaadinIcon.STAR, I18n.t("student.field.scholarship.reference"),
                nz(dto.getScholarshipReference()));
        addFieldToGrid(learnGrid, VaadinIcon.DROP, I18n.t("student.field.blood.type"), nz(dto.getBloodType()));
        addFieldToGrid(learnGrid, VaadinIcon.WARNING, I18n.t("student.field.allergies"), nz(dto.getAllergies()));
        addFieldToGrid(learnGrid, VaadinIcon.NOTEBOOK, I18n.t("student.field.medical.notes"), nz(dto.getMedicalNotes()));
        addFieldToGrid(learnGrid, VaadinIcon.COMMENT, I18n.t("student.field.notes"), nz(dto.getNotes()));
        content.add(createSection(I18n.t("student.dialog.details.section.learning"), learnGrid));

        /* Primary document */
        Component singleFile = buildSingleFileSection();
        if (singleFile != null) content.add(singleFile);

        /* Additional files */
        content.add(buildMultiFileSection());

        add(content);
    }

    /* ══════════════════════════════════════════════════════════════
     * Parents section — read-only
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

        if (dto.getImagePath() != null && !dto.getImagePath().isBlank()) {
            Image img = new Image(dto.getImagePath(), "");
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
        if (dto.getTitle() != null && !dto.getTitle().isBlank()) {
            fullName = dto.getTitle() + " " + fullName;
        }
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
        if (dto.getGender() != null) {
            Span g = new Span(I18n.t("gender." + dto.getGender().name()));
            g.addClassName("status-chip");
            g.addClassName("status-chip--" + dto.getGender().name().toLowerCase());
            chips.add(g);
        }
        if (dto.getStatus() != null) {
            String s = dto.getStatus().name();
            Span sc = new Span(I18n.t("student.status." + s));
            sc.addClassName("status-chip");
            sc.addClassName("status-chip--" + s.toLowerCase());
            chips.add(sc);
        }

        Span email = new Span(dto.getEmail() != null ? dto.getEmail() : "");
        email.getStyle().set("font-size", "13px").set("color", "var(--lumo-secondary-text-color)");

        info.add(name, chips, email);

        hero.add(avatarWrap, info);
        hero.expand(info);
        return hero;
    }

    private Component buildParentsSection() {
        VerticalLayout wrap = sectionWrapper(
                I18n.t("student.dialog.details.section.parents"),
                VaadinIcon.USER_HEART);

        List<StudentParentLinkDto> links = dto.getParents();
        if (links == null || links.isEmpty()) {
            Span empty = new Span(I18n.t("student.dialog.details.parents.empty"));
            empty.getStyle().set("color", "var(--lumo-secondary-text-color)")
                    .set("font-size", "13px");
            wrap.add(empty);
            return wrap;
        }

        for (StudentParentLinkDto link : links) {
            wrap.add(buildFamilyUnitCard(link));
        }
        return wrap;
    }

    private Component buildFamilyUnitCard(StudentParentLinkDto link) {
        VerticalLayout card = new VerticalLayout();
        card.setPadding(false);
        card.setSpacing(false);
        card.setWidthFull();
        card.getStyle()
                .set("padding", "14px")
                .set("border-radius", "12px")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("gap", "8px");

        /* Parents row */
        HorizontalLayout parentsRow = new HorizontalLayout();
        parentsRow.setSpacing(true);
        parentsRow.setAlignItems(FlexComponent.Alignment.CENTER);
        parentsRow.getStyle().set("gap", "8px").set("flex-wrap", "wrap");

        parentsRow.add(parentChip(link.getFatherRef(), link.getFather(),
                I18n.t("student.parent.role.father"), VaadinIcon.MALE));
        parentsRow.add(parentChip(link.getMotherRef(), link.getMother(),
                I18n.t("student.parent.role.mother"), VaadinIcon.FEMALE));

        if (link.getSituation() != null) {
            Span s = new Span(I18n.t("parent.situation." + link.getSituation().name()));
            s.addClassName("status-chip");
            s.addClassName("status-chip--info");
            parentsRow.add(s);
        }
        card.add(parentsRow);

        /* Responsibility chips */
        HorizontalLayout respRow = new HorizontalLayout();
        respRow.setSpacing(true);
        respRow.getStyle().set("gap", "8px").set("flex-wrap", "wrap");
        addSelectionChip(respRow, I18n.t("student.parents.primary.contact"), link.getPrimaryContact());
        addSelectionChip(respRow, I18n.t("student.parents.financial.responsible"), link.getFinancialResponsible());
        addSelectionChip(respRow, I18n.t("student.parents.legal.guardian"), link.getLegalGuardian());
        addSelectionChip(respRow, I18n.t("student.parents.emergency.contact"), link.getEmergencyContact());
        if (respRow.getComponentCount() > 0) card.add(respRow);

        if (link.getNotes() != null && !link.getNotes().isBlank()) {
            Span notes = new Span(link.getNotes());
            notes.getStyle().set("font-size", "12px")
                    .set("color", "var(--lumo-secondary-text-color)");
            card.add(notes);
        }
        return card;
    }

    private Span parentChip(eu.isygoit.dto.data.ParentMinDto ref, String code,
                            String role, VaadinIcon icon) {
        String label;
        if (ref != null && (ref.getFirstName() != null || ref.getLastName() != null)) {
            label = (nz(ref.getFirstName()) + " " + nz(ref.getLastName())).trim()
                    + " (" + role + ")";
        } else if (code != null && !code.isBlank()) {
            label = code + " (" + role + ")";
        } else {
            label = "-";
        }
        Span chip = new Span(icon.create(), new Span(" " + label));
        chip.getStyle().set("display", "inline-flex").set("align-items", "center").set("gap", "4px");
        chip.addClassName("status-chip");
        chip.addClassName("status-chip--neutral");
        return chip;
    }

    /* ══════════════════════════════════════════════════════════════
     * Single file
     * ══════════════════════════════════════════════════════════════ */

    private void addSelectionChip(HorizontalLayout row, String label,
                                  IEnumParentSelection.Types value) {
        if (value == null || value == IEnumParentSelection.Types.NONE) return;
        Span chip = new Span(label + ": " + I18n.t("parent.selection." + value.name()));
        chip.addClassName("status-chip");
        chip.addClassName("status-chip--info");
        row.add(chip);
    }

    private Component buildSingleFileSection() {
        String name = dto.getOriginalFileName();
        if (name == null || name.isBlank()) return null;

        VerticalLayout wrap = sectionWrapper(
                I18n.t("student.dialog.details.section.primary.document"),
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

        Icon icon = LinkedFilesSupport.getFileIcon(dto.getType());
        icon.addClassName("file-row__icon");

        Span fileName = new Span(name);
        fileName.addClassName("file-row__name");
        fileName.setTitle(name);

        Anchor download = new Anchor(buildDownloadResource(), "");
        download.add(VaadinIcon.DOWNLOAD.create());
        download.setTarget("_blank");
        download.addClassName("file-row__download");
        download.getElement().setAttribute("title", I18n.t("files.download.tooltip"));

        row.add(icon, fileName, download);
        row.expand(fileName);
        wrap.add(row);
        return wrap;
    }

    /* ══════════════════════════════════════════════════════════════
     * Multi-file
     * ══════════════════════════════════════════════════════════════ */

    private StreamResource buildDownloadResource() {
        String name = dto.getOriginalFileName() != null ? dto.getOriginalFileName() : "file";
        return new StreamResource(name, () -> {
            ResponseEntity<Resource> resp = service.downloadFile(dto.getId(), null);
            if (resp != null && resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                try {
                    return resp.getBody().getInputStream();
                } catch (Exception ex) {
                    log.error("Failed to open stream for student file {}", dto.getId(), ex);
                    throw new RuntimeException(I18n.t("files.download.failed"));
                }
            }
            throw new RuntimeException(I18n.t("files.download.failed"));
        });
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private Component buildMultiFileSection() {
        VerticalLayout wrap = sectionWrapper(
                I18n.t("student.dialog.details.section.additional.files"),
                VaadinIcon.FILE);

        AdditionalFilesManager<?> manager = AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("student.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();

        wrap.add(manager);
        return wrap;
    }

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

    private String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private String yesNo(Boolean b) {
        if (b == null) return "-";
        return Boolean.TRUE.equals(b) ? I18n.t("common.yes") : I18n.t("common.no");
    }

    private String levels(List<SchoolLevelDto> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream()
                .map(l -> l.getCode() != null ? l.getCode() : l.getName())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private String classes(List<SchoolClassDto> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream()
                .map(SchoolClassDto::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }
}