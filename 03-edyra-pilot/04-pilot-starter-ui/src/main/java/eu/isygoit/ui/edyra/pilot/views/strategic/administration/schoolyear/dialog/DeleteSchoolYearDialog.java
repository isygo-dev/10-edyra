package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.SchoolYearsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

@Slf4j
public class DeleteSchoolYearDialog extends PilotPinActionDialog {

    private final SchoolYearsPanel parentView;
    private final SchoolYearFacadeServiceApi service;
    private final SchoolYearMinDto year;

    public DeleteSchoolYearDialog(SchoolYearsPanel parentView,
                                  SchoolYearFacadeServiceApi service,
                                  SchoolYearMinDto year,
                                  Runnable onSuccess) {
        super(I18n.t("school.year.dialog.delete.title"),
                I18n.t("school.year.dialog.delete.confirmation", year.getName()),
                onSuccess, true);
        this.parentView = parentView;
        this.service = service;
        this.year = year;

        setOkButtonText(I18n.t("school.year.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("school.year.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            ResponseEntity<?> response = service.delete(year.getId());
            if (response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("school.year.dialog.delete.success"));
                return true;
            } else {
                append(I18n.t("school.year.dialog.delete.error", "HTTP " + response.getStatusCode()));
                return false;
            }
        } catch (Exception e) {
            log.error("Error deleting school year {}", year.getId(), e);
            append(I18n.t("school.year.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}