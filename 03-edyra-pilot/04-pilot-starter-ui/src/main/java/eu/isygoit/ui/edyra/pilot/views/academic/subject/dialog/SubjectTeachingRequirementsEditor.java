package eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.*;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.*;

/**
 * Manages the timetable requirements owned by a subject across school years.
 * Requirements are staged in the dialog and persisted only after the subject
 * itself has been saved and has a server-assigned code.
 */
@Slf4j
final class SubjectTeachingRequirementsEditor extends VerticalLayout {

    private static final String REQUIREMENT_KEY = "timetable.planning.requirement.";

    private final TeachingRequirementServiceApi requirementService =
            SpringContextUtil.getBean(TeachingRequirementServiceApi.class);
    private final SchoolYearServiceApi schoolYearService =
            SpringContextUtil.getBean(SchoolYearServiceApi.class);
    private final SchoolClassServiceApi schoolClassService =
            SpringContextUtil.getBean(SchoolClassServiceApi.class);
    private final TeachingGroupServiceApi teachingGroupService =
            SpringContextUtil.getBean(TeachingGroupServiceApi.class);
    private final TeacherServiceApi teacherService =
            SpringContextUtil.getBean(TeacherServiceApi.class);
    private final RoomServiceApi roomService =
            SpringContextUtil.getBean(RoomServiceApi.class);
    private final boolean readOnly;

    private final ComboBox<SchoolYearMinDto> schoolYear =
            new ComboBox<>(I18n.t("school.year.field.name"));
    private final ComboBox<SchoolClassMinDto> schoolClass =
            new ComboBox<>(I18n.t(REQUIREMENT_KEY + "class"));
    private final ComboBox<TeachingGroupDto> teachingGroup =
            new ComboBox<>(I18n.t(REQUIREMENT_KEY + "group"));
    private final TextField subjectField = new TextField(I18n.t(REQUIREMENT_KEY + "subject"));
    private final TextField requirementName = new TextField(I18n.t(REQUIREMENT_KEY + "name"));
    private final IntegerField sessionsPerWeek = new IntegerField(I18n.t(REQUIREMENT_KEY + "sessions"));
    private final IntegerField sessionDuration = new IntegerField(I18n.t(REQUIREMENT_KEY + "duration"));
    private final IntegerField consecutiveSlots = new IntegerField(I18n.t(REQUIREMENT_KEY + "consecutive"));
    private final ComboBox<TeachingRequirementDto.PreferredPeriod> preferredPeriod =
            new ComboBox<>(I18n.t(REQUIREMENT_KEY + "period"));
    private final IntegerField maxSessionsPerDay = new IntegerField(I18n.t(REQUIREMENT_KEY + "maxPerDay"));
    private final ComboBox<IEnumRoomType.Types> requiredRoomType =
            new ComboBox<>(I18n.t(REQUIREMENT_KEY + "roomType"));
    private final MultiSelectComboBox<String> requiredRoomFeatures =
            new MultiSelectComboBox<>(I18n.t(REQUIREMENT_KEY + "roomFeatures"));
    private final Checkbox requiresAccessibleRoom =
            new Checkbox(I18n.t(REQUIREMENT_KEY + "accessibleRoom"));
    private final MultiSelectComboBox<TeacherMinDto> candidateTeachers =
            new MultiSelectComboBox<>(I18n.t(REQUIREMENT_KEY + "candidates"));
    private final Grid<TeachingRequirementDto> requirementsGrid = new Grid<>();
    private final Paragraph emptyState =
            new Paragraph(I18n.t("subject.timetable.requirements.empty"));
    private final Paragraph loadError =
            new Paragraph(I18n.t("subject.timetable.requirements.load.error"));

    private final List<SchoolYearMinDto> schoolYears = new ArrayList<>();
    private final List<SchoolClassMinDto> classes = new ArrayList<>();
    private final List<TeachingGroupDto> groups = new ArrayList<>();
    private final List<TeacherMinDto> teachers = new ArrayList<>();
    private final TreeSet<String> roomFeatures = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    private final List<TeachingRequirementDto> requirements = new ArrayList<>();
    private final List<TeachingRequirementDto> pendingDeletes = new ArrayList<>();
    private TeachingRequirementDto editing;
    private boolean loading;
    private boolean requirementsLoadFailed;
    private boolean optionsLoadFailed;
    private boolean dirty;

