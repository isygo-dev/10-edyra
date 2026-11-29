package eu.isygoit.ui.edyra.studio.views.strategy.resources.dialog;

import eu.isygoit.api.ResourceServiceApi;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.strategy.resources.ResourcesView;

import java.time.LocalDate;

/**
 * Create dialog for {@link ResourceDto}. The form itself lives in
 * {@link AbstractResourceFormDialog}; this class only creates the resource.
 */
public class CreateResourceDialog extends AbstractResourceFormDialog {

    private static final String DEFAULT_CURRENCY = "EUR";

    public CreateResourceDialog(ResourcesView parentView, ResourceServiceApi service, Runnable onSuccess) {
        super(I18n.t("resource.dialog.create.title"), onSuccess, "resource.dialog.create", parentView, service);
        setOkButtonText(I18n.t("resource.dialog.create.button"));

        buildForm();
        statusCombo.setValue(IEnumResourceStatus.Types.AVAILABLE);
        acquisitionDatePicker.setValue(LocalDate.now());
        currencyField.setValue(DEFAULT_CURRENCY);
    }

    @Override
    ResourceDto target() {
        return new ResourceDto();
    }

    @Override
    void persist(ResourceDto dto) {
        service.create(dto);
    }
}
