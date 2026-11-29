package eu.isygoit.ui.edyra.studio.views.schoollife.events;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.api.ParentServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.views.calendar.dialog.CreateEventDialog;
import eu.isygoit.ui.edyra.studio.views.calendar.dialog.DeleteEventDialog;
import eu.isygoit.ui.edyra.studio.views.calendar.dialog.UpdateEventDialog;

import java.time.LocalDate;
import java.util.List;

/**
 * Shared list page of the school-life event views (trips, class councils).
 * <p>
 * The calendar service exposes no paging: the events of the category are wrapped in a single
 * {@link PaginatedResponseDto} page so that the local search keeps covering every event, as before.
 */
public abstract class SchoolEventView extends AbstractPaginatedView<CalendarEventDto> {

    private final CalendarEventFacadeServiceApi calendarService;
    private final StaffServiceApi staffService;
    private final ParentServiceApi parentService;
    private final IEnumEventCategory.Types category;
    private final String titleKey;
    private final String subtitleKey;
    private final String createKey;
    private final String searchKey;
    private final String emptyKey;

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
        this.searchKey = searchKey;
        this.emptyKey = emptyKey;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<CalendarEventDto> fetchPage(int page, int size) {
        var response = calendarService.findAllListFull();
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("Calendar events could not be loaded");
        }
        List<CalendarEventDto> events = response.getBody().stream()
                .filter(event -> event.getCategory() == category)
                .toList();
        return PaginatedResponseDto.<CalendarEventDto>builder()
                .content(events)
                .totalElements(events.size())
                .totalPages(events.isEmpty() ? 0 : 1)
                .pageNumber(0)
                .pageSize(events.size())
                .build();
    }

    @Override
    protected Component renderItem(CalendarEventDto event) {
        return new SchoolEventCard(this, event);
    }

    @Override
    protected boolean matchesSearch(CalendarEventDto event, String search) {
        String query = search == null ? "" : search.trim().toLowerCase();
        return query.isEmpty()
                || contains(event.getTitle(), query)
                || contains(event.getLocation(), query)
                || contains(event.getCode(), query);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }

    @Override
    protected void openCreateDialog() {
        new CreateEventDialog(calendarService, LocalDate.now(), this::refresh,
                staffService, parentService, category).open();
    }

    public final void edit(CalendarEventDto event) {
        new UpdateEventDialog(calendarService, event, this::refresh, staffService, parentService, category).open();
    }

    public final void delete(CalendarEventDto event) {
        new DeleteEventDialog(calendarService, event, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys / hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String getTitleKey() {
        return titleKey;
    }

    @Override
    protected String getSubtitleKey() {
        return subtitleKey;
    }

    @Override
    protected String getCreateButtonKey() {
        return createKey;
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return searchKey;
    }

    @Override
    protected String getEmptyTitleKey() {
        return "schoollife.events.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return emptyKey;
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.CALENDAR;
    }

    @Override
    protected String getLoadErrorKey() {
        return "schoollife.events.load.error";
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"school-life-view"};
    }

    @Override
    public final String getPageTitle() {
        return I18n.t(titleKey);
    }
}
