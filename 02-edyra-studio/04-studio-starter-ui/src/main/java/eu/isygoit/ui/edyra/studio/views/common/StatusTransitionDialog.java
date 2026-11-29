package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import eu.isygoit.dto.data.StatusTransitionOptionDto;
import eu.isygoit.dto.data.StatusTransitionRequestDto;
import eu.isygoit.enums.IEnumStatusChangeReason;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Moves a student or an enrollment to another status through the server workflow.
 *
 * <p>The dialog is fed with the statuses the server allows from the current one, each with what blocks it. Picking a
 * status:
 * <ul>
 *   <li>shows what the change will do to the other objects ({@link #impactKey}), so nothing happens by surprise;</li>
 *   <li>lists the blockers, each with how to clear it, and refuses to submit while any remains;</li>
 *   <li>asks for a reason when the status needs one, and for the 9-digit confirmation code when the change
 *   cannot be undone ({@link #irreversible}), like every destructive action of the application.</li>
 * </ul>
 * Subclasses only say how to submit the request ({@link #submit}) and, optionally, which statuses have an impact or
 * are irreversible. The server stays the authority: its translated explanation is shown when it still refuses.
 * UI thread only.
 */
public abstract class StatusTransitionDialog extends AbstractEditionDialog {

    private final ComboBox<StatusTransitionOptionDto> target;
    private final ComboBox<IEnumStatusChangeReason.Types> reason;
    private final TextArea comment = new TextArea(I18n.t("status.transition.field.comment"));
    private final DatePicker effectiveDate = new DatePicker(I18n.t("status.transition.field.effectiveDate"));
    private final Div impact = new Div();
    private final Div blockers = new Div();
    private final Div confirmation = new Div();
    private final Span codeDisplay = new Span();
    private final TextField pinField = new TextField();
    private String confirmationCode;

    /**
     * @param title           dialog title
     * @param statusKeyPrefix bundle prefix of the status labels, e.g. {@code "enrollment.status."}
     * @param options         statuses allowed by the server from the current one
     * @param onSuccess       run after a successful change
     */
    protected StatusTransitionDialog(String title, String statusKeyPrefix, List<StatusTransitionOptionDto> options,
                                     Runnable onSuccess) {
        super(title, onSuccess);
        setOkButtonText(I18n.t("status.transition.button"));
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_S);

        target = new ComboBox<>(I18n.t("status.transition.field.target"));
        target.setItems(options);
        target.setItemLabelGenerator(option -> I18n.t(statusKeyPrefix + option.getStatus()));
        target.setRequired(true);
        target.setHelperText(options.isEmpty() ? I18n.t("status.transition.none") : null);
        target.setEnabled(!options.isEmpty());

        reason = new ComboBox<>(I18n.t("status.transition.field.reason"));
        reason.setItems(IEnumStatusChangeReason.Types.values());
        reason.setItemLabelGenerator(value -> I18n.t("status.reason." + value.name()));
        reason.setVisible(false);

        comment.setMaxLength(500);
        comment.setVisible(false);
        effectiveDate.setValue(LocalDate.now());
        effectiveDate.setVisible(false);

        impact.addClassName("status-transition-impact");
        impact.setVisible(false);
        blockers.addClassName("status-transition-blockers");
        blockers.setVisible(false);

        codeDisplay.addClassName("status-transition-code");
        pinField.setPlaceholder(I18n.t("common.dialog.pin.field.placeholder"));
        pinField.setWidthFull();
        pinField.setMaxLength(9);
        pinField.setAllowedCharPattern("[0-9]");
        pinField.setValueChangeMode(ValueChangeMode.EAGER);
        confirmation.add(new Span(I18n.t("status.transition.irreversible")),
                new Div(new Span(I18n.t("common.dialog.pin.confirm.instruction"))), new Div(codeDisplay), pinField);
        confirmation.addClassName("status-transition-confirmation");
        confirmation.setVisible(false);

        target.addValueChangeListener(event -> onTargetChanged(event.getValue()));

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(target, impact, blockers, reason, effectiveDate, comment, confirmation);
        for (com.vaadin.flow.component.Component wide : List.of(target, impact, blockers, reason, comment, confirmation)) {
            form.setColspan(wide, 2);
        }
        add(form);
    }

    /**
     * "What is wrong - how to clear it".
     */
    private static String blockerText(String code) {
        return I18n.t("status.blocker." + code) + " - " + I18n.t("status.blocker." + code + ".fix");
    }

    /**
     * Selects the target status when the dialog opens (e.g. the column a card was dropped on); ignored when the
     * status is not among the options the server offers. The usual checks (blockers, reason, confirmation) apply.
     */
    protected final void preselect(String status) {
        if (status == null) {
            return;
        }
        target.getListDataView().getItems()
                .filter(option -> status.equals(option.getStatus()))
                .findFirst()
                .ifPresent(target::setValue);
    }

    /**
     * Sends the request to the server; any exception is shown to the user.
     */
    protected abstract void submit(StatusTransitionRequestDto request) throws Exception;

    /**
     * Bundle key of the text telling what moving to {@code status} does to the other objects (class assignments,
     * the student status, open enrollments...), or {@code null} when it changes nothing else.
     */
    protected String impactKey(String status) {
        return null;
    }

    /**
     * What to run (after closing the dialog) to clear the blocker {@code code}, e.g. opening the class assignment;
     * {@code null} when it cannot be cleared from here. The button text is {@code status.blocker.<code>.action}.
     */
    protected Runnable blockerAction(String code) {
        return null;
    }

    /**
     * True when the change cannot be undone through the workflow: it then needs the confirmation code.
     */
    protected boolean irreversible(String status) {
        return false;
    }

    private void onTargetChanged(StatusTransitionOptionDto option) {
        boolean chosen = option != null;
        reason.setVisible(chosen && option.isReasonRequired());
        reason.setRequired(chosen && option.isReasonRequired());
        reason.clear();
        comment.setVisible(chosen);
        effectiveDate.setVisible(chosen);

        String impactKey = chosen ? impactKey(option.getStatus()) : null;
        impact.setVisible(impactKey != null);
        impact.setText(impactKey == null ? "" : I18n.t(impactKey));

        blockers.removeAll();
        boolean blocked = chosen && !option.getBlockers().isEmpty();
        blockers.setVisible(blocked);
        if (blocked) {
            blockers.add(new Span(I18n.t("status.transition.blocked")));
            option.getBlockers().forEach(code -> {
                Div row = new Div(new Span(blockerText(code)));
                Runnable fix = blockerAction(code);
                if (fix != null) {
                    // one click to the place where the blocker is cleared
                    com.vaadin.flow.component.button.Button go = new com.vaadin.flow.component.button.Button(
                            I18n.t("status.blocker." + code + ".action"), event -> {
                        close();
                        fix.run();
                    });
                    go.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_SMALL,
                            com.vaadin.flow.component.button.ButtonVariant.LUMO_TERTIARY);
                    row.add(go);
                }
                blockers.add(row);
            });
        }

        boolean needsCode = chosen && irreversible(option.getStatus());
        confirmation.setVisible(needsCode);
        pinField.clear();
        confirmationCode = needsCode ? String.valueOf(ThreadLocalRandom.current().nextInt(100_000_000, 1_000_000_000)) : null;
        codeDisplay.setText(confirmationCode == null ? "" : confirmationCode);
    }

    @Override
    protected boolean onOk() {
        StatusTransitionOptionDto option = target.getValue();
        if (option == null) {
            append(I18n.t("status.transition.error.target.required"));
            return false;
        }
        if (!option.getBlockers().isEmpty()) {
            option.getBlockers().forEach(code -> append(blockerText(code)));
            return false;
        }
        if (option.isReasonRequired() && reason.getValue() == null) {
            append(I18n.t("status.transition.error.reason.required"));
            return false;
        }
        if (confirmationCode != null && !confirmationCode.equals(pinField.getValue())) {
            append(I18n.t("status.transition.error.pin"));
            return false;
        }
        StatusTransitionRequestDto request = StatusTransitionRequestDto.builder()
                .toStatus(option.getStatus())
                .reason(reason.getValue())
                .comment(comment.getValue() == null || comment.getValue().isBlank() ? null : comment.getValue().trim())
                .effectiveDate(effectiveDate.getValue())
                .build();
        try {
            submit(request);
            append(I18n.t("status.transition.success"));
            return true;
        } catch (Exception failure) {
            append(ServiceErrors.detail(failure).orElseGet(() -> I18n.t("status.transition.error.generic")));
            return false;
        }
    }
}
