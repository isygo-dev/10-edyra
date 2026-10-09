package eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog;

import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.RegulationsPanel;
import org.springframework.http.ResponseEntity;

/**
 * Update dialog for {@link RegulationDto}. Identity fields ({@code category},
 * {@code key}, {@code scopeType}) are immutable and rendered read-only. The form
 * itself lives in {@link AbstractRegulationFormDialog}; this class only updates
 * the regulation.
 */
public class UpdateRegulationDialog extends AbstractRegulationFormDialog {

    private final RegulationDto original;

    public UpdateRegulationDialog(RegulationsPanel parentView,
                                  RegulationServiceApi service,
                                  RegulationDto original,
                                  Runnable onSuccess) {
        super(I18n.t("regulation.dialog.update.title", original.getKey()), onSuccess,
                "regulation.dialog.update", true, parentView, service);
        this.original = original;
        setOkButtonText(I18n.t("regulation.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    RegulationDto target() {
        return original;
    }

    @Override
    boolean persist(RegulationDto dto) {
        ResponseEntity<RegulationDto> response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("regulation.dialog.update.error", "HTTP " + response.getStatusCode()));
            return false;
        }
        return true;
    }
}
