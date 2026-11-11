package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.*;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import eu.isygoit.ui.edyra.pilot.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Shared form of the teacher create/update dialogs. One tab sheet holds the
 * teacher tab (code, status, specialization, qualifications) followed by the
 * tabs of the embedded {@link TeacherStaffEditor}.
 *
 * <p>Following the DTO refactoring, the teacher <b>no longer carries</b>
 * {@code firstName}, {@code lastName}, {@code email}, {@code phone}, or
 * {@code hireDate} — all of those belong to the linked {@link StaffDto}
 * ({@link TeacherDto#getStaffRef()}).
 *
 * <p>The {@code specialization} picker is fed by the {@code TEACHSPEC} annex
 * table via {@link AnnexPickers}: values are filtered to the current UI
 * language, sorted by {@code annexOrder}, and a brand-new value is persisted
 * to the annex when the user types it.
 */
@Slf4j
abstract class AbstractTeacherFormDialog extends AbstractEditionDialog {

    /**
     * Annex table code the specialization picker is fed from.
     */
    private static final String TEACHSPEC_TABLE_CODE = "TEACHSPEC";

    final TeacherView parentView;
    final TeacherServiceApi service;
    final StaffFacadeServiceApi staffService;
    final AnnexServiceApi annexService;
    private final SubjectServiceApi subjectService = SpringContextUtil.getBean(SubjectServiceApi.class);
    private final SchoolLevelServiceApi schoolLevelService =
            SpringContextUtil.getBean(SchoolLevelServiceApi.class);

    /* teacher-only fields */
    TextField codeField;
    ComboBox<IEnumTeacherStatus.Types> statusCombo;
    ComboBox<String> specializationField;
    MultiSelectComboBox<String> qualificationsField;
    MultiSelectComboBox<SubjectMinDto> mainSubjectPicker;
    MultiSelectComboBox<SubjectMinDto> secondarySubjectsPicker;
    MultiSelectComboBox<SchoolLevelMinDto> teachingLevelsPicker;
    /* staff editor */
    TeacherStaffEditor staffEditor;
    /* tabs */
    TabSheet tabs;
    Tab teacherTab;
    List<Tab> staffTabs = List.of();
    TeacherPlanningProfileEditor planningProfileEditor;
    private List<SubjectMinDto> subjectOptions = List.of();
    private List<SchoolLevelMinDto> schoolLevelOptions = List.of();

    AbstractTeacherFormDialog(String title,
                              Runnable onSuccess,
                              TeacherView parentView,
                              TeacherServiceApi service,
                              StaffFacadeServiceApi staffService,
                              AnnexServiceApi annexService) {
        super(title, onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.staffService = staffService;
        this.annexService = annexService;
    }

    /* ------------------------------------------------------------------
     * Hooks
     * ------------------------------------------------------------------ */

    static void applyStaffLink(TeacherDto dto, StaffDto staff) {
        dto.setStaff(staff.getCode());
        dto.setStaffRef(staff);
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    private static void configureChips(MultiSelectComboBox<String> field) {
        field.setAllowCustomValue(true);
        field.setItemLabelGenerator(value -> value);
        field.setClearButtonVisible(true);
        field.addCustomValueSetListener(event -> {
            String newValue = event.getDetail();
            if (newValue == null || newValue.isBlank()) return;
            String trimmed = newValue.trim();

            Set<String> selected = new LinkedHashSet<>(
                    field.getValue() == null ? Set.of() : field.getValue());
            selected.add(trimmed);

            Set<String> items = new LinkedHashSet<>(field.getListDataView().getItems().toList());
            items.add(trimmed);
            field.setItems(items);
            field.setValue(selected);
        });
    }

    private static void populateChips(MultiSelectComboBox<String> field, List<String> values) {
        Set<String> items = new LinkedHashSet<>();
        if (values != null) {
            for (String value : values) {
                if (value != null && !value.isBlank()) items.add(value.trim());
            }
        }
        field.setItems(items);
        field.setValue(items);
    }

    private static List<String> chipsToList(MultiSelectComboBox<String> field) {
        Set<String> value = field.getValue();
        return value == null || value.isEmpty() ? List.of() : new ArrayList<>(value);
    }

    private static SubjectDto toSubjectDto(SubjectMinDto subject) {
        if (subject == null) return null;
        if (subject instanceof SubjectDto full) return full;
        return SubjectDto.builder()
                .id(subject.getId())
                .code(subject.getCode())
                .name(subject.getName())
                .category(subject.getCategory())
                .status(subject.getStatus())
                .build();
    }

    private static SchoolLevelDto toSchoolLevelDto(SchoolLevelMinDto level) {
        if (level == null) return null;
        if (level instanceof SchoolLevelDto full) return full;
        return SchoolLevelDto.builder()
                .id(level.getId())
                .code(level.getCode())
                .name(level.getName())
                .cycle(level.getCycle())
                .orderIndex(level.getOrderIndex())
                .status(level.getStatus())
                .build();
    }

    private static String subjectLabel(SubjectMinDto subject) {
        return subject.getName() == null || subject.getName().isBlank()
                ? nvl(subject.getCode()) : subject.getName();
    }

    private static String schoolLevelLabel(SchoolLevelMinDto level) {
        return level.getName() == null || level.getName().isBlank()
                ? nvl(level.getCode()) : level.getName();
    }

    /* ------------------------------------------------------------------
     * Teacher tab
     * ------------------------------------------------------------------ */

    abstract TeacherDto target();

    abstract boolean persist();

    abstract void onPersistError(Exception ex);

    final void buildForm(TeacherStaffEditor editor, Component header) {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_L);
        this.staffEditor = editor;

        tabs = new TabSheet();
        tabs.setWidthFull();
        teacherTab = new Tab(I18n.t("teacher.tab.teacher"));
        tabs.add(teacherTab, buildTeacherTab());
        planningProfileEditor = new TeacherPlanningProfileEditor(false);
        tabs.add(new Tab(I18n.t("teacher.tab.planning")), planningProfileEditor);
        staffTabs = editor.addTabsTo(tabs);

        VerticalLayout root = PilotDialogLayout.stack();
        if (header != null) {
            root.add(header);
        }
        root.add(editor.photoSection(), tabs);
        add(root);
    }

    private Component buildTeacherTab() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("teacher.section.teacher"), VaadinIcon.ACADEMY_CAP);
        FormLayout form = PilotDialogLayout.responsiveForm();

        codeField = new TextField(I18n.t("teacher.field.code"));
        codeField.setReadOnly(true);

        statusCombo = new ComboBox<>(I18n.t("teacher.field.status"));
        statusCombo.setItems(IEnumTeacherStatus.Types.values());
        statusCombo.setItemLabelGenerator(value -> I18n.t("teacher.status." + value.name()));
        statusCombo.setRequired(true);

        // Specialization — annex-backed picker (TEACHSPEC).
        specializationField = AnnexPickers.picker(
                "teacher.field.specialization",
                TEACHSPEC_TABLE_CODE,
                annexService,
                AnnexPickers.currentLanguage());
        specializationField.setPlaceholder(I18n.t("teacher.field.specialization.placeholder"));
        specializationField.setHelperText(I18n.t("teacher.field.specialization.helper"));
        specializationField.setWidthFull();

        // Qualifications — free-value chips
        qualificationsField = new MultiSelectComboBox<>(I18n.t("teacher.field.qualifications"));
        qualificationsField.setHelperText(I18n.t("teacher.field.qualifications.helper"));
        configureChips(qualificationsField);

        mainSubjectPicker = new MultiSelectComboBox<>(I18n.t("staff.field.mainSubject"));
        mainSubjectPicker.setItemLabelGenerator(AbstractTeacherFormDialog::subjectLabel);
        mainSubjectPicker.setItems(loadSubjects());
        mainSubjectPicker.addValueChangeListener(event -> {
            Set<SubjectMinDto> value = event.getValue();
            if (value == null || value.size() <= 1) return;
            Set<SubjectMinDto> oldValue = event.getOldValue() == null ? Set.of() : event.getOldValue();
            SubjectMinDto latest = value.stream()
                    .filter(item -> !oldValue.contains(item))
                    .findFirst()
                    .orElseGet(() -> value.iterator().next());
            mainSubjectPicker.setValue(Set.of(latest));
        });

        secondarySubjectsPicker = new MultiSelectComboBox<>(I18n.t("staff.field.secondarySubjects"));
        secondarySubjectsPicker.setItemLabelGenerator(AbstractTeacherFormDialog::subjectLabel);
        secondarySubjectsPicker.setItems(subjectOptions);
        secondarySubjectsPicker.setClearButtonVisible(true);

        teachingLevelsPicker = new MultiSelectComboBox<>(I18n.t("staff.field.teachingLevels"));
        teachingLevelsPicker.setItemLabelGenerator(AbstractTeacherFormDialog::schoolLevelLabel);
        teachingLevelsPicker.setItems(loadSchoolLevels());
        teachingLevelsPicker.setClearButtonVisible(true);

        form.add(codeField, statusCombo);
        form.add(specializationField, 2);
        form.add(qualificationsField, 2);
        form.add(mainSubjectPicker, secondarySubjectsPicker);
        form.add(teachingLevelsPicker, 2);

        section.add(form);
        return section;
    }

    /**
     * Fills the teacher-only fields (identity/contact/hireDate live in staff tabs).
     */
    final void fillTeacher(TeacherDto dto) {
        codeField.setValue(nvl(dto.getCode()));
        statusCombo.setValue(dto.getStatus());
        AnnexPickers.select(specializationField, dto.getSpecialization());
        populateChips(qualificationsField, dto.getQualifications());
        selectMainSubject(dto.getMainSubjectRef(), dto.getMainSubject());
        selectSecondarySubjects(dto.getSecondarySubjects());
        selectTeachingLevels(dto.getTeachingLevels());
    }

    /**
     * Copies the teacher-only fields; {@code id}, {@code code} and staff link are untouched.
     */
    final void applyTeacher(TeacherDto dto) {
        dto.setStatus(statusCombo.getValue());
        dto.setSpecialization(specializationField.getValue());
        dto.setQualifications(chipsToList(qualificationsField));

        SubjectMinDto mainSubject = mainSubjectPicker.getValue() == null || mainSubjectPicker.getValue().isEmpty()
                ? null : mainSubjectPicker.getValue().iterator().next();
        dto.setMainSubject(mainSubject == null ? null : mainSubject.getCode());
        dto.setMainSubjectRef(toSubjectDto(mainSubject));
        Set<SubjectMinDto> secondarySubjects = secondarySubjectsPicker.getValue();
        dto.setSecondarySubjects(secondarySubjects == null ? List.of() : secondarySubjects.stream()
                .map(AbstractTeacherFormDialog::toSubjectDto)
                .filter(java.util.Objects::nonNull)
                .toList());
        Set<SchoolLevelMinDto> teachingLevels = teachingLevelsPicker.getValue();
        dto.setTeachingLevels(teachingLevels == null ? List.of() : teachingLevels.stream()
                .map(AbstractTeacherFormDialog::toSchoolLevelDto)
                .filter(java.util.Objects::nonNull)
                .toList());
    }

    final void loadPlanningProfiles(String teacherCode) {
        planningProfileEditor.loadForTeacher(teacherCode);
    }

    final void persistPlanningProfiles(String teacherCode) {
        planningProfileEditor.persistForTeacher(teacherCode);
    }

    private List<SubjectMinDto> loadSubjects() {
        try {
            var response = subjectService.findAllList();
            subjectOptions = response != null && response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null ? response.getBody() : List.of();
        } catch (Exception ex) {
            log.warn("Failed to load teacher subject options", ex);
            subjectOptions = List.of();
        }
        return subjectOptions;
    }

    private List<SchoolLevelMinDto> loadSchoolLevels() {
        try {
            var response = schoolLevelService.findAllList();
            schoolLevelOptions = response != null && response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null ? response.getBody() : List.of();
        } catch (Exception ex) {
            log.warn("Failed to load teacher school-level options", ex);
            schoolLevelOptions = List.of();
        }
        return schoolLevelOptions;
    }

    private void selectMainSubject(SubjectDto current, String fallbackCode) {
        List<SubjectMinDto> items = subjectOptionsWith(current == null ? List.of() : List.of(current));
        mainSubjectPicker.setItems(items);
        SubjectMinDto match = current == null ? null : items.stream()
                .filter(item -> java.util.Objects.equals(item.getCode(), current.getCode()))
                .findFirst().orElse(null);
        if (match == null && fallbackCode != null) {
            match = items.stream().filter(item -> fallbackCode.equals(item.getCode())).findFirst().orElse(null);
        }
        mainSubjectPicker.setValue(match == null ? Set.of() : Set.of(match));
    }

    private void selectSecondarySubjects(List<SubjectDto> current) {
        if (current == null || current.isEmpty()) {
            secondarySubjectsPicker.clear();
            return;
        }
        List<SubjectMinDto> items = subjectOptionsWith(current);
        secondarySubjectsPicker.setItems(items);
        Set<SubjectMinDto> selected = new LinkedHashSet<>();
        for (SubjectDto subject : current) {
            items.stream()
                    .filter(item -> java.util.Objects.equals(item.getCode(), subject.getCode()))
                    .findFirst()
                    .ifPresent(selected::add);
        }
        secondarySubjectsPicker.setValue(selected);
    }

    private void selectTeachingLevels(List<SchoolLevelDto> current) {
        if (current == null || current.isEmpty()) {
            teachingLevelsPicker.clear();
            return;
        }
        List<SchoolLevelMinDto> items = new ArrayList<>(schoolLevelOptions);
        Set<SchoolLevelMinDto> selected = new LinkedHashSet<>();
        for (SchoolLevelDto level : current) {
            SchoolLevelMinDto match = items.stream()
                    .filter(item -> java.util.Objects.equals(item.getCode(), level.getCode()))
                    .findFirst()
                    .orElse(null);
            if (match == null) {
                match = level;
                items.add(match);
            }
            selected.add(match);
        }
        teachingLevelsPicker.setItems(items);
        teachingLevelsPicker.setValue(selected);
    }

    private List<SubjectMinDto> subjectOptionsWith(List<? extends SubjectMinDto> selected) {
        List<SubjectMinDto> items = new ArrayList<>(subjectOptions);
        if (selected != null) {
            for (SubjectMinDto subject : selected) {
                if (subject != null && items.stream()
                        .noneMatch(item -> java.util.Objects.equals(item.getCode(), subject.getCode()))) {
                    items.add(subject);
                }
            }
        }
        return items;
    }

    @Override
    protected final boolean onOk() {
        if (statusCombo.getValue() == null) {
            append(I18n.t("teacher.error.required.fields"));
            return false;
        }
        parentView.showLoading(true);
        try {
            return persist();
        } catch (Exception ex) {
            onPersistError(ex);
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}