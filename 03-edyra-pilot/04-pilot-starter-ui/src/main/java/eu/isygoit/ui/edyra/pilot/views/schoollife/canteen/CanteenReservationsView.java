package eu.isygoit.ui.edyra.pilot.views.schoollife.canteen;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.CanteenMenuServiceApi;
import eu.isygoit.api.CanteenReservationServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.CanteenReservationDto;
import eu.isygoit.dto.data.CanteenReservationMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import eu.isygoit.ui.edyra.pilot.views.schoollife.SchoolLifeRecordCard;
import eu.isygoit.ui.edyra.pilot.views.schoollife.SchoolLifeViewSupport;
import eu.isygoit.ui.edyra.pilot.views.schoollife.canteen.dialog.CanteenReservationDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/canteen/reservations", layout = EdyraPilotMainLayout.class)
@PermitAll
public class CanteenReservationsView extends AbstractPaginatedView<CanteenReservationMinDto> {

    private final CanteenReservationServiceApi service;
    private final StudentServiceApi studentService;
    private final CanteenReservationDialog dialogs;

    @Autowired
    public CanteenReservationsView(CanteenReservationServiceApi service,
                                   StudentServiceApi studentService,
                                   CanteenMenuServiceApi menuService) {
        this.service = service;
        this.studentService = studentService;
        this.dialogs = new CanteenReservationDialog(service, studentService, menuService,
                this::refresh, this::showLoading);
        initPaginatedView();
    }

    @Override
    protected PaginatedResponseDto<CanteenReservationMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response == null ? null : response.getBody();
    }

    @Override
    protected Component renderItem(CanteenReservationMinDto item) {
        Button details = SchoolLifeViewSupport.action(VaadinIcon.EYE, I18n.t("canteen.reservation.details"),
                () -> viewDetails(item));
        Button edit = SchoolLifeViewSupport.action(VaadinIcon.EDIT, I18n.t("canteen.reservation.edit"),
                () -> edit(item));
        Button delete = SchoolLifeViewSupport.action(VaadinIcon.TRASH, I18n.t("canteen.reservation.delete"),
                () -> delete(item));
        return new SchoolLifeRecordCard(this, item.getStudentCode(),
                List.of(
                        SchoolLifeViewSupport.row(VaadinIcon.CALENDAR, "canteen.reservation.field.date",
                                item.getMealDate()),
                        SchoolLifeViewSupport.row(VaadinIcon.MENU, "canteen.reservation.field.menu",
                                item.getMenuCode()),
                        SchoolLifeViewSupport.row(VaadinIcon.CALC, "canteen.reservation.field.quantity",
                                item.getQuantity()),
                        SchoolLifeViewSupport.row(VaadinIcon.CHECK, "canteen.reservation.field.status",
                                item.getStatus() == null ? null : I18n.t(
                                        "canteen.reservation.status." + item.getStatus().name()))),
                List.of(details, edit, delete));
    }

    @Override
    protected boolean configureGrid(Grid<CanteenReservationMinDto> table) {
        table.addColumn(CanteenReservationMinDto::getStudentCode)
                .setHeader(I18n.t("canteen.reservation.field.student")).setAutoWidth(true).setSortable(true);
        table.addColumn(CanteenReservationMinDto::getMenuCode)
                .setHeader(I18n.t("canteen.reservation.field.menu")).setAutoWidth(true).setSortable(true);
        table.addColumn(CanteenReservationMinDto::getMealDate)
                .setHeader(I18n.t("canteen.reservation.field.date")).setAutoWidth(true).setSortable(true);
        table.addColumn(CanteenReservationMinDto::getQuantity)
                .setHeader(I18n.t("canteen.reservation.field.quantity")).setAutoWidth(true);
        PilotGridColumns.tagColumn(table, I18n.t("canteen.reservation.field.status"),
                CanteenReservationMinDto::getStatus, "canteen.reservation.status");
        addCardActionsColumn(table);
        return true;
    }

    @Override
    protected boolean matchesSearch(CanteenReservationMinDto item, String search) {
        return SchoolLifeViewSupport.contains(search, item.getCode(), item.getStudentCode(), item.getMenuCode(),
                item.getMealDate() == null ? null : item.getMealDate().toString(),
                item.getStatus() == null ? null : item.getStatus().name());
    }

    @Override
    protected void openCreateDialog() {
        dialogs.openForm(null);
    }

    public void edit(CanteenReservationMinDto item) {
        loadFull(item).ifPresent(dialogs::openForm);
    }

    public void viewDetails(CanteenReservationMinDto item) {
        loadFull(item).ifPresent(dialogs::openDetails);
    }

    public void delete(CanteenReservationMinDto item) {
        dialogs.openDelete(item);
    }

    private Optional<CanteenReservationDto> loadFull(CanteenReservationMinDto item) {
        try {
            var response = service.findById(item.getId());
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("Canteen reservation could not be loaded");
            }
            return Optional.of(response.getBody());
        } catch (Exception exception) {
            log.error("Cannot load canteen reservation {}", item.getId(), exception);
            Notification.show(I18n.t("canteen.reservation.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return Optional.empty();
        }
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"school-life-view", "canteen-reservation-view"};
    }

    @Override
    protected String getTitleKey() {
        return "canteen.reservation.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "canteen.reservation.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "canteen.reservation.view.create";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "canteen.reservation.view.search";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "canteen.reservation.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "canteen.reservation.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.CALENDAR_CLOCK;
    }

    @Override
    public String getPageTitle() {
        return I18n.t(getTitleKey());
    }
}