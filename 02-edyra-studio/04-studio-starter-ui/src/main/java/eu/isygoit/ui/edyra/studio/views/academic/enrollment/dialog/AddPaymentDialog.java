package eu.isygoit.ui.edyra.studio.views.academic.enrollment.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.api.PaymentServiceApi;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.enums.IEnumPaymentMethod;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.academic.enrollment.EnrollmentView;
import eu.isygoit.ui.edyra.studio.views.common.ServiceErrors;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Adds a {@link PaymentDto} to an enrollment (single plain form). Edited payment fields:
 * {@code amount}, {@code paymentDate}, {@code paymentMethod}, {@code reference}, {@code notes}.
 * {@code id} is never displayed, {@code code} is assigned by the server (new payment) and
 * {@code enrollment} is set from the enrollment being edited.
 */
public class AddPaymentDialog extends AbstractEditionDialog {

    private final EnrollmentView parentView;
    private final EnrollmentServiceApi enrollmentService;
    private final PaymentServiceApi paymentService;
    private final EnrollmentDto enrollment;

    private NumberField amountField;
    private DatePicker paymentDatePicker;
    private ComboBox<IEnumPaymentMethod.Types> paymentMethodCombo;
    private TextField referenceField;
    private TextArea notesField;

    public AddPaymentDialog(EnrollmentView parentView,
                            EnrollmentServiceApi enrollmentService,
                            PaymentServiceApi paymentService,
                            EnrollmentDto enrollment,
                            Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.add.payment.title",
                enrollment.getStudentName() != null ? enrollment.getStudentName() : ""), onSuccess);
        this.parentView = parentView;
        this.enrollmentService = enrollmentService;
        this.paymentService = paymentService;
        this.enrollment = enrollment;

        setOkButtonText(I18n.t("enrollment.dialog.add.payment.button"));
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_S);

        buildForm();
    }

    private void buildForm() {
        FormLayout form = StudioDialogLayout.responsiveForm();

        amountField = new NumberField(I18n.t("enrollment.field.amount"));
        amountField.setPlaceholder(I18n.t("enrollment.field.amount.placeholder"));
        amountField.setRequired(true);

        paymentDatePicker = new DatePicker(I18n.t("enrollment.field.payment.date"));
        MaskedDatePicker.applyMask(paymentDatePicker);
        paymentDatePicker.setValue(LocalDate.now());
        paymentDatePicker.setRequired(true);

        paymentMethodCombo = new ComboBox<>(I18n.t("enrollment.field.payment.method"));
        paymentMethodCombo.setItems(IEnumPaymentMethod.Types.values());
        paymentMethodCombo.setItemLabelGenerator(e -> StudioEnumTag.label(e, "enrollment.payment.method"));
        StudioEnumTag.useTagRenderer(paymentMethodCombo, "enrollment.payment.method");
        paymentMethodCombo.setRequired(true);

        referenceField = new TextField(I18n.t("enrollment.field.payment.reference"));

        notesField = StudioDialogLayout.tall(new TextArea(I18n.t("enrollment.field.notes")));

        form.add(amountField, paymentDatePicker);
        form.add(paymentMethodCombo, referenceField);
        form.add(notesField, 2);
        add(form);
    }

    @Override
    protected boolean onOk() {
        Double amount = amountField.getValue();
        if (amount == null) {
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
        if (amount <= 0) {
            append(I18n.t("enrollment.error.amount.invalid"));
            return false;
        }

        parentView.showLoading(true);
        PaymentDto created = null;
        try {
            // 1. create the payment through the payment service (the server assigns its code)
            PaymentDto payment = PaymentDto.builder()
                    .enrollment(enrollment.getId())
                    .amount(amount)
                    .paymentDate(paymentDatePicker.getValue())
                    .paymentMethod(paymentMethodCombo.getValue())
                    .reference(referenceField.getValue())
                    .notes(notesField.getValue())
                    .build();
            var createResponse = paymentService.create(payment);
            if (!createResponse.getStatusCode().is2xxSuccessful() || createResponse.getBody() == null) {
                append(I18n.t("enrollment.dialog.add.payment.error",
                        "HTTP " + createResponse.getStatusCode().value()));
                return false;
            }
            created = createResponse.getBody();

            // 2. then update the enrollment with the created payment
            List<PaymentDto> payments = enrollment.getPayments() != null
                    ? new ArrayList<>(enrollment.getPayments())
                    : new ArrayList<>();
            payments.add(created);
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
            // the payment may already exist when only the enrollment update failed: say so instead of retrying blindly
            append(I18n.t(created == null
                            ? "enrollment.dialog.add.payment.error"
                            : "enrollment.dialog.add.payment.error.update",
                    ServiceErrors.detail(e).orElse(String.valueOf(e.getMessage()))));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
