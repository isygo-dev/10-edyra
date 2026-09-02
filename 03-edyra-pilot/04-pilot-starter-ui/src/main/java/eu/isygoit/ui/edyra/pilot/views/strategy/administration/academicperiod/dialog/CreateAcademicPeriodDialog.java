package eu.isygoit.ui.edyra.pilot.views.strategy.administration.academicperiod.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.AcademicPeriodService;
import eu.isygoit.service.edyra.SchoolYearService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.AcademicPeriodsPanel;

import java.util.List;
import java.util.stream.Collectors;

public class CreateAcademicPeriodDialog extends BaseActionDialog {
    private final AcademicPeriodsPanel parentView;
    private final AcademicPeriodService service;
    private final SchoolYearService schoolYearService;
    private final Runnable onSuccess;

    private TextField nameField;
    private ComboBox<String> typeCombo;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private ComboBox<String> schoolYearCombo;
    private Checkbox activeCheckbox;

    public CreateAcademicPeriodDialog(AcademicPeriodsPanel parentView, AcademicPeriodService service,
                                      SchoolYearService schoolYearService, Runnable onSuccess) {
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

        // Populate school years
        List<String> yearNames = schoolYearService.findAll().stream()
                .map(SchoolYearDto::getName).collect(Collectors.toList());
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
        // Find school year id by name (simplified: assume unique)
        Long yearId = schoolYearService.findAll().stream()
                .filter(y -> y.getName().equals(schoolYearCombo.getValue()))
                .findFirst().map(SchoolYearDto::getId).orElse(null);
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