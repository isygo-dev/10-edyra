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
import eu.isygoit.api.CanteenBillingEntryServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.CanteenBillingEntryDto;
import eu.isygoit.dto.data.CanteenBillingEntryMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import eu.isygoit.ui.edyra.pilot.views.schoollife.SchoolLifeRecordCard;
import eu.isygoit.ui.edyra.pilot.views.schoollife.SchoolLifeViewSupport;
import eu.isygoit.ui.edyra.pilot.views.schoollife.canteen.dialog.CanteenBillingDialogs;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/canteen/billing", layout = EdyraPilotMainLayout.class)
@PermitAll
public class CanteenBillingView extends AbstractPaginatedView<CanteenBillingEntryMinDto> {

    private final CanteenBillingEntryServiceApi service;
    private final StudentServiceApi studentService;
    private final CanteenBillingDialogs dialogs;

    @Autowired
    public CanteenBillingView(CanteenBillingEntryServiceApi service, StudentServiceApi studentService) {
        this.service = service;
        this.studentService = studentService;
        this.dialogs = new CanteenBillingDialogs(service, studentService, this::refresh, this::showLoading);
        initPaginatedView();
    }

    @Override
    protected PaginatedResponseDto<CanteenBillingEntryMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response == null ? null : response.getBody();
    }

    @Override
    protected Component renderItem(CanteenBillingEntryMinDto item) {
        Button details = SchoolLifeViewSupport.action(VaadinIcon.EYE, I18n.t("canteen.billing.details"),
                () -> viewDetails(item));
        Button edit = SchoolLifeViewSupport.action(VaadinIcon.EDIT, I18n.t("canteen.billing.edit"),
                () -> edit(item));
        Button delete = SchoolLifeViewSupport.action(VaadinIcon.TRASH, I18n.t("canteen.billing.delete"),
                () -> delete(item));
        return new SchoolLifeRecordCard(this, item.getStudentCode(),
                List.of(
                        SchoolLifeViewSupport.row(VaadinIcon.CALENDAR, "canteen.billing.field.date",
                                item.getTransactionDate()),
                        SchoolLifeViewSupport.row(VaadinIcon.MONEY, "canteen.billing.field.amount",
                                price(item.getAmount(), item.getCurrency())),
                        SchoolLifeViewSupport.row(VaadinIcon.FILE_TEXT, "canteen.billing.field.reference",
                                item.getReference()),
                        SchoolLifeViewSupport.row(VaadinIcon.TAG, "canteen.billing.field.type",
                                item.getType() == null ? null : I18n.t(
                                        "canteen.billing.type." + item.getType().name()))),
                List.of(details, edit, delete));
    }

    @Override
    protected boolean configureGrid(Grid<CanteenBillingEntryMinDto> table) {
        table.addColumn(CanteenBillingEntryMinDto::getStudentCode)
                .setHeader(I18n.t("canteen.billing.field.student")).setAutoWidth(true).setSortable(true);
        table.addColumn(CanteenBillingEntryMinDto::getTransactionDate)
                .setHeader(I18n.t("canteen.billing.field.date")).setAutoWidth(true).setSortable(true);
        table.addColumn(item -> price(item.getAmount(), item.getCurrency()))
                .setHeader(I18n.t("canteen.billing.field.amount")).setAutoWidth(true);
        PilotGridColumns.tagColumn(table, I18n.t("canteen.billing.field.type"),
                CanteenBillingEntryMinDto::getType, "canteen.billing.type");
        table.addColumn(CanteenBillingEntryMinDto::getReference)
                .setHeader(I18n.t("canteen.billing.field.reference")).setAutoWidth(true);
        addCardActionsColumn(table);
        return true;
    }

    @Override
    protected boolean matchesSearch(CanteenBillingEntryMinDto item, String search) {
        return SchoolLifeViewSupport.contains(search, item.getCode(), item.getStudentCode(), item.getReference(),
                item.getCurrency(), item.getType() == null ? null : item.getType().name(),
                item.getTransactionDate() == null ? null : item.getTransactionDate().toString());
    }

    @Override
    protected void openCreateDialog() {
        dialogs.openForm(null);
    }

    public void edit(CanteenBillingEntryMinDto item) {
        loadFull(item).ifPresent(dialogs::openForm);
    }

    public void viewDetails(CanteenBillingEntryMinDto item) {
        loadFull(item).ifPresent(dialogs::openDetails);
    }

    public void delete(CanteenBillingEntryMinDto item) {
        dialogs.openDelete(item);
    }

    private Optional<CanteenBillingEntryDto> loadFull(CanteenBillingEntryMinDto item) {
        try {
            var response = service.findById(item.getId());
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("Canteen billing entry could not be loaded");
            }
            return Optional.of(response.getBody());
        } catch (Exception exception) {
            log.error("Cannot load canteen billing entry {}", item.getId(), exception);
            Notification.show(I18n.t("canteen.billing.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return Optional.empty();
        }
    }

    private String price(BigDecimal amount, String currency) {
        return eu.isygoit.ui.edyra.pilot.views.common.PilotMoney.format(amount);
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"school-life-view", "canteen-billing-view"};
    }

    @Override
    protected String getTitleKey() {
        return "canteen.billing.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "canteen.billing.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "canteen.billing.view.create";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "canteen.billing.view.search";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "canteen.billing.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "canteen.billing.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.MONEY;
    }

    @Override
    public String getPageTitle() {
        return I18n.t(getTitleKey());
    }
}