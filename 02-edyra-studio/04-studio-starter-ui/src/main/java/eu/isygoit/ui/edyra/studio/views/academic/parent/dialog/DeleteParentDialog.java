package eu.isygoit.ui.edyra.studio.views.academic.parent.dialog;

import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.academic.parent.ParentView;

/**
 * Dialog for deleting a parent with PIN confirmation.
 */
public class DeleteParentDialog extends DeleteActionDialog {

    public DeleteParentDialog(ParentView parentView, ParentFacadeServiceApi service, ParentMinDto parent, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("parent.dialog.delete.title"),
                        I18n.t("parent.dialog.delete.confirmation", parent.getFirstName() + " " + parent.getLastName()),
                        I18n.t("parent.dialog.delete.button"),
                        I18n.t("parent.dialog.delete.invalid.code"),
                        I18n.t("parent.dialog.delete.success"),
                        detail -> I18n.t("parent.dialog.delete.error", detail)),
                () -> service.delete(parent.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
