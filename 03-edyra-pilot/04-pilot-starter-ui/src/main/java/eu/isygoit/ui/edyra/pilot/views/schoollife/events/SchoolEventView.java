package eu.isygoit.ui.edyra.pilot.views.schoollife.events;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.HasDynamicTitle;
import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.api.ParentServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.CreateEventDialog;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.DeleteEventDialog;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.UpdateEventDialog;
import eu.isygoit.ui.edyra.pilot.views.schoollife.SchoolLifeViewSupport;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public abstract class SchoolEventView extends ManagementVerticalView implements HasDynamicTitle {

    private final CalendarEventFacadeServiceApi calendarService;
    private final StaffServiceApi staffService;
    private final ParentServiceApi parentService;
    private final IEnumEventCategory.Types category;
    private final String titleKey;
    private final String subtitleKey;
    private final String createKey;
    private final String emptyKey;

    private final Div cards = new Div();
    private final ProgressBar loading = new ProgressBar();
    private final TextField search;
    private List<CalendarEventDto> events = new ArrayList<>();

    protected SchoolEventView(CalendarEventFacadeServiceApi calendarService,
                              StaffServiceApi staffService,
                              ParentServiceApi parentService,
                              IEnumEventCategory.Types category,
                              String titleKey,
                              String subtitleKey,
                              String createKey,
                              String searchKey,
                              String emptyKey) {
        this.calendarService = calendarService;
        this.staffService = staffService;
        this.parentService = parentService;
        this.category = category;
        this.titleKey = titleKey;
        this.subtitleKey = subtitleKey;
        this.createKey = createKey;
        this.emptyKey = emptyKey;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("school-life-view");

        search = SchoolLifeViewSupport.searchField(searchKey);
        search.addValueChangeListener(event -> render());

        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");
        panel.add(SchoolLifeViewSupport.toolbar(search,
                SchoolLifeViewSupport.toolbarPrimaryAction(createKey, VaadinIcon.PLUS_CIRCLE,
                        () -> new CreateEventDialog(calendarService, LocalDate.now(),
                                this::refresh, staffService, parentService, category).open())));

        loading.setIndeterminate(true);
        loading.setVisible(false);
        loading.setWidthFull();
        panel.add(loading);
        cards.addClassName("cards-grid");
        cards.setWidthFull();
        panel.add(cards);
        add(SchoolLifeViewSupport.header(titleKey, subtitleKey), panel);
        refresh();
    }

    public final void refresh() {
        loading.setVisible(true);
        try {
            var response = calendarService.findAllListFull();
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("Calendar events could not be loaded");
            }
            events = response.getBody().stream()
                    .filter(event -> event.getCategory() == category)
                    .toList();
            render();
        } catch (Exception exception) {
            log.error("Cannot load {} events", category, exception);
            Notification.show(I18n.t("schoollife.events.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            loading.setVisible(false);
        }
    }

    private void render() {
        String query = search.getValue() == null ? "" : search.getValue().trim().toLowerCase();
        List<CalendarEventDto> filtered = events.stream()
                .filter(event -> query.isEmpty()
                        || contains(event.getTitle(), query)
                        || contains(event.getLocation(), query)
                        || contains(event.getCode(), query))
                .toList();
        cards.removeAll();
        if (filtered.isEmpty()) {
            Div empty = new Div();
            empty.addClassName("panel__empty");
            empty.add(new Paragraph(I18n.t(emptyKey)));
            cards.add(empty);
            return;
        }
        filtered.forEach(event -> cards.add(new SchoolEventCard(this, event)));
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }

    public final void edit(CalendarEventDto event) {
        new UpdateEventDialog(calendarService, event, this::refresh, staffService, parentService, category).open();
    }

    public final void delete(CalendarEventDto event) {
        new DeleteEventDialog(calendarService, event, this::refresh).open();
    }

    @Override
    public final String getPageTitle() {
        return I18n.t(titleKey);
    }
}
