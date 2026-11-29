package eu.isygoit.ui.edyra.studio.views.analysis.admissions;

import com.vaadin.flow.component.dialog.Dialog;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.notification.AppNotifications;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

/**
 * Opens the dialogs of the admission screens. Vaadin only logs an exception thrown by a click listener, so a dialog
 * that fails while it is built simply does not appear and nobody knows why: here the failure is logged with its stack
 * trace and shown to the user, with its cause.
 */
@Slf4j
public final class AdmissionDialogs {

    private AdmissionDialogs() {
    }

    /**
     * Builds the dialog and opens it; a failure is logged and notified instead of being swallowed.
     */
    public static void open(Supplier<? extends Dialog> factory) {
        try {
            factory.get().open();
        } catch (RuntimeException | LinkageError failure) {
            log.error("Cannot open an admission dialog", failure);
            AppNotifications.error(I18n.t("admission.dialog.open.error",
                    failure.getClass().getSimpleName() + (failure.getMessage() == null ? ""
                            : ": " + failure.getMessage())));
        }
    }
}
