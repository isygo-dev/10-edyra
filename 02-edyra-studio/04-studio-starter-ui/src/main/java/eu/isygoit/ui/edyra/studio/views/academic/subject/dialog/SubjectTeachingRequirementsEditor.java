package eu.isygoit.ui.edyra.studio.views.academic.subject.dialog;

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
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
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
    private final SchoolLevelServiceApi schoolLevelService =
            SpringContextUtil.getBean(SchoolLevelServiceApi.class);
    private final TeacherServiceApi teacherService =
            SpringContextUtil.getBean(TeacherServiceApi.class);
    private final ResourceServiceApi resourceService =
            SpringContextUtil.getBean(ResourceServiceApi.class);
    private final boolean readOnly;

    private final ComboBox<SchoolYearMinDto> schoolYear =
            new ComboBox<>(I18n.t("school.year.field.name"));
    private final ComboBox<SchoolLevelMinDto> schoolLevel =
            new ComboBox<>(I18n.t(REQUIREMENT_KEY + "schoolLevel"));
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
    private final MultiSelectComboBox<ResourceMinDto> requiredEquipment =
            new MultiSelectComboBox<>(I18n.t(REQUIREMENT_KEY + "equipment"));
    private final Checkbox requiresAccessibleRoom =
            new Checkbox(I18n.t(REQUIREMENT_KEY + "accessibleRoom"));
    private final MultiSelectComboBox<String> candidateTeachers =
            new MultiSelectComboBox<>(I18n.t(REQUIREMENT_KEY + "candidates"));
    private final Grid<TeachingRequirementDto> requirementsGrid = new Grid<>();
    private final Paragraph emptyState =
            new Paragraph(I18n.t("subject.timetable.requirements.empty"));
    private final Paragraph loadError =
            new Paragraph(I18n.t("subject.timetable.requirements.load.error"));

    private final List<SchoolYearMinDto> schoolYears = new ArrayList<>();
    private final List<SchoolLevelMinDto> schoolLevels = new ArrayList<>();
    private final List<TeacherMinDto> teachers = new ArrayList<>();
    private final List<ResourceMinDto> equipment = new ArrayList<>();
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

    private static String schoolLevelLabel(SchoolLevelMinDto value) {
        return referenceLabel(value.getName(), value.getCode());
    }

    private static String equipmentLabel(ResourceMinDto value) {
        return referenceLabel(value.getName(), value.getCode());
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

    private String teacherLabel(String code) {
        TeacherMinDto teacher = teachers.stream()
                .filter(item -> same(item.getCode(), code)).findFirst().orElse(null);
        if (teacher == null || teacher.getStaffRef() == null) {
            return Objects.toString(code, "-");
        }
        StaffDto staff = teacher.getStaffRef();
        String name = String.join(" ", Arrays.asList(staff.getFirstName(), staff.getLastName()).stream()
                .filter(value -> value != null && !value.isBlank()).toList());
        return referenceLabel(name, code);
    }

    private SchoolLevelMinDto placeholderSchoolLevel(String code) {
        SchoolLevelMinDto placeholder = new SchoolLevelMinDto();
        placeholder.setCode(code);
        placeholder.setName(code);
        return placeholder;
    }

    private ResourceMinDto placeholderEquipment(String code) {
        ResourceMinDto placeholder = new ResourceMinDto();
        placeholder.setCode(code);
        placeholder.setName(code);
        return placeholder;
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
            schoolYears.sort(Comparator.comparing(SchoolYearMinDto::getStartDate,
                    Comparator.nullsLast(Comparator.reverseOrder())));
        } catch (Exception exception) {
            optionsLoadFailed = true;
            log.error("Failed to load school year choices for subject timetable requirements", exception);
        }
        try {
            appendBody(schoolLevelService.findAllList(), schoolLevels, "school levels");
            schoolLevels.sort(Comparator.comparing(SchoolLevelMinDto::getOrderIndex,
                    Comparator.nullsLast(Comparator.naturalOrder())));
        } catch (Exception exception) {
            optionsLoadFailed = true;
            log.error("Failed to load school level choices for subject timetable requirements", exception);
        }
        try {
            appendBody(teacherService.findAllList(), teachers, "teachers");
            teachers.sort(Comparator.comparing(TeacherMinDto::getCode,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        } catch (Exception exception) {
            optionsLoadFailed = true;
            log.error("Failed to load candidate teacher choices for subject timetable requirements", exception);
        }
        try {
            List<ResourceMinDto> allResources = new ArrayList<>();
            appendBody(resourceService.findAllList(), allResources, "room equipment");
            Set<IEnumResourceCategory.Types> categories = Set.of(
                    IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE,
                    IEnumResourceCategory.Types.MATERIEL_PEDAGOGIQUE,
                    IEnumResourceCategory.Types.INFORMATIQUE,
                    IEnumResourceCategory.Types.AUDIOVISUEL,
                    IEnumResourceCategory.Types.MOBILIER);
            equipment.addAll(allResources.stream()
                    .filter(resource -> resource.getRoomId() != null)
                    .filter(resource -> categories.contains(resource.getCategory()))
                    .filter(resource -> resource.getStatus() == IEnumResourceStatus.Types.AVAILABLE
                            || resource.getStatus() == IEnumResourceStatus.Types.ASSIGNED)
                    .toList());
            equipment.sort(Comparator.comparing(ResourceMinDto::getName,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        } catch (Exception exception) {
            optionsLoadFailed = true;
            log.error("Failed to load room equipment choices for subject timetable requirements", exception);
        }
    }

    private void configureFields() {
        schoolYear.setItems(schoolYears);
        schoolYear.setItemLabelGenerator(SubjectTeachingRequirementsEditor::schoolYearLabel);
        schoolYear.setRequiredIndicatorVisible(true);
        schoolYear.setWidthFull();
        schoolLevel.setItems(schoolLevels);
        schoolLevel.setItemLabelGenerator(SubjectTeachingRequirementsEditor::schoolLevelLabel);
        schoolLevel.setRequiredIndicatorVisible(true);
        schoolLevel.setWidthFull();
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
        requiredEquipment.setItems(equipment);
        requiredEquipment.setItemLabelGenerator(SubjectTeachingRequirementsEditor::equipmentLabel);
        requiredEquipment.setHelperText(I18n.t(REQUIREMENT_KEY + "equipment.hint"));
        requiredEquipment.setWidthFull();
        requiresAccessibleRoom.setHelperText(I18n.t(REQUIREMENT_KEY + "accessibleRoom.hint"));
        candidateTeachers.setItems(teachers.stream().map(TeacherMinDto::getCode)
                .filter(Objects::nonNull).toList());
        candidateTeachers.setItemLabelGenerator(this::teacherLabel);
        candidateTeachers.setHelperText(I18n.t(REQUIREMENT_KEY + "candidates.hint"));
        candidateTeachers.setWidthFull();

        tooltip(schoolYear, "requirement.schoolYear");
        tooltip(schoolLevel, "requirement.schoolLevel");
        tooltip(requirementName, "requirement.name");
        tooltip(sessionsPerWeek, "requirement.sessions");
        tooltip(sessionDuration, "requirement.duration");
        tooltip(consecutiveSlots, "requirement.consecutive");
        tooltip(preferredPeriod, "requirement.period");
        tooltip(maxSessionsPerDay, "requirement.maxPerDay");
        tooltip(requiredRoomType, "requirement.roomType");
        tooltip(requiredEquipment, "requirement.equipment");
        tooltip(requiresAccessibleRoom, "requirement.accessibleRoom");
        tooltip(candidateTeachers, "requirement.candidates");
    }

    private Component buildEditorForm() {
        HorizontalLayout targetRow = new HorizontalLayout(schoolYear, schoolLevel, subjectField);
        targetRow.setWidthFull();
        targetRow.setAlignItems(FlexComponent.Alignment.END);
        targetRow.setFlexGrow(1, schoolYear);
        targetRow.setFlexGrow(1, schoolLevel);
        targetRow.setFlexGrow(1, subjectField);

        HorizontalLayout scheduleRow = new HorizontalLayout(
                sessionsPerWeek, sessionDuration, consecutiveSlots, preferredPeriod, maxSessionsPerDay);
        scheduleRow.setWidthFull();
        scheduleRow.setAlignItems(FlexComponent.Alignment.END);
        scheduleRow.addClassName("timetable-input-row");

        HorizontalLayout roomRow = new HorizontalLayout(requiredRoomType, requiredEquipment);
        roomRow.setWidthFull();
        roomRow.setAlignItems(FlexComponent.Alignment.END);
        roomRow.setFlexGrow(1, requiredRoomType);
        roomRow.setFlexGrow(2, requiredEquipment);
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
        requirementsGrid.addColumn(requirement -> equipmentListLabel(requirement.getRequiredEquipmentCodes()))
                .setHeader(I18n.t(REQUIREMENT_KEY + "equipment")).setFlexGrow(1);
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

    private String equipmentListLabel(List<String> codes) {
        return codes == null || codes.isEmpty() ? "-" : codes.stream()
                .map(code -> equipment.stream().filter(item -> same(item.getCode(), code))
                        .findFirst().map(SubjectTeachingRequirementsEditor::equipmentLabel)
                        .orElse(code))
                .collect(java.util.stream.Collectors.joining(", "));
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
        draft.setSchoolLevel(schoolLevel.getValue().getCode());
        draft.setSessionsPerWeek(sessionsPerWeek.getValue());
        draft.setSessionDurationMinutes(sessionDuration.getValue());
        draft.setConsecutiveSlots(consecutiveSlots.getValue());
        draft.setPreferredPeriod(preferredPeriod.getValue());
        draft.setMaxSessionsPerDay(maxSessionsPerDay.getValue());
        draft.setRequiredRoomType(requiredRoomType.getValue() == null
                ? null : requiredRoomType.getValue().name());
        draft.setRequiredEquipmentCodes(requiredEquipment.getValue().stream()
                .filter(Objects::nonNull).map(ResourceMinDto::getCode)
                .filter(Objects::nonNull).map(String::trim).filter(value -> !value.isBlank())
                .sorted(String.CASE_INSENSITIVE_ORDER).toList());
        draft.setRequiresAccessibleRoom(Boolean.TRUE.equals(requiresAccessibleRoom.getValue()));
        draft.setCandidateTeacherCodes(candidateTeachers.getValue().stream()
                .filter(Objects::nonNull)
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
        List<String> missingFields = new ArrayList<>();
        if (schoolYear.getValue() == null) {
            missingFields.add(I18n.t("teacher.planning.schoolYear"));
        }
        if (schoolLevel.getValue() == null) {
            missingFields.add(I18n.t("timetable.planning.requirement.schoolLevel"));
        }
        if (requirementName.getValue() == null || requirementName.getValue().isBlank()) {
            missingFields.add(I18n.t("timetable.planning.requirement.name"));
        }
        if (sessionsPerWeek.getValue() == null) {
            missingFields.add(I18n.t("timetable.planning.requirement.sessions"));
        }
        if (sessionDuration.getValue() == null) {
            missingFields.add(I18n.t("timetable.planning.requirement.duration"));
        }
        if (!missingFields.isEmpty()) {
            return I18n.t("timetable.planning.requirement.required", String.join(", ", missingFields));
        }
        Integer weekly = sessionsPerWeek.getValue();
        if (consecutiveSlots.getValue() != null && consecutiveSlots.getValue() > weekly) {
            return I18n.t("timetable.planning.requirement.consecutive.tooMany",
                    consecutiveSlots.getValue(), weekly);
        }
        if (maxSessionsPerDay.getValue() != null && maxSessionsPerDay.getValue() > weekly) {
            return I18n.t("timetable.planning.requirement.maxPerDay.tooMany",
                    maxSessionsPerDay.getValue(), weekly);
        }
        return null;
    }

    private boolean isDraftEmpty() {
        return editing == null && (schoolYear.getValue() == null && schoolLevel.getValue() == null
                && (requirementName.getValue() == null || requirementName.getValue().isBlank())
                && sessionsPerWeek.getValue() == null && sessionDuration.getValue() == null
                && consecutiveSlots.getValue() == null && preferredPeriod.getValue() == null
                && maxSessionsPerDay.getValue() == null && requiredRoomType.getValue() == null
                && requiredEquipment.getValue().isEmpty()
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
        SchoolLevelMinDto selectedLevel = findSchoolLevel(requirement.getSchoolLevel());
        if (selectedLevel == null && requirement.getSchoolLevel() != null) {
            selectedLevel = placeholderSchoolLevel(requirement.getSchoolLevel());
        }
        schoolLevel.setItems(withItem(schoolLevels, selectedLevel));
        schoolLevel.setValue(selectedLevel);
        sessionsPerWeek.setValue(requirement.getSessionsPerWeek());
        sessionDuration.setValue(requirement.getSessionDurationMinutes());
        consecutiveSlots.setValue(requirement.getConsecutiveSlots());
        preferredPeriod.setValue(requirement.getPreferredPeriod());
        maxSessionsPerDay.setValue(requirement.getMaxSessionsPerDay());
        requiredRoomType.setValue(parseRoomType(requirement.getRequiredRoomType()));
        Set<String> equipmentCodes = requirement.getRequiredEquipmentCodes() == null
                ? Set.of() : new TreeSet<>(requirement.getRequiredEquipmentCodes());
        List<ResourceMinDto> equipmentOptions = new ArrayList<>(equipment);
        for (String code : equipmentCodes) {
            if (equipmentOptions.stream().noneMatch(item -> same(item.getCode(), code))) {
                equipmentOptions.add(placeholderEquipment(code));
            }
        }
        requiredEquipment.setItems(equipmentOptions);
        requiredEquipment.setValue(equipmentOptions.stream()
                .filter(item -> equipmentCodes.stream().anyMatch(code -> same(code, item.getCode())))
                .collect(java.util.stream.Collectors.toSet()));
        requiresAccessibleRoom.setValue(Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom()));
        Set<String> teacherCodes = requirement.getCandidateTeacherCodes() == null
                ? Set.of() : Set.copyOf(requirement.getCandidateTeacherCodes());
        List<String> teacherOptions = teachers.stream().map(TeacherMinDto::getCode)
                .filter(Objects::nonNull).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        teacherCodes.stream().filter(code -> teacherOptions.stream().noneMatch(item -> same(item, code)))
                .forEach(teacherOptions::add);
        candidateTeachers.setItems(teacherOptions);
        candidateTeachers.setValue(new HashSet<>(teacherCodes));
        loading = false;
    }

    private SchoolLevelMinDto findSchoolLevel(String code) {
        return schoolLevels.stream().filter(item -> same(item.getCode(), code)).findFirst().orElse(null);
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
        schoolLevel.clear();
        schoolLevel.setItems(schoolLevels);
        requirementName.clear();
        sessionsPerWeek.clear();
        sessionDuration.clear();
        consecutiveSlots.clear();
        preferredPeriod.clear();
        maxSessionsPerDay.clear();
        requiredRoomType.clear();
        requiredEquipment.clear();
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
                    draftValidationError(), I18n.t("timetable.planning.requirement.validation.failed")));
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
        SchoolLevelMinDto value = findSchoolLevel(requirement.getSchoolLevel());
        return value == null ? Objects.toString(requirement.getSchoolLevel(), "-")
                : schoolLevelLabel(value);
    }

    private String yearLabel(String code) {
        return schoolYears.stream().filter(item -> same(item.getCode(), code))
                .findFirst().map(SubjectTeachingRequirementsEditor::schoolYearLabel)
                .orElse(Objects.toString(code, "-"));
    }

}
