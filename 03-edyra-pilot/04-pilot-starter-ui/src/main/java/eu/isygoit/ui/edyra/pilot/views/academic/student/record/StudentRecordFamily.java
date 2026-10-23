package eu.isygoit.ui.edyra.pilot.views.academic.student.record;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentParentLinkDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.notification.AppNotifications;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * The parents of a student with every detail and the photo: loaded once (details, photos and files are fetched from
 * the parent service) and shared by the record view and the printed PDF.
 *
 * <p>Each parent carries its files (principal document + additional files). On screen they are rendered as
 * <b>separate cards below the info cards</b>, one column per parent — the whole row is skipped when neither parent
 * has files. In the PDF they appear as label/value rows at the bottom of each parent card.
 */
@Slf4j
final class StudentRecordFamily {

    private static final String DOWNLOAD_JS =
            "const bytes = Uint8Array.from(atob($0), c => c.charCodeAt(0));"
                    + "const a = document.createElement('a');"
                    + "a.href = URL.createObjectURL(new Blob([bytes], {type: $2}));"
                    + "a.download = $1; document.body.appendChild(a); a.click();"
                    + "setTimeout(() => { URL.revokeObjectURL(a.href); a.remove(); }, 1000);";

    private StudentRecordFamily() {
    }

    static List<Unit> load(StudentDto student, ParentFacadeServiceApi parentService) {
        List<StudentParentLinkDto> links = student.getParents() == null ? List.of() : student.getParents();
        Map<Object, Parent> cache = new HashMap<>();
        List<Unit> units = new ArrayList<>();
        for (int i = 0; i < links.size(); i++) {
            StudentParentLinkDto link = links.get(i);
            String title = links.size() > 1 ? I18n.t("student.parents.unit") + " " + (i + 1) : null;
            units.add(new Unit(title,
                    parent("FATHER", link.getFatherRef(), link.getFather(), parentService, cache),
                    parent("MOTHER", link.getMotherRef(), link.getMother(), parentService, cache)));
        }
        return units;
    }

    private static Parent parent(String role, ParentMinDto ref, String code, ParentFacadeServiceApi service,
                                 Map<Object, Parent> cache) {
        String roleLabel = I18n.t("parent.selection." + role);
        ParentMinDto slot = ref != null ? ref
                : StringUtils.hasText(code) ? ParentMinDto.builder().code(code).build() : null;
        if (slot == null) {
            return new Parent(roleLabel, I18n.t("student.parents.dialog.none"),
                    null, null, null, List.of(), true, null);
        }
        Object key = slot.getId() != null ? slot.getId() : slot.getCode();
        return cache.computeIfAbsent(key, k -> build(roleLabel, slot, service));
    }

    private static Parent build(String roleLabel, ParentMinDto slot, ParentFacadeServiceApi service) {
        ParentMinDto parent = slot;
        byte[] photo = null;
        if (slot.getId() != null && service != null) {
            try {
                ResponseEntity<ParentDto> response = service.findById(slot.getId());
                if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    parent = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to load parent {} details", slot.getId(), ex);
            }
            try {
                ResponseEntity<Resource> response = service.downloadImage(slot.getId());
                if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    byte[] bytes = response.getBody().getContentAsByteArray();
                    photo = bytes.length > 0 ? bytes : null;
                }
            } catch (Exception ex) {
                log.warn("Failed to download the photo of parent {}", slot.getId(), ex);
            }
        }

        List<Detail> details = new ArrayList<>();
        add(details, "parent.field.phone", parent.getPhone(), true);
        add(details, "parent.field.email", parent.getEmail());
        if (parent instanceof ParentDto full) {
            add(details, "parent.field.phone.alt", full.getPhoneAlt(), true);
            add(details, "parent.field.occupation", full.getOccupation());
            add(details, "parent.field.employer", full.getEmployer());
            add(details, "parent.field.address", address(full));
            add(details, "parent.field.nationality", full.getNationality());
            add(details, "parent.field.birth.date", StudentRecordModel.date(full.getBirthDate()), true);
            add(details, "parent.field.national.id", full.getNationalId());
        }

        Files files = extractFiles(parent);

