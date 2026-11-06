package eu.isygoit.ui.edyra.pilot.views.calendar;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.api.ParentServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.MaskedDatePicker;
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

/**
 * Main calendar page.
 *
 * <p>Injects {@link CalendarEventFacadeServiceApi} so that both the CRUD API
 * and the multi-file API are available and can be handed down to the
 * create/update/day dialogs (the facade extends both
 * {@code CalendarEventServiceApi} and {@code CalendarEventMultiFileServiceApi}).
 *
 * <p>{@link StaffServiceApi} and {@link ParentServiceApi} are injected as well
 * so the event form can offer staff/parent pickers for {@code owner} and
 * {@code participants}. They are forwarded unchanged to
 * {@link CreateEventDialog}, {@link UpdateEventDialog} and the three calendar
 * component views ({@link MonthlyView}, {@link WeeklyView}, {@link DailyView}).
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/calendar", layout = EdyraPilotMainLayout.class)
@PermitAll
public class CalendarView extends ManagementVerticalView implements HasDynamicTitle, AfterNavigationObserver {

    private final CalendarEventFacadeServiceApi calendarService;
    private final StaffServiceApi staffService;
    private final ParentServiceApi parentService;

    // ── Navigation widgets ───────────────────────────────────────────────
    private final DatePicker datePicker = new DatePicker();
    private final Button prevBtn = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextBtn = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Button todayBtn = new Button(I18n.t("calendar.today.button"));
    private final Button addEventBtn = new Button(I18n.t("calendar.add.event.button"),
            VaadinIcon.PLUS.create());
    private final Button refreshBtn = new Button(new Icon(VaadinIcon.REFRESH));
    private final ProgressBar loadingBar = new ProgressBar();

    // ── Header labels (updated on every loadView) ────────────────────────
    private final Span navTitle = new Span();
    private final Span navSubtitle = new Span();

    // ── Views ────────────────────────────────────────────────────────────
    private final Tabs viewTabs;
    private final Div viewContainer = new Div();
    private MonthlyView monthlyView;
    private WeeklyView weeklyView;
    private DailyView dailyView;

    private LocalDate currentDate;
    private CalendarViewMode currentMode = CalendarViewMode.MONTH;

    @Autowired
    public CalendarView(CalendarEventFacadeServiceApi calendarService,
                        StaffServiceApi staffService,
                        ParentServiceApi parentService) {
        this.calendarService = calendarService;
        this.staffService = staffService;
        this.parentService = parentService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");
        addClassName("calendar-page");

        initializeViews();

        add(buildHeaderCard());
        add(buildNavigationBar());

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

        viewContainer.setWidthFull();
        viewContainer.addClassName("calendar-view-container");
        viewContainer.addClassName("calendar-grid-panel");
        add(viewContainer);

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        currentDate = LocalDate.now();
        datePicker.setValue(currentDate);
        loadView();
    }

    /* ================================================================== */
    /*  Header card                                                       */
    /* ================================================================== */

    private Div buildHeaderCard() {
        Div card = new Div();
        card.addClassName("calendar-header");

        Div iconTile = new Div(VaadinIcon.CALENDAR_O.create());
        iconTile.addClassName("calendar-header__icon");

        H2 title = new H2(I18n.t("calendar.view.title"));
        title.addClassName("calendar-header__title");

        Span subtitle = new Span(I18n.t("calendar.view.subtitle"));
        subtitle.addClassName("calendar-header__subtitle");

        VerticalLayout textStack = new VerticalLayout(title, subtitle);
        textStack.setPadding(false);
        textStack.setSpacing(false);
        textStack.addClassName("calendar-header__text");

        HorizontalLayout left = new HorizontalLayout(iconTile, textStack);
        left.setPadding(false);
        left.setSpacing(true);
        left.setAlignItems(Alignment.CENTER);
        left.addClassName("calendar-header__left");

        addEventBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addEventBtn.addClassName("calendar-header__add");
        addEventBtn.addClickListener(e -> openCreateEventDialog(null));

        HorizontalLayout root = new HorizontalLayout(left, addEventBtn);
        root.setWidthFull();
        root.setPadding(false);
        root.setSpacing(true);
        root.setAlignItems(Alignment.CENTER);
        root.setJustifyContentMode(JustifyContentMode.BETWEEN);
        root.addClassName("calendar-header__inner");

        card.add(root);
        return card;
    }

    /* ================================================================== */
    /*  Navigation bar                                                    */
    /* ================================================================== */

    private HorizontalLayout buildNavigationBar() {
        HorizontalLayout bar = new HorizontalLayout();
        bar.setWidthFull();
        bar.setPadding(false);
        bar.setSpacing(true);
        bar.setAlignItems(Alignment.CENTER);
        bar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        bar.addClassName("calendar-nav");

        prevBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        prevBtn.addClassName("calendar-nav__arrow");
        prevBtn.addClickListener(e -> navigate(-1));

        nextBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextBtn.addClassName("calendar-nav__arrow");
        nextBtn.addClickListener(e -> navigate(1));

        navTitle.addClassName("calendar-nav__title");
        navSubtitle.addClassName("calendar-nav__subtitle");

        VerticalLayout centerStack = new VerticalLayout(navTitle, navSubtitle);
        centerStack.setPadding(false);
        centerStack.setSpacing(false);
        centerStack.setAlignItems(Alignment.CENTER);
        centerStack.addClassName("calendar-nav__center-text");

        HorizontalLayout center = new HorizontalLayout(prevBtn, centerStack, nextBtn);
        center.setPadding(false);
        center.setSpacing(true);
        center.setAlignItems(Alignment.CENTER);
        center.addClassName("calendar-nav__center");

        MaskedDatePicker.applyMask(datePicker);
        datePicker.setWidth("180px");
        datePicker.addClassName("calendar-nav__picker");
        datePicker.setPlaceholder(I18n.t("calendar.month.picker.placeholder"));
        datePicker.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                currentDate = e.getValue();
                loadView();
            }
        });

        todayBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        todayBtn.addClassName("calendar-nav__today");
        todayBtn.addClickListener(e -> {
            currentDate = LocalDate.now();
            datePicker.setValue(currentDate);
            loadView();
        });

        refreshBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshBtn.addClassName("calendar-nav__refresh");
        refreshBtn.addClickListener(e -> loadView());

        HorizontalLayout actions = new HorizontalLayout(datePicker, todayBtn, refreshBtn);
        actions.setPadding(false);
        actions.setSpacing(true);
        actions.setAlignItems(Alignment.CENTER);
        actions.addClassName("calendar-nav__actions");

        bar.add(center, actions);
        bar.expand(center);
        return bar;
    }

    /* ================================================================== */
    /*  Views + loading                                                   */
    /* ================================================================== */

    private void initializeViews() {
        monthlyView = new MonthlyView(calendarService, staffService, parentService,
                this::onDayClick, this::refreshCurrentView);
        weeklyView = new WeeklyView(calendarService, staffService, parentService,
                this::onDayClick, this::refreshCurrentView);
        dailyView = new DailyView(calendarService, staffService, parentService,
                this::refreshCurrentView);
        viewContainer.add(monthlyView, weeklyView, dailyView);
        monthlyView.setVisible(true);
        weeklyView.setVisible(false);
        dailyView.setVisible(false);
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
            updateNavLabels();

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

    /**
     * Every argument passed to {@link I18n#t(String, Object...)} must already
     * be a {@code String} (or a primitive wrapper). Passing a
     * {@link LocalDate} directly would select a functional-interface overload
     * of {@code I18n.t(...)} and fail with
     * {@code java.time.LocalDate is not a functional interface}.
     */
    private void updateNavLabels() {
        String titleKey = "calendar.month." + currentDate.getMonth().name();
        String title = I18n.t(titleKey, String.valueOf(currentDate.getYear()));
        String subtitle = BidiLtr.wrap(LocaleAwareDateFormat.format(currentDate));

        navTitle.setText(title);
        navSubtitle.setText(subtitle);

        datePicker.setLabel(switch (currentMode) {
            case MONTH -> title;
            case WEEK -> I18n.t("calendar.week.label", BidiLtr.wrap(LocaleAwareDateFormat.format(currentDate)));
            case DAY -> BidiLtr.wrap(LocaleAwareDateFormat.format(currentDate));
        });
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

    /* ================================================================== */
    /*  Actions                                                           */
    /* ================================================================== */

    public void onDayClick(LocalDate date) {
        currentDate = date;
        datePicker.setValue(date);
        viewTabs.setSelectedIndex(2);
        currentMode = CalendarViewMode.DAY;
        loadView();
    }

    public void openCreateEventDialog(LocalDate date) {
        new CreateEventDialog(calendarService,
                date != null ? date : currentDate,
                this::refreshCurrentView,
                staffService,
                parentService)
                .open();
    }

    public void openUpdateDialog(CalendarEventDto event) {
        new UpdateEventDialog(calendarService,
                event,
                this::refreshCurrentView,
                staffService,
                parentService)
                .open();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("calendar.view.title");
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        event.getLocation().getQueryParameters().getSingleParameter("briefId")
                .ifPresent(value -> openBriefEvent(value));
    }

    private void openBriefEvent(String value) {
        try {
            long id = Long.parseLong(value);
            var response = calendarService.findById(id);
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("Calendar event was not found");
            }
            openUpdateDialog(response.getBody());
        } catch (Exception exception) {
            log.error("Cannot open daily-brief calendar event {}", value, exception);
            Notification.show(I18n.t("calendar.load.error", exception.getMessage()), 6000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    public enum CalendarViewMode {
        MONTH, WEEK, DAY
    }
}