package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.EnrollmentService;
import eu.isygoit.service.edyra.SchoolClassService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.EnrollmentView;

import java.time.LocalDate;

public class AssignClassDialog extends BaseActionDialog {

    private final EnrollmentView parentView;
    private final EnrollmentService enrollmentService;
    private final SchoolClassService schoolClassService;
    private final EnrollmentDto enrollment;

    private ComboBox<SchoolClassDto> classCombo;
    private DatePicker assignmentDatePicker;

    public AssignClassDialog(EnrollmentView parentView,
                             EnrollmentService enrollmentService,
                             SchoolClassService schoolClassService,
                             EnrollmentDto enrollment,
                             Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.assign.class.title", enrollment.getStudentName()), onSuccess);
        this.parentView = parentView;
        this.enrollmentService = enrollmentService;
        this.schoolClassService = schoolClassService;
        this.enrollment = enrollment;

        setOkButtonText(I18n.t("enrollment.dialog.assign.class.button"));
        setWidth("500px");

        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        classCombo = new ComboBox<>(I18n.t("enrollment.field.class"));
        classCombo.setItems(schoolClassService.findAll());
        classCombo.setItemLabelGenerator(SchoolClassDto::getName);
        classCombo.setRequired(true);

        assignmentDatePicker = new DatePicker(I18n.t("enrollment.field.assignment.date"));
        assignmentDatePicker.setValue(LocalDate.now());
        assignmentDatePicker.setRequired(true);

        form.add(classCombo, assignmentDatePicker);
        add(form);
    }

    @Override
    protected boolean onOk() {
        if (classCombo.getValue() == null) {
            append(I18n.t("enrollment.error.class.required"));
            return false;
        }
        if (assignmentDatePicker.getValue() == null) {
            append(I18n.t("enrollment.error.assignment.date.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            enrollmentService.addAssignment(enrollment.getId(),
                    classCombo.getValue().getId(),
                    assignmentDatePicker.getValue());
            append(I18n.t("enrollment.dialog.assign.class.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("enrollment.dialog.assign.class.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}