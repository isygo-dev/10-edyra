package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.RegulationService;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.RegulationCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.CreateRegulationDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.DeleteRegulationDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.RegulationDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.UpdateRegulationDialog;

import java.util.List;

public class RegulationsPanel extends BaseAdministrationPanel<RegulationDto> {

    private final RegulationService service;
    private final AdministrationView parentView;

    public RegulationsPanel(AdministrationView parentView, RegulationService service, Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("regulation.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("regulation.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("regulation.load.error");
    }

    @Override
    protected List<RegulationDto> fetchItems() {
        return service.findAll();
    }

    @Override
    protected String getSearchKey(RegulationDto item) {
        return item.getKey();
    }

    @Override
    protected Component createCard(RegulationDto item) {
        return new RegulationCard(parentView, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateRegulationDialog(this, service, this::refresh).open();
    }

    @Override
    public void deleteItem(RegulationDto item) {
        new DeleteRegulationDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(RegulationDto item) {
        new UpdateRegulationDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void viewItem(RegulationDto item) {
        new RegulationDetailsViewDialog(item).open();
    }
}