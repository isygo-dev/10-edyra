package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog;

import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.SchoolYearUnifiedService;
import eu.isygoit.api.SchoolYearUnifiedService;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.SchoolYearsPanel;
import org.springframework.http.ResponseEntity;

public class CreateSchoolYearDialog extends BaseActionDialog {

    private final SchoolYearsPanel parentView;
    private final SchoolYearUnifiedService service;
    private final Runnable onSuccess;

    private TextField nameField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;

    public CreateSchoolYearDialog(SchoolYearsPanel parentView, SchoolYearUnifiedService service, Runnable onSuccess) {
        super(I18n.t("school.year.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("school.year.dialog.create.button"));
        setWidth("500px");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("school.year.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("school.year.field.name.placeholder"));

        startDatePicker = new DatePicker(I18n.t("school.year.field.start"));
        startDatePicker.setRequired(true);

        endDatePicker = new DatePicker(I18n.t("school.year.field.end"));
        endDatePicker.setRequired(true);

        form.add(nameField, startDatePicker, endDatePicker);
        add(form);
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("school.year.error.name.required"));
            return false;
        }
        if (startDatePicker.getValue() == null || endDatePicker.getValue() == null) {
            append(I18n.t("school.year.error.dates.required"));
            return false;
        }
        if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            append(I18n.t("school.year.error.end.before.start"));
            return false;
        }

        parentView.showLoading(true);
        try {
            SchoolYearDto newYear = SchoolYearDto.builder()
                    .name(nameField.getValue().trim())
                    .startDate(startDatePicker.getValue())
                    .endDate(endDatePicker.getValue())
                    .active(false)
                    .build();

            ResponseEntity<SchoolYearDto> response = service.create(newYear);
            if (response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("school.year.dialog.create.success"));
                return true;
            } else {
                append(I18n.t("school.year.dialog.create.error", "HTTP " + response.getStatusCode()));
                return false;
            }
        } catch (Exception e) {
            append(I18n.t("school.year.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}