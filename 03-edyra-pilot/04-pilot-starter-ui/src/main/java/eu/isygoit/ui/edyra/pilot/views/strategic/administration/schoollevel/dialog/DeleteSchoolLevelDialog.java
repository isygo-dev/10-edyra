package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.SchoolLevelsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

@Slf4j
public class DeleteSchoolLevelDialog extends PilotPinActionDialog {

    private final SchoolLevelsPanel parentView;
    private final SchoolLevelFacadeServiceApi service;
    private final SchoolLevelMinDto level;

    public DeleteSchoolLevelDialog(SchoolLevelsPanel parentView,
                                   SchoolLevelFacadeServiceApi service,
                                   SchoolLevelMinDto level,
                                   Runnable onSuccess) {
        super(I18n.t("school.level.dialog.delete.title"),
                I18n.t("school.level.dialog.delete.confirmation", level.getName()),
                onSuccess, true);
        this.parentView = parentView;
        this.service = service;
        this.level = level;

        setOkButtonText(I18n.t("school.level.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("school.level.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            ResponseEntity<?> response = service.delete(level.getId());
            if (response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("school.level.dialog.delete.success"));
                return true;
            } else {
                append(I18n.t("school.level.dialog.delete.error", "HTTP " + response.getStatusCode()));
                return false;
            }
        } catch (Exception e) {
            log.error("Error deleting school level {}", level.getId(), e);
            append(I18n.t("school.level.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}