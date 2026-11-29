package eu.isygoit.ui.edyra.studio.views.academic.enrollment.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.util.ArrayList;
import java.util.List;

/**
 * The payments of an enrollment as a list of tag rows (method tag, amount, date, reference, code) with the total
 * paid underneath.
 *
 * <p>Read-only in the details dialog; in the create and edit forms ({@code editable}) each row can be edited or
 * deleted and a payment can be added. Changes only touch the list held here: the form copies it into the
 * enrollment when it is saved, and the server then creates, updates and removes the payments with it.
 * UI thread only.
 */
public class PaymentList extends Div {

    private final boolean editable;
    private final List<PaymentDto> payments = new ArrayList<>();
    private final Div rows = new Div();
    private final Span total = new Span();
    private java.util.function.Consumer<List<PaymentDto>> onChange = list -> {
    };

    public PaymentList(boolean editable) {
        this.editable = editable;
        addClassName("payment-list");
        setWidthFull();
        rows.addClassName("payment-list__rows");
        total.addClassName("payment-list__total");
        add(rows);
        if (editable) {
            Button add = new Button(I18n.t("enrollment.payment.list.add"), VaadinIcon.PLUS.create(),
                    event -> new PaymentEditorDialog(null, this::added).open());
            add.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            add(add);
        }
        add(total);
        render();
    }

    private static String amount(double value) {
        return eu.isygoit.ui.edyra.studio.views.common.StudioMoney.format(value);
    }

    /**
     * Called with the new list each time the user adds, edits or deletes a payment (not when the list is set from
     * code). By default nothing happens: the host form copies the list when it is saved.
     */
    public PaymentList onChange(java.util.function.Consumer<List<PaymentDto>> listener) {
        this.onChange = listener == null ? list -> {
        } : listener;
        return this;
    }

    /**
     * The payments as currently shown, new and edited ones included.
     */
    public List<PaymentDto> getPayments() {
        return new ArrayList<>(payments);
    }

    public void setPayments(List<PaymentDto> values) {
        payments.clear();
        if (values != null) {
            payments.addAll(values);
        }
        render();
    }

    private void added(PaymentDto payment) {
        payments.add(payment);
        render();
        onChange.accept(getPayments());
    }

    private void edited(PaymentDto original, PaymentDto changed) {
        payments.set(payments.indexOf(original), changed);
        render();
        onChange.accept(getPayments());
    }

    private void render() {
        rows.removeAll();
        if (payments.isEmpty()) {
            Span empty = new Span(I18n.t("enrollment.payment.list.empty"));
            empty.addClassName("payment-list__empty");
            rows.add(empty);
        }
        double sum = 0;
        // most recent payment first
        List<PaymentDto> ordered = payments.stream()
                .sorted(java.util.Comparator.comparing(PaymentDto::getPaymentDate,
                        java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())))
                .toList();
        for (PaymentDto payment : ordered) {
            if (payment.getAmount() != null) {
                sum += payment.getAmount();
            }
            rows.add(row(payment));
        }
        total.setText(I18n.t("enrollment.field.total.paid") + ": " + amount(sum));
    }

    private Div row(PaymentDto payment) {
        Div row = new Div();
        row.addClassName("payment-list__row");

        if (payment.getPaymentMethod() != null) {
            row.add(StudioEnumTag.of(payment.getPaymentMethod(), "enrollment.payment.method"));
        }
        Span amount = new Span(amount(payment.getAmount() == null ? 0.0 : payment.getAmount()));
        amount.addClassName("payment-list__amount");
        row.add(amount);
        if (payment.getPaymentDate() != null) {
            row.add(new Span(BidiLtr.wrap(LocaleAwareDateFormat.format(payment.getPaymentDate()))));
        }
        if (payment.getReference() != null && !payment.getReference().isBlank()) {
            Span reference = new Span(payment.getReference());
            reference.addClassName("payment-list__reference");
            row.add(reference);
        }
        if (payment.getCode() != null) {
            Span code = new Span(payment.getCode());
            code.addClassName("payment-list__code");
            row.add(code);
        }

        if (editable) {
            Div actions = new Div();
            actions.addClassName("payment-list__actions");
            Button edit = new Button(VaadinIcon.EDIT.create(),
                    event -> new PaymentEditorDialog(payment, changed -> edited(payment, changed)).open());
            edit.setTooltipText(I18n.t("enrollment.payment.list.edit"));
            Button delete = new Button(VaadinIcon.TRASH.create(), event -> {
                payments.remove(payment);
                render();
                onChange.accept(getPayments());
            });
            delete.setTooltipText(I18n.t("enrollment.payment.list.delete"));
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
            for (Button button : List.of(edit, delete)) {
                button.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_SMALL);
                actions.add(button);
            }
            row.add(actions);
        }
        return row;
    }
}
