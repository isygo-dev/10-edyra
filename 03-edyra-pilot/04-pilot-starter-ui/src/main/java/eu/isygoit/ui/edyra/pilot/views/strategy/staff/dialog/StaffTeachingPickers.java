package eu.isygoit.ui.edyra.pilot.views.strategy.staff.dialog;

import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Pickers shared by the staff create/update dialogs for the teaching fields that
 * reference other entities: {@code mainSubject} (single), {@code secondarySubjects}
 * (multiple) and {@code teachingLevels} (multiple).
 *
 * <p>All three pickers are {@link MultiSelectComboBox} so the selected values
 * render as chips. The main subject picker enforces single selection through a
 * value-change listener.
 *
 * <p>Labels display the <b>name only</b> — codes are technical identifiers and
 * are intentionally hidden from the user (the code is still stored on the DTO).
 *
 * <p><b>Note on per-level data.</b> Following the Subject redesign,
 * {@link SubjectMinDto} no longer carries {@code weeklyHours} or
 * {@code coefficient} — those are now on
 * {@link eu.isygoit.dto.data.SubjectForLevelDto}. The picker therefore stores
 * only the subject code / name / category / status on the DTO; the per-level
 * plan is managed in the Subject editor, not here.
 */
@Slf4j
final class StaffTeachingPickers {

    private StaffTeachingPickers() {
    }

    /* ──── subjects ──────────────────────────────────────────────── */

    /**
     * Multi-select picker for secondary subjects. Selected items are shown as chips.
     */
    static MultiSelectComboBox<SubjectMinDto> subjectPicker(SubjectServiceApi service) {
        MultiSelectComboBox<SubjectMinDto> picker =
                new MultiSelectComboBox<>(I18n.t("staff.field.secondarySubjects"));
        picker.setItemLabelGenerator(s -> label(s.getCode(), s.getName()));
        picker.setItems(load(() -> service == null ? null : service.findAllList().getBody()));
        return picker;
    }

    /**
     * Single-select picker for the main subject. Built on
     * {@link MultiSelectComboBox} so the selected item renders as a chip; a
     * value-change listener keeps only the most recently added item.
     */
    static MultiSelectComboBox<SubjectMinDto> singleSubjectPicker(SubjectServiceApi service) {
        MultiSelectComboBox<SubjectMinDto> picker =
                new MultiSelectComboBox<>(I18n.t("staff.field.mainSubject"));
        picker.setItemLabelGenerator(s -> label(s.getCode(), s.getName()));
        picker.setItems(load(() -> service == null ? null : service.findAllList().getBody()));

        picker.addValueChangeListener(event -> {
            Set<SubjectMinDto> value = event.getValue();
            if (value == null || value.size() <= 1) return;
            SubjectMinDto latest = value.stream()
                    .filter(item -> !event.getOldValue().contains(item))
                    .findFirst()
                    .orElseGet(() -> value.iterator().next());
            picker.setValue(Collections.singleton(latest));
        });
        return picker;
    }

    static void selectSubjects(MultiSelectComboBox<SubjectMinDto> picker, List<SubjectDto> current) {
        if (current == null || current.isEmpty()) return;

        Map<Object, SubjectMinDto> items = new LinkedHashMap<>();
        picker.getListDataView().getItems().forEach(i -> items.put(key(i.getId(), i.getCode()), i));
        for (SubjectDto subject : current) {
            items.putIfAbsent(key(subject.getId(), subject.getCode()), subject);
        }
        picker.setItems(new ArrayList<>(items.values()));
        picker.select(current.stream()
                .map(s -> items.get(key(s.getId(), s.getCode())))
                .filter(Objects::nonNull)
                .toList());
    }

    /**
     * Preselects the main subject from {@code current} (full DTO) when present,
     * otherwise matches the {@code fallbackCode} against the picker items.
     */
    static void selectSingleSubject(MultiSelectComboBox<SubjectMinDto> picker,
                                    SubjectDto current, String fallbackCode) {
        if (current == null && (fallbackCode == null || fallbackCode.isBlank())) {
            picker.clear();
            return;
        }

        Map<Object, SubjectMinDto> items = new LinkedHashMap<>();
        picker.getListDataView().getItems().forEach(i -> items.put(key(i.getId(), i.getCode()), i));
        if (current != null) {
            items.putIfAbsent(key(current.getId(), current.getCode()), current);
        }
        picker.setItems(new ArrayList<>(items.values()));

        SubjectMinDto match = current != null
                ? items.get(key(current.getId(), current.getCode()))
                : null;
        if (match == null && fallbackCode != null && !fallbackCode.isBlank()) {
            match = items.values().stream()
                    .filter(s -> fallbackCode.equals(s.getCode()))
                    .findFirst()
                    .orElse(null);
        }

        if (match != null) {
            picker.select(match);
        } else {
            picker.clear();
        }
    }

