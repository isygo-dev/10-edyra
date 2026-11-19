package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentParentLinkDto;
import eu.isygoit.enums.IEnumParentSelection;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.common.dialog.DialogLayout;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

/**
 * Read-only view of a student's parents.
 *
 * <p>Layout:
 * <ol>
 *   <li>Row 1 — two info cards side by side (father · mother): large square
 *       photo with a change button, name, role/code chips, and the parent's
 *       details. A missing parent still gets its card, saying so.</li>
 *   <li>Row 2 — <b>files cards</b>, one per parent, aligned with the info cards
 *       above. Each shows the <b>principal document</b> and the
 *       <b>additional files</b> (read-only). The whole row is omitted when
 *       neither parent has any file.</li>
 *   <li>Row 3+ — one family unit card per {@link StudentParentLinkDto}.</li>
 * </ol>
 *
 * <p>Parents are resolved once and the resolved {@link ParentDto} feeds both
 * the info card and the files card — no double {@code findById} call.
 */
@Slf4j
public class StudentParentsDialog extends DetailsViewDialog {

    private final ParentFacadeServiceApi parentService;

    public StudentParentsDialog(StudentDto student, ParentFacadeServiceApi parentService) {
        super(I18n.t("student.parents.dialog.title", fullName(student)));
        this.parentService = parentService;

        DialogLayout.size(this, DialogLayout.WIDTH_L);

        List<StudentParentLinkDto> links = student.getParents() == null ? List.of() : student.getParents();

        // ── Resolve father and mother ONCE (used by info card + files card) ──
        ParentMinDto fatherSlot = null;
        ParentMinDto motherSlot = null;
        for (StudentParentLinkDto link : links) {
            if (fatherSlot == null) fatherSlot = parentOf(link.getFatherRef(), link.getFather());
            if (motherSlot == null) motherSlot = parentOf(link.getMotherRef(), link.getMother());
        }
        ParentMinDto father = fatherSlot != null ? withDetails(fatherSlot) : null;
        ParentMinDto mother = motherSlot != null ? withDetails(motherSlot) : null;

        // ── Row 1: info cards ───────────────────────────────────────
        Div parentCards = new Div();
        parentCards.addClassName("student-parents-grid");
        parentCards.add(buildParentCard(IEnumParentSelection.Types.FATHER, father),
                buildParentCard(IEnumParentSelection.Types.MOTHER, mother));

        // ── Row 2: files cards (only when relevant) ─────────────────
        Div parentFilesGrid = buildParentFilesGrid(father, mother);

        Div content = new Div(parentCards);
        content.addClassName("student-parents-content");
        if (parentFilesGrid != null) {
            content.add(parentFilesGrid);
        }

        // ── Row 3+: family units ────────────────────────────────────
        if (links.isEmpty()) {
            content.add(emptyUnitsCard());
        } else {
            for (int i = 0; i < links.size(); i++) {
                content.add(buildLinkCard(links.get(i), i + 1, links.size()));
            }
        }
        add(content);
    }

    private static String fullName(StudentDto student) {
        String first = student.getFirstName() == null ? "" : student.getFirstName();
        String last = student.getLastName() == null ? "" : student.getLastName();
        return (first + " " + last).trim();
    }

    private static ParentMinDto parentOf(ParentMinDto ref, String code) {
        if (ref != null) {
            return ref;
        }
        return StringUtils.hasText(code) ? ParentMinDto.builder().code(code).build() : null;
    }

    private static String displayName(ParentMinDto parent) {
        String name = ((parent.getFirstName() == null ? "" : parent.getFirstName()) + " "
                + (parent.getLastName() == null ? "" : parent.getLastName())).trim();
        if (parent instanceof ParentDto full && StringUtils.hasText(full.getTitle()) && !name.isEmpty()) {
            name = full.getTitle().trim() + " " + name;
        }
        if (!name.isEmpty()) {
            return name;
        }
        return StringUtils.hasText(parent.getCode()) ? parent.getCode() : "-";
    }

