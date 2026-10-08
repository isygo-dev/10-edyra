package eu.isygoit.ui.edyra.pilot.views.academic.parent.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.parent.ParentView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

/**
 * Dialog for deleting a parent with PIN confirmation.
 */
@Slf4j
public class DeleteParentDialog extends PilotPinActionDialog {

    private final ParentView parentView;
    private final ParentFacadeServiceApi service;
    private final ParentMinDto parent;

    public DeleteParentDialog(ParentView parentView,
                              ParentFacadeServiceApi service,
                              ParentMinDto parent,
                              Runnable onSuccess) {
        super(
                I18n.t("parent.dialog.delete.title"),
                I18n.t("parent.dialog.delete.confirmation",
                        parent.getFirstName() + " " + parent.getLastName()),
                onSuccess,
                true
        );
        this.parentView = parentView;
        this.service = service;
        this.parent = parent;

        setOkButtonText(I18n.t("parent.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("parent.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            service.delete(parent.getId());
            append(I18n.t("parent.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du parent {}", parent.getId(), e);
            append(I18n.t("parent.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}