package eu.isygoit.ui.edyra.studio.views.schoollife.canteen;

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
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.schoollife.SchoolLifeRecordCard;
import eu.isygoit.ui.edyra.studio.views.schoollife.SchoolLifeViewSupport;
import eu.isygoit.ui.edyra.studio.views.schoollife.canteen.card.CanteenMenuCard;
import eu.isygoit.ui.edyra.studio.views.schoollife.canteen.dialog.CanteenMenuDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/canteen/menus", layout = EdyraStudioMainLayout.class)
@PermitAll
public class CanteenMenusView extends AbstractPaginatedView<CanteenMenuMinDto> {

    private final CanteenMenuServiceApi service;
    private final CanteenMenuDialog dialogs;

    @Autowired
    public CanteenMenusView(CanteenMenuServiceApi service) {
        this.service = service;
        this.dialogs = new CanteenMenuDialog(service, this::refresh, this::showLoading);
        initPaginatedView();
    }

    @Override
    protected PaginatedResponseDto<CanteenMenuMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response == null ? null : response.getBody();
    }

    @Override
    protected Component renderItem(CanteenMenuMinDto item) {
        return new CanteenMenuCard(this, item);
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
        dialogs.openForm(null);
    }

    public void edit(CanteenMenuMinDto item) {
        loadFull(item).ifPresent(dialogs::openForm);
    }

    public void viewDetails(CanteenMenuMinDto item) {
        loadFull(item).ifPresent(dialogs::openDetails);
    }

    public void delete(CanteenMenuMinDto item) {
        dialogs.openDelete(item);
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
        return eu.isygoit.ui.edyra.studio.views.common.StudioMoney.format(amount);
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