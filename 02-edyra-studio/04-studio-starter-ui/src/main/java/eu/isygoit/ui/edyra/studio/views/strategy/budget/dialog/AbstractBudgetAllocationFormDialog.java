package eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetAllocationLinkedFileDto;
import eu.isygoit.enums.IEnumAllocationType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared form of the budget allocation create/update dialogs: every editable
 * {@link BudgetAllocationDto} field is declared here once. {@code id} is never
 * shown, {@code code} is always read-only (assigned by the server) and the
 * parent {@code budget} reference is read-only. Subclasses only decide how the
 * DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractBudgetAllocationFormDialog
        extends AbstractBudgetFileFormDialog<BudgetAllocationDto, BudgetAllocationLinkedFileDto> {

    final BudgetAllocationFacadeServiceApi allocationService;

    TextField budgetField;
    ComboBox<IEnumAllocationType.Types> allocationTypeCombo;
    NumberField targetIdField;
    TextField targetNameField;
    NumberField allocatedAmountField;
    NumberField percentageField;
    DatePicker allocatedAtPicker;

    AbstractBudgetAllocationFormDialog(String title,
                                       Runnable onSuccess,
                                       String messagePrefix,
                                       boolean creating,
                                       BudgetAllocationFacadeServiceApi allocationService) {
        super(title, onSuccess, messagePrefix, creating);
        this.allocationService = allocationService;
    }

    /**
     * Lets the subclass add download, delete and change handlers to the attachments upload.
     */
    AdditionalFilesManager<BudgetAllocationLinkedFileDto> customizeFiles(
            AdditionalFilesManager<BudgetAllocationLinkedFileDto> manager) {
        return manager;
    }

    @Override
    final ResponseEntity<List<BudgetAllocationLinkedFileDto>> upload(Long id, MultipartFile file) {
        return allocationService.uploadAdditionalFile(id, file);
    }

    @Override
    final ResponseEntity<Boolean> updateCategory(Long id, Long fileId, String category) {
        return allocationService.updateAdditionalFileCategory(id, fileId, category);
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);

        additionalFilesManager = customizeFiles(stagedFiles()).build();

        VerticalLayout root = StudioDialogLayout.stack();
        root.add(buildTargetSection(), buildAmountsSection(), filesSection("budget.allocation.field.additional.files"));
        add(root);
    }

    private VerticalLayout buildTargetSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("budget.allocation.dialog.details.section.target"), VaadinIcon.TAG);
        FormLayout form = StudioDialogLayout.responsiveForm();

        allocationTypeCombo = new ComboBox<>(I18n.t("budget.allocation.field.type"));
        allocationTypeCombo.setItems(IEnumAllocationType.Types.values());
        allocationTypeCombo.setRequired(true);
        allocationTypeCombo.setItemLabelGenerator(t -> I18n.t("budget.allocation.type." + t.name()));

        targetIdField = idField("budget.allocation.field.targetId");
        targetIdField.setRequired(true);

        targetNameField = new TextField(I18n.t("budget.allocation.field.targetName"));
        targetNameField.setPlaceholder(I18n.t("budget.allocation.field.targetName.hint"));


        budgetField = new TextField(I18n.t("budget.field.budget"));
        budgetField.setReadOnly(true);

        form.add(allocationTypeCombo, targetIdField);
        form.add(targetNameField, 2);
        form.add(budgetField);
        section.add(form);
        return section;
    }

    private VerticalLayout buildAmountsSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("budget.allocation.dialog.details.section.amounts"), VaadinIcon.WALLET);
        FormLayout form = StudioDialogLayout.responsiveForm();

        allocatedAmountField = amountField("budget.field.allocated");

        percentageField = new NumberField(I18n.t("budget.field.percentage"));
        percentageField.setMin(0.0);
        percentageField.setMax(100.0);
        percentageField.setStep(0.1);

        allocatedAtPicker = new DatePicker(I18n.t("budget.allocation.field.allocatedAt"));
        MaskedDatePicker.applyMask(allocatedAtPicker);

        form.add(allocatedAmountField, percentageField);
        form.add(allocatedAtPicker);
        section.add(form);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Fills every field from an existing allocation.
     */
    final void fillFrom(BudgetAllocationDto dto) {
        budgetField.setValue(safe(dto.getBudget()));
        allocationTypeCombo.setValue(dto.getAllocationType());
        setNumber(targetIdField, dto.getTargetId());
        targetNameField.setValue(safe(dto.getTargetName()));
        setNumber(allocatedAmountField, dto.getAllocatedAmount());
        setNumber(percentageField, dto.getPercentage());
        allocatedAtPicker.setValue(dto.getAllocatedAt());

        additionalFilesManager.setFiles(dto.getAdditionalFiles() != null
                ? new ArrayList<>(dto.getAdditionalFiles())
                : new ArrayList<>());
    }

    @Override
    final void applyTo(BudgetAllocationDto dto) {
        dto.setAllocationType(allocationTypeCombo.getValue());
        dto.setTargetId(targetIdField.getValue().longValue());
        dto.setTargetName(targetNameField.getValue());
        dto.setAllocatedAmount(asBigDecimal(allocatedAmountField));
        dto.setPercentage(asBigDecimal(percentageField));
        dto.setAllocatedAt(allocatedAtPicker.getValue());
    }

    @Override
    final boolean isValid() {
        if (allocationTypeCombo.getValue() == null) {
            append(I18n.t("budget.allocation.error.type.required"));
            return false;
        }
        if (targetIdField.getValue() == null) {
            append(I18n.t("budget.allocation.error.target.required"));
            return false;
        }
        return true;
    }
}
