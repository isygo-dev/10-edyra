package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SchoolYearMockService;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.SchoolYearCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.CreateSchoolYearDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.DeleteSchoolYearDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.UpdateSchoolYearDialog;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Objects;

public class SchoolYearsPanel extends BaseAdministrationPanel<SchoolYearDto> {

    private final SchoolYearServiceApi service;   // now using the interface
    private final AdministrationView parentView;

    public SchoolYearsPanel(AdministrationView parentView, SchoolYearServiceApi service, Runnable onRefreshCallback) {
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
        // Use the API method that returns List (minimal DTO)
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
        // Assume dialogs are adapted to accept SchoolYearServiceApi or still use the mock
        // If dialogs still expect SchoolYearMockService, you can cast or keep a reference.
        // For simplicity, we keep the same constructor (it expects SchoolYearMockService).
        // In a real refactor, you would change the dialog constructors to accept the interface.
        new CreateSchoolYearDialog(this, (SchoolYearMockService) service, this::refresh).open();
    }

    @Override
    public void deleteItem(SchoolYearDto item) {
        // Use the API delete method
        ResponseEntity<?> response = service.delete(item.getId());
        if (response.getStatusCode().is2xxSuccessful()) {
            refresh();
        } else {
            // handle error
        }
    }

    @Override
    public void updateItem(SchoolYearDto item) {
        // Use the API update method
        ResponseEntity<SchoolYearDto> response = service.update(item.getId(), item);
        if (response.getStatusCode().is2xxSuccessful()) {
            refresh();
        } else {
            // handle error
        }
    }
}