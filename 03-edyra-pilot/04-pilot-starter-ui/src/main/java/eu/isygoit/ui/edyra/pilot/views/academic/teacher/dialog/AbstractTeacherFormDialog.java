package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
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
import eu.isygoit.dto.data.AnnexDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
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
 * <p>The teacher-level {@code qualifications} field is a free-value chips
 * input ({@link MultiSelectComboBox} with custom values allowed) matching the
 * {@code List<String>} shape it has on {@link TeacherDto}.
 *
 * <p>The {@code specialization} field is a picker fed by the annex table
 * ({@code tableCode = "TEACHSPEC"}). Values are filtered to the current UI
 * language and sorted by {@code annexOrder}; a stored value that no longer
 * exists in the list is appended on load so it stays visible.
 */
@Slf4j
abstract class AbstractTeacherFormDialog extends PilotActionDialog {

    /** Annex table code the specialization picker is fed from. */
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

    /**
     * Configures a free-value chips field (custom values allowed).
     *
     * <p><b>Important:</b> the current selection is captured <b>before</b>
     * {@link MultiSelectComboBox#setItems} is called, because that method
     * resets the current value.
     */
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

        // Specialization — picker from the TEACHSPEC annex, with legacy free text support.
        specializationField = new ComboBox<>(I18n.t("teacher.field.specialization"));
        specializationField.setItems(loadSpecializationOptions());
        specializationField.setAllowCustomValue(true);
        specializationField.addCustomValueSetListener(e -> specializationField.setValue(e.getDetail()));
        specializationField.setPlaceholder(I18n.t("teacher.field.specialization.placeholder"));
        specializationField.setHelperText(I18n.t("teacher.field.specialization.helper"));
        specializationField.setClearButtonVisible(true);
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
     * Loads the specialization options from the annex table, filtered to the
     * current UI language and sorted by {@code annexOrder} (nulls last) then
     * alphabetically.
     */
    private List<String> loadSpecializationOptions() {
        if (annexService == null) return new ArrayList<>();
        try {
            var response = annexService.getAnnexByTableCode(TEACHSPEC_TABLE_CODE);
            if (response == null
                    || !response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null) {
                return new ArrayList<>();
            }
            IEnumLanguage.Types lang = currentLanguage();
            return response.getBody().stream()
                    .filter(a -> a.getLanguage() == null || a.getLanguage() == lang)
                    .filter(a -> a.getValue() != null && !a.getValue().isBlank())
                    .sorted(Comparator
                            .comparing(AnnexDto::getAnnexOrder,
                                    Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(AnnexDto::getValue))
                    .map(AnnexDto::getTranslated)
                    .distinct()
                    .toList();
        } catch (Exception e) {
            log.warn("Cannot load '{}' annexes for the specialization picker", TEACHSPEC_TABLE_CODE, e);
            return new ArrayList<>();
        }
    }

    /**
     * Maps the current Vaadin UI locale to the corresponding annex language.
     * Falls back to {@link IEnumLanguage.Types#FR} when no locale is set.
     */
    private IEnumLanguage.Types currentLanguage() {
        try {
            Locale locale = UI.getCurrent() != null ? UI.getCurrent().getLocale() : null;
            if (locale != null && locale.getLanguage() != null) {
                return switch (locale.getLanguage()) {
                    case "en" -> IEnumLanguage.Types.EN;
                    case "ar" -> IEnumLanguage.Types.AR;
                    case "it" -> IEnumLanguage.Types.IT;
                    case "es", "sp" -> IEnumLanguage.Types.SP;
                    case "de" -> IEnumLanguage.Types.DE;
                    default -> IEnumLanguage.Types.FR;
                };
            }
        } catch (Exception ignored) {
            // fall through to FR
        }
        return IEnumLanguage.Types.FR;
    }

    /**
     * Fills the teacher-only fields (identity/contact/hireDate live in staff tabs).
     */
    final void fillTeacher(TeacherDto dto) {
        codeField.setValue(nvl(dto.getCode()));
        statusCombo.setValue(dto.getStatus());
        setSpecialization(dto.getSpecialization());
        populateChips(qualificationsField, dto.getQualifications());
    }

    /**
     * Selects the stored value. A value that is not in the current list
     * (legacy free text, or a value recorded under another language) is
     * appended so it stays visible and round-trips on save.
     */
    private void setSpecialization(String value) {
        if (value == null || value.isBlank()) {
            specializationField.setValue(null);
            return;
        }
        List<String> current = new ArrayList<>(specializationField.getListDataView().getItems().toList());
        if (!current.contains(value)) {
            current.add(value);
            specializationField.setItems(current);
        }
        specializationField.setValue(value);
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