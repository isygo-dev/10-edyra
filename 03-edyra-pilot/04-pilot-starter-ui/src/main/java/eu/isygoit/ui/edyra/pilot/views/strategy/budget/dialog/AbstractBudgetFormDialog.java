package eu.isygoit.ui.edyra.pilot.views.strategy.budget.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.api.DepartmentServiceApi;
import eu.isygoit.api.ProjectServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLinkedFileDto;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.dto.data.ProjectMinDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.enums.IEnumBudgetCategory;
import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DatePeriodBinder;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.strategy.budget.BudgetView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared form of the budget create/update dialogs: every editable
 * {@link BudgetDto} field is declared here once, in three tabs (general,
 * financial, files). {@code id} is never shown and {@code code} is always
 * read-only (assigned by the server). {@code variance}, {@code executionRate},
 * the submission / approval workflow fields, {@code projectName},
 * {@code lineItems} and {@code allocations} are server-managed and only shown
 * in the details dialog. Subclasses only decide how the DTO is persisted.
 *
 * <p>The <b>project</b>, <b>department</b> and <b>responsible</b> fields are
 * pickers fed from {@link ProjectServiceApi}, {@link DepartmentServiceApi}
 * and {@link StaffServiceApi} respectively. The project stores its
 * {@code code} on {@link BudgetDto#getProject()}, the department its
 * {@code id} on {@link BudgetDto#getDepartmentId()}, and the responsible its
 * staff {@code id} on {@link BudgetDto#getResponsibleId()}.
 *
 * <p>The <b>category</b> picker is annex-backed, fed from
 * {@value #BUDGET_CATEGORY_TABLE}: existing enum values are seeded as
 * translated labels, and new values typed by the user are persisted to the
 * annex with the current UI language (see {@link AnnexPickers}). Because
 * {@link BudgetDto#getCategory()} is still typed
 * {@link IEnumBudgetCategory.Types}, the label is reverse-mapped to the enum
 * on save; a custom value that matches no enum translation is logged and
 * stored as {@code null}. Making {@link BudgetDto#getCategory()} a
 * {@code String} would let custom values round-trip too.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractBudgetFormDialog extends AbstractBudgetFileFormDialog<BudgetDto, BudgetLinkedFileDto> {

    /**
     * Annex table that stores the budget category values.
     */
    private static final String BUDGET_CATEGORY_TABLE = "BUDGETCAT";

    final BudgetView parentView;
    final BudgetFacadeServiceApi service;

    /* Lookup APIs — resolved lazily so a missing bean does not break the dialog. */
    private ProjectServiceApi projectLookupApi;
    private DepartmentServiceApi departmentLookupApi;
    private StaffServiceApi staffLookupApi;
    private AnnexServiceApi annexServiceApi;
    private boolean lookupApisResolved;

    TextField nameField;
    ComboBox<ProjectMinDto> projectField;
    TextArea descriptionField;
    ComboBox<String> categoryCombo;
    ComboBox<IEnumBudgetStatus.Types> statusCombo;
    NumberField yearField;
    TextField currencyField;
    DatePicker startDatePicker;
    DatePicker endDatePicker;
    NumberField plannedAmountField;
    NumberField actualAmountField;
    ComboBox<DepartmentMinDto> departmentField;
    ComboBox<StaffMinDto> responsibleField;
    TextField accountCodeField;
    TextArea notesField;

    AbstractBudgetFormDialog(String title,
                             Runnable onSuccess,
                             String messagePrefix,
                             boolean creating,
                             BudgetView parentView,
                             BudgetFacadeServiceApi service) {
        super(title, onSuccess, messagePrefix, creating);
        this.parentView = parentView;
        this.service = service;
    }

    /**
     * Whether category and year can be changed (identity of an existing budget is immutable).
     */
    boolean identityEditable() {
        return true;
    }

    /**
     * Lets the subclass add download, delete and change handlers to the attachments upload.
     */
    AdditionalFilesManager<BudgetLinkedFileDto> customizeFiles(AdditionalFilesManager<BudgetLinkedFileDto> manager) {
        return manager;
    }

    @Override
    final ResponseEntity<List<BudgetLinkedFileDto>> upload(Long id, MultipartFile file) {
        return service.uploadAdditionalFile(id, file);
    }

    @Override
    final ResponseEntity<Boolean> updateCategory(Long id, Long fileId, String category) {
        return service.updateAdditionalFileCategory(id, fileId, category);
    }

    @Override
    final void loading(boolean show) {
        parentView.showLoading(show);
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_L);

        additionalFilesManager = customizeFiles(stagedFiles()).build();

        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("pilot.dialog.tab.general")), buildGeneralTab());
        tabs.add(new Tab(I18n.t("budget.tab.financial")), buildFinancialTab());
        tabs.add(new Tab(I18n.t("budget.field.additional.files")), filesSection("budget.field.additional.files"));

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(tabs);
        add(root);
    }

    private Component buildGeneralTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("pilot.dialog.tab.general"), VaadinIcon.BOOK);
        FormLayout form = PilotDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("budget.field.name"));
        nameField.setRequired(true);

        // Annex-backed category picker. Seed with the enum translations
        // (see fillFrom) so existing budgets keep their category.
        categoryCombo = AnnexPickers.picker(
                "budget.field.category",
                BUDGET_CATEGORY_TABLE,
                annexService(),
                AnnexPickers.currentLanguage());
        categoryCombo.setRequired(true);
        categoryCombo.setReadOnly(!identityEditable());
        categoryCombo.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("budget.field.status"));
        statusCombo.setItems(IEnumBudgetStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setItemLabelGenerator(s -> I18n.t("budget.status." + s.name()));

        yearField = new NumberField(I18n.t("budget.field.year"));
        yearField.setRequired(true);
        yearField.setReadOnly(!identityEditable());
        yearField.setMin(2000);
        yearField.setMax(2100);
        yearField.setStep(1);

        projectField = new ComboBox<>(I18n.t("budget.field.project"));
        projectField.setItems(loadProjects());
        projectField.setItemLabelGenerator(AbstractBudgetFormDialog::projectLabel);
        projectField.setClearButtonVisible(true);
        projectField.setAllowCustomValue(false);
        projectField.setWidthFull();

        departmentField = new ComboBox<>(I18n.t("budget.field.department"));
        departmentField.setItems(loadDepartments());
        departmentField.setItemLabelGenerator(AbstractBudgetFormDialog::departmentLabel);
        departmentField.setClearButtonVisible(true);
        departmentField.setAllowCustomValue(false);
        departmentField.setWidthFull();

        responsibleField = new ComboBox<>(I18n.t("budget.field.responsible"));
        responsibleField.setItems(loadResponsibles());
        responsibleField.setItemLabelGenerator(AbstractBudgetFormDialog::staffLabel);
        responsibleField.setClearButtonVisible(true);
        responsibleField.setAllowCustomValue(false);
        responsibleField.setWidthFull();

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("budget.field.description")));
        notesField = PilotDialogLayout.tall(new TextArea(I18n.t("budget.field.notes")));

        form.add(nameField);
        form.add(categoryCombo, statusCombo);
        form.add(yearField, projectField);
        form.add(departmentField, responsibleField);
        form.add(descriptionField, 2);
        form.add(notesField, 2);
        section.add(form);
        return section;
    }

    private Component buildFinancialTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("budget.tab.financial"), VaadinIcon.WALLET);
        FormLayout form = PilotDialogLayout.responsiveForm();

        currencyField = new TextField(I18n.t("budget.field.currency"));
        currencyField.setMaxLength(3);
        // the currency is set once in the institution profile: shown here, not chosen per record
        currencyField.setReadOnly(true);
        currencyField.setValue(eu.isygoit.ui.edyra.pilot.views.common.PilotMoney.currency().isoCode());

        accountCodeField = new TextField(I18n.t("budget.field.accountCode"));

        plannedAmountField = amountField("budget.field.planned");
        actualAmountField = amountField("budget.field.actual");

        startDatePicker = new DatePicker(I18n.t("budget.field.startDate"));
        MaskedDatePicker.applyMask(startDatePicker);
        endDatePicker = new DatePicker(I18n.t("budget.field.endDate"));
        MaskedDatePicker.applyMask(endDatePicker);
        DatePeriodBinder.bind(startDatePicker, endDatePicker);

        form.add(currencyField, accountCodeField);
        form.add(plannedAmountField, actualAmountField);
        form.add(startDatePicker, endDatePicker);
        section.add(form);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * Lookup loading
     * ══════════════════════════════════════════════════════════════ */

    private void ensureLookupApis() {
        if (lookupApisResolved) return;
        lookupApisResolved = true;
        try {
            projectLookupApi = SpringContextUtil.getBean(ProjectServiceApi.class);
        } catch (Exception e) {
            log.warn("ProjectServiceApi unavailable; project picker will be empty", e);
        }
        try {
            departmentLookupApi = SpringContextUtil.getBean(DepartmentServiceApi.class);
        } catch (Exception e) {
            log.warn("DepartmentServiceApi unavailable; department picker will be empty", e);
        }
        try {
            staffLookupApi = SpringContextUtil.getBean(StaffServiceApi.class);
        } catch (Exception e) {
            log.warn("StaffServiceApi unavailable; responsible picker will be empty", e);
        }
    }

    /**
     * Resolves {@link AnnexServiceApi} on first use; a failure here leaves the
     * category picker free-text (same as before this change).
     */
    private AnnexServiceApi annexService() {
        if (annexServiceApi == null) {
            try {
                annexServiceApi = SpringContextUtil.getBean(AnnexServiceApi.class);
            } catch (Exception e) {
                log.warn("AnnexServiceApi unavailable; budget category picker will be free-text", e);
            }
        }
        return annexServiceApi;
    }

    private List<ProjectMinDto> loadProjects() {
        ensureLookupApis();
        if (projectLookupApi == null) return new ArrayList<>();
        try {
            var response = projectLookupApi.findAllList();
            return response != null
                    && response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null
                    ? new ArrayList<>(response.getBody())
                    : new ArrayList<>();
        } catch (Exception e) {
            log.warn("Failed to load projects for budget picker", e);
            return new ArrayList<>();
        }
    }

    private List<DepartmentMinDto> loadDepartments() {
        ensureLookupApis();
        if (departmentLookupApi == null) return new ArrayList<>();
        try {
            var response = departmentLookupApi.findAllList();
            return response != null
                    && response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null
                    ? new ArrayList<>(response.getBody())
                    : new ArrayList<>();
        } catch (Exception e) {
            log.warn("Failed to load departments for budget picker", e);
            return new ArrayList<>();
        }
    }

    private List<StaffMinDto> loadResponsibles() {
        ensureLookupApis();
        if (staffLookupApi == null) return new ArrayList<>();
        try {
            var response = staffLookupApi.findAllList();
            return response != null
                    && response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null
                    ? new ArrayList<>(response.getBody())
                    : new ArrayList<>();
        } catch (Exception e) {
            log.warn("Failed to load staff for budget responsible picker", e);
            return new ArrayList<>();
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Labels
     * ══════════════════════════════════════════════════════════════ */

    private static String projectLabel(ProjectMinDto p) {
        if (p == null) return "";
        String name = p.getName() == null ? "" : p.getName().trim();
        String code = p.getCode() == null ? null : p.getCode().trim();
        if (!name.isEmpty()) {
            return code == null || code.isEmpty() || code.equals(name) ? name : name + " (" + code + ")";
        }
        if (code != null && !code.isEmpty()) return code;
        return p.getId() == null ? "" : "#" + p.getId();
    }

    private static String departmentLabel(DepartmentMinDto d) {
        if (d == null) return "";
        String name = d.getName() == null ? "" : d.getName().trim();
        String code = d.getCode() == null ? null : d.getCode().trim();
        if (!name.isEmpty()) {
            return code == null || code.isEmpty() || code.equals(name) ? name : name + " (" + code + ")";
        }
        if (code != null && !code.isEmpty()) return code;
        return d.getId() == null ? "" : "#" + d.getId();
    }

    private static String staffLabel(StaffMinDto s) {
        if (s == null) return "";
        String first = s.getFirstName() == null ? "" : s.getFirstName();
        String last = s.getLastName() == null ? "" : s.getLastName();
        String name = (first + " " + last).trim();
        String code = s.getCode() == null ? null : s.getCode().trim();
        if (!name.isEmpty()) {
            return code == null || code.isEmpty() ? name : name + " (" + code + ")";
        }
        if (code != null && !code.isEmpty()) return code;
        return s.getId() == null ? "" : "#" + s.getId();
    }

    /* ══════════════════════════════════════════════════════════════
     * Category conversion: enum <-> annex label
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Translated label used by the picker for the given enum value.
     */
    private static String labelFor(IEnumBudgetCategory.Types category) {
        return category == null ? null : I18n.t("budget.category." + category.name());
    }

    /**
     * Reverse-maps the picker's label back to {@link IEnumBudgetCategory.Types}.
     * Tries the translated label first ({@code budget.category.<NAME>}), then the
     * raw enum name (for budgets persisted before the picker turned annex-backed,
     * or for values stored as {@code .name()}). Returns {@code null} when the
     * label matches no enum.
     */
    private static IEnumBudgetCategory.Types categoryFromLabel(String label) {
        if (label == null || label.isBlank()) return null;
        String trimmed = label.trim();
        for (IEnumBudgetCategory.Types t : IEnumBudgetCategory.Types.values()) {
            if (I18n.t("budget.category." + t.name()).equalsIgnoreCase(trimmed)) return t;
        }
        for (IEnumBudgetCategory.Types t : IEnumBudgetCategory.Types.values()) {
            if (t.name().equalsIgnoreCase(trimmed)) return t;
        }
        return null;
    }

    /* ══════════════════════════════════════════════════════════════
     * Selection helpers (add a stub when the value is not in the list)
     * ══════════════════════════════════════════════════════════════ */

    private void selectProject(String code) {
        if (code == null || code.isBlank()) {
            projectField.clear();
            return;
        }
        ProjectMinDto match = projectField.getListDataView().getItems()
                .filter(p -> code.equals(p.getCode()))
                .findFirst()
                .orElse(null);
        if (match == null) {
            match = ProjectMinDto.builder().code(code).name(code).build();
            List<ProjectMinDto> items = new ArrayList<>(
                    projectField.getListDataView().getItems().toList());
            items.add(match);
            projectField.setItems(items);
        }
        projectField.setValue(match);
    }

    private void selectDepartment(Long departmentId) {
        if (departmentId == null) {
            departmentField.clear();
            return;
        }
        DepartmentMinDto match = departmentField.getListDataView().getItems()
                .filter(d -> departmentId.equals(d.getId()))
                .findFirst()
                .orElse(null);
        if (match == null) {
            match = DepartmentMinDto.builder().id(departmentId).build();
            List<DepartmentMinDto> items = new ArrayList<>(
                    departmentField.getListDataView().getItems().toList());
            items.add(match);
            departmentField.setItems(items);
        }
        departmentField.setValue(match);
    }

    private void selectResponsible(Long responsibleId) {
        if (responsibleId == null) {
            responsibleField.clear();
            return;
        }
        StaffMinDto match = responsibleField.getListDataView().getItems()
                .filter(s -> responsibleId.equals(s.getId()))
                .findFirst()
                .orElse(null);
        if (match == null) {
            match = StaffMinDto.builder().id(responsibleId).build();
            List<StaffMinDto> items = new ArrayList<>(
                    responsibleField.getListDataView().getItems().toList());
            items.add(match);
            responsibleField.setItems(items);
        }
        responsibleField.setValue(match);
    }

    /**
     * Pre-seeds the annex-backed category picker with the label of the given
     * enum value (appending it to the items when the annex does not already
     * contain it) and selects it. A {@code null} value clears the picker.
     */
    private void selectCategory(IEnumBudgetCategory.Types category) {
        if (category == null) {
            categoryCombo.clear();
            return;
        }
        String label = labelFor(category);
        // AnnexPickers.select appends the value to the items if not already present
        AnnexPickers.select(categoryCombo, label);
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Fills every field from an existing budget.
     */
    final void fillFrom(BudgetDto dto) {
        nameField.setValue(safe(dto.getName()));
        descriptionField.setValue(safe(dto.getDescription()));
        selectCategory(dto.getCategory());
        statusCombo.setValue(dto.getStatus());
        setNumber(yearField, dto.getBudgetYear());

        currencyField.setValue(eu.isygoit.ui.edyra.pilot.views.common.PilotMoney.currency().isoCode());
        startDatePicker.setValue(dto.getStartDate());
        endDatePicker.setValue(dto.getEndDate());
        setNumber(plannedAmountField, dto.getPlannedAmount());
        setNumber(actualAmountField, dto.getActualAmount());

        selectProject(dto.getProject());
        selectDepartment(dto.getDepartmentId());
        selectResponsible(dto.getResponsibleId());

        accountCodeField.setValue(safe(dto.getAccountCode()));
        notesField.setValue(safe(dto.getNotes()));

        additionalFilesManager.setFiles(dto.getAdditionalFiles() != null
                ? new ArrayList<>(dto.getAdditionalFiles())
                : new ArrayList<>());
    }

    @Override
    final void applyTo(BudgetDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setDescription(descriptionField.getValue());
        if (identityEditable()) {
            IEnumBudgetCategory.Types resolved = categoryFromLabel(categoryCombo.getValue());
            if (resolved == null && categoryCombo.getValue() != null
                    && !categoryCombo.getValue().isBlank()) {
                log.warn("Budget category '{}' does not match any IEnumBudgetCategory translation; "
                                + "storing null. Convert BudgetDto.category to String to keep custom values.",
                        categoryCombo.getValue());
            }
            dto.setCategory(resolved);
            dto.setBudgetYear(yearField.getValue().intValue());
        }
        dto.setStatus(statusCombo.getValue());
        dto.setCurrency(currencyField.getValue());
        dto.setStartDate(startDatePicker.getValue());
        dto.setEndDate(endDatePicker.getValue());
        dto.setPlannedAmount(asBigDecimal(plannedAmountField));
        dto.setActualAmount(asBigDecimal(actualAmountField));

        ProjectMinDto project = projectField.getValue();
        dto.setProject(project == null ? null : project.getCode());

        DepartmentMinDto department = departmentField.getValue();
        dto.setDepartmentId(department == null ? null : department.getId());

        StaffMinDto responsible = responsibleField.getValue();
        dto.setResponsibleId(responsible == null ? null : responsible.getId());

        dto.setAccountCode(accountCodeField.getValue());
        dto.setNotes(notesField.getValue());
    }

    @Override
    final boolean isValid() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("budget.error.name.required"));
            return false;
        }
        if (identityEditable()) {
            String categoryValue = categoryCombo.getValue();
            if (categoryValue == null || categoryValue.isBlank()) {
                append(I18n.t("budget.error.category.required"));
                return false;
            }
            if (categoryFromLabel(categoryValue) == null) {
                append(I18n.t("budget.error.category.unknown", categoryValue));
                return false;
            }
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("budget.error.status.required"));
            return false;
        }
        if (identityEditable() && yearField.getValue() == null) {
            append(I18n.t("budget.error.year.required"));
            return false;
        }
        if (startDatePicker.getValue() != null && endDatePicker.getValue() != null
                && endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            append("End date must not be before start date");
            return false;
        }
        return true;
    }
}