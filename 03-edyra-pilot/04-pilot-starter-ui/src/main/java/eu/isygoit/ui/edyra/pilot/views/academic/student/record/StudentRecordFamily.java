package eu.isygoit.ui.edyra.pilot.views.academic.student.record;

import com.vaadin.flow.component.Component;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * The parents of a student with every detail and the photo: loaded once (details and photos are fetched from the
 * parent service) and shared by the record view and the printed PDF.
 */
@Slf4j
final class StudentRecordFamily {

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
            return new Parent(roleLabel, I18n.t("student.parents.dialog.none"), null, null, List.of(), true);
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
        return new Parent(roleLabel, name(parent), parent.getCode(), photo, details, false);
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

    /**
     * Father and mother cards (large square rounded photo, name, code, all details) for each family unit.
     */
    static Component view(List<Unit> units) {
        Div root = new Div();
        root.addClassName("record-family");
        for (Unit unit : units) {
            if (unit.title() != null) {
                Span title = new Span(unit.title());
                title.addClassName("record-family__title");
                root.add(title);
            }
            Div grid = new Div(card(unit.father()), card(unit.mother()));
            grid.addClassName("student-parents-grid");
            root.add(grid);
        }
        return root;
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
     * Screen rendering
     * ══════════════════════════════════════════════════════════════ */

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

    /**
     * One parent card. {@code details} are label/value pairs (empty values already dropped).
     */
    record Parent(String role, String name, String code, byte[] photo, List<Detail> details, boolean missing) {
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
