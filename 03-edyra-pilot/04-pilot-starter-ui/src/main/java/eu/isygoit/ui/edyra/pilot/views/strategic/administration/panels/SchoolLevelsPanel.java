package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SchoolLevelService;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.SchoolLevelCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.CreateSchoolLevelDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.DeleteSchoolLevelDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.SchoolLevelDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.UpdateSchoolLevelDialog;

import java.util.List;

public class SchoolLevelsPanel extends BaseAdministrationPanel<SchoolLevelDto> {

    private final SchoolLevelService service;
    private final AdministrationView parentView;

    public SchoolLevelsPanel(AdministrationView parentView, SchoolLevelService service, Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("level.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("level.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("level.load.error");
    }

    @Override
    protected List<SchoolLevelDto> fetchItems() {
        return service.findAll();
    }

    @Override
    protected String getSearchKey(SchoolLevelDto item) {
        return item.getName();
    }

    @Override
    protected Component createCard(SchoolLevelDto item) {
        return new SchoolLevelCard(parentView, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateSchoolLevelDialog(this, service, this::refresh).open();
    }

    @Override
    public void deleteItem(SchoolLevelDto item) {
        new DeleteSchoolLevelDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(SchoolLevelDto item) {
        new UpdateSchoolLevelDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void viewItem(SchoolLevelDto item) {
        new SchoolLevelDetailsViewDialog(item).open();
    }
}