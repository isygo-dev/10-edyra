package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.enums.IEnumStudentCategory;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Pickers shared by the student create/update dialogs for the DTO fields that
 * reference other entities (levels, classes) or an enumerated String
 * (studentCategory).
 */
@Slf4j
final class StudentAcademicPickers {

    private StudentAcademicPickers() {
    }

    /* ---- studentCategory (String in the DTO, enum-backed in the UI) ---- */

    static ComboBox<String> categoryCombo() {
        ComboBox<String> combo = new ComboBox<>(I18n.t("student.field.category"));
        combo.setItems(java.util.Arrays.stream(IEnumStudentCategory.Types.values())
                .map(Enum::name)
                .toList());
        combo.setItemLabelGenerator(StudentAcademicPickers::categoryLabel);
        combo.setClearButtonVisible(true);
        return combo;
    }

    /**
     * Selects the stored value; a legacy free-text value that is not in the enum
     * is kept as an extra item so that it is not silently lost on save.
     */
    static void selectCategory(ComboBox<String> combo, String value) {
        if (value == null || value.isBlank()) {
            combo.clear();
            return;
        }
        List<String> items = new ArrayList<>(combo.getListDataView().getItems().toList());
        if (!items.contains(value)) {
            items.add(value);
            combo.setItems(items);
        }
        combo.setValue(value);
    }

    static String categoryLabel(String value) {
        try {
            IEnumStudentCategory.Types.valueOf(value);
            return I18n.t("student.category." + value);
        } catch (IllegalArgumentException legacyValue) {
            return value;
        }
    }

    /* ---- levels ---- */

    static MultiSelectComboBox<SchoolLevelMinDto> levelPicker(SchoolLevelServiceApi service) {
        MultiSelectComboBox<SchoolLevelMinDto> picker =
                new MultiSelectComboBox<>(I18n.t("student.field.levels"));
        picker.setItemLabelGenerator(l -> label(l.getCode(), l.getName()));
        picker.setItems(load(() -> service.findAllList().getBody()));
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

    /* ---- classes ---- */

    static MultiSelectComboBox<SchoolClassMinDto> classPicker(SchoolClassServiceApi service) {
        MultiSelectComboBox<SchoolClassMinDto> picker =
                new MultiSelectComboBox<>(I18n.t("student.field.classes"));
        picker.setItemLabelGenerator(c -> label(c.getCode(), c.getName()));
        picker.setItems(load(() -> service.findAllList().getBody()));
        return picker;
    }

    static void selectClasses(MultiSelectComboBox<SchoolClassMinDto> picker, List<SchoolClassDto> current) {
        if (current == null || current.isEmpty()) {
            return;
        }
        Map<Object, SchoolClassMinDto> items = new LinkedHashMap<>();
        picker.getListDataView().getItems().forEach(i -> items.put(key(i.getId(), i.getName()), i));
        for (SchoolClassDto schoolClass : current) {
            items.putIfAbsent(key(schoolClass.getId(), schoolClass.getName()), schoolClass);
        }
        picker.setItems(new ArrayList<>(items.values()));
        picker.select(current.stream()
                .map(c -> items.get(key(c.getId(), c.getName())))
                .toList());
    }

    static List<SchoolClassDto> toClassDtos(Set<SchoolClassMinDto> selected) {
        if (selected == null) {
            return List.of();
        }
        return selected.stream()
                .map(c -> c instanceof SchoolClassDto full ? full : SchoolClassDto.builder()
                        .id(c.getId())
                        .code(c.getCode())
                        .name(c.getName())
                        .section(c.getSection())
                        .maxStudents(c.getMaxStudents())
                        .status(c.getStatus())
                        .schoolLevel(c.getSchoolLevel())
                        .schoolYear(c.getSchoolYear())
                        .studentCount(c.getStudentCount())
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

    private static <T> List<T> load(java.util.function.Supplier<List<T>> loader) {
        try {
            List<T> items = loader.get();
            return items == null ? List.of() : items;
        } catch (Exception e) {
            log.warn("Failed to load picker items", e);
            return List.of();
        }
    }
}
