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
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.CanteenMenuDto;
import eu.isygoit.dto.data.CanteenMenuMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.schoollife.SchoolLifeRecordCard;
import eu.isygoit.ui.edyra.pilot.views.schoollife.SchoolLifeViewSupport;
import eu.isygoit.ui.edyra.pilot.views.schoollife.dialog.SchoolLifeRecordDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.schoollife.dialog.SchoolLifeRecordFormDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/canteen/menus", layout = EdyraPilotMainLayout.class)
@PermitAll
public class CanteenMenusView extends AbstractPaginatedView<CanteenMenuMinDto> {

    private final CanteenMenuServiceApi service;

    @Autowired
    public CanteenMenusView(CanteenMenuServiceApi service) {
        this.service = service;
        initPaginatedView();
    }

    @Override
    protected PaginatedResponseDto<CanteenMenuMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response == null ? null : response.getBody();
    }

    @Override
    protected Component renderItem(CanteenMenuMinDto item) {
        Button details = SchoolLifeViewSupport.action(VaadinIcon.EYE, I18n.t("canteen.menu.details"),
                () -> viewDetails(item));
        Button edit = SchoolLifeViewSupport.action(VaadinIcon.EDIT, I18n.t("canteen.menu.edit"),
                () -> edit(item));
        Button delete = SchoolLifeViewSupport.action(VaadinIcon.TRASH, I18n.t("canteen.menu.delete"),
                () -> delete(item));
        return new SchoolLifeRecordCard(this, item.getTitle(),
                List.of(
                        SchoolLifeViewSupport.row(VaadinIcon.CALENDAR, "canteen.menu.field.date", item.getMealDate()),
                        SchoolLifeViewSupport.row(VaadinIcon.MONEY, "canteen.menu.field.price",
                                price(item.getPrice(), item.getCurrency())),
                        SchoolLifeViewSupport.row(VaadinIcon.CHECK, "canteen.menu.field.published",
                                item.isPublished())),
                List.of(details, edit, delete));
    }

    @Override
    protected boolean configureGrid(Grid<CanteenMenuMinDto> table) {
        table.addColumn(CanteenMenuMinDto::getTitle)
                .setHeader(I18n.t("canteen.menu.field.title")).setAutoWidth(true).setSortable(true);
        table.addColumn(CanteenMenuMinDto::getMealDate)
                .setHeader(I18n.t("canteen.menu.field.date")).setAutoWidth(true).setSortable(true);
        table.addColumn(item -> price(item.getPrice(), item.getCurrency()))
                .setHeader(I18n.t("canteen.menu.field.price")).setAutoWidth(true);
        table.addColumn(CanteenMenuMinDto::isPublished)
                .setHeader(I18n.t("canteen.menu.field.published")).setAutoWidth(true);
        addCardActionsColumn(table);
        return true;
    }

    @Override
    protected boolean matchesSearch(CanteenMenuMinDto item, String search) {
        return SchoolLifeViewSupport.contains(search, item.getCode(), item.getTitle(),
                item.getMealDate() == null ? null : item.getMealDate().toString());
    }

    @Override
    protected void openCreateDialog() {
        openForm(null);
    }

    public void edit(CanteenMenuMinDto item) {
        loadFull(item).ifPresent(this::openForm);
    }

    private void openForm(CanteenMenuDto original) {
        new SchoolLifeRecordFormDialog<>("canteen.menu", "canteen.menu.dialog.section", VaadinIcon.CUTLERY,
                CanteenMenuDto.class, original, this::newMenu, service::create, service::update,
                this::showLoading, CanteenMenuDto::getId, this::refresh, (dialog, form) -> {
            dialog.addTextField(form, "title", "canteen.menu.field.title",
                    "canteen.menu.error.title.required", 150);
            dialog.addDatePicker(form, "mealDate", "canteen.menu.field.date",
                    "canteen.menu.error.date.required");
            dialog.addRequiredTextArea(form, "description", "canteen.menu.field.description",
                    "canteen.menu.error.description.required", 2000);
            dialog.addTextField(form, "allergens", "canteen.menu.field.allergens", null, 500);
            dialog.addBigDecimalField(form, "price", "canteen.menu.field.price",
                    "canteen.menu.error.price.required", BigDecimal.ZERO,
                    "canteen.menu.error.price.minimum");
            dialog.addTextField(form, "currency", "canteen.menu.field.currency",
                    "canteen.menu.error.currency.required", 3);
            dialog.addCheckbox(form, "published", "canteen.menu.field.published");
        }).open();
    }

    private CanteenMenuDto newMenu() {
        CanteenMenuDto dto = new CanteenMenuDto();
        dto.setMealDate(LocalDate.now());
        dto.setPrice(BigDecimal.ZERO);
        dto.setCurrency(eu.isygoit.ui.edyra.pilot.views.common.PilotMoney.currency().isoCode());
        return dto;
    }

    public void viewDetails(CanteenMenuMinDto item) {
        loadFull(item).ifPresent(dto -> new SchoolLifeRecordDetailsDialog(
                "canteen.menu.dialog.details.title", dto.getTitle(),
                List.of(
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.TAG,
                                "canteen.menu.field.code", dto.getCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CALENDAR,
                                "canteen.menu.field.date", dto.getMealDate()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.FILE_TEXT,
                                "canteen.menu.field.description", dto.getDescription()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.WARNING,
                                "canteen.menu.field.allergens", dto.getAllergens()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.MONEY,
                                "canteen.menu.field.price", price(dto.getPrice(), dto.getCurrency())),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CHECK,
                                "canteen.menu.field.published", dto.isPublished()))).open());
    }

    public void delete(CanteenMenuMinDto item) {
        new DeleteActionDialog(new DeleteActionDialog.Texts(
                I18n.t("canteen.menu.delete.title"),
                I18n.t("canteen.menu.delete.confirmation", item.getTitle()),
                I18n.t("canteen.menu.delete.confirm"),
                I18n.t("canteen.menu.delete.invalid.code"),
                I18n.t("canteen.menu.delete.success"),
                detail -> I18n.t("canteen.menu.delete.error", detail)),
                () -> service.delete(item.getId()), this::refresh, this::showLoading, null).open();
    }

    private Optional<CanteenMenuDto> loadFull(CanteenMenuMinDto item) {
        try {
            var response = service.findById(item.getId());
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("Canteen menu could not be loaded");
            }
            return Optional.of(response.getBody());
        } catch (Exception exception) {
            log.error("Cannot load canteen menu {}", item.getId(), exception);
            Notification.show(I18n.t("canteen.menu.load.error", exception.getMessage()), 5000,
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
        return new String[]{"school-life-view", "canteen-menu-view"};
    }

    @Override
    protected String getTitleKey() {
        return "canteen.menu.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "canteen.menu.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "canteen.menu.view.create";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "canteen.menu.view.search";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "canteen.menu.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "canteen.menu.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.CUTLERY;
    }

    @Override
    public String getPageTitle() {
        return I18n.t(getTitleKey());
    }
}
