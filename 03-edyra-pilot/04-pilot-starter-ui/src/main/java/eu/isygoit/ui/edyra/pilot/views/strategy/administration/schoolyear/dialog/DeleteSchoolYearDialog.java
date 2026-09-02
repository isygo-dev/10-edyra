package eu.isygoit.ui.edyra.pilot.views.strategy.administration.schoolyear.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SchoolYearService;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.SchoolYearsPanel;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteSchoolYearDialog extends PinBaseActionDialog {

    private final SchoolYearsPanel parentView;
    private final SchoolYearService service;
    private final SchoolYearDto year;

    public DeleteSchoolYearDialog(SchoolYearsPanel parentView,
                                  SchoolYearService service,
                                  SchoolYearDto year,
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
            service.deleteById(year.getId());
            append(I18n.t("school.year.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur suppression année scolaire {}", year.getId(), e);
            append(I18n.t("school.year.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}