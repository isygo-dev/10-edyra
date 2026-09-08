package eu.isygoit.ui.edyra.pilot.views.strategic.staff;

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
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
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

    private final Div cardsContainer = new Div();
    private final Button createBtn = new Button(I18n.t("staff.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshBtn = new Button(VaadinIcon.REFRESH.create());
    private final TextField searchField = new TextField();
    private final ComboBox<IEnumStaffRole.Types> roleFilter = new ComboBox<>();
    private final ComboBox<IEnumStaffStatus.Types> statusFilter = new ComboBox<>();
    private final ComboBox<String> departmentFilter = new ComboBox<>();
    private final ProgressBar loadingBar = new ProgressBar();

    private List<StaffDto> allStaff = new ArrayList<>();
    private List<StaffDto> currentStaff = new ArrayList<>();

    @Autowired
    public StaffView(StaffService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        // Header
        H2 header = new H2(I18n.t("staff.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        // Toolbar
        HorizontalLayout toolbar = buildToolbar();
        add(toolbar);

        // Cards container
        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        // Loading bar
        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        // Event listeners
        createBtn.addClickListener(e -> new CreateStaffDialog(this, service, this::loadStaff).open());
        refreshBtn.addClickListener(e -> loadStaff());

        searchField.setPlaceholder(I18n.t("staff.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterStaff());

        roleFilter.setPlaceholder(I18n.t("staff.filter.role"));
        roleFilter.setItems(IEnumStaffRole.Types.values());
        roleFilter.setItemLabelGenerator(role -> I18n.t("staff.role." + role.name()));
        roleFilter.addValueChangeListener(e -> filterStaff());

        statusFilter.setPlaceholder(I18n.t("staff.filter.status"));
        statusFilter.setItems(IEnumStaffStatus.Types.values());
        statusFilter.setItemLabelGenerator(status -> I18n.t("staff.status." + status.name()));
        statusFilter.addValueChangeListener(e -> filterStaff());

        departmentFilter.setPlaceholder(I18n.t("staff.filter.department"));
        departmentFilter.addValueChangeListener(e -> filterStaff());

        // Initial load
        loadStaff();
    }

    /**
     * Builds the toolbar with search and filter components.
     */
    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setSpacing(true);
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.getStyle().set("flex-wrap", "wrap");
        toolbar.addClassName("staff-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(Alignment.END);
        leftGroup.getStyle().set("flex-wrap", "wrap");
        searchField.setWidth("200px");
        roleFilter.setWidth("160px");
        statusFilter.setWidth("140px");
        departmentFilter.setWidth("150px");
        leftGroup.add(searchField, roleFilter, statusFilter, departmentFilter);

        HorizontalLayout rightGroup = new HorizontalLayout();
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(Alignment.END);
        refreshBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        rightGroup.add(refreshBtn, createBtn);

        toolbar.add(leftGroup, rightGroup);
        return toolbar;
    }

    /**
     * Loads all staff members from the service.
     */
    private void loadStaff() {
        showLoading(true);
        try {
            allStaff = service.findAll();
            updateDepartmentFilter();
            filterStaff();
        } catch (Exception e) {
            log.error("Error loading staff", e);
            Notification.show(I18n.t("staff.load.error", e.getMessage()), 6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    /**
     * Updates the department filter dropdown with distinct department names.
     */
    private void updateDepartmentFilter() {
        List<String> departments = allStaff.stream()
                .map(StaffDto::getDepartment)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        departmentFilter.setItems(departments);
        departmentFilter.setValue(null);
    }

    /**
     * Applies the current search and filter criteria to the staff list.
     */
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

    /**
     * Renders the staff cards in the container.
     */
    private void renderCards() {
        cardsContainer.removeAll();
        if (currentStaff.isEmpty()) {
            Div empty = new Div();
            empty.addClassName(LumoUtility.TextAlignment.CENTER);
            empty.addClassName(LumoUtility.Padding.XLARGE);
            Icon emptyIcon = VaadinIcon.USERS.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("staff.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("staff.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            empty.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(empty);
            return;
        }
        for (StaffDto dto : currentStaff) {
            StaffCard card = new StaffCard(this, dto, this::loadStaff);
            cardsContainer.add(card);
        }
    }

    /**
     * Shows or hides the loading indicator and disables controls during loading.
     *
     * @param show true to show loading, false to hide
     */
    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        createBtn.setEnabled(!show);
        refreshBtn.setEnabled(!show);
    }

    // ─── Actions ─────────────────────────────────────────────────────────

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