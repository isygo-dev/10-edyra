package eu.isygoit.ui.edyra.studio.views.strategy.administration.annex.dialog;

import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.dto.data.AnnexDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.AnnexesPanel;
import org.springframework.http.ResponseEntity;

public class UpdateAnnexDialog extends AbstractAnnexFormDialog {

    private final AnnexDto original;

    public UpdateAnnexDialog(AnnexesPanel parentView,
                             AnnexServiceApi service,
                             AnnexDto original,
                             Runnable onSuccess) {
        super(I18n.t("annex.dialog.update.title",
                        original.getTableCode() != null ? original.getTableCode() : "-"),
                onSuccess, "annex.dialog.update", false, parentView, service);
        this.original = original;
        setOkButtonText(I18n.t("annex.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    AnnexDto target() {
        return original;
    }

    @Override
    Long persist(AnnexDto dto) {
        ResponseEntity<AnnexDto> response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("annex.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return dto.getId();
    }
}