package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.api.SchoolYearUnifiedService;
import eu.isygoit.api.SchoolYearUnifiedService;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.SchoolYearCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.CreateSchoolYearDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.DeleteSchoolYearDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.UpdateSchoolYearDialog;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Objects;

public class SchoolYearsPanel extends BaseAdministrationPanel<SchoolYearDto> {

    private final SchoolYearUnifiedService service;
    private final AdministrationView parentView;

    public SchoolYearsPanel(AdministrationView parentView, SchoolYearUnifiedService service, Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("school.year.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("school.year.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("school.year.load.error");
    }

    @Override
    protected List<SchoolYearDto> fetchItems() {
        ResponseEntity<List<SchoolYearDto>> response = service.findAllList();
        return response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();
    }

    @Override
    protected String getSearchKey(SchoolYearDto item) {
        return item.getName();
    }

    @Override
    protected Component createCard(SchoolYearDto item) {
        return new SchoolYearCard(parentView, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateSchoolYearDialog(this, service, this::refresh).open();
    }

    @Override
    public void deleteItem(SchoolYearDto item) {
        new DeleteSchoolYearDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(SchoolYearDto item) {
        new UpdateSchoolYearDialog(this, service, item, this::refresh).open();
    }

    /**
     * Toggles the active status of a school year and refreshes the UI.
     * This method is called by the card's toggle button via the AdministrationView.
     */
    public void toggleActive(SchoolYearDto year) {
        if (year == null) {
            return;
        }
        year.setActive(!year.getActive());
        ResponseEntity<SchoolYearDto> response = service.update(year.getId(), year);
        if (response.getStatusCode().is2xxSuccessful()) {
            refresh();
        } else {
            // Show error notification (e.g., using Notification.show)
            // You can also use the panel's append() or a dialog if available.
            // Since BaseAdministrationPanel might not have append, we'll use a simple notification.
            com.vaadin.flow.component.notification.Notification.show(
                    I18n.t("school.year.error.toggle", response.getStatusCode()),
                    3000,
                    com.vaadin.flow.component.notification.Notification.Position.MIDDLE
            );
        }
    }
}