    private static String addressLine(ParentDto parent) {
        String cityLine = Stream.of(parent.getPostalCode(), parent.getCity())
                .filter(StringUtils::hasText)
                .reduce((a, b) -> a + " " + b)
                .orElse("");
        return Stream.of(parent.getAddress(), cityLine, parent.getCountry())
                .filter(StringUtils::hasText)
                .reduce((a, b) -> a + ", " + b)
                .orElse(null);
    }

    /* ══════════════════════════════════════════════════════════════
     * Row 1 — Father / mother info cards (photo, name, details)
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Empty cell used to keep column alignment when one side has no files.
     */
    private static Div spacer() {
        Div placeholder = new Div();
        placeholder.addClassName("student-parent-files-card--empty");
        return placeholder;
    }

    private Component buildParentCard(IEnumParentSelection.Types role, ParentMinDto parent) {
        Div card = new Div();
        card.addClassName("student-parent-card");

        Span roleChip = new Span(I18n.t("parent.selection." + role.name()));
        roleChip.addClassName("status-chip");
        roleChip.addClassName("status-chip--info");

        if (parent == null) {
            Span empty = new Span(I18n.t("student.parents.dialog.none"));
            empty.addClassName("student-parent-card__empty");
            card.add(roleChip, photo(null, null, ""), empty);
            return card;
        }

        String name = displayName(parent);

        Span nameSpan = new Span(name);
        nameSpan.addClassName("student-parent-card__name");

        Div chips = new Div(roleChip);
        chips.addClassName("student-parent-card__chips");
        if (StringUtils.hasText(parent.getCode())) {
            Span code = new Span(parent.getCode());
            code.addClassName("status-chip");
            code.addClassName("status-chip--neutral");
            chips.add(code);
        }

        card.add(photoSection(parent, name), nameSpan, chips, buildDetails(parent));
        return card;
    }

    /**
     * The photo with a change button over its corner. Only a saved parent (with an id) can get a new photo.
     */
    private Component photoSection(ParentMinDto parent, String name) {
        Div wrapper = new Div();
        wrapper.addClassName("student-parent-card__photo-wrap");
        fillPhotoSection(wrapper, parent, parent.getImagePath(), name);
        return wrapper;
    }

    private void fillPhotoSection(Div wrapper, ParentMinDto parent, String imagePath, String name) {
        wrapper.removeAll();
        wrapper.add(photo(parent.getId(), imagePath, name));
        if (parent.getId() == null || parentService == null) {
            return;
        }
        Button change = new Button(VaadinIcon.CAMERA.create());
        change.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        change.addClassName("student-parent-card__photo-change");
        change.setTooltipText(I18n.t("student.parents.photo.change"));
        change.setAriaLabel(I18n.t("student.parents.photo.change"));
        change.addClickListener(e -> new ImageCropperDialog(file -> uploadPhoto(wrapper, parent, name, file)).open());
        wrapper.add(change);
    }

    private void uploadPhoto(Div wrapper, ParentMinDto parent, String name, MultipartFile file) {
        try {
            ResponseEntity<ParentDto> response = parentService.uploadImage(parent.getId(), file);
            if (response != null && response.getStatusCode().is2xxSuccessful()) {
                ParentDto updated = response.getBody();
                fillPhotoSection(wrapper, parent, updated != null ? updated.getImagePath() : parent.getImagePath(), name);
                Notification.show(I18n.t("student.parents.photo.updated"), 3000, Notification.Position.BOTTOM_END);
                return;
            }
        } catch (Exception ex) {
            log.warn("Failed to upload the photo of parent {}", parent.getId(), ex);
        }
        Notification.show(I18n.t("student.parents.photo.error"), 4000, Notification.Position.BOTTOM_END);
    }

    /* ══════════════════════════════════════════════════════════════
     * Row 2 — files cards (principal document + additional files)
     * ══════════════════════════════════════════════════════════════ */

