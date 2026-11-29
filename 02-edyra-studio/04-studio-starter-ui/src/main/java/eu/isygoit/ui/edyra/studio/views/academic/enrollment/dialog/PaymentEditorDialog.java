package eu.isygoit.ui.edyra.studio.views.academic.enrollment.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.enums.IEnumPaymentMethod;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.time.LocalDate;
import java.util.function.Consumer;

/**
 * Small form to add or edit one payment of the enrollment being edited. It does not save anything: it hands the
 * resulting {@link PaymentDto} (an edited copy keeps the id, code and audit of the original) to the caller, and the
 * payment is persisted with the enrollment. UI thread only.
 */
class PaymentEditorDialog extends Dialog {

    private final PaymentDto original;
    private final Consumer<PaymentDto> onDone;

    private final NumberField amount = new NumberField(I18n.t("enrollment.field.amount"));
    private final DatePicker date = new DatePicker(I18n.t("enrollment.field.payment.date"));
    private final ComboBox<IEnumPaymentMethod.Types> method = new ComboBox<>(I18n.t("enrollment.field.payment.method"));
    private final TextField reference = new TextField(I18n.t("enrollment.field.payment.reference"));
    private final TextArea notes = new TextArea(I18n.t("enrollment.field.notes"));
    private final Span error = new Span();

    /**
     * @param original the payment to edit, or {@code null} to add one
     */
    PaymentEditorDialog(PaymentDto original, Consumer<PaymentDto> onDone) {
        this.original = original;
        this.onDone = onDone;
        setHeaderTitle(I18n.t(original == null ? "enrollment.payment.editor.add" : "enrollment.payment.editor.edit"));
        setWidth(StudioDialogLayout.WIDTH_S);

        MaskedDatePicker.applyMask(date);
        method.setItems(IEnumPaymentMethod.Types.values());
        method.setItemLabelGenerator(value -> StudioEnumTag.label(value, "enrollment.payment.method"));
        StudioEnumTag.useTagRenderer(method, "enrollment.payment.method");
        amount.setRequired(true);
        date.setRequired(true);
        method.setRequired(true);
        error.addClassName("payment-list__error");

        if (original == null) {
            date.setValue(LocalDate.now());
        } else {
            amount.setValue(original.getAmount());
            date.setValue(original.getPaymentDate());
            method.setValue(original.getPaymentMethod());
            reference.setValue(original.getReference() == null ? "" : original.getReference());
            notes.setValue(original.getNotes() == null ? "" : original.getNotes());
        }

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(amount, date, method, reference);
        form.add(notes, 2);
        form.add(error, 2);
        add(form);

        Button save = new Button(I18n.t("common.validate"), event -> save());
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button(I18n.t("common.cancel"), event -> close()), save);
    }

    /**
     * Copy keeping the identity of the stored payment (id, code, enrollment) so the server updates it.
     */
    private static PaymentDto copyOf(PaymentDto source) {
        PaymentDto copy = new PaymentDto();
        copy.setId(source.getId());
        copy.setCode(source.getCode());
        copy.setEnrollment(source.getEnrollment());
        return copy;
    }

    private void save() {
        if (amount.getValue() == null || amount.getValue() <= 0) {
            error.setText(I18n.t("enrollment.error.amount.invalid"));
            return;
        }
        if (date.getValue() == null) {
            error.setText(I18n.t("enrollment.error.payment.date.required"));
            return;
        }
        if (method.getValue() == null) {
            error.setText(I18n.t("enrollment.error.payment.method.required"));
            return;
        }
        PaymentDto result = original == null ? new PaymentDto() : copyOf(original);
        result.setAmount(amount.getValue());
        result.setPaymentDate(date.getValue());
        result.setPaymentMethod(method.getValue());
        result.setReference(reference.getValue());
        result.setNotes(notes.getValue());
        close();
        onDone.accept(result);
    }
}
