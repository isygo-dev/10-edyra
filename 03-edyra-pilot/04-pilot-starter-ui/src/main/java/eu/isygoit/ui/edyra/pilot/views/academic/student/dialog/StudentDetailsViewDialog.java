package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentParentLinkDto;
import eu.isygoit.enums.IEnumParentSelection;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import lombok.extern.slf4j.Slf4j;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class StudentDetailsViewDialog extends PilotDetailsDialog {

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

    /* ══════════════════════════════════════════════════════════════
     * Hero
     * ══════════════════════════════════════════════════════════════ */

    private void buildContent() {
        /* Identity */
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.CODE, "Code", nz(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("student.field.title"), nz(dto.getTitle()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("student.field.first.name"), nz(dto.getFirstName()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("student.field.last.name"), nz(dto.getLastName()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(idGrid, VaadinIcon.USER_CARD, I18n.t("student.field.gender"),
                dto.getGender(), "student.gender");
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("student.field.birth.date"),
                dto.getBirthDate() != null ? dto.getBirthDate().format(DATE_FMT) : "-");
        addFieldToGrid(idGrid, VaadinIcon.MAP_MARKER, I18n.t("student.field.birth.place"), nz(dto.getBirthPlace()));
        addFieldToGrid(idGrid, VaadinIcon.CREDIT_CARD, I18n.t("student.field.national.id"), nz(dto.getNationalId()));
        addFieldToGrid(idGrid, VaadinIcon.FLAG, I18n.t("student.field.nationality"), nz(dto.getNationality()));
        VerticalLayout identity = new VerticalLayout(
                buildHeroSection(),
                createSection(I18n.t("student.dialog.details.section.identity"), idGrid));
        identity.setPadding(false);
        identity.setSpacing(true);
        addTab(I18n.t("student.dialog.details.section.identity"), identity);

        /* Contact */
        Div contactGrid = createDetailGrid();
        addFieldToGrid(contactGrid, VaadinIcon.ENVELOPE, I18n.t("student.field.email"), nz(dto.getEmail()));
        addFieldToGrid(contactGrid, VaadinIcon.PHONE, I18n.t("student.field.phone"), nz(dto.getPhone()));
        addFieldToGrid(contactGrid, VaadinIcon.HOME, I18n.t("student.field.address"), nz(dto.getAddress()));
        addFieldToGrid(contactGrid, VaadinIcon.BUILDING, I18n.t("student.field.city"), nz(dto.getCity()));
        addFieldToGrid(contactGrid, VaadinIcon.MAP_MARKER, I18n.t("student.field.postal.code"), nz(dto.getPostalCode()));
        addFieldToGrid(contactGrid, VaadinIcon.FLAG, I18n.t("student.field.country"), nz(dto.getCountry()));
        addTab(I18n.t("student.dialog.details.section.contact"),
                createSection(I18n.t("student.dialog.details.section.contact"), contactGrid));

        /* Academic */
        Div acadGrid = createDetailGrid();
        addFieldToGrid(acadGrid, VaadinIcon.ARCHIVE, I18n.t("student.field.category"), nz(dto.getStudentCategory()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(acadGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("student.field.status"),
                dto.getStatus(), "student.status");
        addFieldToGrid(acadGrid, VaadinIcon.DATE_INPUT, I18n.t("student.field.enrollment.date"),
                dto.getEnrollmentDate() != null ? dto.getEnrollmentDate().format(DATE_FMT) : "-");
        addFieldToGrid(acadGrid, VaadinIcon.TAG, I18n.t("student.field.admission.number"), nz(dto.getAdmissionNumber()));
        addFieldToGrid(acadGrid, VaadinIcon.TAG, I18n.t("student.field.registration.number"), nz(dto.getRegistrationNumber()));
        addFieldToGrid(acadGrid, VaadinIcon.BUILDING, I18n.t("student.field.previous.school"), nz(dto.getPreviousSchool()));
        addFieldToGrid(acadGrid, VaadinIcon.GRID, I18n.t("student.field.previous.class"), nz(dto.getPreviousClass()));
        addFieldToGrid(acadGrid, VaadinIcon.LEVEL_UP, I18n.t("student.field.levels"), levels(dto.getLevels()));
        addFieldToGrid(acadGrid, VaadinIcon.GRID, I18n.t("student.field.classes"), classes(dto.getClasses()));
        addTab(I18n.t("student.dialog.details.section.academic"),
                createSection(I18n.t("student.dialog.details.section.academic"), acadGrid));

        /* Parents */
        addTab(I18n.t("student.dialog.details.section.parents"), buildParentsSection());

        /* Learning & medical */
        Div learnGrid = createDetailGrid();
        HorizontalLayout languageTags = new HorizontalLayout();
        languageTags.setSpacing(true);
        if (dto.getLanguages() != null && !dto.getLanguages().isEmpty()) {
            dto.getLanguages().forEach(language -> languageTags.add(
                    eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(language, "language")));
        } else {
            languageTags.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN"));
        }
        learnGrid.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.detailField(
                VaadinIcon.FLAG, I18n.t("student.field.languages"), languageTags));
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
        addTab(I18n.t("student.dialog.details.section.learning"),
                createSection(I18n.t("student.dialog.details.section.learning"), learnGrid));

        /* Primary document */
        Component singleFile = buildSingleFileSection();
        if (singleFile != null) {
            addTab(I18n.t("student.dialog.details.section.primary.document"), singleFile);
        }

        /* Additional files */
        addTab(I18n.t("student.dialog.details.section.additional.files"), buildMultiFileSection());

        Div fileGrid = createDetailGrid();
        addFieldToGrid(fileGrid, VaadinIcon.FILE_TEXT, "File name", nz(dto.getFileName()));
        addFieldToGrid(fileGrid, VaadinIcon.FILE_TEXT_O, "Original file name", nz(dto.getOriginalFileName()));
        addFieldToGrid(fileGrid, VaadinIcon.FOLDER, "Path", nz(dto.getPath()));
        addFieldToGrid(fileGrid, VaadinIcon.FILE_TEXT, "Extension", nz(dto.getExtension()));
        addFieldToGrid(fileGrid, VaadinIcon.TAG, "File type", dto.getType() == null ? "-" : dto.getType());
        addFieldToGrid(fileGrid, VaadinIcon.TAG, "Category", dto.getCategory() == null ? "-" : dto.getCategory());
        addTab("File metadata", createSection("File metadata", fileGrid));

        Div auditGrid = createDetailGrid();
        addFieldToGrid(auditGrid, VaadinIcon.USER, "Created by", nz(dto.getCreatedBy()));
        addFieldToGrid(auditGrid, VaadinIcon.CALENDAR, "Created at",
                dto.getCreateDate() == null ? "-" : dto.getCreateDate().toString());
        addFieldToGrid(auditGrid, VaadinIcon.USER, "Updated by", nz(dto.getUpdatedBy()));
        addFieldToGrid(auditGrid, VaadinIcon.CALENDAR, "Updated at",
                dto.getUpdateDate() == null ? "-" : dto.getUpdateDate().toString());
        addTab("Audit", createSection("Audit", auditGrid));
    }

    /* ══════════════════════════════════════════════════════════════
     * Parents section — read-only
     * ══════════════════════════════════════════════════════════════ */

    private Component buildHeroSection() {
        HorizontalLayout hero = new HorizontalLayout();
        hero.setWidthFull();
        hero.setAlignItems(FlexComponent.Alignment.CENTER);
        hero.setSpacing(true);
        hero.addClassName("edyra-academic-student-dialog-student-details-view-dialog-hero-aeb8375");

        Div avatarWrap = new Div();
        avatarWrap.addClassName("edyra-academic-student-dialog-student-details-view-dialog-avatar-wrap-45ba542");

        if (dto.getImagePath() != null && !dto.getImagePath().isBlank()) {
            Image img = new Image(dto.getImagePath(), "");
            img.setWidth("100%");
            img.setHeight("100%");
            img.addClassName("edyra-academic-student-dialog-student-details-view-dialog-img-1e5126a");
            avatarWrap.add(img);
        } else {
            Icon icon = VaadinIcon.USER.create();
            icon.setSize("48px");
            icon.addClassName("edyra-academic-student-dialog-student-details-view-dialog-icon-1a38f4e");
            avatarWrap.add(icon);
        }

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.addClassName("edyra-academic-student-dialog-student-details-view-dialog-info-abaad5e");
        info.setWidthFull();

        String fullName = (nz(dto.getFirstName()) + " " + nz(dto.getLastName())).trim();
        if (dto.getTitle() != null && !dto.getTitle().isBlank()) {
            fullName = dto.getTitle() + " " + fullName;
        }
        Span name = new Span(fullName);
        name.addClassName("edyra-academic-student-dialog-student-details-view-dialog-name-a4b1961");

        HorizontalLayout chips = new HorizontalLayout();
        chips.setSpacing(true);
        chips.addClassName("edyra-academic-student-dialog-student-details-view-dialog-chips-c48d1da");

        if (dto.getCode() != null && !dto.getCode().isBlank()) {
            Span c = new Span(dto.getCode());
            c.addClassName("status-chip");
            c.addClassName("status-chip--neutral");
            chips.add(c);
        }
        if (dto.getGender() != null) {
            chips.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(dto.getGender(), "student.gender"));
        }
        if (dto.getStatus() != null) {
            chips.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(dto.getStatus(), "student.status"));
        }

        Span email = new Span(dto.getEmail() != null ? dto.getEmail() : "");
        email.addClassName("edyra-academic-student-dialog-student-details-view-dialog-email-c40a8b5");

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
            empty.addClassName("edyra-academic-student-dialog-student-details-view-dialog-empty-95461e8");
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
        card.addClassName("edyra-academic-student-dialog-student-details-view-dialog-card-3b67c39");

        /* Parents row */
        HorizontalLayout parentsRow = new HorizontalLayout();
        parentsRow.setSpacing(true);
        parentsRow.setAlignItems(FlexComponent.Alignment.CENTER);
        parentsRow.addClassName("edyra-academic-student-dialog-student-details-view-dialog-parents-row-19ec2ee");

        parentsRow.add(parentChip(link.getFatherRef(), link.getFather(),
                I18n.t("student.parent.role.father"), VaadinIcon.MALE));
        parentsRow.add(parentChip(link.getMotherRef(), link.getMother(),
                I18n.t("student.parent.role.mother"), VaadinIcon.FEMALE));

        if (link.getSituation() != null) {
            parentsRow.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                    link.getSituation(), "parent.situation"));
        }
        card.add(parentsRow);

        /* Responsibility chips */
        HorizontalLayout respRow = new HorizontalLayout();
        respRow.setSpacing(true);
        respRow.addClassName("edyra-academic-student-dialog-student-details-view-dialog-resp-row-19ec2ee");
        addSelectionChip(respRow, I18n.t("student.parents.primary.contact"), link.getPrimaryContact());
        addSelectionChip(respRow, I18n.t("student.parents.financial.responsible"), link.getFinancialResponsible());
        addSelectionChip(respRow, I18n.t("student.parents.legal.guardian"), link.getLegalGuardian());
        addSelectionChip(respRow, I18n.t("student.parents.emergency.contact"), link.getEmergencyContact());
        if (respRow.getComponentCount() > 0) card.add(respRow);

        if (link.getNotes() != null && !link.getNotes().isBlank()) {
            Span notes = new Span(link.getNotes());
            notes.addClassName("edyra-academic-student-dialog-student-details-view-dialog-notes-7964932");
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
        chip.addClassName("edyra-academic-student-dialog-student-details-view-dialog-chip-8533c32");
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
        row.add(new Span(label + ":"));
        row.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(value, "parent.selection"));
    }

    private Component buildSingleFileSection() {
        String name = dto.getOriginalFileName();
        if (name == null || name.isBlank()) return null;

        VerticalLayout wrap = sectionWrapper(
                I18n.t("student.dialog.details.section.primary.document"),
                VaadinIcon.FILE_TEXT_O);

        OneFilesManager fileManager = OneFilesManager.create()
                .readOnly(true)
                .downloader((fileId, version) -> service.downloadFile(dto.getId(), null))
                .build();
        fileManager.setFile(name, dto.getType(), dto.getId());
        wrap.add(fileManager);
        return wrap;
    }

    /* ══════════════════════════════════════════════════════════════
     * Multi-file
     * ══════════════════════════════════════════════════════════════ */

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
        wrap.addClassName("edyra-academic-student-dialog-student-details-view-dialog-wrap-3937e57");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.addClassName("edyra-academic-student-dialog-student-details-view-dialog-ic-c457bbe");

        Span title = new Span(ic, new Span(" " + titleText));
        title.addClassName("edyra-academic-student-dialog-student-details-view-dialog-title-59a595b");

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