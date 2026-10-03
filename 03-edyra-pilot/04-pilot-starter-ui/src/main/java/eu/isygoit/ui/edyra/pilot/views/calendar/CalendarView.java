package eu.isygoit.ui.edyra.pilot.views.calendar;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.edyra.mock.CalendarMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.calendar.component.DailyView;
import eu.isygoit.ui.edyra.pilot.views.calendar.component.MonthlyView;
import eu.isygoit.ui.edyra.pilot.views.calendar.component.WeeklyView;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.CreateEventDialog;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.UpdateEventDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.YearMonth;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/calendar", layout = EdyraPilotMainLayout.class)
@PermitAll
public class CalendarView extends ManagementVerticalView implements HasDynamicTitle {

    private final CalendarEventServiceApi calendarService;

    // Navigation
    private final DatePicker datePicker = new DatePicker();
    private final Button prevBtn = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextBtn = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Button todayBtn = new Button(I18n.t("calendar.today.button"), VaadinIcon.CALENDAR.create());
    private final Button addEventBtn = new Button(I18n.t("calendar.add.event.button"), VaadinIcon.PLUS_CIRCLE.create());
    private final Button refreshBtn = new Button(new Icon(VaadinIcon.REFRESH));
    private final ProgressBar loadingBar = new ProgressBar();

    // Views
    private final Tabs viewTabs;
    private final Div viewContainer = new Div();
    private MonthlyView monthlyView;
    private WeeklyView weeklyView;
    private DailyView dailyView;

    private LocalDate currentDate;
    private CalendarViewMode currentMode = CalendarViewMode.MONTH;

    @Autowired
    public CalendarView(CalendarEventServiceApi calendarService) {
        this.calendarService = calendarService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        // Header
        H2 header = new H2(I18n.t("calendar.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        initializeViews();

        // Toolbar
        HorizontalLayout toolbar = buildToolbar();
        add(toolbar);

        // View tabs
        viewTabs = new Tabs();
        Tab monthTab = new Tab(I18n.t("calendar.view.month"));
        Tab weekTab = new Tab(I18n.t("calendar.view.week"));
        Tab dayTab = new Tab(I18n.t("calendar.view.day"));
        viewTabs.add(monthTab, weekTab, dayTab);
        viewTabs.setSelectedIndex(0);
        viewTabs.addSelectedChangeListener(e -> {
            Tab selected = e.getSelectedTab();
            if (selected == null) return;
            if (selected.equals(monthTab)) currentMode = CalendarViewMode.MONTH;
            else if (selected.equals(weekTab)) currentMode = CalendarViewMode.WEEK;
            else if (selected.equals(dayTab)) currentMode = CalendarViewMode.DAY;
            loadView();
        });
        add(viewTabs);

        // View container
        viewContainer.setWidthFull();
        viewContainer.addClassName("calendar-view-container");
        add(viewContainer);

        // Loading bar
        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        // Initialize
        currentDate = LocalDate.now();
        datePicker.setValue(currentDate);
        loadView();
    }

    private void initializeViews() {
        monthlyView = new MonthlyView(calendarService, this::onDayClick, this::refreshCurrentView);
        weeklyView = new WeeklyView(calendarService, this::onDayClick, this::refreshCurrentView);
        dailyView = new DailyView(calendarService, this::refreshCurrentView);
        viewContainer.add(monthlyView, weeklyView, dailyView);
        // Initially show only monthly
        monthlyView.setVisible(true);
        weeklyView.setVisible(false);
        dailyView.setVisible(false);
    }

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("calendar-toolbar");

        // Navigation group
        HorizontalLayout navGroup = new HorizontalLayout();
        navGroup.setSpacing(true);
        navGroup.setAlignItems(Alignment.CENTER);

        prevBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        prevBtn.addClickListener(e -> navigate(-1));

        nextBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextBtn.addClickListener(e -> navigate(1));

        datePicker.setWidth("180px");
        datePicker.setPlaceholder(I18n.t("calendar.month.picker.placeholder"));
        datePicker.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                currentDate = e.getValue();
                loadView();
            }
        });

        navGroup.add(prevBtn, datePicker, nextBtn);

        // Today button
        todayBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        todayBtn.addClickListener(e -> {
            currentDate = LocalDate.now();
            datePicker.setValue(currentDate);
            loadView();
        });

        // Actions
        HorizontalLayout actionGroup = new HorizontalLayout();
        actionGroup.setSpacing(true);
        actionGroup.setAlignItems(Alignment.CENTER);

        addEventBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addEventBtn.addClickListener(e -> openCreateEventDialog(null));

        refreshBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshBtn.addClickListener(e -> loadView());

        actionGroup.add(refreshBtn, addEventBtn);

        toolbar.add(navGroup, todayBtn, actionGroup);
        toolbar.expand(navGroup);
        return toolbar;
    }

    private void navigate(int delta) {
        switch (currentMode) {
            case MONTH -> currentDate = currentDate.plusMonths(delta);
            case WEEK -> currentDate = currentDate.plusWeeks(delta);
            case DAY -> currentDate = currentDate.plusDays(delta);
        }
        datePicker.setValue(currentDate);
        loadView();
    }

    private void loadView() {
        showLoading(true);
        try {
            // Update date picker label
            String label = switch (currentMode) {
                case MONTH -> I18n.t("calendar.month." + currentDate.getMonth().name(),
                        currentDate.getYear());
                case WEEK -> I18n.t("calendar.week.label", currentDate);
                case DAY -> currentDate.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            };
            datePicker.setLabel(label);

            // Hide all views, show the active one
            monthlyView.setVisible(false);
            weeklyView.setVisible(false);
            dailyView.setVisible(false);

            switch (currentMode) {
                case MONTH -> {
                    monthlyView.setVisible(true);
                    monthlyView.setMonth(YearMonth.from(currentDate));
                }
                case WEEK -> {
                    weeklyView.setVisible(true);
                    weeklyView.setWeek(currentDate);
                }
                case DAY -> {
                    dailyView.setVisible(true);
                    dailyView.setDay(currentDate);
                }
            }
        } catch (Exception e) {
            log.error("Error loading calendar view", e);
            Notification.show(I18n.t("calendar.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    public void refreshCurrentView() {
        loadView();
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        viewContainer.setVisible(!show);
        addEventBtn.setEnabled(!show);
        refreshBtn.setEnabled(!show);
    }

    // ─── Actions ──────────────────────────────────────────────────────────

    public void onDayClick(LocalDate date) {
        currentDate = date;
        datePicker.setValue(date);
        viewTabs.setSelectedIndex(2); // Day tab index
        currentMode = CalendarViewMode.DAY;
        loadView();
    }

    public void openCreateEventDialog(LocalDate date) {
        new CreateEventDialog(calendarService,
                date != null ? date : currentDate,
                this::refreshCurrentView).open();
    }

    public void openUpdateDialog(CalendarEventDto event) {
        new UpdateEventDialog(calendarService, event, this::refreshCurrentView).open();
    }

    public enum CalendarViewMode {
        MONTH, WEEK, DAY
    }

    @Override
    public String getPageTitle() {
        return I18n.t("calendar.view.title");
    }
}