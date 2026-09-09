package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SchoolYearMockService;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.SchoolYearCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.CreateSchoolYearDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.DeleteSchoolYearDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.UpdateSchoolYearDialog;

import java.util.List;

public class SchoolYearsPanel extends BaseAdministrationPanel<SchoolYearDto> {

    private final SchoolYearMockService service;
    private final AdministrationView parentView;

    public SchoolYearsPanel(AdministrationView parentView, SchoolYearMockService service, Runnable onRefreshCallback) {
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
        return service.findAll();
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
}