    SubjectTeachingRequirementsEditor(boolean readOnly) {
        this.readOnly = readOnly;
        setPadding(false);
        setSpacing(true);
        setWidthFull();
        addClassName("subject-timetable-requirements");
        loadOptions();
        configureFields();
        configureGrid();
        subjectField.setReadOnly(true);
        subjectField.setWidthFull();
        loadError.addClassName("wams-dlg-note--error");
        loadError.setVisible(optionsLoadFailed && !readOnly);
        if (readOnly) {
            add(subjectField, loadError, emptyState, new Paragraph(
                    I18n.t("subject.timetable.requirements.room.hint")), requirementsGrid);
        } else {
            add(buildEditorForm(), loadError, emptyState,
                    new Paragraph(I18n.t("subject.timetable.requirements.room.hint")), requirementsGrid);
        }
        emptyState.setVisible(true);
    }

    private static <T> void appendBody(ResponseEntity<List<T>> response, List<T> target, String label) {
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("Could not load " + label);
        }
        target.addAll(response.getBody());
    }

    private static void configureLimit(IntegerField field, int max) {
        field.setMin(1);
        field.setMax(max);
        field.setStepButtonsVisible(true);
    }

    private static String value(Integer value) {
        return value == null ? "-" : value.toString();
    }

    private static String yesNo(Boolean value) {
        return Boolean.TRUE.equals(value) ? I18n.t("common.yes") : I18n.t("common.no");
    }

    private static SchoolYearMinDto placeholderYear(String code) {
        SchoolYearMinDto placeholder = new SchoolYearMinDto();
        placeholder.setCode(code);
        placeholder.setName(code);
        return placeholder;
    }

    private static <T> List<T> withItem(List<T> items, T item) {
        if (item == null || items.contains(item)) {
            return items;
        }
        List<T> result = new ArrayList<>(items);
        result.add(item);
        return result;
    }

    private static boolean same(String left, String right) {
        return left != null && right != null && left.equalsIgnoreCase(right);
    }

    private static String schoolYearLabel(SchoolYearMinDto value) {
        return referenceLabel(value.getName(), value.getCode());
    }

    private static String classLabel(SchoolClassMinDto value) {
        return referenceLabel(value.getName(), value.getCode());
    }

    private static String groupLabel(TeachingGroupDto value) {
        return referenceLabel(value.getName(), value.getCode());
    }

    private static String teacherLabel(TeacherMinDto value) {
        return Objects.toString(value.getCode(), "-");
    }

    private static String referenceLabel(String name, String code) {
        if (name == null || name.isBlank()) {
            return Objects.toString(code, "-");
        }
        return code == null || code.isBlank() ? name : name + " (" + code + ")";
    }

    private static String listLabel(List<String> values) {
        return values == null || values.isEmpty() ? "-" : String.join(", ", values);
    }

    private static String roomFeatureLabel(String value) {
        return value == null ? "" : value.replace('_', ' ');
    }

    private static String roomTypeLabel(String value) {
        try {
            return I18n.t("room.type." + IEnumRoomType.Types.valueOf(value));
        } catch (IllegalArgumentException exception) {
            return value;
        }
    }

    private static IEnumRoomType.Types parseRoomType(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return IEnumRoomType.Types.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private static void tooltip(Component component, String key) {
        Tooltip.forComponent(component).setText(I18n.t("timetable.planning.tooltip." + key));
    }

    void loadForSubject(String subjectCode) {
        requirements.clear();
        pendingDeletes.clear();
        dirty = false;
        if (subjectCode == null || subjectCode.isBlank()) {
            requirementsLoadFailed = false;
            refreshGrid();
            return;
        }
        try {
            ResponseEntity<List<TeachingRequirementDto>> response = requirementService.findAllList();
            if (response == null || !response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null) {
                throw new IllegalStateException("The timetable requirements could not be loaded.");
            }
            response.getBody().stream()
                    .filter(Objects::nonNull)
                    .filter(requirement -> subjectCode.equalsIgnoreCase(requirement.getSubject()))
                    .sorted(Comparator.comparing(TeachingRequirementDto::getSchoolYear,
                                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                            .thenComparing(TeachingRequirementDto::getName,
                                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .forEach(requirements::add);
            requirementsLoadFailed = false;
        } catch (Exception exception) {
            requirementsLoadFailed = true;
            log.error("Failed to load timetable requirements for subject {}", subjectCode, exception);
        }
        loadError.setVisible(requirementsLoadFailed || optionsLoadFailed);
        refreshGrid();
    }

    void setSubject(String name, String code) {
        subjectField.setValue(referenceLabel(name, code));
    }

    private void loadOptions() {
        try {
            appendBody(schoolYearService.findAllList(), schoolYears, "school years");
            appendBody(schoolClassService.findAllList(), classes, "school classes");
            appendBody(teachingGroupService.findAllList(), groups, "teaching groups");
            appendBody(teacherService.findAllList(), teachers, "teachers");
            schoolYears.sort(Comparator.comparing(SchoolYearMinDto::getStartDate,
                    Comparator.nullsLast(Comparator.reverseOrder())));
            classes.sort(Comparator.comparing(SchoolClassMinDto::getName,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
            groups.sort(Comparator.comparing(TeachingGroupDto::getName,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
            teachers.sort(Comparator.comparing(TeacherMinDto::getCode,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        } catch (Exception exception) {
            optionsLoadFailed = true;
            log.error("Failed to load timetable requirement choices for subject dialog", exception);
        }
        try {
            List<String> equipment = roomService.equipment();
            if (equipment != null) {
                equipment.stream().filter(Objects::nonNull).map(String::trim)
                        .filter(value -> !value.isBlank()).forEach(roomFeatures::add);
            }
        } catch (Exception exception) {
            log.warn("Could not load room equipment choices for subject dialog", exception);
        }
    }

    private void configureFields() {
        schoolYear.setItems(schoolYears);
        schoolYear.setItemLabelGenerator(SubjectTeachingRequirementsEditor::schoolYearLabel);
        schoolYear.setRequiredIndicatorVisible(true);
        schoolYear.setWidthFull();
        schoolClass.setItemLabelGenerator(SubjectTeachingRequirementsEditor::classLabel);
        schoolClass.setWidthFull();
        teachingGroup.setItemLabelGenerator(SubjectTeachingRequirementsEditor::groupLabel);
        teachingGroup.setWidthFull();
        requirementName.setWidthFull();
        requirementName.setRequiredIndicatorVisible(true);

        configureLimit(sessionsPerWeek, 40);
        sessionsPerWeek.setRequiredIndicatorVisible(true);
        configureLimit(sessionDuration, 1440);
        sessionDuration.setRequiredIndicatorVisible(true);
        configureLimit(consecutiveSlots, 12);
        configureLimit(maxSessionsPerDay, 12);
        preferredPeriod.setItems(TeachingRequirementDto.PreferredPeriod.values());
        preferredPeriod.setItemLabelGenerator(value ->
                I18n.t(REQUIREMENT_KEY + "period." + value.name()));
        requiredRoomType.setItems(IEnumRoomType.Types.values());
        requiredRoomType.setItemLabelGenerator(value -> I18n.t("room.type." + value.name()));
        requiredRoomType.setClearButtonVisible(true);
        requiredRoomFeatures.setItems(roomFeatures);
        requiredRoomFeatures.setItemLabelGenerator(SubjectTeachingRequirementsEditor::roomFeatureLabel);
        requiredRoomFeatures.setAllowCustomValue(true);
        requiredRoomFeatures.setHelperText(I18n.t(REQUIREMENT_KEY + "roomFeatures.hint"));
        requiredRoomFeatures.setWidthFull();
        requiredRoomFeatures.addCustomValueSetListener(event -> addCustomRoomFeature(event.getDetail()));
        requiresAccessibleRoom.setHelperText(I18n.t(REQUIREMENT_KEY + "accessibleRoom.hint"));
        candidateTeachers.setItems(teachers);
        candidateTeachers.setItemLabelGenerator(SubjectTeachingRequirementsEditor::teacherLabel);
        candidateTeachers.setHelperText(I18n.t(REQUIREMENT_KEY + "candidates.hint"));
        candidateTeachers.setWidthFull();

        schoolYear.addValueChangeListener(event -> {
            if (!loading) {
                updateTargets();
            }
        });
        schoolClass.addValueChangeListener(event -> {
            if (!loading && event.getValue() != null) {
                loading = true;
                teachingGroup.clear();
                loading = false;
            }
        });
        teachingGroup.addValueChangeListener(event -> {
            if (!loading && event.getValue() != null) {
                loading = true;
                schoolClass.clear();
                loading = false;
            }
        });
        tooltip(schoolYear, "requirement.schoolYear");
        tooltip(schoolClass, "requirement.class");
        tooltip(teachingGroup, "requirement.group");
        tooltip(requirementName, "requirement.name");
        tooltip(sessionsPerWeek, "requirement.sessions");
        tooltip(sessionDuration, "requirement.duration");
        tooltip(consecutiveSlots, "requirement.consecutive");
        tooltip(preferredPeriod, "requirement.period");
        tooltip(maxSessionsPerDay, "requirement.maxPerDay");
        tooltip(requiredRoomType, "requirement.roomType");
        tooltip(requiredRoomFeatures, "requirement.roomFeatures");
        tooltip(requiresAccessibleRoom, "requirement.accessibleRoom");
        tooltip(candidateTeachers, "requirement.candidates");
    }

    private Component buildEditorForm() {
        HorizontalLayout targetRow = new HorizontalLayout(schoolYear, schoolClass, teachingGroup);
        targetRow.setWidthFull();
        targetRow.setAlignItems(FlexComponent.Alignment.END);
        targetRow.setFlexGrow(1, schoolYear);
        targetRow.setFlexGrow(1, schoolClass);
        targetRow.setFlexGrow(1, teachingGroup);
        targetRow.setFlexGrow(1, subjectField);
        targetRow.add(subjectField);

        HorizontalLayout scheduleRow = new HorizontalLayout(
                sessionsPerWeek, sessionDuration, consecutiveSlots, preferredPeriod, maxSessionsPerDay);
        scheduleRow.setWidthFull();
        scheduleRow.setAlignItems(FlexComponent.Alignment.END);
        scheduleRow.addClassName("timetable-input-row");

        HorizontalLayout roomRow = new HorizontalLayout(requiredRoomType, requiredRoomFeatures);
        roomRow.setWidthFull();
        roomRow.setAlignItems(FlexComponent.Alignment.END);
        roomRow.setFlexGrow(1, requiredRoomType);
        roomRow.setFlexGrow(2, requiredRoomFeatures);
        roomRow.addClassName("timetable-input-row");

        Button save = new Button(I18n.t(REQUIREMENT_KEY + "save"), VaadinIcon.CHECK.create(),
                event -> stageForm(true));
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button clear = new Button(I18n.t(REQUIREMENT_KEY + "new"), VaadinIcon.PLUS.create(),
                event -> clearForm());
        HorizontalLayout actions = new HorizontalLayout(save, clear);
        VerticalLayout form = new VerticalLayout(
                requirementName, targetRow, scheduleRow, roomRow,
                requiresAccessibleRoom, candidateTeachers, actions);
        form.setPadding(false);
        form.setSpacing(true);
        return form;
    }

    private void configureGrid() {
        requirementsGrid.setWidthFull();
        requirementsGrid.addColumn(requirement -> yearLabel(requirement.getSchoolYear()))
                .setHeader(I18n.t("school.year.field.name")).setAutoWidth(true);
        requirementsGrid.addColumn(this::targetLabel)
                .setHeader(I18n.t(REQUIREMENT_KEY + "target")).setAutoWidth(true);
        requirementsGrid.addColumn(requirement -> value(requirement.getSessionsPerWeek()))
                .setHeader(I18n.t(REQUIREMENT_KEY + "sessions")).setAutoWidth(true);
        requirementsGrid.addColumn(requirement -> value(requirement.getSessionDurationMinutes()))
                .setHeader(I18n.t(REQUIREMENT_KEY + "duration")).setAutoWidth(true);
        requirementsGrid.addColumn(requirement -> value(requirement.getConsecutiveSlots()))
                .setHeader(I18n.t(REQUIREMENT_KEY + "consecutive")).setAutoWidth(true);
        requirementsGrid.addColumn(requirement -> requirement.getPreferredPeriod() == null ? "-"
                        : I18n.t(REQUIREMENT_KEY + "period." + requirement.getPreferredPeriod().name()))
                .setHeader(I18n.t(REQUIREMENT_KEY + "period")).setAutoWidth(true);
        requirementsGrid.addColumn(requirement -> value(requirement.getMaxSessionsPerDay()))
                .setHeader(I18n.t(REQUIREMENT_KEY + "maxPerDay")).setAutoWidth(true);
        requirementsGrid.addColumn(requirement -> requirement.getRequiredRoomType() == null
                        ? I18n.t(REQUIREMENT_KEY + "roomType.any")
                        : roomTypeLabel(requirement.getRequiredRoomType()))
                .setHeader(I18n.t(REQUIREMENT_KEY + "roomType")).setAutoWidth(true);
        requirementsGrid.addColumn(requirement -> listLabel(requirement.getRequiredRoomFeatures()))
                .setHeader(I18n.t(REQUIREMENT_KEY + "roomFeatures")).setFlexGrow(1);
        requirementsGrid.addColumn(requirement -> yesNo(requirement.getRequiresAccessibleRoom()))
                .setHeader(I18n.t(REQUIREMENT_KEY + "accessibleRoom")).setAutoWidth(true);
        requirementsGrid.addColumn(requirement -> listLabel(requirement.getCandidateTeacherCodes()))
                .setHeader(I18n.t(REQUIREMENT_KEY + "candidates")).setFlexGrow(1);
        if (!readOnly) {
            requirementsGrid.addComponentColumn(requirement -> {
                Button edit = new Button(VaadinIcon.EDIT.create(), event -> edit(requirement));
                edit.setAriaLabel(I18n.t("timetable.planning.action.edit"));
                Button delete = new Button(VaadinIcon.TRASH.create(), event -> remove(requirement));
                delete.setAriaLabel(I18n.t("timetable.planning.action.delete"));
                delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
                return new HorizontalLayout(edit, delete);
            }).setAutoWidth(true);
        }
    }

    private void updateTargets() {
        String yearCode = schoolYear.getValue() == null ? null : schoolYear.getValue().getCode();
        List<SchoolClassMinDto> yearClasses = classes.stream()
                .filter(item -> same(yearCode, item.getSchoolYear())).toList();
        List<TeachingGroupDto> yearGroups = groups.stream()
                .filter(item -> same(yearCode, item.getSchoolYear())).toList();
        schoolClass.setItems(yearClasses);
        teachingGroup.setItems(yearGroups);
        schoolClass.clear();
        teachingGroup.clear();
    }

    private void addCustomRoomFeature(String rawValue) {
        String value = rawValue == null ? "" : rawValue.trim();
        if (value.isBlank()) {
            return;
        }
        roomFeatures.add(value);
        Set<String> selected = new HashSet<>(requiredRoomFeatures.getValue());
        selected.add(value);
        requiredRoomFeatures.setItems(roomFeatures);
        requiredRoomFeatures.setValue(selected);
    }

    private boolean stageForm(boolean notify) {
        String error = draftValidationError();
        if (error != null) {
            if (notify) {
                Notification notification = Notification.show(error);
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
            return false;
        }
        if (isDraftEmpty()) {
            return true;
        }
        TeachingRequirementDto draft = editing == null ? new TeachingRequirementDto() : editing;
        draft.setName(requirementName.getValue().trim());
        draft.setSchoolYear(schoolYear.getValue().getCode());
        draft.setSchoolClass(schoolClass.getValue() == null ? null : schoolClass.getValue().getCode());
        draft.setTeachingGroup(teachingGroup.getValue() == null ? null : teachingGroup.getValue().getCode());
        draft.setSessionsPerWeek(sessionsPerWeek.getValue());
        draft.setSessionDurationMinutes(sessionDuration.getValue());
        draft.setConsecutiveSlots(consecutiveSlots.getValue());
        draft.setPreferredPeriod(preferredPeriod.getValue());
        draft.setMaxSessionsPerDay(maxSessionsPerDay.getValue());
        draft.setRequiredRoomType(requiredRoomType.getValue() == null
                ? null : requiredRoomType.getValue().name());
        draft.setRequiredRoomFeatures(requiredRoomFeatures.getValue().stream()
                .filter(Objects::nonNull).map(String::trim).filter(value -> !value.isBlank())
                .sorted(String.CASE_INSENSITIVE_ORDER).toList());
        draft.setRequiresAccessibleRoom(Boolean.TRUE.equals(requiresAccessibleRoom.getValue()));
        draft.setCandidateTeacherCodes(candidateTeachers.getValue().stream()
                .map(TeacherMinDto::getCode).filter(Objects::nonNull)
                .sorted(String.CASE_INSENSITIVE_ORDER).toList());
        if (editing == null) {
            requirements.add(draft);
        }
        dirty = true;
        editing = null;
        clearForm();
        refreshGrid();
        return true;
    }

    private String draftValidationError() {
        if (isDraftEmpty()) {
            return null;
        }
        boolean hasClass = schoolClass.getValue() != null;
        boolean hasGroup = teachingGroup.getValue() != null;
        if (schoolYear.getValue() == null || hasClass == hasGroup
                || requirementName.getValue() == null || requirementName.getValue().isBlank()
                || sessionsPerWeek.getValue() == null || sessionDuration.getValue() == null) {
            return I18n.t("timetable.planning.requirement.required");
        }
        Integer weekly = sessionsPerWeek.getValue();
        if (consecutiveSlots.getValue() != null && consecutiveSlots.getValue() > weekly) {
            return I18n.t("timetable.planning.requirement.consecutive.tooMany", weekly);
        }
        if (maxSessionsPerDay.getValue() != null && maxSessionsPerDay.getValue() > weekly) {
            return I18n.t("timetable.planning.requirement.maxPerDay.tooMany", weekly);
        }
        return null;
    }

    private boolean isDraftEmpty() {
        return editing == null && (schoolYear.getValue() == null && schoolClass.getValue() == null
                && teachingGroup.getValue() == null
                && (requirementName.getValue() == null || requirementName.getValue().isBlank())
                && sessionsPerWeek.getValue() == null && sessionDuration.getValue() == null
                && consecutiveSlots.getValue() == null && preferredPeriod.getValue() == null
                && maxSessionsPerDay.getValue() == null && requiredRoomType.getValue() == null
                && requiredRoomFeatures.getValue().isEmpty()
                && !Boolean.TRUE.equals(requiresAccessibleRoom.getValue())
                && candidateTeachers.getValue().isEmpty());
    }

    private void edit(TeachingRequirementDto requirement) {
        editing = requirement;
        loading = true;
        requirementName.setValue(Objects.toString(requirement.getName(), ""));
        SchoolYearMinDto selectedYear = schoolYears.stream()
                .filter(item -> same(item.getCode(), requirement.getSchoolYear()))
                .findFirst().orElseGet(() -> placeholderYear(requirement.getSchoolYear()));
        schoolYear.setItems(withItem(schoolYears, selectedYear));
        schoolYear.setValue(selectedYear);
        updateTargets();
        SchoolClassMinDto selectedClass = findClass(requirement.getSchoolClass());
        TeachingGroupDto selectedGroup = findGroup(requirement.getTeachingGroup());
        if (selectedClass != null) {
            schoolClass.setItems(withItem(classesFor(selectedYear), selectedClass));
            schoolClass.setValue(selectedClass);
        }
        if (selectedGroup != null) {
            teachingGroup.setItems(withItem(groupsFor(selectedYear), selectedGroup));
            teachingGroup.setValue(selectedGroup);
        }
        sessionsPerWeek.setValue(requirement.getSessionsPerWeek());
        sessionDuration.setValue(requirement.getSessionDurationMinutes());
        consecutiveSlots.setValue(requirement.getConsecutiveSlots());
        preferredPeriod.setValue(requirement.getPreferredPeriod());
        maxSessionsPerDay.setValue(requirement.getMaxSessionsPerDay());
        requiredRoomType.setValue(parseRoomType(requirement.getRequiredRoomType()));
        Set<String> features = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (requirement.getRequiredRoomFeatures() != null) {
            requirement.getRequiredRoomFeatures().stream().filter(Objects::nonNull)
                    .map(String::trim).filter(value -> !value.isBlank()).forEach(features::add);
        }
        roomFeatures.addAll(features);
        requiredRoomFeatures.setItems(roomFeatures);
        requiredRoomFeatures.setValue(features);
        requiresAccessibleRoom.setValue(Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom()));
        Set<String> teacherCodes = requirement.getCandidateTeacherCodes() == null
                ? Set.of() : Set.copyOf(requirement.getCandidateTeacherCodes());
        candidateTeachers.setValue(teachers.stream()
                .filter(teacher -> teacherCodes.contains(teacher.getCode()))
                .collect(java.util.stream.Collectors.toSet()));
        loading = false;
    }

    private List<SchoolClassMinDto> classesFor(SchoolYearMinDto year) {
        return classes.stream().filter(item -> same(year == null ? null : year.getCode(), item.getSchoolYear())).toList();
    }

    private List<TeachingGroupDto> groupsFor(SchoolYearMinDto year) {
        return groups.stream().filter(item -> same(year == null ? null : year.getCode(), item.getSchoolYear())).toList();
    }

    private void remove(TeachingRequirementDto requirement) {
        requirements.remove(requirement);
        if (requirement.getId() != null) {
            pendingDeletes.add(requirement);
        }
        dirty = true;
        if (editing == requirement) {
            editing = null;
            clearForm();
        }
        refreshGrid();
    }

    private void clearForm() {
        loading = true;
        schoolYear.clear();
        schoolClass.clear();
        teachingGroup.clear();
        schoolClass.setItems(List.of());
        teachingGroup.setItems(List.of());
        requirementName.clear();
        sessionsPerWeek.clear();
        sessionDuration.clear();
        consecutiveSlots.clear();
        preferredPeriod.clear();
        maxSessionsPerDay.clear();
        requiredRoomType.clear();
        requiredRoomFeatures.clear();
        requiresAccessibleRoom.setValue(false);
        candidateTeachers.clear();
        loading = false;
    }

    private void refreshGrid() {
        requirementsGrid.setItems(requirements);
        emptyState.setVisible(requirements.isEmpty() && !requirementsLoadFailed);
        loadError.setVisible(requirementsLoadFailed || (optionsLoadFailed && !readOnly));
    }

    String validationError() {
        boolean hasPendingInput = dirty || !isDraftEmpty();
        if (hasPendingInput && (optionsLoadFailed || requirementsLoadFailed)) {
            return I18n.t("subject.timetable.requirements.load.error");
        }
        return draftValidationError();
    }

    void persistForSubject(String subjectCode) {
        if (!dirty && isDraftEmpty()) {
            return;
        }
        if (optionsLoadFailed || requirementsLoadFailed) {
            throw new IllegalStateException(I18n.t("subject.timetable.requirements.load.error"));
        }
        if (subjectCode == null || subjectCode.isBlank()) {
            throw new IllegalStateException("The saved subject does not have a code.");
        }
        if (!stageForm(false)) {
            throw new IllegalArgumentException(Objects.requireNonNullElse(
                    draftValidationError(), I18n.t("timetable.planning.requirement.required")));
        }
        for (TeachingRequirementDto requirement : requirements) {
            requirement.setSubject(subjectCode);
            ResponseEntity<TeachingRequirementDto> response;
            if (requirement.getId() == null) {
                response = requirementService.create(requirement);
                if (response == null || !response.getStatusCode().is2xxSuccessful()
                        || response.getBody() == null || response.getBody().getId() == null) {
                    throw new IllegalStateException("Could not create a timetable requirement.");
                }
                requirement.setId(response.getBody().getId());
                requirement.setCode(response.getBody().getCode());
            } else {
                response = requirementService.update(requirement.getId(), requirement);
                if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                    throw new IllegalStateException("Could not update a timetable requirement.");
                }
            }
        }
        for (int index = 0; index < pendingDeletes.size(); ) {
            TeachingRequirementDto requirement = pendingDeletes.get(index);
            var response = requirementService.delete(requirement.getId());
            if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                throw new IllegalStateException("Could not delete a timetable requirement.");
            }
            pendingDeletes.remove(index);
        }
        dirty = false;
        refreshGrid();
    }

    private String targetLabel(TeachingRequirementDto requirement) {
        if (requirement.getSchoolClass() != null) {
            SchoolClassMinDto value = findClass(requirement.getSchoolClass());
            return value == null ? requirement.getSchoolClass() : classLabel(value);
        }
        TeachingGroupDto value = findGroup(requirement.getTeachingGroup());
        return value == null ? Objects.toString(requirement.getTeachingGroup(), "-") : groupLabel(value);
    }

    private String yearLabel(String code) {
        return schoolYears.stream().filter(item -> same(item.getCode(), code))
                .findFirst().map(SubjectTeachingRequirementsEditor::schoolYearLabel)
                .orElse(Objects.toString(code, "-"));
    }

    private SchoolClassMinDto findClass(String code) {
        return classes.stream().filter(item -> same(item.getCode(), code)).findFirst().orElse(null);
    }

    private TeachingGroupDto findGroup(String code) {
        return groups.stream().filter(item -> same(item.getCode(), code)).findFirst().orElse(null);
    }
}
