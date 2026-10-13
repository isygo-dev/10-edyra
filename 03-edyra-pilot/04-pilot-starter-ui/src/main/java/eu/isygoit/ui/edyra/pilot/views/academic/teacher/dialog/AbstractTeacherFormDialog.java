package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.util.Arrays;
import java.util.List;

/**
 * Shared form of the teacher create/update dialogs. One tab sheet holds the
 * teacher tab (code, status, specialization, hire date, qualifications) followed
 * by the tabs of the embedded {@link TeacherStaffEditor} (identity, contact,
 * professional, contract, teaching, files). {@code id} is never shown and both
 * the teacher and the staff {@code code} are read-only.
 *
 * <p>The teacher first name, last name, email and phone are not edited here: they
 * are copied from the linked staff on save, so they are edited in the staff tabs.
 * Subclasses decide how the staff and the teacher are persisted.
 *
 * <p>Subclasses must call {@link #buildForm(TeacherStaffEditor, Component)} once
 * their own fields are assigned.
 */
abstract class AbstractTeacherFormDialog extends PilotActionDialog {

    final TeacherView parentView;
    final TeacherServiceApi service;
    final StaffFacadeServiceApi staffService;

    /* teacher */
    TextField codeField;
    ComboBox<IEnumTeacherStatus.Types> statusCombo;
    TextField specializationField;
    DateTimePicker hireDatePicker;
    TextArea qualificationsField;

    /* staff */
    TeacherStaffEditor staffEditor;

    /* tabs */
    TabSheet tabs;
    Tab teacherTab;
    List<Tab> staffTabs = List.of();

    AbstractTeacherFormDialog(String title,
                              Runnable onSuccess,
                              TeacherView parentView,
                              TeacherServiceApi service,
                              StaffFacadeServiceApi staffService) {
        super(title, onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.staffService = staffService;
    }

    /* ------------------------------------------------------------------
     * Hooks
     * ------------------------------------------------------------------ */

    /**
     * Links the teacher to its staff and copies the staff identity (first/last name, email, phone).
     */
    static void applyStaffLink(TeacherDto dto, StaffDto staff) {
        dto.setStaff(staff.getCode());
        dto.setFirstName(staff.getFirstName());
        dto.setLastName(staff.getLastName());
        dto.setEmail(staff.getEmail());
        dto.setPhone(staff.getPhone());
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    private static String join(List<String> values) {
        return values == null ? "" : String.join(", ", values);
    }

    /* ------------------------------------------------------------------
     * Layout
     * ------------------------------------------------------------------ */

    private static List<String> csv(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(",")).map(String::trim).filter(item -> !item.isEmpty()).toList();
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract TeacherDto target();

    /* ------------------------------------------------------------------
     * DTO <-> form
     * ------------------------------------------------------------------ */

    /**
     * Saves the staff and the teacher; returns true on success, false after appending an error.
     */
    abstract boolean persist();

    /**
     * Reports an unexpected exception thrown by {@link #persist()}.
     */
    abstract void onPersistError(Exception ex);

    /**
     * Builds the dialog content.
     *
     * @param editor the staff editor whose photo and tabs are embedded
     * @param header optional component shown above the photo (may be {@code null})
     */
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
     * Save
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

        specializationField = new TextField(I18n.t("teacher.field.specialization"));
        specializationField.setPlaceholder(I18n.t("teacher.field.specialization.placeholder"));

        hireDatePicker = new DateTimePicker(I18n.t("teacher.field.hire.date"));

        qualificationsField = PilotDialogLayout.tall(new TextArea(I18n.t("teacher.field.qualifications")));
        qualificationsField.setPlaceholder(I18n.t("teacher.field.qualifications.placeholder"));
        qualificationsField.setHelperText(I18n.t("teacher.field.qualifications.helper"));

        form.add(codeField, statusCombo);
        form.add(specializationField, hireDatePicker);
        form.add(qualificationsField, 2);

        section.add(form);
        return section;
    }

    /**
     * Fills the teacher fields from the DTO (update flow).
     */
    final void fillTeacher(TeacherDto dto) {
        codeField.setValue(nvl(dto.getCode()));
        statusCombo.setValue(dto.getStatus());
        specializationField.setValue(nvl(dto.getSpecialization()));
        hireDatePicker.setValue(dto.getHireDate());
        qualificationsField.setValue(join(dto.getQualifications()));
    }

    /**
     * Copies the teacher fields into the DTO. {@code id} and {@code code} are left untouched.
     */
    final void applyTeacher(TeacherDto dto) {
        dto.setStatus(statusCombo.getValue());
        dto.setSpecialization(specializationField.getValue());
        dto.setHireDate(hireDatePicker.getValue());
        dto.setQualifications(csv(qualificationsField.getValue()));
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
