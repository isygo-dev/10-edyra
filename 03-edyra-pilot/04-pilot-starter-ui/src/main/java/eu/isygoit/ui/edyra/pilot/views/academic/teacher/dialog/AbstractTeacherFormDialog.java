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
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import eu.isygoit.ui.edyra.pilot.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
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
abstract class AbstractTeacherFormDialog extends PilotActionDialog {

    /**
     * Annex table code the specialization picker is fed from.
     */
    private static final String TEACHSPEC_TABLE_CODE = "TEACHSPEC";

    final TeacherView parentView;
    final TeacherServiceApi service;
    final StaffFacadeServiceApi staffService;
    final AnnexServiceApi annexService;

    /* teacher-only fields */
    TextField codeField;
    ComboBox<IEnumTeacherStatus.Types> statusCombo;
    ComboBox<String> specializationField;
    MultiSelectComboBox<String> qualificationsField;

    /* staff editor */
    TeacherStaffEditor staffEditor;

    /* tabs */
    TabSheet tabs;
    Tab teacherTab;
    List<Tab> staffTabs = List.of();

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
        staffTabs = editor.addTabsTo(tabs);

        VerticalLayout root = PilotDialogLayout.stack();
        if (header != null) {
            root.add(header);
        }
        root.add(editor.photoSection(), tabs);
        add(root);
    }

    /* ------------------------------------------------------------------
     * Teacher tab
     * ------------------------------------------------------------------ */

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

        form.add(codeField, statusCombo);
        form.add(specializationField, 2);
        form.add(qualificationsField, 2);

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
    }

    /**
     * Copies the teacher-only fields; {@code id}, {@code code} and staff link are untouched.
     */
    final void applyTeacher(TeacherDto dto) {
        dto.setStatus(statusCombo.getValue());
        dto.setSpecialization(specializationField.getValue());
        dto.setQualifications(chipsToList(qualificationsField));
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