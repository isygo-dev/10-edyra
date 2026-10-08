package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.enums.IEnumPaymentMethod;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.EnrollmentView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AddPaymentDialog extends PilotActionDialog {

    private final EnrollmentView parentView;
    private final EnrollmentServiceApi enrollmentService;
    private final EnrollmentDto enrollment;

    private TextField amountField;
    private DatePicker paymentDatePicker;
    private ComboBox<IEnumPaymentMethod.Types> paymentMethodCombo;
    private TextField referenceField;
    private TextField notesField;

    public AddPaymentDialog(EnrollmentView parentView,
                            EnrollmentServiceApi enrollmentService,
                            EnrollmentDto enrollment,
                            Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.add.payment.title",
                enrollment.getStudentName() != null ? enrollment.getStudentName() : ""), onSuccess);
        this.parentView = parentView;
        this.enrollmentService = enrollmentService;
        this.enrollment = enrollment;

        setOkButtonText(I18n.t("enrollment.dialog.add.payment.button"));
        setWidth("500px");

        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        amountField = new TextField(I18n.t("enrollment.field.amount"));
        amountField.setPlaceholder(I18n.t("enrollment.field.amount.placeholder"));
        amountField.setRequired(true);

        paymentDatePicker = new DatePicker(I18n.t("enrollment.field.payment.date"));
        paymentDatePicker.setValue(LocalDate.now());
        paymentDatePicker.setRequired(true);

        paymentMethodCombo = new ComboBox<>(I18n.t("enrollment.field.payment.method"));
        paymentMethodCombo.setItems(IEnumPaymentMethod.Types.values());
        paymentMethodCombo.setItemLabelGenerator(I18n::enumLabel);
        paymentMethodCombo.setRequired(true);

        referenceField = new TextField(I18n.t("enrollment.field.payment.reference"));
        notesField = new TextField(I18n.t("enrollment.field.notes"));

        form.add(amountField, paymentDatePicker, paymentMethodCombo, referenceField, notesField);
        add(form);
    }

    @Override
    protected boolean onOk() {
        if (amountField.getValue() == null || amountField.getValue().isBlank()) {
            append(I18n.t("enrollment.error.amount.required"));
            return false;
        }
        if (paymentDatePicker.getValue() == null) {
            append(I18n.t("enrollment.error.payment.date.required"));
            return false;
        }
        if (paymentMethodCombo.getValue() == null) {
            append(I18n.t("enrollment.error.payment.method.required"));
            return false;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountField.getValue().replace(',', '.'));
        } catch (NumberFormatException e) {
            append(I18n.t("enrollment.error.amount.invalid"));
            return false;
        }
        if (amount <= 0) {
            append(I18n.t("enrollment.error.amount.invalid"));
            return false;
        }

        parentView.showLoading(true);
        try {
            // Append the new payment to the DTO's list and update the parent
            List<PaymentDto> payments = enrollment.getPayments() != null
                    ? new ArrayList<>(enrollment.getPayments())
                    : new ArrayList<>();

            PaymentDto payment = PaymentDto.builder()
                    .enrollment(enrollment.getId())
                    .amount(amount)
                    .paymentDate(paymentDatePicker.getValue())
                    .paymentMethod(paymentMethodCombo.getValue())
                    .reference(referenceField.getValue())
                    .notes(notesField.getValue())
                    .build();
            payments.add(payment);
            enrollment.setPayments(payments);

            var response = enrollmentService.update(enrollment.getId(), enrollment);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("enrollment.dialog.add.payment.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("enrollment.dialog.add.payment.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("enrollment.dialog.add.payment.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}