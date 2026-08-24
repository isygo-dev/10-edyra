package eu.isygoit.ui.edyra.pilot.views.resource.schoolclass.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SchoolClassService;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.resource.schoolclass.SchoolClassView;
import lombok.extern.slf4j.Slf4j;

/**
 * Dialogue de suppression d'une classe.
 * Si la classe est active (ACTIVE), une confirmation par code PIN est requise.
 * Pour les classes archivées ou diplômées, une simple confirmation suffit.
 */
@Slf4j
public class DeleteSchoolClassDialog extends PinBaseActionDialog {

    private final SchoolClassView parentView;
    private final SchoolClassService service;
    private final SchoolClassDto schoolClass;

    public DeleteSchoolClassDialog(SchoolClassView parentView,
                                   SchoolClassService service,
                                   SchoolClassDto schoolClass,
                                   Runnable onSuccess) {
        super(
                I18n.t("school.class.dialog.delete.title"),
                buildMessage(schoolClass),
                onSuccess,
                requiresPin(schoolClass)
        );
        this.parentView = parentView;
        this.service = service;
        this.schoolClass = schoolClass;

        setOkButtonText(I18n.t("school.class.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    private static String buildMessage(SchoolClassDto dto) {
        if (requiresPin(dto)) {
            return I18n.t("school.class.dialog.delete.active.warning", dto.getName());
        } else {
            return I18n.t("school.class.dialog.delete.confirmation", dto.getName());
        }
    }

    private static boolean requiresPin(SchoolClassDto dto) {
        return dto.getStatus() == SchoolClassDto.ClassStatus.ACTIVE;
    }

    @Override
    protected boolean onOk() {
        // Vérifier le PIN si requis (la classe de base le fait déjà, mais on double‑vérifie)
        if (requiresPin(schoolClass) && !validatePin()) {
            append(I18n.t("school.class.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            service.deleteById(schoolClass.getId());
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