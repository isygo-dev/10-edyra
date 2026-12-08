package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.textfield.TextArea;
import eu.isygoit.i18n.I18n;

import java.util.function.Consumer;

/**
 * Asks for the reason of a state change that must be explained (withdrawing a diary entry, cancelling homework).
 * The reason is required; the action runs with it, and a failure is shown in the dialog, which then stays open.
 */
public class StudioReasonDialog extends StudioActionDialog {

    private final TextArea reason = new TextArea();
    private final Consumer<String> action;

    /**
     * @param titleKey   dialog title
     * @param messageKey explanation of the consequence, shown above the field
     * @param action     runs with the trimmed reason; may throw a runtime exception to keep the dialog open
     * @param onSuccess  runs after a successful action (refresh the list)
     */
    public StudioReasonDialog(String titleKey, String messageKey, Consumer<String> action, Runnable onSuccess) {
        super(I18n.t(titleKey), onSuccess);
        this.action = action;
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);
        reason.setLabel(I18n.t("edyra.studio.reason.label"));
        reason.setRequired(true);
        reason.setMaxLength(500);
        reason.setWidthFull();
        reason.setMinHeight("6rem");
        addContent(StudioDialogLayout.help(I18n.t(messageKey)), reason);
    }

    @Override
    protected boolean onOk() {
        if (reason.getValue() == null || reason.getValue().isBlank()) {
            reason.setInvalid(true);
            reason.setErrorMessage(I18n.t("edyra.studio.field.required"));
            append(I18n.t("edyra.studio.field.required"));
            return false;
        }
        try {
            action.accept(reason.getValue().trim());
            return true;
        } catch (RuntimeException failure) {
            append(StudioCalls.userMessage(failure));
            return false;
        }
    }
}
