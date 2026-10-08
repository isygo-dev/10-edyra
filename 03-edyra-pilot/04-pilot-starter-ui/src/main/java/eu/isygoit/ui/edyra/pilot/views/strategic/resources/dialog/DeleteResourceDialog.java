package eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.ResourceServiceApi;
import eu.isygoit.dto.data.ResourceMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.resources.ResourcesView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteResourceDialog extends PilotPinActionDialog {

    private final ResourcesView parentView;
    private final ResourceServiceApi service;
    private final ResourceMinDto resource;

    public DeleteResourceDialog(ResourcesView parentView,
                                ResourceServiceApi service,
                                ResourceMinDto resource,
                                Runnable onSuccess) {
        super(I18n.t("resource.dialog.delete.title"),
                I18n.t("resource.dialog.delete.confirmation", resource.getName()),
                onSuccess, true);
        this.parentView = parentView;
        this.service = service;
        this.resource = resource;

        setOkButtonText(I18n.t("resource.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("resource.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            service.delete(resource.getId());
            append(I18n.t("resource.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur suppression ressource {}", resource.getId(), e);
            append(I18n.t("resource.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}