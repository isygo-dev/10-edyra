package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.EnrollmentView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AssignClassDialog extends PilotActionDialog {

    private final EnrollmentView parentView;
    private final EnrollmentServiceApi enrollmentService;
    private final SchoolClassServiceApi schoolClassServiceApi;
    private final EnrollmentDto enrollment;

    private ComboBox<SchoolClassMinDto> classCombo;
    private DatePicker assignmentDatePicker;

    public AssignClassDialog(EnrollmentView parentView,
                             EnrollmentServiceApi enrollmentService,
                             SchoolClassServiceApi schoolClassServiceApi,
                             EnrollmentDto enrollment,
                             Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.assign.class.title",
                enrollment.getStudentName() != null ? enrollment.getStudentName() : ""), onSuccess);
        this.parentView = parentView;
        this.enrollmentService = enrollmentService;
        this.schoolClassServiceApi = schoolClassServiceApi;
        this.enrollment = enrollment;

        setOkButtonText(I18n.t("enrollment.dialog.assign.class.button"));
        setWidth("500px");

        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        // IMappedCrudApi.findAllList() → ResponseEntity<List<SchoolClassMinDto>>
        List<SchoolClassMinDto> classes = schoolClassServiceApi.findAllList().getBody();
        if (classes == null) classes = Collections.emptyList();

        classCombo = new ComboBox<>(I18n.t("enrollment.field.class"));
        classCombo.setItems(classes);
        classCombo.setItemLabelGenerator(SchoolClassMinDto::getName);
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
            SchoolClassMinDto cls = classCombo.getValue();
            LocalDate assignmentDate = assignmentDatePicker.getValue();

            // 1. Close any active assignment (endDate == null → TRANSFERRED)
            List<AssignmentDto> assignments = enrollment.getAssignments() != null
                    ? new ArrayList<>(enrollment.getAssignments())
                    : new ArrayList<>();

            for (AssignmentDto a : assignments) {
                if (a.getEndDate() == null) {
                    a.setEndDate(assignmentDate.minusDays(1));
                    a.setStatus(IEnumAssignmentStatus.Types.TRANSFERRED);
                }
            }

            // 2. Append the new provisional assignment using the class business code
            AssignmentDto newAssignment = AssignmentDto.builder()
                    .enrollment(enrollment.getId())
                    .schoolClass(cls.getCode())                // write-side business code
                    .schoolClassName(cls.getName())            // display-only
                    .assignmentDate(assignmentDate)
                    .status(IEnumAssignmentStatus.Types.PROVISIONAL)
                    .build();
            assignments.add(newAssignment);
            enrollment.setAssignments(assignments);

            // 3. Persist the whole enrollment via IMappedCrudApi.update(...)
            var response = enrollmentService.update(enrollment.getId(), enrollment);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("enrollment.dialog.assign.class.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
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