package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolsection.dialog;

import eu.isygoit.api.SchoolSectionServiceApi;
import eu.isygoit.dto.data.SchoolSectionMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.SchoolSectionsPanel;

public class DeleteSchoolSectionDialog extends DeleteActionDialog {

    public DeleteSchoolSectionDialog(SchoolSectionsPanel parentView,
                                     SchoolSectionServiceApi service,
                                     SchoolSectionMinDto section,
                                     Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("school.section.dialog.delete.title"),
                        I18n.t("school.section.dialog.delete.confirmation", section.getName()),
                        I18n.t("school.section.dialog.delete.button"),
                        I18n.t("school.section.dialog.delete.invalid.code"),
                        I18n.t("school.section.dialog.delete.success"),
                        detail -> I18n.t("school.section.dialog.delete.error", detail)),
                () -> service.delete(section.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}