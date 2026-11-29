package eu.isygoit.ui.edyra.studio.views.strategy.resources.dialog;

import eu.isygoit.api.ResourceServiceApi;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.strategy.resources.ResourcesView;

/**
 * Update dialog for {@link ResourceDto}. The form itself lives in
 * {@link AbstractResourceFormDialog}; this class only updates the resource.
 * The category of an existing resource is immutable.
 */
public class UpdateResourceDialog extends AbstractResourceFormDialog {

    private final ResourceDto original;

    public UpdateResourceDialog(ResourcesView parentView, ResourceServiceApi service,
                                ResourceDto original, Runnable onSuccess) {
        super(I18n.t("resource.dialog.update.title", safe(original.getName())), onSuccess,
                "resource.dialog.update", parentView, service);
        this.original = original;
        setOkButtonText(I18n.t("resource.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    boolean categoryEditable() {
        return false;
    }

    @Override
    ResourceDto target() {
        return original;
    }

    @Override
    void persist(ResourceDto dto) {
        service.update(dto.getId(), dto);
    }
}
