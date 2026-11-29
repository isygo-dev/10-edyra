package eu.isygoit.ui.edyra.studio.views.strategy.administration.annex.dialog;

import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.dto.data.AnnexDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.AnnexesPanel;
import org.springframework.http.ResponseEntity;

public class CreateAnnexDialog extends AbstractAnnexFormDialog {

    public CreateAnnexDialog(AnnexesPanel parentView,
                             AnnexServiceApi service,
                             Runnable onSuccess) {
        super(I18n.t("annex.dialog.create.title"), onSuccess,
                "annex.dialog.create", true, parentView, service);
        setOkButtonText(I18n.t("annex.dialog.create.button"));
        buildForm();
    }

    @Override
    AnnexDto target() {
        return new AnnexDto();
    }

    @Override
    Long persist(AnnexDto dto) {
        ResponseEntity<AnnexDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("annex.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return response.getBody().getId();
    }
}