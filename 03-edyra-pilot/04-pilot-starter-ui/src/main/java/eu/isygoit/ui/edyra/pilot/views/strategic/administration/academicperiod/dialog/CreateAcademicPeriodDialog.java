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
import java.util.Objects;
import java.util.stream.Collectors;

public class CreateAcademicPeriodDialog extends BaseActionDialog {
    private final AcademicPeriodsPanel parentView;
    private final AcademicPeriodService service;
    private final SchoolYearUnifiedService schoolYearService;
    private final Runnable onSuccess;

    private TextField nameField;
    private ComboBox<String> typeCombo;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private ComboBox<String> schoolYearCombo;
    private Checkbox activeCheckbox;

    public CreateAcademicPeriodDialog(AcademicPeriodsPanel parentView, AcademicPeriodService service,
                                      SchoolYearUnifiedService schoolYearService, Runnable onSuccess) {
        super(I18n.t("period.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.schoolYearService = schoolYearService;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("period.dialog.create.button"));
        setWidth("550px");
        buildForm();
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
        activeCheckbox.setValue(true);

        form.add(nameField, typeCombo, startDatePicker, endDatePicker, schoolYearCombo, activeCheckbox);
        add(form);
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
                    .map(SchoolYearDto::getId)      // method reference is fine here because we have a concrete type
                    .findFirst()
                    .orElse(null);
        }
        if (yearId == null) {
            append(I18n.t("period.error.invalid.schoolYear"));
            return false;
        }

        parentView.showLoading(true);
        try {
            AcademicPeriodDto newPeriod = AcademicPeriodDto.builder()
                    .name(nameField.getValue().trim())
                    .type(typeCombo.getValue())
                    .startDate(startDatePicker.getValue())
                    .endDate(endDatePicker.getValue())
                    .schoolYearId(yearId)
                    .active(activeCheckbox.getValue())
                    .build();
            service.save(newPeriod);
            append(I18n.t("period.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("period.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}