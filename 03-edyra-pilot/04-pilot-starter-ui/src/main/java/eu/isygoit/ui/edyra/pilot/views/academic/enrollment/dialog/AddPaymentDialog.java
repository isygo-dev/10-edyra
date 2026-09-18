package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.edyra.mock.mock.EnrollmentMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.EnrollmentView;

import java.time.LocalDate;

public class AddPaymentDialog extends BaseActionDialog {

    private final EnrollmentView parentView;
    private final EnrollmentMockService enrollmentService;
    private final EnrollmentDto enrollment;

    private TextField amountField;
    private DatePicker paymentDatePicker;
    private ComboBox<String> paymentMethodCombo;
    private TextField referenceField;
    private TextField notesField;

    public AddPaymentDialog(EnrollmentView parentView,
                            EnrollmentMockService enrollmentService,
                            EnrollmentDto enrollment,
                            Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.add.payment.title", enrollment.getStudentName()), onSuccess);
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
        paymentMethodCombo.setItems("CASH", "CHECK", "TRANSFER", "CARD");
        paymentMethodCombo.setRequired(true);

        referenceField = new TextField(I18n.t("enrollment.field.payment.reference"));

        notesField = new TextField(I18n.t("enrollment.field.notes"));

        form.add(amountField, paymentDatePicker, paymentMethodCombo, referenceField, notesField);
        add(form);
    }

    @Override
    protected boolean onOk() {
        if (amountField.getValue().isBlank()) {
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

        parentView.showLoading(true);
        try {
            double amount = Double.parseDouble(amountField.getValue().replace(',', '.'));
            PaymentDto payment = PaymentDto.builder()
                    .amount(amount)
                    .paymentDate(paymentDatePicker.getValue())
                    .paymentMethod(paymentMethodCombo.getValue())
                    .reference(referenceField.getValue())
                    .notes(notesField.getValue())
                    .build();

            enrollmentService.addPayment(enrollment.getId(), payment);
            append(I18n.t("enrollment.dialog.add.payment.success"));
            return true;
        } catch (NumberFormatException e) {
            append(I18n.t("enrollment.error.amount.invalid"));
            return false;
        } catch (Exception e) {
            append(I18n.t("enrollment.dialog.add.payment.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}