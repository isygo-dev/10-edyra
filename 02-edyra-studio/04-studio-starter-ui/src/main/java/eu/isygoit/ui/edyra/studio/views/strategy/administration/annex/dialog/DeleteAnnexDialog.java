package eu.isygoit.ui.edyra.studio.views.strategy.administration.annex.dialog;

import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.dto.data.AnnexDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.AnnexesPanel;

public class DeleteAnnexDialog extends DeleteActionDialog {

    public DeleteAnnexDialog(AnnexesPanel parentView,
                             AnnexServiceApi service,
                             AnnexDto annex,
                             Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("annex.dialog.delete.title"),
                        I18n.t("annex.dialog.delete.confirmation", displayName(annex)),
                        I18n.t("annex.dialog.delete.button"),
                        I18n.t("annex.dialog.delete.invalid.code"),
                        I18n.t("annex.dialog.delete.success"),
                        detail -> I18n.t("annex.dialog.delete.error", detail)),
                () -> service.delete(annex.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }

    private static String displayName(AnnexDto a) {
        if (a == null) return "-";
        String reference = a.getReference();
        if (reference != null && !reference.isBlank()) return reference;
        String value = a.getValue();
        if (value != null && !value.isBlank()) {
            return value.length() > 40 ? value.substring(0, 37) + "…" : value;
        }
        return a.getTableCode() != null ? a.getTableCode() : "-";
    }
}