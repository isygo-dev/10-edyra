package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.api.SchoolYearUnifiedService;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.AcademicPeriodService;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.AcademicPeriodCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog.AcademicPeriodDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog.CreateAcademicPeriodDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog.DeleteAcademicPeriodDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog.UpdateAcademicPeriodDialog;

import java.util.List;

public class AcademicPeriodsPanel extends BaseAdministrationPanel<AcademicPeriodDto> {

    private final AcademicPeriodService service;
    private final SchoolYearUnifiedService schoolYearService;
    private final AdministrationView parentView;

    public AcademicPeriodsPanel(AdministrationView parentView,
                                AcademicPeriodService service,
                                SchoolYearUnifiedService schoolYearService,
                                Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
        this.schoolYearService = schoolYearService;
    }

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("period.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("period.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("period.load.error");
    }

    @Override
    protected List<AcademicPeriodDto> fetchItems() {
        return service.findAll();
    }

    @Override
    protected String getSearchKey(AcademicPeriodDto item) {
        return item.getName();
    }

    @Override
    protected Component createCard(AcademicPeriodDto item) {
        return new AcademicPeriodCard(parentView, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateAcademicPeriodDialog(this, service, schoolYearService, this::refresh).open();
    }

    @Override
    public void deleteItem(AcademicPeriodDto item) {
        new DeleteAcademicPeriodDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(AcademicPeriodDto item) {
        new UpdateAcademicPeriodDialog(this, service, schoolYearService, item, this::refresh).open();
    }

    @Override
    public void viewItem(AcademicPeriodDto item) {
        new AcademicPeriodDetailsViewDialog(item).open();
    }
}