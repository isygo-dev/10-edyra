package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Pickers shared by the staff create/update dialogs for the teaching fields that
 * reference other entities: {@code secondarySubjects} (subjects) and
 * {@code teachingLevels} (school levels).
 */
@Slf4j
final class StaffTeachingPickers {

    private StaffTeachingPickers() {
    }

    /* ---- subjects ---- */

    static MultiSelectComboBox<SubjectMinDto> subjectPicker(SubjectServiceApi service) {
        MultiSelectComboBox<SubjectMinDto> picker =
                new MultiSelectComboBox<>(I18n.t("staff.field.secondarySubjects"));
        picker.setItemLabelGenerator(s -> label(s.getCode(), s.getName()));
        picker.setItems(load(() -> service == null ? null : service.findAllList().getBody()));
        return picker;
    }

    static void selectSubjects(MultiSelectComboBox<SubjectMinDto> picker, List<SubjectDto> current) {
        if (current == null || current.isEmpty()) {
            return;
        }
        Map<Object, SubjectMinDto> items = new LinkedHashMap<>();
        picker.getListDataView().getItems().forEach(i -> items.put(key(i.getId(), i.getCode()), i));
        for (SubjectDto subject : current) {
            items.putIfAbsent(key(subject.getId(), subject.getCode()), subject);
        }
        picker.setItems(new ArrayList<>(items.values()));
        picker.select(current.stream()
                .map(s -> items.get(key(s.getId(), s.getCode())))
                .toList());
    }

    static List<SubjectDto> toSubjectDtos(Set<SubjectMinDto> selected) {
        if (selected == null) {
            return List.of();
        }
        return selected.stream()
                .map(s -> s instanceof SubjectDto full ? full : SubjectDto.builder()
                        .id(s.getId())
                        .code(s.getCode())
                        .name(s.getName())
                        .weeklyHours(s.getWeeklyHours())
                        .coefficient(s.getCoefficient())
                        .category(s.getCategory())
                        .status(s.getStatus())
                        .build())
                .collect(Collectors.toList());
    }

    /* ---- school levels ---- */

    static MultiSelectComboBox<SchoolLevelMinDto> levelPicker(SchoolLevelServiceApi service) {
        MultiSelectComboBox<SchoolLevelMinDto> picker =
                new MultiSelectComboBox<>(I18n.t("staff.field.teachingLevels"));
        picker.setItemLabelGenerator(l -> label(l.getCode(), l.getName()));
        picker.setItems(load(() -> service == null ? null : service.findAllList().getBody()));
        return picker;
    }

    static void selectLevels(MultiSelectComboBox<SchoolLevelMinDto> picker, List<SchoolLevelDto> current) {
        if (current == null || current.isEmpty()) {
            return;
        }
        Map<Object, SchoolLevelMinDto> items = new LinkedHashMap<>();
        picker.getListDataView().getItems().forEach(i -> items.put(key(i.getId(), i.getCode()), i));
        for (SchoolLevelDto level : current) {
            items.putIfAbsent(key(level.getId(), level.getCode()), level);
        }
        picker.setItems(new ArrayList<>(items.values()));
        picker.select(current.stream()
                .map(l -> items.get(key(l.getId(), l.getCode())))
                .toList());
    }

    static List<SchoolLevelDto> toLevelDtos(Set<SchoolLevelMinDto> selected) {
        if (selected == null) {
            return List.of();
        }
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

    /* ---- helpers ---- */

    private static Object key(Long id, String fallback) {
        return id != null ? id : fallback;
    }

    private static String label(String code, String name) {
        if (code == null || code.isBlank()) {
            return Objects.toString(name, "");
        }
        return name == null || name.isBlank() ? code : code + " - " + name;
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