        return new Parent(roleLabel, name(parent), parent.getCode(), parent.getId(),
                photo, details, false, files);
    }

    /**
     * Extracts the files metadata from a fully resolved {@link ParentDto}. Returns {@code null} when the parent
     * has no file at all (nothing to render, and the caller can skip its placeholder cell too).
     */
    private static Files extractFiles(ParentMinDto parent) {
        if (!(parent instanceof ParentDto full)) {
            return null;
        }
        String primaryName = full.getOriginalFileName();
        String primaryType = full.getType();
        List<FileEntry> additional = new ArrayList<>();
        if (full.getAdditionalFiles() != null) {
            for (var f : full.getAdditionalFiles()) {
                if (f != null && StringUtils.hasText(f.getOriginalFileName())) {
                    additional.add(new FileEntry(f.getId(), f.getOriginalFileName(), f.getSize()));
                }
            }
        }
        if (!StringUtils.hasText(primaryName) && additional.isEmpty()) {
            return null;
        }
        return new Files(primaryName, primaryType, additional);
    }

    private static void add(List<Detail> details, String labelKey, String value) {
        add(details, labelKey, value, false);
    }

    private static void add(List<Detail> details, String labelKey, String value, boolean forceLtr) {
        if (StringUtils.hasText(value)) {
            details.add(new Detail(I18n.t(labelKey), value, forceLtr));
        }
    }

    private static String name(ParentMinDto parent) {
        String name = Stream.of(parent.getFirstName(), parent.getLastName())
                .filter(StringUtils::hasText).reduce((a, b) -> a + " " + b).orElse("");
        if (parent instanceof ParentDto full && StringUtils.hasText(full.getTitle()) && !name.isEmpty()) {
            name = full.getTitle().trim() + " " + name;
        }
        return !name.isEmpty() ? name : StringUtils.hasText(parent.getCode()) ? parent.getCode() : "-";
    }

    private static String address(ParentDto parent) {
        String cityLine = Stream.of(parent.getPostalCode(), parent.getCity())
                .filter(StringUtils::hasText).reduce((a, b) -> a + " " + b).orElse("");
        return Stream.of(parent.getAddress(), cityLine, parent.getCountry())
                .filter(StringUtils::hasText).reduce((a, b) -> a + ", " + b).orElse(null);
    }

    /* ══════════════════════════════════════════════════════════════
     * Screen rendering
     * ══════════════════════════════════════════════════════════════ */

    static Component view(List<Unit> units, ParentFacadeServiceApi service) {
        Div root = new Div();
        root.addClassName("record-family");
        for (Unit unit : units) {
            if (unit.title() != null) {
                Span title = new Span(unit.title());
                title.addClassName("record-family__title");
                root.add(title);
            }

            // Info cards row (father | mother)
            Div infoGrid = new Div(card(unit.father()), card(unit.mother()));
            infoGrid.addClassName("student-parents-grid");
            root.add(infoGrid);

            // Files cards row — only when at least one parent has files
            boolean fatherHasFiles = hasFiles(unit.father()) && service != null;
            boolean motherHasFiles = hasFiles(unit.mother()) && service != null;
            if (fatherHasFiles || motherHasFiles) {
                Div filesGrid = new Div();
                filesGrid.addClassName("student-parents-files-grid");
                filesGrid.add(fatherHasFiles ? filesCard(unit.father(), service) : spacer());
                filesGrid.add(motherHasFiles ? filesCard(unit.mother(), service) : spacer());
                root.add(filesGrid);
            }
        }
        return root;
    }

    private static boolean hasFiles(Parent parent) {
        return parent != null
                && !parent.missing()
                && parent.id() != null
                && parent.files() != null
                && parent.files().hasAny();
    }

    private static Component card(Parent parent) {
        Div card = new Div();
        card.addClassNames("student-parent-card", "record-parent-card");

        Span role = new Span(parent.role());
        role.addClassNames("status-chip", "status-chip--info");

        Div photoWrap = new Div(photo(parent));
        photoWrap.addClassName("student-parent-card__photo-wrap");

        Span name = new Span(parent.name());
        name.addClassName(parent.missing() ? "student-parent-card__empty" : "student-parent-card__name");

        Div chips = new Div(role);
        chips.addClassName("student-parent-card__chips");
        if (StringUtils.hasText(parent.code())) {
            Span code = new Span(parent.code());
            code.addClassNames("status-chip", "status-chip--neutral");
            chips.add(code);
        }
        card.add(photoWrap, name, chips);

        if (!parent.details().isEmpty()) {
            Div fields = new Div();
            fields.addClassName("record-parent-card__details");
            for (Detail detail : parent.details()) {
                Span label = new Span(detail.label());
                label.addClassName("record-field__label");
                Span value = new Span(detail.forceLtr()
                        ? PhoneField.forDisplay(detail.value()) : detail.value());
                value.addClassName("record-field__value");
                Div field = new Div(label, value);
                field.addClassName("record-field");
                fields.add(field);
            }
            card.add(fields);
        }
        return card;
    }

    /* ══════════════════════════════════════════════════════════════
     * Files card (per parent) — principal document + additional files
     * ══════════════════════════════════════════════════════════════ */

    private static Component filesCard(Parent parent, ParentFacadeServiceApi service) {
        Div card = new Div();
        card.addClassNames("student-parent-files-card", "record-parent-files-card");

        Span role = new Span(parent.role());
        role.addClassNames("status-chip", "status-chip--info");
        card.add(role);

        Files files = parent.files();
        if (StringUtils.hasText(files.primaryFileName())) {
            card.add(downloadRow(
                    I18n.t("student.field.primary.document"),
                    files.primaryFileName(),
                    null,
                    () -> service.downloadFile(parent.id(), null),
                    files.primaryFileName()));
        }
        for (FileEntry file : files.additional()) {
            card.add(downloadRow(
                    I18n.t("student.field.additional.files"),
                    file.name(),
                    file.size(),
                    () -> service.download(parent.id(), file.id(), null),
                    file.name()));
        }
        return card;
    }

    private static Component downloadRow(String kind, String name, Long size,
                                         Supplier<ResponseEntity<Resource>> loader, String fileName) {
        Span kindSpan = new Span(kind);
        kindSpan.addClassName("record-field__label");
        Span nameSpan = new Span(name);
        nameSpan.addClassName("record-docs__name");
        nameSpan.getElement().setAttribute("title", name);
        Div text = new Div(kindSpan, nameSpan);
        text.addClassName("record-docs__text");

        Div icon = new Div(VaadinIcon.FILE_TEXT_O.create());
        icon.addClassName("record-docs__icon");

        Div row = new Div(icon, text);
        row.addClassName("record-docs__row");

        if (size != null && size > 0) {
            Span sizeSpan = new Span(humanSize(size));
            sizeSpan.addClassName("record-docs__size");
            row.add(sizeSpan);
        }

        Button download = new Button(VaadinIcon.DOWNLOAD.create());
        download.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        download.setAriaLabel(I18n.t("record.pdf.download"));
        download.addClickListener(e -> download(loader, fileName));
        row.add(download);
        return row;
    }

    private static void download(Supplier<ResponseEntity<Resource>> loader, String fileName) {
        try {
            ResponseEntity<Resource> response = loader.get();
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                byte[] bytes = response.getBody().getContentAsByteArray();
                MediaType type = response.getHeaders().getContentType();
                UI.getCurrent().getPage().executeJs(DOWNLOAD_JS, Base64.getEncoder().encodeToString(bytes),
                        fileName, type != null ? type.toString() : "application/octet-stream");
                return;
            }
        } catch (Exception ex) {
            log.warn("Failed to download the parent document {}", fileName, ex);
        }
        AppNotifications.error(I18n.t("record.docs.download.error"));
    }

    private static String humanSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        return kb < 1024 ? String.format("%.0f KB", kb) : String.format("%.1f MB", kb / 1024.0);
    }

    private static Div spacer() {
        Div placeholder = new Div();
        placeholder.addClassName("student-parent-files-card--empty");
        return placeholder;
    }

    private static Component photo(Parent parent) {
        if (parent.photo() != null) {
            byte[] bytes = parent.photo();
            Image image = new Image(new StreamResource("parent_" + System.identityHashCode(bytes) + ".jpg",
                    () -> new ByteArrayInputStream(bytes)), parent.name());
            image.addClassName("student-parent-card__photo");
            return image;
        }
        Div placeholder = new Div(VaadinIcon.USER.create());
        placeholder.addClassNames("student-parent-card__photo", "student-parent-card__photo--empty");
        return placeholder;
    }

    /* ══════════════════════════════════════════════════════════════
     * Records
     * ══════════════════════════════════════════════════════════════ */

    /**
     * One parent card. {@code id} is used for downloads. {@code files} is {@code null} when the parent has no file
     * at all — the files card is then skipped entirely.
     */
    record Parent(String role, String name, String code, Long id, byte[] photo,
                  List<Detail> details, boolean missing, Files files) {
    }

    /**
     * Files attached to a parent: the principal (primary) document and the additional files.
     */
    record Files(String primaryFileName, String primaryType, List<FileEntry> additional) {

        boolean hasAny() {
            return StringUtils.hasText(primaryFileName) || (additional != null && !additional.isEmpty());
        }
    }

    /**
     * One additional file of a parent — {@code id} for the download, {@code name} for display, {@code size} in bytes
     * (may be {@code null}).
     */
    record FileEntry(Long id, String name, Long size) {
    }

    /**
     * One label/value row of a parent card. {@code forceLtr} is for values that must never be
     * bidi-reordered regardless of document/page direction (e.g. a phone number).
     */
    record Detail(String label, String value, boolean forceLtr) {
    }

    /**
     * A family unit: its father and mother ({@code null} parents are given as {@code missing} cards).
     */
    record Unit(String title, Parent father, Parent mother) {
    }
}