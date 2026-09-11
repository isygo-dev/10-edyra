package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.api.SchoolLevelUnifiedService;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.SchoolLevelCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.CreateSchoolLevelDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.DeleteSchoolLevelDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.SchoolLevelDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.UpdateSchoolLevelDialog;
import org.springframework.http.ResponseEntity;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class SchoolLevelsPanel extends BaseAdministrationPanel<SchoolLevelDto> {

    private final SchoolLevelUnifiedService service;
    private final AdministrationView parentView;

    public SchoolLevelsPanel(AdministrationView parentView, SchoolLevelUnifiedService service, Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("school.level.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("school.level.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("school.level.load.error");
    }

    @Override
    protected List<SchoolLevelDto> fetchItems() {
        ResponseEntity<List<SchoolLevelDto>> response = service.findAllList();
        List<SchoolLevelDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        // Sort by orderIndex ascending; nulls last
        return items.stream()
                .sorted(Comparator.comparing(
                        SchoolLevelDto::getOrderIndex,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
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
        new SchoolLevelDetailsViewDialog(item, service).open();
    }

    public void toggleActive(SchoolLevelDto level) {
        if (level == null) return;
        level.setActive(!Boolean.TRUE.equals(level.getActive()));
        ResponseEntity<SchoolLevelDto> response = service.update(level.getId(), level);
        if (response.getStatusCode().is2xxSuccessful()) {
            refresh();
        } else {
            com.vaadin.flow.component.notification.Notification.show(
                    I18n.t("school.level.error.toggle", response.getStatusCode()),
                    3000,
                    com.vaadin.flow.component.notification.Notification.Position.MIDDLE
            );
        }
    }
}