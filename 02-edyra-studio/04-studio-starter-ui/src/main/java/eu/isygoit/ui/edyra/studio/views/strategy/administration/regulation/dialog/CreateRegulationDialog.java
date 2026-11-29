package eu.isygoit.ui.edyra.studio.views.strategy.administration.regulation.dialog;

import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.RegulationsPanel;
import org.springframework.http.ResponseEntity;

/**
 * Create dialog for {@link RegulationDto}. Identity (category, key, scope type)
 * is editable. The form itself lives in {@link AbstractRegulationFormDialog};
 * this class only creates the regulation.
 */
public class CreateRegulationDialog extends AbstractRegulationFormDialog {

    public CreateRegulationDialog(RegulationsPanel parentView,
                                  RegulationServiceApi service,
                                  Runnable onSuccess) {
        super(I18n.t("regulation.dialog.create.title"), onSuccess,
                "regulation.dialog.create", false, parentView, service);
        setOkButtonText(I18n.t("regulation.dialog.create.button"));

        buildForm();
    }

    @Override
    RegulationDto target() {
        return new RegulationDto();
    }

    @Override
    boolean persist(RegulationDto dto) {
        ResponseEntity<RegulationDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("regulation.dialog.create.error", "HTTP " + response.getStatusCode()));
            return false;
        }
        return true;
    }
}
