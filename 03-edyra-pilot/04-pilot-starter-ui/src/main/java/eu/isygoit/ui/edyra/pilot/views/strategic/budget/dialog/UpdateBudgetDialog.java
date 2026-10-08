package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLinkedFileDto;
import eu.isygoit.enums.IEnumBudgetCategory;
import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.BudgetView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Édition d'un budget. Les pièces jointes sont gérées par
 * {@link AdditionalFilesManager} en mode staging :
 * <ul>
 *     <li>Fichiers existants — téléchargement / suppression immédiats.</li>
 *     <li>Nouveaux fichiers — mis en attente, envoyés après
 *         {@code service.update(...)} réussi.</li>
 * </ul>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class UpdateBudgetDialog extends PilotActionDialog {

    private final BudgetView parentView;
    private final BudgetFacadeServiceApi service;
    private final BudgetDto original;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField projectField;
    private TextField nameField;
    private TextArea descriptionField;
    private ComboBox<IEnumBudgetCategory.Types> categoryCombo;
    private ComboBox<IEnumBudgetStatus.Types> statusCombo;
    private NumberField yearField;
    private TextField currencyField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private NumberField plannedAmountField;
    private NumberField actualAmountField;
    private NumberField departmentIdField;
    private NumberField responsibleIdField;
    private TextField accountCodeField;
    private TextArea notesField;
    private AdditionalFilesManager<BudgetLinkedFileDto> filesManager;

    public UpdateBudgetDialog(BudgetView parentView,
                              BudgetFacadeServiceApi service,
                              BudgetDto original,
                              Runnable onSuccess) {
        super(I18n.t("budget.dialog.update.title",
                original.getCode() + " - " + original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("budget.dialog.update.button"));
        setWidth("760px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
        prefill();
        loadExistingFiles();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );

        codeField = new TextField(I18n.t("budget.field.code"));
        codeField.setReadOnly(true);

        nameField = new TextField(I18n.t("budget.field.name"));
        nameField.setRequired(true);

        projectField = new TextField(I18n.t("budget.field.project"));

        descriptionField = new TextArea(I18n.t("budget.field.description"));
        descriptionField.setWidthFull();

        categoryCombo = new ComboBox<>(I18n.t("budget.field.category"));
        categoryCombo.setItems(IEnumBudgetCategory.Types.values());
        categoryCombo.setRequired(true);
        categoryCombo.setReadOnly(true);
        categoryCombo.setItemLabelGenerator(cat -> I18n.t("budget.category." + cat.name()));

        statusCombo = new ComboBox<>(I18n.t("budget.field.status"));
        statusCombo.setItems(IEnumBudgetStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setItemLabelGenerator(s -> I18n.t("budget.status." + s.name()));

        yearField = new NumberField(I18n.t("budget.field.year"));
        yearField.setRequired(true);
        yearField.setReadOnly(true);
        yearField.setMin(2000);
        yearField.setMax(2100);

        currencyField = new TextField(I18n.t("budget.field.currency"));
        currencyField.setMaxLength(3);

        startDatePicker = new DatePicker(I18n.t("budget.field.startDate"));
        endDatePicker = new DatePicker(I18n.t("budget.field.endDate"));

        plannedAmountField = new NumberField(I18n.t("budget.field.planned"));
        plannedAmountField.setMin(0.0);
        plannedAmountField.setStep(100.0);

        actualAmountField = new NumberField(I18n.t("budget.field.actual"));
        actualAmountField.setMin(0.0);
        actualAmountField.setStep(100.0);

        departmentIdField = new NumberField(I18n.t("budget.field.department"));
        departmentIdField.setMin(0);
        departmentIdField.setStep(1);

        responsibleIdField = new NumberField(I18n.t("budget.field.responsible"));
        responsibleIdField.setMin(0);
        responsibleIdField.setStep(1);

        accountCodeField = new TextField(I18n.t("budget.field.accountCode"));

        notesField = new TextArea(I18n.t("budget.field.notes"));
        notesField.setWidthFull();

        filesManager = AdditionalFilesManager.<BudgetLinkedFileDto>empty()
                .title(I18n.t("budget.field.additional.files"))
                .dropLabel(I18n.t("budget.upload.drop.label"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(
                        "application/pdf", "image/*",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .downloader((fileId, version) ->
                        service.download(original.getId(), fileId, version))
                .deleter(fileId -> {
                    ResponseEntity<Boolean> resp =
                            service.deleteAdditionalFile(original.getId(), fileId);
                    return resp.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(resp.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles)
                .build();

        form.add(codeField, nameField);
        form.add(projectField, 2);
        form.add(descriptionField, 2);
        form.add(categoryCombo, statusCombo);
        form.add(yearField, currencyField);
        form.add(startDatePicker, endDatePicker);
        form.add(plannedAmountField, actualAmountField);
        form.add(departmentIdField, responsibleIdField);
        form.add(accountCodeField, 2);
        form.add(notesField, 2);
        form.add(filesManager, 2);

        add(form);
    }

    private void prefill() {
        codeField.setValue(safe(original.getCode()));
        nameField.setValue(safe(original.getName()));
        projectField.setValue(safe(original.getProject()));
        descriptionField.setValue(safe(original.getDescription()));
        categoryCombo.setValue(original.getCategory());
        statusCombo.setValue(original.getStatus());

        if (original.getBudgetYear() != null) {
            yearField.setValue(original.getBudgetYear().doubleValue());
        }

        currencyField.setValue(safe(original.getCurrency()));
        startDatePicker.setValue(original.getStartDate());
        endDatePicker.setValue(original.getEndDate());

        if (original.getPlannedAmount() != null)
            plannedAmountField.setValue(original.getPlannedAmount().doubleValue());
        if (original.getActualAmount() != null)
            actualAmountField.setValue(original.getActualAmount().doubleValue());
        if (original.getDepartmentId() != null)
            departmentIdField.setValue(original.getDepartmentId().doubleValue());
        if (original.getResponsibleId() != null)
            responsibleIdField.setValue(original.getResponsibleId().doubleValue());

        accountCodeField.setValue(safe(original.getAccountCode()));
        notesField.setValue(safe(original.getNotes()));
    }

    private void loadExistingFiles() {
        filesManager.setFiles(original.getAdditionalFiles() != null
                ? new ArrayList<>(original.getAdditionalFiles())
                : new ArrayList<>());
    }

    private static String safe(String value) {
        return value != null ? value : "";
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("budget.error.name.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("budget.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setProject(projectField.getValue());
            original.setDescription(descriptionField.getValue());
            original.setStatus(statusCombo.getValue());
            original.setCurrency(currencyField.getValue());
            original.setStartDate(startDatePicker.getValue());
            original.setEndDate(endDatePicker.getValue());
            original.setPlannedAmount(asBigDecimal(plannedAmountField));
            original.setActualAmount(asBigDecimal(actualAmountField));
            original.setDepartmentId(asLong(departmentIdField));
            original.setResponsibleId(asLong(responsibleIdField));
            original.setAccountCode(accountCodeField.getValue());
            original.setNotes(notesField.getValue());

            if (original.getAdditionalFiles() == null) {
                original.setAdditionalFiles(new ArrayList<>(filesManager.getFiles()));
            }

            ResponseEntity<BudgetDto> response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("budget.dialog.update.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }

            int uploaded = 0;
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<BudgetLinkedFileDto>> up =
                            service.uploadAdditionalFile(original.getId(),
                                    pending.toMultipartFile());
                    if (up.getStatusCode().is2xxSuccessful() && up.getBody() != null) {
                        for (BudgetLinkedFileDto f : up.getBody()) {
                            filesManager.addFile(f);
                        }
                        uploaded += up.getBody().size();
                    } else {
                        append(I18n.t("budget.upload.error", up.getStatusCode()));
                    }
                } catch (Exception ex) {
                    log.error("Failed to upload {}", pending.name, ex);
                    append(I18n.t("budget.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            append(uploaded > 0
                    ? I18n.t("budget.dialog.update.success.with.files", uploaded)
                    : I18n.t("budget.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("budget.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    private Long asLong(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : v.longValue();
    }

    private BigDecimal asBigDecimal(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : BigDecimal.valueOf(v);
    }
}