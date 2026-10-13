package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.StaffView;

/**
 * Dialog for deleting a staff member with PIN confirmation.
 */
public class DeleteStaffDialog extends DeleteActionDialog {

    public DeleteStaffDialog(StaffView parentView, StaffFacadeServiceApi service, StaffMinDto staff, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("staff.dialog.delete.title"),
                        I18n.t("staff.dialog.delete.confirmation", staff.getFirstName() + " " + staff.getLastName()),
                        I18n.t("staff.dialog.delete.button"),
                        I18n.t("staff.dialog.delete.invalid.code"),
                        I18n.t("staff.dialog.delete.success"),
                        detail -> I18n.t("staff.dialog.delete.error", detail)),
                () -> service.delete(staff.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
