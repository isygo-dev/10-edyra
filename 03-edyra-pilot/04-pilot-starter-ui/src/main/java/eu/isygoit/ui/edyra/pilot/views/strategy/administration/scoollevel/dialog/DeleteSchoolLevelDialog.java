package eu.isygoit.ui.edyra.pilot.views.strategy.administration.scoollevel.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SchoolLevelService;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.SchoolLevelsPanel;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteSchoolLevelDialog extends PinBaseActionDialog {
    private final SchoolLevelsPanel parentView;
    private final SchoolLevelService service;
    private final SchoolLevelDto level;

    public DeleteSchoolLevelDialog(SchoolLevelsPanel parentView, SchoolLevelService service,
                                   SchoolLevelDto level, Runnable onSuccess) {
        super(I18n.t("level.dialog.delete.title"),
                I18n.t("level.dialog.delete.confirmation", level.getName()),
                onSuccess, true);
        this.parentView = parentView;
        this.service = service;
        this.level = level;

        setOkButtonText(I18n.t("level.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("level.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }
        parentView.showLoading(true);
        try {
            service.deleteById(level.getId());
            append(I18n.t("level.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur suppression niveau {}", level.getId(), e);
            append(I18n.t("level.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}