package eu.isygoit.ui.edyra.studio.views.schoollife.health;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.StudentHealthEventServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StudentHealthEventDto;
import eu.isygoit.dto.data.StudentHealthEventMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.schoollife.health.dialog.CreateStudentHealthEventDialog;
import eu.isygoit.ui.edyra.studio.views.schoollife.health.dialog.DeleteStudentHealthEventDialog;
import eu.isygoit.ui.edyra.studio.views.schoollife.health.dialog.StudentHealthEventDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.schoollife.health.dialog.UpdateStudentHealthEventDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/health", layout = EdyraStudioMainLayout.class)
@PermitAll
public class HealthView extends AbstractPaginatedView<StudentHealthEventMinDto> implements AfterNavigationObserver {

    private final StudentHealthEventServiceApi service;
    private final StudentServiceApi studentService;

    @Autowired
    public HealthView(StudentHealthEventServiceApi service, StudentServiceApi studentService) {
        this.service = service;
        this.studentService = studentService;
        initPaginatedView();
    }

    @Override
    protected PaginatedResponseDto<StudentHealthEventMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response == null ? null : response.getBody();
    }

    @Override
    protected Component renderItem(StudentHealthEventMinDto item) {
        return new StudentHealthEventCard(this, item);
    }

    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<StudentHealthEventMinDto> grid) {
        grid.addColumn(StudentHealthEventMinDto::getStudentCode)
                .setHeader(I18n.t("health.field.student")).setAutoWidth(true).setSortable(true);
        grid.addColumn(StudentHealthEventMinDto::getEventAt)
                .setHeader(I18n.t("health.field.event-at")).setAutoWidth(true).setSortable(true);
        StudioGridColumns.tagColumn(grid, I18n.t("health.field.category"),
                StudentHealthEventMinDto::getCategory, "health.category");
        StudioGridColumns.tagColumn(grid, I18n.t("health.field.status"),
                StudentHealthEventMinDto::getStatus, "health.status");
        grid.addColumn(item -> Boolean.TRUE.equals(item.getGuardianNotified())
                        ? I18n.t("common.yes") : I18n.t("common.no"))
                .setHeader(I18n.t("health.field.guardian-notified")).setAutoWidth(true);
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(StudentHealthEventMinDto item, String search) {
        if (search == null || search.isBlank()) return true;
        String query = search.toLowerCase();
        return contains(item.getCode(), query)
                || contains(item.getStudentCode(), query)
                || (item.getCategory() != null && contains(item.getCategory().name(), query))
                || (item.getStatus() != null && contains(item.getStatus().name(), query));
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }

    @Override
    protected void openCreateDialog() {
        new CreateStudentHealthEventDialog(this, service, studentService, this::refresh).open();
    }

    public void edit(StudentHealthEventMinDto item) {
        StudentHealthEventDto dto = loadFull(item);
        if (dto != null) {
            new UpdateStudentHealthEventDialog(this, service, studentService, dto, this::refresh).open();
        }
    }

    public void viewDetails(StudentHealthEventMinDto item) {
        StudentHealthEventDto dto = loadFull(item);
        if (dto != null) {
            new StudentHealthEventDetailsDialog(dto).open();
        }
    }

    private StudentHealthEventDto loadFull(StudentHealthEventMinDto item) {
        try {
            var response = service.findById(item.getId());
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("Health record could not be loaded");
            }
            return response.getBody();
        } catch (Exception exception) {
            log.error("Cannot load student health event {}", item.getId(), exception);
            Notification.show(I18n.t("health.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return null;
        }
    }

    public void delete(StudentHealthEventMinDto item) {
        new DeleteStudentHealthEventDialog(this, service, item, this::refresh).open();
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"school-life-view", "health-view"};
    }

    @Override
    protected String getTitleKey() {
        return "health.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "health.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "health.view.create";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "health.view.search";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "health.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "health.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.HEART;
    }

    @Override
    protected String getLoadErrorKey() {
        return "health.load.error";
    }

    public StudentHealthEventServiceApi service() {
        return service;
    }

    @Override
    public String getPageTitle() {
        return I18n.t(getTitleKey());
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        event.getLocation().getQueryParameters().getSingleParameter("briefId")
                .ifPresent(value -> openBriefRecord(value));
    }

    private void openBriefRecord(String value) {
        try {
            long id = Long.parseLong(value);
            var response = service.findById(id);
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("Health record was not found");
            }
            new UpdateStudentHealthEventDialog(this, service, studentService,
                    response.getBody(), this::refresh).open();
        } catch (Exception exception) {
            log.error("Cannot open daily-brief health record {}", value, exception);
            Notification.show(I18n.t("health.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}
