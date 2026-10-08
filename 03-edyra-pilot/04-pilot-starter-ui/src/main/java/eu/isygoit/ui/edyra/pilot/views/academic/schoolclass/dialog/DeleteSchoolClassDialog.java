package eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.SchoolClassView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteSchoolClassDialog extends PilotPinActionDialog {

    private final SchoolClassView parentView;
    private final SchoolClassServiceApi service;
    private final SchoolClassMinDto schoolClass;

    public DeleteSchoolClassDialog(SchoolClassView parentView,
                                   SchoolClassServiceApi service,
                                   SchoolClassMinDto schoolClass,
                                   Runnable onSuccess) {
        super(
                I18n.t("school.class.dialog.delete.title"),
                I18n.t("school.class.dialog.delete.confirmation", schoolClass.getName()),
                onSuccess,
                true
        );
        this.parentView = parentView;
        this.service = service;
        this.schoolClass = schoolClass;

        setOkButtonText(I18n.t("school.class.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("school.class.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            // IMappedCrudApi.delete(Long) → ResponseEntity<?>
            var response = service.delete(schoolClass.getId());
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("school.class.dialog.delete.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("school.class.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de la classe {}", schoolClass.getName(), e);
            append(I18n.t("school.class.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}