    static List<SubjectDto> toSubjectDtos(Set<SubjectMinDto> selected) {
        if (selected == null) return List.of();
        return selected.stream()
                .map(StaffTeachingPickers::toSubjectDto)
                .collect(Collectors.toList());
    }

    /**
     * Returns the single selected subject as a full DTO, or {@code null}.
     */
    static SubjectDto toMainSubject(Set<SubjectMinDto> selected) {
        if (selected == null || selected.isEmpty()) return null;
        return toSubjectDto(selected.iterator().next());
    }

    /**
     * Widens a picker item to a {@link SubjectDto}.
     *
     * <p>{@code weeklyHours} and {@code coefficient} are <b>not</b> copied —
     * they were removed from {@link SubjectMinDto} when the per-level plan
     * moved to {@link eu.isygoit.dto.data.SubjectForLevelDto}. Copying them
     * was wrong even before the redesign: the picker's item is a catalogue
     * projection and has no per-level context.
     */
    private static SubjectDto toSubjectDto(SubjectMinDto s) {
        if (s == null) return null;
        if (s instanceof SubjectDto full) return full;
        return SubjectDto.builder()
                .id(s.getId())
                .code(s.getCode())
                .name(s.getName())
                .category(s.getCategory())
                .status(s.getStatus())
                .build();
    }

    /* ──── school levels ─────────────────────────────────────────── */

    static MultiSelectComboBox<SchoolLevelMinDto> levelPicker(SchoolLevelServiceApi service) {
        MultiSelectComboBox<SchoolLevelMinDto> picker =
                new MultiSelectComboBox<>(I18n.t("staff.field.teachingLevels"));
        picker.setItemLabelGenerator(l -> label(l.getCode(), l.getName()));
        picker.setItems(load(() -> service == null ? null : service.findAllList().getBody()));
        return picker;
    }

    static void selectLevels(MultiSelectComboBox<SchoolLevelMinDto> picker, List<SchoolLevelDto> current) {
        if (current == null || current.isEmpty()) return;

        Map<Object, SchoolLevelMinDto> items = new LinkedHashMap<>();
        picker.getListDataView().getItems().forEach(i -> items.put(key(i.getId(), i.getCode()), i));
        for (SchoolLevelDto level : current) {
            items.putIfAbsent(key(level.getId(), level.getCode()), level);
        }
        picker.setItems(new ArrayList<>(items.values()));
        picker.select(current.stream()
                .map(l -> items.get(key(l.getId(), l.getCode())))
                .filter(Objects::nonNull)
                .toList());
    }

    static List<SchoolLevelDto> toLevelDtos(Set<SchoolLevelMinDto> selected) {
        if (selected == null) return List.of();
        return selected.stream()
                .map(l -> l instanceof SchoolLevelDto full ? full : SchoolLevelDto.builder()
                        .id(l.getId())
                        .code(l.getCode())
                        .name(l.getName())
                        .cycle(l.getCycle())
                        .orderIndex(l.getOrderIndex())
                        .status(l.getStatus())
                        .build())
                .collect(Collectors.toList());
    }

    /* ──── helpers ───────────────────────────────────────────────── */

    private static Object key(Long id, String fallback) {
        return id != null ? id : fallback;
    }

    /**
     * Display label for a subject / level: <b>name only</b>, no code.
     * Falls back to the code when the name is missing (defensive — a picker
     * chip must never be empty).
     */
    private static String label(String code, String name) {
        if (name != null && !name.isBlank()) {
            return name;
        }
        return Objects.toString(code, "");
    }

    private static <T> List<T> load(Supplier<List<T>> loader) {
        try {
            List<T> items = loader.get();
            return items == null ? List.of() : items;
        } catch (Exception e) {
            log.warn("Failed to load picker items", e);
            return List.of();
        }
    }
}