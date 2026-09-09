package eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.SchoolYearUnifiedService;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.AcademicPeriodService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.AcademicPeriodsPanel;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.stream.Collectors;

public class UpdateAcademicPeriodDialog extends BaseActionDialog {
    private final AcademicPeriodsPanel parentView;
    private final AcademicPeriodService service;
    private final SchoolYearUnifiedService schoolYearService;
    private final AcademicPeriodDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private ComboBox<String> typeCombo;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private ComboBox<String> schoolYearCombo;
    private Checkbox activeCheckbox;

    public UpdateAcademicPeriodDialog(AcademicPeriodsPanel parentView, AcademicPeriodService service,
                                      SchoolYearUnifiedService schoolYearService, AcademicPeriodDto original,
                                      Runnable onSuccess) {
        super(I18n.t("period.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.schoolYearService = schoolYearService;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("period.dialog.update.button"));
        setWidth("550px");
        buildForm();
        prefill();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
        nameField = new TextField(I18n.t("period.field.name"));
        nameField.setRequired(true);
        typeCombo = new ComboBox<>(I18n.t("period.field.type"));
        typeCombo.setItems("TRIMESTER", "SEMESTER", "TERM");
        typeCombo.setRequired(true);
        startDatePicker = new DatePicker(I18n.t("period.field.start"));
        startDatePicker.setRequired(true);
        endDatePicker = new DatePicker(I18n.t("period.field.end"));
        endDatePicker.setRequired(true);

        // Load school years using the API – use lambda to avoid method reference issues
        ResponseEntity<List<SchoolYearDto>> response = schoolYearService.findAllList();
        List<String> yearNames = response.getStatusCode().is2xxSuccessful() && response.getBody() != null
                ? response.getBody().stream()
                .map(year -> year.getName())          // explicit lambda
                .collect(Collectors.toList())
                : List.of();

        schoolYearCombo = new ComboBox<>(I18n.t("period.field.schoolYear"));
        schoolYearCombo.setItems(yearNames);
        schoolYearCombo.setRequired(true);

        activeCheckbox = new Checkbox(I18n.t("period.field.active"));
        form.add(nameField, typeCombo, startDatePicker, endDatePicker, schoolYearCombo, activeCheckbox);
        add(form);
    }

    private void prefill() {
        nameField.setValue(original.getName());
        typeCombo.setValue(original.getType());
        startDatePicker.setValue(original.getStartDate());
        endDatePicker.setValue(original.getEndDate());

        // Find school year name by ID using the API
        ResponseEntity<SchoolYearDto> response = schoolYearService.findById(original.getSchoolYearId());
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            schoolYearCombo.setValue(response.getBody().getName());
        }
        activeCheckbox.setValue(original.getActive());
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank() || typeCombo.getValue() == null ||
                startDatePicker.getValue() == null || endDatePicker.getValue() == null ||
                schoolYearCombo.getValue() == null) {
            append(I18n.t("period.error.fields.required"));
            return false;
        }
        if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            append(I18n.t("period.error.end.before.start"));
            return false;
        }

        // Find school year ID by name using the API
        ResponseEntity<List<SchoolYearDto>> response = schoolYearService.findAllList();
        Long yearId = null;
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            yearId = response.getBody().stream()
                    .filter(year -> year.getName().equals(schoolYearCombo.getValue()))
                    .map(SchoolYearDto::getId)
                    .findFirst()
                    .orElse(null);
        }
        if (yearId == null) {
            append(I18n.t("period.error.invalid.schoolYear"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setType(typeCombo.getValue());
            original.setStartDate(startDatePicker.getValue());
            original.setEndDate(endDatePicker.getValue());
            original.setSchoolYearId(yearId);
            original.setActive(activeCheckbox.getValue());
            service.save(original);
            append(I18n.t("period.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("period.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}