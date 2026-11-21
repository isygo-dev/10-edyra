package eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.ResourceMinDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.dto.data.TeacherMinDto;
import eu.isygoit.dto.data.TeachingRequirementDto;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.i18n.I18n;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class TeachingRequirementEditorDialog extends Dialog {

    private static final String REQUIREMENT_KEY = "timetable.planning.requirement.";

    private final Supplier<String> schoolYear;
    private final Function<TeachingRequirementDto, Boolean> saveHandler;
    private final Consumer<String> errorHandler;

    private final TextField name = new TextField(I18n.t(REQUIREMENT_KEY + "name"));
    private final ComboBox<SchoolLevelMinDto> schoolLevel = new ComboBox<>(I18n.t(REQUIREMENT_KEY + "schoolLevel"));
    private final ComboBox<SubjectMinDto> subject = new ComboBox<>(I18n.t(REQUIREMENT_KEY + "subject"));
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
    private final Checkbox requiresAccessibleRoom = new Checkbox(I18n.t(REQUIREMENT_KEY + "accessibleRoom"));
    private final MultiSelectComboBox<String> candidateTeachers =
            new MultiSelectComboBox<>(I18n.t(REQUIREMENT_KEY + "candidates"));

    private List<SchoolLevelMinDto> schoolLevels = List.of();
    private List<SubjectMinDto> subjects = List.of();
    private List<ResourceMinDto> equipment = List.of();
    private List<TeacherMinDto> teachers = List.of();
    private Function<String, String> teacherLabel = Function.identity();
    private TeachingRequirementDto editingRequirement;

    public TeachingRequirementEditorDialog(Supplier<String> schoolYear,
                                           Function<TeachingRequirementDto, Boolean> saveHandler,
                                           Consumer<String> errorHandler) {
        this.schoolYear = schoolYear;
        this.saveHandler = saveHandler;
        this.errorHandler = errorHandler;

        addClassName("teaching-requirement-editor-dialog");
        setWidth("min(960px, 96vw)");
        setMaxHeight("90vh");
        setModal(true);
        setDraggable(false);
        setResizable(false);
        setCloseOnOutsideClick(false);

        configureFields();
        add(buildContent());

        Button cancel = new Button(I18n.t("timetable.planning.action.cancel"), event -> cancel());
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        Button save = new Button(I18n.t(REQUIREMENT_KEY + "save"), VaadinIcon.CHECK.create(),
                event -> submit());
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(cancel, save);
    }

    public void setOptions(List<SchoolLevelMinDto> schoolLevels,
                           List<SubjectMinDto> subjects,
                           List<ResourceMinDto> equipment,
                           List<TeacherMinDto> teachers,
                           Function<String, String> teacherLabel) {
        this.schoolLevels = new ArrayList<>(schoolLevels);
        this.subjects = new ArrayList<>(subjects);
        this.equipment = new ArrayList<>(equipment);
        this.teachers = new ArrayList<>(teachers);
        this.teacherLabel = teacherLabel;

        schoolLevel.setItems(this.schoolLevels);
        subject.setItems(this.subjects);
        requiredEquipment.setItems(this.equipment);
        candidateTeachers.setItems(this.teachers.stream()
                .map(TeacherMinDto::getCode)
                .filter(StringUtils::hasText)
                .toList());
        candidateTeachers.setItemLabelGenerator(this.teacherLabel::apply);
    }

    public void openForCreate() {
        clearForm();
        setHeaderTitle(I18n.t(REQUIREMENT_KEY + "dialog.createTitle"));
        open();
    }

    public void openForEdit(TeachingRequirementDto requirement) {
        editingRequirement = requirement;
        setHeaderTitle(I18n.t(REQUIREMENT_KEY + "dialog.editTitle"));
        name.setValue(Objects.toString(requirement.getName(), ""));

        SchoolLevelMinDto selectedLevel = findSchoolLevel(requirement.getSchoolLevel());
        if (selectedLevel == null && StringUtils.hasText(requirement.getSchoolLevel())) {
            selectedLevel = new SchoolLevelMinDto();
            selectedLevel.setCode(requirement.getSchoolLevel());
            selectedLevel.setName(requirement.getSchoolLevel());
        }
        schoolLevel.setItems(withItem(schoolLevels, selectedLevel));
        schoolLevel.setValue(selectedLevel);
        subject.setValue(subjects.stream()
                .filter(value -> Objects.equals(value.getCode(), requirement.getSubject()))
                .findFirst().orElse(null));
        sessionsPerWeek.setValue(requirement.getSessionsPerWeek());
        sessionDuration.setValue(requirement.getSessionDurationMinutes());
        consecutiveSlots.setValue(requirement.getConsecutiveSlots());
        preferredPeriod.setValue(requirement.getPreferredPeriod());
        maxSessionsPerDay.setValue(requirement.getMaxSessionsPerDay());
        requiredRoomType.setValue(parseRoomType(requirement.getRequiredRoomType()));

        Set<String> equipmentCodes = requirement.getRequiredEquipmentCodes() == null
                ? Set.of() : Set.copyOf(requirement.getRequiredEquipmentCodes());
        List<ResourceMinDto> equipmentOptions = new ArrayList<>(equipment);
        for (String code : equipmentCodes) {
            if (equipmentOptions.stream().noneMatch(resource ->
                    Objects.equals(normalizeCode(resource.getCode()), normalizeCode(code)))) {
                ResourceMinDto placeholder = new ResourceMinDto();
                placeholder.setCode(code);
                placeholder.setName(code);
                equipmentOptions.add(placeholder);
            }
        }
        requiredEquipment.setItems(equipmentOptions);
        requiredEquipment.setValue(equipmentOptions.stream()
                .filter(resource -> equipmentCodes.stream().anyMatch(code ->
                        Objects.equals(normalizeCode(resource.getCode()), normalizeCode(code))))
                .collect(java.util.stream.Collectors.toSet()));
        requiresAccessibleRoom.setValue(Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom()));

        Set<String> selectedTeacherCodes = requirement.getCandidateTeacherCodes() == null
                ? Set.of() : Set.copyOf(requirement.getCandidateTeacherCodes());
        List<String> teacherOptions = teachers.stream()
                .map(TeacherMinDto::getCode)
                .filter(StringUtils::hasText)
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        selectedTeacherCodes.stream()
                .filter(code -> teacherOptions.stream().noneMatch(item ->
                        Objects.equals(normalizeCode(item), normalizeCode(code))))
                .forEach(teacherOptions::add);
        candidateTeachers.setItems(teacherOptions);
        candidateTeachers.setValue(new HashSet<>(selectedTeacherCodes));
        open();
    }

    private void configureFields() {
        tooltip(name, "name");
        tooltip(schoolLevel, "schoolLevel");
        tooltip(subject, "subject");
        tooltip(sessionsPerWeek, "sessions");
        tooltip(sessionDuration, "duration");
        tooltip(consecutiveSlots, "consecutive");
        tooltip(preferredPeriod, "period");
        tooltip(maxSessionsPerDay, "maxPerDay");
        tooltip(requiredRoomType, "roomType");
        tooltip(requiredEquipment, "equipment");
        tooltip(requiresAccessibleRoom, "accessibleRoom");
        tooltip(candidateTeachers, "candidates");

        name.setRequiredIndicatorVisible(true);
        schoolLevel.setRequiredIndicatorVisible(true);
        schoolLevel.setItemLabelGenerator(value -> referenceLabel(value.getName(), value.getCode()));
        subject.setRequiredIndicatorVisible(true);
        subject.setItemLabelGenerator(value -> referenceLabel(value.getName(), value.getCode()));
        name.setWidthFull();
        schoolLevel.setWidthFull();
        subject.setWidthFull();
        configureLimit(sessionsPerWeek, 40);
        sessionsPerWeek.setRequiredIndicatorVisible(true);
        configureLimit(sessionDuration, 1440);
        sessionDuration.setRequiredIndicatorVisible(true);
        configureLimit(consecutiveSlots, 12);
        configureLimit(maxSessionsPerDay, 12);

        preferredPeriod.setItems(TeachingRequirementDto.PreferredPeriod.values());
        preferredPeriod.setItemLabelGenerator(value -> I18n.t(REQUIREMENT_KEY + "period." + value.name()));
        requiredRoomType.setItems(IEnumRoomType.Types.values());
        requiredRoomType.setItemLabelGenerator(value -> I18n.t("room.type." + value.name()));
        requiredRoomType.setClearButtonVisible(true);
        requiredRoomType.setPlaceholder(I18n.t(REQUIREMENT_KEY + "roomType.any"));
        requiredEquipment.setItemLabelGenerator(value -> referenceLabel(value.getName(), value.getCode()));
        requiredEquipment.setHelperText(I18n.t(REQUIREMENT_KEY + "equipment.hint"));
        requiredEquipment.setWidthFull();
        requiresAccessibleRoom.setHelperText(I18n.t(REQUIREMENT_KEY + "accessibleRoom.hint"));
        candidateTeachers.setItemLabelGenerator(teacherLabel::apply);
        candidateTeachers.setHelperText(I18n.t(REQUIREMENT_KEY + "candidates.hint"));
        candidateTeachers.setWidthFull();
    }

    private Component buildContent() {
        Paragraph intro = new Paragraph(I18n.t(REQUIREMENT_KEY + "dialog.subtitle"));
        intro.addClassName("teaching-requirement-editor__intro");

        FormLayout targetFields = form(schoolLevel, subject);
        FormLayout scheduleFields = form(
                sessionsPerWeek, sessionDuration, consecutiveSlots, preferredPeriod, maxSessionsPerDay);
        FormLayout roomFields = form(requiredRoomType, requiredEquipment);

        VerticalLayout content = new VerticalLayout(
                intro,
                section("dialog.target", VaadinIcon.BOOK, name, targetFields),
                section("dialog.schedule", VaadinIcon.CLOCK, scheduleFields),
                section("dialog.room", VaadinIcon.HOME, roomFields, requiresAccessibleRoom),
                section("dialog.teachers", VaadinIcon.USERS, candidateTeachers));
        content.setPadding(false);
        content.setSpacing(true);
        content.addClassName("teaching-requirement-editor");
        return content;
    }

    private static FormLayout form(Component... fields) {
        FormLayout form = new FormLayout();
        form.setWidthFull();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("850px", 3));
        form.add(fields);
        return form;
    }

    private static Div section(String titleKey, VaadinIcon icon, Component... components) {
        Div section = new Div();
        section.addClassName("teaching-requirement-editor__section");
        Span title = new Span(I18n.t(REQUIREMENT_KEY + titleKey));
        title.addClassName("teaching-requirement-editor__section-title");
        HorizontalLayout heading = new HorizontalLayout(icon.create(), title);
        heading.setAlignItems(FlexComponent.Alignment.CENTER);
        heading.addClassName("teaching-requirement-editor__section-heading");
        section.add(heading);
        section.add(components);
        return section;
    }

    private void submit() {
        String validationError = validationError();
        if (validationError != null) {
            errorHandler.accept(validationError);
            return;
        }

        TeachingRequirementDto request = editingRequirement == null
                ? new TeachingRequirementDto() : editingRequirement;
        request.setName(name.getValue().trim());
        request.setSchoolYear(schoolYear.get());
        request.setSchoolLevel(schoolLevel.getValue().getCode());
        request.setSubject(subject.getValue().getCode());
        request.setSessionsPerWeek(sessionsPerWeek.getValue());
        request.setSessionDurationMinutes(sessionDuration.getValue());
        request.setConsecutiveSlots(consecutiveSlots.getValue());
        request.setPreferredPeriod(preferredPeriod.getValue());
        request.setMaxSessionsPerDay(maxSessionsPerDay.getValue());
        request.setRequiredRoomType(requiredRoomType.getValue() == null
                ? null : requiredRoomType.getValue().name());
        request.setRequiredEquipmentCodes(requiredEquipment.getValue().stream()
                .map(ResourceMinDto::getCode)
                .filter(StringUtils::hasText)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList());
        request.setRequiresAccessibleRoom(Boolean.TRUE.equals(requiresAccessibleRoom.getValue()));
        request.setCandidateTeacherCodes(candidateTeachers.getValue().stream()
                .filter(StringUtils::hasText)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList());

        if (Boolean.TRUE.equals(saveHandler.apply(request))) {
            clearForm();
            close();
        }
    }

    private String validationError() {
        List<String> missingFields = new ArrayList<>();
        if (!StringUtils.hasText(schoolYear.get())) {
            missingFields.add(I18n.t("teacher.planning.schoolYear"));
        }
        if (schoolLevel.getValue() == null) {
            missingFields.add(I18n.t(REQUIREMENT_KEY + "schoolLevel"));
        }
        if (subject.getValue() == null) {
            missingFields.add(I18n.t(REQUIREMENT_KEY + "subject"));
        }
        if (!StringUtils.hasText(name.getValue())) {
            missingFields.add(I18n.t(REQUIREMENT_KEY + "name"));
        }
        if (sessionsPerWeek.getValue() == null) {
            missingFields.add(I18n.t(REQUIREMENT_KEY + "sessions"));
        }
        if (sessionDuration.getValue() == null) {
            missingFields.add(I18n.t(REQUIREMENT_KEY + "duration"));
        }
        if (!missingFields.isEmpty()) {
            return I18n.t(REQUIREMENT_KEY + "required", String.join(", ", missingFields));
        }

        Integer weeklySessions = sessionsPerWeek.getValue();
        if (consecutiveSlots.getValue() != null && consecutiveSlots.getValue() > weeklySessions) {
            return I18n.t(REQUIREMENT_KEY + "consecutive.tooMany",
                    consecutiveSlots.getValue(), weeklySessions);
        }
        if (maxSessionsPerDay.getValue() != null && maxSessionsPerDay.getValue() > weeklySessions) {
            return I18n.t(REQUIREMENT_KEY + "maxPerDay.tooMany",
                    maxSessionsPerDay.getValue(), weeklySessions);
        }
        return null;
    }

    private void cancel() {
        clearForm();
        close();
    }

    private void clearForm() {
        editingRequirement = null;
        name.clear();
        schoolLevel.clear();
        schoolLevel.setItems(schoolLevels);
        subject.clear();
        sessionsPerWeek.clear();
        sessionDuration.clear();
        consecutiveSlots.clear();
        preferredPeriod.clear();
        maxSessionsPerDay.clear();
        requiredRoomType.clear();
        requiredEquipment.clear();
        requiredEquipment.setItems(equipment);
        requiresAccessibleRoom.setValue(false);
        candidateTeachers.clear();
        candidateTeachers.setItems(teachers.stream()
                .map(TeacherMinDto::getCode)
                .filter(StringUtils::hasText)
                .toList());
    }

    private SchoolLevelMinDto findSchoolLevel(String code) {
        return schoolLevels.stream()
                .filter(level -> Objects.equals(normalizeCode(level.getCode()), normalizeCode(code)))
                .findFirst()
                .orElse(null);
    }

    private static void tooltip(Component component, String descriptionKey) {
        Tooltip.forComponent(component).setText(I18n.t("timetable.planning.tooltip.requirement." + descriptionKey));
    }

    private static void configureLimit(IntegerField field, int max) {
        field.setMin(1);
        field.setMax(max);
        field.setStepButtonsVisible(true);
    }

    private static IEnumRoomType.Types parseRoomType(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return IEnumRoomType.Types.valueOf(value);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static <T> List<T> withItem(List<T> items, T item) {
        if (item == null || items.contains(item)) {
            return items;
        }
        List<T> result = new ArrayList<>(items);
        result.add(item);
        return result;
    }

    private static String normalizeCode(String code) {
        return StringUtils.hasText(code) ? code.trim().toLowerCase(Locale.ROOT) : null;
    }

    private static String referenceLabel(String name, String code) {
        if (!StringUtils.hasText(name)) {
            return StringUtils.hasText(code) ? code.trim() : "";
        }
        String label = name.trim();
        if (!StringUtils.hasText(code) || label.equalsIgnoreCase(code.trim())) {
            return label;
        }
        return label + " (" + code.trim() + ")";
    }
}
