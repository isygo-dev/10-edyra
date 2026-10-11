package eu.isygoit.ui.edyra.pilot.views.academic.teacher;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.dto.data.TeacherMinDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog.CreateTeacherDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog.DeleteTeacherDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog.TeacherDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog.UpdateTeacherDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * EDYRA Pilot — Gestion des enseignants.
 * <p>
 * A teacher is always backed by a staff record, and the full staff data is
 * available through {@link TeacherDto#getStaffRef()}. The cards and dialogs
 * reuse the Staff UI design (avatar, chips, tabs, files).
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/teachers", layout = EdyraPilotMainLayout.class)
@PermitAll
public class TeacherView extends ManagementVerticalView implements HasDynamicTitle {

    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;

    private final Div cardsContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final TextField searchField = new TextField();
    private final Button createButton = new Button(I18n.t("teacher.view.create.button"),
            new Icon(VaadinIcon.PLUS_CIRCLE));

    private IEnumTeacherStatus.Types selectedStatus;

    private List<TeacherMinDto> allTeachers = new ArrayList<>();
    private List<TeacherMinDto> currentTeachers = new ArrayList<>();

    @Autowired
    public TeacherView(TeacherServiceApi service, StaffFacadeServiceApi staffService, TeacherServiceApi teacherServiceApi) {
        this.service = service;
        this.staffService = staffService;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("teacher-view");

        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("teacher.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("teacher.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        panel.add(buildToolbar());
        panel.add(buildFilterBar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.addClassName("panel__loading");
        panel.add(loadingBar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        panel.add(cardsContainer);

        add(panel);

        loadTeachers();
    }

    private HorizontalLayout buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("teacher.view.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterTeachers());

        createButton.addClassName("toolbar-add-btn");
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createButton.addClickListener(e -> openCreateDialog());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, createButton);
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::loadTeachers);

        bar.<IEnumTeacherStatus.Types>addEnumFilter("teacher.view.filter.status",
                IEnumTeacherStatus.Types.values(),
                s -> I18n.t("teacher.status." + s.name()),
                v -> {
                    selectedStatus = v;
                    filterTeachers();
                });

        return bar;
    }

    public void loadTeachers() {
        showLoading(true);
        try {
            var response = service.findAllList();
            List<TeacherMinDto> body = response != null ? response.getBody() : null;
            // Defensive copy — REST responses may be immutable.
            allTeachers = body != null ? new ArrayList<>(body) : new ArrayList<>();
            filterTeachers();
        } catch (Exception e) {
            log.error("Erreur chargement enseignants", e);
            Notification.show(I18n.t("teacher.view.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void filterTeachers() {
        String search = searchField.getValue();

        currentTeachers = allTeachers.stream()
                .filter(t -> matchesSearch(t, search))
                .filter(t -> selectedStatus == null || t.getStatus() == selectedStatus)
                .collect(Collectors.toList());

        renderCards();
    }

    private boolean matchesSearch(TeacherMinDto t, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(t.getFirstName(), lower)
                || contains(t.getLastName(), lower)
                || contains(t.getEmail(), lower)
                || contains(t.getCode(), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentTeachers.isEmpty()) {
            cardsContainer.add(buildEmptyState());
            return;
        }
        for (TeacherMinDto dto : currentTeachers) {
            cardsContainer.add(new TeacherCard(this, dto, staffService, this::loadTeachers));
        }
    }

    private Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.USER_STAR.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("teacher.view.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("teacher.view.empty.description"));
        description.addClassName("panel__empty__description");

        empty.add(iconWrap, title, description);
        return empty;
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        createButton.setEnabled(!show);
    }

    private void openCreateDialog() {
        new CreateTeacherDialog(this, service, staffService, this::loadTeachers).open();
    }

    public void deleteTeacher(TeacherMinDto dto) {
        new DeleteTeacherDialog(this, service, dto, this::loadTeachers).open();
    }

    public void openDetailsDialog(TeacherMinDto dto) {
        new TeacherDetailsViewDialog(fetchFull(dto), service, staffService).open();
    }

    public void openUpdateDialog(TeacherMinDto dto) {
        new UpdateTeacherDialog(this, service, staffService, fetchFull(dto), this::loadTeachers).open();
    }

    private TeacherDto fetchFull(TeacherMinDto dto) {
        if (dto == null) return null;
        try {
            ResponseEntity<TeacherDto> resp = service.findById(dto.getId());
            TeacherDto full = resp != null ? resp.getBody() : null;
            if (full != null) return full;
        } catch (Exception e) {
            log.warn("Cannot load teacher {} details", dto.getId(), e);
        }
        return TeacherDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .status(dto.getStatus())
                .build();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("teacher.view.title");
    }
}