    private Component buildDetails(ParentMinDto parent) {
        Div grid = createDetailGrid();
        grid.addClassName("wams-card__detail-grid--single-column");
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("parent.field.phone"), PhoneField.forDisplay(parent.getPhone()), false);
        addFieldToGrid(grid, VaadinIcon.ENVELOPE, I18n.t("parent.field.email"), parent.getEmail(), false);
        if (parent instanceof ParentDto full) {
            addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("parent.field.phone.alt"), PhoneField.forDisplay(full.getPhoneAlt()), false);
            addFieldToGrid(grid, VaadinIcon.BRIEFCASE, I18n.t("parent.field.occupation"), full.getOccupation(), false);
            addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("parent.field.employer"), full.getEmployer(), false);
            addFieldToGrid(grid, VaadinIcon.HOME, I18n.t("parent.field.address"), addressLine(full), false);
            addFieldToGrid(grid, VaadinIcon.FLAG, I18n.t("parent.field.nationality"), full.getNationality(), false);
            LocalDate birth = full.getBirthDate();
            addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("parent.field.birth.date"),
                    BidiLtr.wrap(LocaleAwareDateFormat.format(birth)), false);
            addFieldToGrid(grid, VaadinIcon.CREDIT_CARD, I18n.t("parent.field.national.id"), full.getNationalId(), false);
        }
        Div wrapper = new Div(grid);
        wrapper.addClassName("student-parent-card__details");
        return wrapper;
    }

    /**
     * Builds the files grid — two columns, one per parent, aligned with the
     * info cards above. Returns {@code null} when <b>neither</b> parent has
     * any file (the whole row disappears from the dialog).
     */
    private Div buildParentFilesGrid(ParentMinDto father, ParentMinDto mother) {
        Component fatherFiles = buildParentFilesCard(IEnumParentSelection.Types.FATHER, father);
        Component motherFiles = buildParentFilesCard(IEnumParentSelection.Types.MOTHER, mother);
        if (fatherFiles == null && motherFiles == null) {
            return null;
        }

        Div grid = new Div();
        grid.addClassName("student-parents-files-grid");
        // Keep both columns aligned with the info cards above: when a parent
        // has no files, still emit a placeholder cell for that column.
        grid.add(fatherFiles != null ? fatherFiles : spacer(),
                motherFiles != null ? motherFiles : spacer());
        return grid;
    }

    /**
     * Builds the read-only files card for one parent. Returns {@code null}
     * when the parent has no files at all, or when the parent isn't a fully
     * resolved {@link ParentDto} with an id (nothing to fetch against).
     */
    private Component buildParentFilesCard(IEnumParentSelection.Types role, ParentMinDto parent) {
        if (!(parent instanceof ParentDto full)) return null;
        if (full.getId() == null || parentService == null) return null;

        boolean hasPrimary = StringUtils.hasText(full.getOriginalFileName());
        boolean hasAdditional = full.getAdditionalFiles() != null && !full.getAdditionalFiles().isEmpty();
        if (!hasPrimary && !hasAdditional) return null;

        Div card = new Div();
        card.addClassName("student-parent-files-card");

        Span roleChip = new Span(I18n.t("parent.selection." + role.name()));
        roleChip.addClassName("status-chip");
        roleChip.addClassName("status-chip--info");
        card.add(roleChip);

        // ── Principal (primary) document ────────────────────────────
        if (hasPrimary) {
            VerticalLayout primary = PilotDialogLayout.section(
                    I18n.t("parent.dialog.details.section.primary.document"), VaadinIcon.FILE_TEXT_O);

            OneFilesManager primaryFile = OneFilesManager.create()
                    .readOnly(true)
                    .downloader((fileId, version) -> parentService.downloadFile(full.getId(), null))
                    .build();
            primaryFile.setFile(full.getOriginalFileName(), full.getMimetype(), full.getId());

            primary.add(primaryFile);
            card.add(primary);
        }

        // ── Additional files ────────────────────────────────────────
        if (hasAdditional) {
            VerticalLayout multi = PilotDialogLayout.section(
                    I18n.t("parent.dialog.details.section.additional.files"), VaadinIcon.FILE);

            AdditionalFilesManager<?> additionalFiles = AdditionalFilesManager
                    .from(full.getAdditionalFiles())
                    .emptyMessage(I18n.t("parent.dialog.details.files.empty"))
                    .readOnly(true)
                    .downloader((fileId, version) -> parentService.download(full.getId(), fileId, version))
                    .build();

            multi.add(additionalFiles);
            card.add(multi);
        }

        return card;
    }

    /* ══════════════════════════════════════════════════════════════
     * Row 3+ — Family unit card(s): situation, responsibilities, notes
     * ══════════════════════════════════════════════════════════════ */

    private Component buildLinkCard(StudentParentLinkDto link, int index, int total) {
        Div card = new Div();
        card.addClassName("student-parent-link-card");

        String title = I18n.t("student.parents.unit");
        Span heading = new Span(total > 1 ? title + " " + index : title);
        heading.addClassName("student-parent-link-card__title");

        Div grid = createDetailGrid();
        addTagField(grid, VaadinIcon.USERS, I18n.t("student.parents.situation"),
                link.getSituation() == null ? null : PilotEnumTag.of(link.getSituation(), "parent.situation"));
        addSelectionField(grid, VaadinIcon.PHONE, "student.parents.primary.contact", link.getPrimaryContact());
        addSelectionField(grid, VaadinIcon.WALLET, "student.parents.financial.responsible",
                link.getFinancialResponsible());
        addSelectionField(grid, VaadinIcon.SHIELD, "student.parents.legal.guardian", link.getLegalGuardian());
        addSelectionField(grid, VaadinIcon.AMBULANCE, "student.parents.emergency.contact",
                link.getEmergencyContact());

        card.add(heading, grid);

        if (StringUtils.hasText(link.getNotes())) {
            Span notesLabel = new Span(I18n.t("student.parents.notes"));
            notesLabel.addClassName("wams-card__detail-field-label");
            Span notes = new Span(link.getNotes());
            notes.addClassName("student-parent-link-card__notes");
            card.add(notesLabel, notes);
        }
        return card;
    }

    private Component emptyUnitsCard() {
        Div card = new Div(new Span(I18n.t("student.dialog.details.parents.empty")));
        card.addClassNames("student-parent-link-card", "student-parent-card__empty");
        return card;
    }

    private void addSelectionField(Div grid, VaadinIcon icon, String labelKey, IEnumParentSelection.Types selection) {
        addTagField(grid, icon, I18n.t(labelKey),
                selection == null ? null : PilotEnumTag.of(selection, "parent.selection"));
    }

    private void addTagField(Div grid, VaadinIcon icon, String label, Component tag) {
        if (tag != null) {
            grid.add(PilotEnumTag.detailField(icon, label, tag));
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Data and photo
     * ══════════════════════════════════════════════════════════════ */

    private ParentMinDto withDetails(ParentMinDto parent) {
        if (parent instanceof ParentDto || parent.getId() == null || parentService == null) {
            return parent;
        }
        try {
            ResponseEntity<ParentDto> response = parentService.findById(parent.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception ex) {
            log.warn("Failed to load parent {} details", parent.getId(), ex);
        }
        return parent;
    }

    /**
     * Large, square, rounded photo: the downloaded image, else the static path, else a neutral placeholder.
     */
    private Component photo(Long parentId, String imagePath, String name) {
        StreamResource resource = downloadPhoto(parentId);
        if (resource != null || StringUtils.hasText(imagePath)) {
            Image image = new Image();
            if (resource != null) {
                image.setSrc(resource);
            } else {
                image.setSrc(imagePath);
            }
            image.setAlt(name);
            image.addClassName("student-parent-card__photo");
            return image;
        }
        Div placeholder = new Div(VaadinIcon.USER.create());
        placeholder.addClassNames("student-parent-card__photo", "student-parent-card__photo--empty");
        return placeholder;
    }

    private StreamResource downloadPhoto(Long parentId) {
        if (parentId == null || parentService == null) {
            return null;
        }
        try {
            ResponseEntity<Resource> response = parentService.downloadImage(parentId);
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                byte[] bytes = response.getBody().getContentAsByteArray();
                if (bytes.length > 0) {
                    return new StreamResource("parent_" + parentId + ".jpg", () -> new ByteArrayInputStream(bytes));
                }
            }
        } catch (Exception ex) {
            log.warn("Failed to download the photo of parent {}", parentId, ex);
        }
        return null;
    }
}