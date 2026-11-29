package eu.isygoit.ui.edyra.studio.views.academic.room;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.SchoolSiteServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SchoolSiteDto;
import eu.isygoit.dto.data.SchoolSiteMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/school-sites", layout = EdyraStudioMainLayout.class)
@PermitAll
public class SchoolSitesView extends AbstractPaginatedView<SchoolSiteMinDto> {

    private final SchoolSiteServiceApi service;

    @Autowired
    public SchoolSitesView(SchoolSiteServiceApi service) {
        this.service = service;
        initPaginatedView();
    }

    @Override
    protected PaginatedResponseDto<SchoolSiteMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        if (response == null || response.getBody() == null) {
            throw new IllegalStateException("School site page returned no data");
        }
        return response.getBody();
    }

    @Override
    protected PaginatedResponseDto<? extends SchoolSiteMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var response = service.findAllFilteredByCriteria(criteria, page, size);
        if (response == null || response.getBody() == null) {
            throw new IllegalStateException("Filtered school site page returned no data");
        }
        return response.getBody();
    }

    @Override
    protected Map<String, String> fetchCriteriaMetadata() {
        try {
            var response = service.getAnnotatedCriteria();
            if (response != null && response.getBody() != null) {
                LinkedHashMap<String, String> ordered = new LinkedHashMap<>(response.getBody().size());
                for (CriteriaFieldDto field : response.getBody()) {
                    ordered.put(field.name(), field.type());
                }
                return ordered;
            }
        } catch (Exception exception) {
            log.warn("Cannot load school site criteria metadata", exception);
        }
        return new LinkedHashMap<>();
    }

    @Override
    protected Component renderItem(SchoolSiteMinDto site) {
        return new SchoolSiteCard(this, site);
    }

    @Override
    protected boolean configureGrid(Grid<SchoolSiteMinDto> grid) {
        grid.addColumn(SchoolSiteMinDto::getCode)
                .setHeader(I18n.t("school.site.column.code")).setAutoWidth(true).setSortable(true);
        grid.addColumn(SchoolSiteMinDto::getName)
                .setHeader(I18n.t("school.site.column.name")).setFlexGrow(1).setSortable(true);
        grid.addColumn(SchoolSiteMinDto::getTimeZone)
                .setHeader(I18n.t("school.site.column.timezone")).setAutoWidth(true).setSortable(true);
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(SchoolSiteMinDto site, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }
        String query = search.toLowerCase();
        return contains(site.getCode(), query)
                || contains(site.getName(), query)
                || contains(site.getTimeZone(), query);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }

    @Override
    protected void openCreateDialog() {
        openForm(new SchoolSiteDto(), true);
    }

    public void openUpdateDialog(SchoolSiteMinDto site) {
        try {
            var response = service.findById(site.getId());
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("School site details returned no data");
            }
            openForm(response.getBody(), false);
        } catch (Exception exception) {
            Notification.show(I18n.t("school.site.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void openForm(SchoolSiteDto site, boolean creating) {
        new SiteFormDialog(site, creating, this::refresh).open();
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar(fetchCriteriaMetadata());
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
        return bar;
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"school-sites-view"};
    }

    @Override
    protected String getTitleKey() {
        return "school.site.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "school.site.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "school.site.create";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "school.site.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "school.site.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "school.site.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.MAP_MARKER;
    }

    @Override
    protected String getLoadErrorKey() {
        return "school.site.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t(getTitleKey());
    }

    private final class SiteFormDialog extends AbstractEditionDialog {

        private final SchoolSiteDto site;
        private final boolean creating;
        private final TextField name = new TextField(I18n.t("school.site.field.name"));
        private final TextField address = new TextField(I18n.t("school.site.field.address"));
        private final TextField city = new TextField(I18n.t("school.site.field.city"));
        private final ComboBox<String> timeZone = new ComboBox<>(I18n.t("school.site.field.timezone"));

        private SiteFormDialog(SchoolSiteDto site, boolean creating, Runnable onSuccess) {
            super(I18n.t(creating ? "school.site.dialog.create.title"
                    : "school.site.dialog.update.title"), onSuccess);
            this.site = site;
            this.creating = creating;
            StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);
            name.setRequired(true);
            timeZone.setItems(ZoneId.getAvailableZoneIds().stream().sorted().toList());
            timeZone.setRequired(true);
            timeZone.setAllowCustomValue(false);
            if (!creating) {
                name.setValue(site.getName() == null ? "" : site.getName());
                address.setValue(site.getAddress() == null ? "" : site.getAddress());
                city.setValue(site.getCity() == null ? "" : site.getCity());
                timeZone.setValue(site.getTimeZone() == null ? "" : site.getTimeZone());
            }
            var form = StudioDialogLayout.responsiveForm();
            form.add(name, address, city, timeZone);
            add(form);
            setOkButtonText(I18n.t(creating ? "school.site.create" : "school.site.save"));
        }

        @Override
        protected boolean onOk() {
            if (name.getValue() == null || name.getValue().isBlank()
                    || timeZone.getValue() == null || timeZone.getValue().isBlank()) {
                append(I18n.t("school.site.error.required"));
                return false;
            }
            site.setName(name.getValue().trim());
            site.setAddress(address.getValue());
            site.setCity(city.getValue());
            site.setTimeZone(timeZone.getValue());
            try {
                var response = creating ? service.create(site) : service.update(site.getId(), site);
                if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                    append(I18n.t("school.site.save.error",
                            response == null ? "no response" : "HTTP " + response.getStatusCode().value()));
                    return false;
                }
                append(I18n.t(creating ? "school.site.create.success" : "school.site.update.success"));
                return true;
            } catch (Exception exception) {
                append(I18n.t("school.site.save.error", exception.getMessage()));
                return false;
            }
        }
    }
}
