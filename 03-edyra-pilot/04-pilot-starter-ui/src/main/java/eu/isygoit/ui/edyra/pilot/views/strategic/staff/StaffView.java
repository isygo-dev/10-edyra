package eu.isygoit.ui.edyra.pilot.views.strategic.staff;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.StaffService;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog.CreateStaffDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog.DeleteStaffDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog.StaffDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog.UpdateStaffDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Main view for managing staff members.
 * Provides search, filtering, and CRUD operations.
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/staff", layout = EdyraPilotMainLayout.class)
@PageTitle("Staff Management")
@PermitAll
public class StaffView extends ManagementVerticalView {

    private final StaffService service;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div cardsContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final TextField searchField = new TextField();
    private final Button createBtn = new Button(I18n.t("staff.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshBtn = new Button(VaadinIcon.REFRESH.create());
    private final ComboBox<IEnumStaffRole.Types> roleFilter = new ComboBox<>();
    private final ComboBox<IEnumStaffStatus.Types> statusFilter = new ComboBox<>();
    private final ComboBox<String> departmentFilter = new ComboBox<>();

    // ─── Data ──────────────────────────────────────────────────────
    private List<StaffDto> allStaff = new ArrayList<>();
    private List<StaffDto> currentStaff = new ArrayList<>();

    @Autowired
    public StaffView(StaffService service) {
        this.service = service;

        setSizeFull();
        // Chrome, padding and responsive behaviour come from the shared
        // .administration-view rules — do NOT set Vaadin's own padding or
        // spacing, they would fight the container-query-driven CSS.
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("staff-view");

        // ─── Header — same markup as AdministrationView / SettingsView ─
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("staff.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("staff.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell — same structure as BaseAdministrationPanel ──
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        panel.add(buildToolbar());
        panel.add(buildFilterBar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        panel.add(loadingBar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        panel.add(cardsContainer);

        add(panel);

        // Initial load
        loadStaff();
    }

    // ==================================================================
    // Toolbar — search + refresh + add, mirrors BaseAdministrationPanel
    // ==================================================================

    private Component buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("staff.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterStaff());

        // Refresh: secondary action, sits next to the primary add button so
        // the whole toolbar keeps the search-left / actions-right contract.
        refreshBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshBtn.addClassName("toolbar-refresh-btn");
        refreshBtn.addClickListener(e -> loadStaff());

        createBtn.addClassName("toolbar-add-btn");
        createBtn.addClickListener(e -> new CreateStaffDialog(this, service, this::loadStaff).open());

        HorizontalLayout actions = new HorizontalLayout(refreshBtn, createBtn);
        actions.setSpacing(false);
        actions.setPadding(false);
        actions.setAlignItems(Alignment.END);
        actions.addClassName("toolbar-actions");

        HorizontalLayout toolbar = new HorizontalLayout(searchField, actions);
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(Alignment.END);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    // ==================================================================
    // Filter row — its own full-width row, below the toolbar
    // ==================================================================

    private Component buildFilterBar() {
        roleFilter.setPlaceholder(I18n.t("staff.filter.role"));
        roleFilter.setItems(IEnumStaffRole.Types.values());
        roleFilter.setItemLabelGenerator(role -> I18n.t("staff.role." + role.name()));
        roleFilter.setClearButtonVisible(true);
        roleFilter.addValueChangeListener(e -> filterStaff());

        statusFilter.setPlaceholder(I18n.t("staff.filter.status"));
        statusFilter.setItems(IEnumStaffStatus.Types.values());
        statusFilter.setItemLabelGenerator(status -> I18n.t("staff.status." + status.name()));
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> filterStaff());

        departmentFilter.setPlaceholder(I18n.t("staff.filter.department"));
        departmentFilter.setClearButtonVisible(true);
        departmentFilter.addValueChangeListener(e -> filterStaff());

        HorizontalLayout filters = new HorizontalLayout(roleFilter, statusFilter, departmentFilter);
        filters.setSpacing(false);
        filters.setPadding(false);
        filters.setAlignItems(Alignment.END);
        filters.addClassName("panel__filters");
        return filters;
    }

    // ==================================================================
    // Load / Filter / Render
    // ==================================================================

    private void loadStaff() {
        showLoading(true);
        try {
            allStaff = service.findAll();
            updateDepartmentFilter();
            filterStaff();
        } catch (Exception e) {
            log.error("Error loading staff", e);
            Notification.show(I18n.t("staff.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    /** Updates the department filter dropdown with distinct department names. */
    private void updateDepartmentFilter() {
        String previous = departmentFilter.getValue();
        List<String> departments = allStaff.stream()
                .map(StaffDto::getDepartment)
                .filter(d -> d != null && !d.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        departmentFilter.setItems(departments);
        // Preserve the current selection if it still exists, otherwise clear.
        departmentFilter.setValue(departments.contains(previous) ? previous : null);
    }

    /** Applies the current search and filter criteria to the staff list. */
    private void filterStaff() {
        String search = searchField.getValue();
        IEnumStaffRole.Types role = roleFilter.getValue();
        IEnumStaffStatus.Types status = statusFilter.getValue();
        String department = departmentFilter.getValue();

        currentStaff = allStaff.stream()
                .filter(s -> {
                    if (search != null && !search.isEmpty()) {
                        String lower = search.toLowerCase();
                        return s.getFirstName().toLowerCase().contains(lower) ||
                                s.getLastName().toLowerCase().contains(lower) ||
                                s.getEmail().toLowerCase().contains(lower) ||
                                s.getCode().toLowerCase().contains(lower);
                    }
                    return true;
                })
                .filter(s -> role == null || s.getRole() == role)
                .filter(s -> status == null || s.getStatus() == status)
                .filter(s -> department == null || department.equals(s.getDepartment()))
                .collect(Collectors.toList());

        renderCards();
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentStaff.isEmpty()) {
            cardsContainer.add(buildEmptyState());
            return;
        }
        for (StaffDto dto : currentStaff) {
            cardsContainer.add(new StaffCard(this, dto, this::loadStaff));
        }
    }

    /**
     * Same markup contract as BaseAdministrationPanel.buildEmptyState so the
     * .panel__empty rules in components/_panel.scss apply without overrides.
     */
    private Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.USERS.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("staff.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("staff.empty.description"));
        description.addClassName("panel__empty__description");

        empty.add(iconWrap, title, description);
        return empty;
    }

    /**
     * Shows or hides the loading indicator and disables controls during loading.
     *
     * @param show true to show loading, false to hide
     */
    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        // Dim/disable the grid while loading — same contract as
        // BaseAdministrationPanel.showLoading. Do NOT hide the grid: the
        // .is-loading class handles the visual state.
        cardsContainer.setClassName("is-loading", show);
        createBtn.setEnabled(!show);
        refreshBtn.setEnabled(!show);
    }

    // ==================================================================
    // Actions
    // ==================================================================

    /**
     * Opens the delete confirmation dialog for a staff member.
     *
     * @param dto the staff member to delete
     */
    public void deleteStaff(StaffDto dto) {
        new DeleteStaffDialog(this, service, dto, this::loadStaff).open();
    }

    /**
     * Opens the update dialog for a staff member.
     *
     * @param dto the staff member to update
     */
    public void openUpdateDialog(StaffDto dto) {
        new UpdateStaffDialog(this, service, dto, this::loadStaff).open();
    }

    /**
     * Opens the details dialog for a staff member.
     *
     * @param dto the staff member to display details for
     */
    public void openDetailsDialog(StaffDto dto) {
        new StaffDetailsViewDialog(dto).open();
    }
}