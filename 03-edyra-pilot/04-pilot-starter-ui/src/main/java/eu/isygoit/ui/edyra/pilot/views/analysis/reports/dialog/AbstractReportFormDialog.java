package eu.isygoit.ui.edyra.pilot.views.analysis.reports.dialog;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.ReportServiceApi;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumReportType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.analysis.reports.ReportView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared form of the report create/update dialogs: every editable
 * {@link ReportDto} field is declared here once. {@code id} is never shown,
 * {@code code} is always read-only, and {@code lastGeneratedAt} /
 * {@code lastGeneratedBy} are server-managed (details dialog only). Subclasses
 * only decide how the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractReportFormDialog extends PilotActionDialog {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final TypeReference<Map<String, Object>> PARAMETERS_TYPE = new TypeReference<>() {
    };

    final ReportView parentView;
    final ReportServiceApi service;
    private final String messagePrefix;

    TextField nameField;
    TextField codeField;
    ComboBox<IEnumReportType.Types> typeCombo;
    TextArea descriptionArea;
    TextArea parametersField;
    ComboBox<String> scheduleCombo;
    TextField recipientsField;
    ComboBox<String> formatCombo;
    Checkbox activeCheckbox;

    AbstractReportFormDialog(String title,
                             Runnable onSuccess,
                             String messagePrefix,
                             ReportView parentView,
                             ReportServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract ReportDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(ReportDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildGeneralSection(), buildDeliverySection(), buildParametersSection());
        add(root);
    }

    private VerticalLayout buildGeneralSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("report.dialog.details.section.general"), VaadinIcon.FILE_TEXT);
        FormLayout form = PilotDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("report.field.name"));
        nameField.setRequired(true);
        nameField.setRequiredIndicatorVisible(true);
        nameField.setPlaceholder(I18n.t("report.field.name.placeholder"));
        nameField.setWidthFull();

        codeField = new TextField(I18n.t("report.field.code"));
        codeField.setReadOnly(true);
        codeField.setWidthFull();

        typeCombo = new ComboBox<>(I18n.t("report.field.type"));
        typeCombo.setItems(IEnumReportType.Types.values());
        typeCombo.setItemLabelGenerator(type -> I18n.t("report.type." + type.name()));
        typeCombo.setRequired(true);
        typeCombo.setRequiredIndicatorVisible(true);
        typeCombo.setWidthFull();

        activeCheckbox = new Checkbox(I18n.t("report.field.active"));

        descriptionArea = PilotDialogLayout.tall(new TextArea(I18n.t("report.field.description")));
        descriptionArea.setPlaceholder(I18n.t("report.field.description.placeholder"));

        form.add(nameField, codeField, typeCombo, activeCheckbox, descriptionArea);
        form.setColspan(descriptionArea, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildDeliverySection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("report.dialog.section.delivery"), VaadinIcon.ENVELOPE);
        FormLayout form = PilotDialogLayout.responsiveForm();

        formatCombo = new ComboBox<>(I18n.t("report.field.format"));
        formatCombo.setItems("PDF", "CSV", "EXCEL");
        formatCombo.setItemLabelGenerator(format -> I18n.t("report.format." + format));
        formatCombo.setRequired(true);
        formatCombo.setRequiredIndicatorVisible(true);
        formatCombo.setWidthFull();

        scheduleCombo = new ComboBox<>(I18n.t("report.field.schedule"));
        scheduleCombo.setItems("NONE", "DAILY", "WEEKLY", "MONTHLY", "QUARTERLY", "YEARLY");
        scheduleCombo.setItemLabelGenerator(schedule -> I18n.t("report.schedule." + schedule));
        scheduleCombo.setRequired(true);
        scheduleCombo.setRequiredIndicatorVisible(true);
        scheduleCombo.setWidthFull();

        recipientsField = new TextField(I18n.t("report.field.recipients"));
        recipientsField.setPlaceholder(I18n.t("report.field.recipients.placeholder"));
        recipientsField.setWidthFull();

        form.add(formatCombo, scheduleCombo, recipientsField);
        form.setColspan(recipientsField, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildParametersSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("report.dialog.details.section.parameters"), VaadinIcon.COGS);

        parametersField = PilotDialogLayout.tall(new TextArea(I18n.t("report.field.parameters")));
        parametersField.setPlaceholder(I18n.t("report.field.parameters.placeholder"));

        section.add(parametersField);
        return section;
    }

    private Map<String, Object> parseParameters() throws Exception {
        String value = parametersField.getValue();
        if (value == null || value.isBlank()) {
            return new HashMap<>();
        }
        return OBJECT_MAPPER.readValue(value, PARAMETERS_TYPE);
    }

    /**
     * Fills the form from an existing report.
     */
    final void fillFrom(ReportDto dto) {
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        codeField.setValue(dto.getCode() != null ? dto.getCode() : "");
        typeCombo.setValue(dto.getType());
        descriptionArea.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        try {
            parametersField.setValue(dto.getParameters() != null
                    ? OBJECT_MAPPER.writeValueAsString(dto.getParameters()) : "{}");
        } catch (Exception e) {
            parametersField.setValue("{}");
        }
        scheduleCombo.setValue(dto.getSchedule() != null ? dto.getSchedule() : "NONE");
        recipientsField.setValue(dto.getRecipients() != null ? String.join(", ", dto.getRecipients()) : "");
        formatCombo.setValue(dto.getFormat());
        activeCheckbox.setValue(dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    private void applyTo(ReportDto dto) throws Exception {
        dto.setName(nameField.getValue().trim());
        dto.setType(typeCombo.getValue());
        dto.setDescription(descriptionArea.getValue());
        dto.setParameters(parseParameters());
        dto.setSchedule(scheduleCombo.getValue());
        String recipients = recipientsField.getValue();
        dto.setRecipients(recipients == null || recipients.isBlank()
                ? List.of()
                : Arrays.stream(recipients.split(",")).map(String::trim)
                .filter(value -> !value.isEmpty()).toList());
        dto.setFormat(formatCombo.getValue());
        dto.setStatus(Boolean.TRUE.equals(activeCheckbox.getValue())
                ? IEnumEnabledBinaryStatus.Types.ENABLED
                : IEnumEnabledBinaryStatus.Types.DISABLED);
    }

    private boolean isValid() {
        if (nameField.getValue() == null || nameField.getValue().isBlank()) {
            append(I18n.t("report.error.name.required"));
            return false;
        }
        if (typeCombo.getValue() == null) {
            append(I18n.t("report.error.type.required"));
            return false;
        }
        if (scheduleCombo.getValue() == null) {
            append(I18n.t("report.error.schedule.required"));
            return false;
        }
        if (formatCombo.getValue() == null) {
            append(I18n.t("report.error.format.required"));
            return false;
        }
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        try {
            ReportDto dto = target();
            applyTo(dto);
            if (!persist(dto)) {
                return false;
            }
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        }
    }
}
