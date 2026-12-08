package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.shared.Registration;
import com.vaadin.flow.shared.communication.PushMode;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;
import eu.isygoit.ui.edyra.studio.context.TeacherContextPanel;
import eu.isygoit.ui.edyra.studio.context.TeacherContextResult;

import java.util.List;

/**
 * A list of the teacher's own STUDIO records (lesson plans, diary entries, homework, subjects). It is an
 * {@link AbstractPaginatedView}, like the PILOT list pages: header, search and status filter, "new" button, cards or
 * table (the Cards / Table switch appears when a subclass overrides {@code configureGrid}), server-side pagination
 * and the floating refresh. Subclasses supply the paged data call, the card of one record and the "create" action,
 * and must call {@code initPaginatedView()} at the end of their constructor.
 *
 * <p>Search and status are sent to the server with the page request. While the teacher context is not loaded, or
 * when the user is not linked to a teacher, the list is empty and the context panel above it explains why.
 */
public abstract class StudioRecordListView<T> extends AbstractPaginatedView<T> {

    /**
     * Records fetched by a call that is not paged (for example the lessons still to fill in).
     */
    protected static final int FETCH_SIZE = 100;

    private final TeacherContextHolder contextHolder;
    private final String titleKey;
    private final String subtitleKey;
    private final String createKey;
    private final String searchKey;
    private final VaadinIcon emptyIcon;
    private final String emptyTitleKey;
    private final String emptyMessageKey;
    private final ComboBox<String> status = new ComboBox<>();
    private final Div above = new Div();
    private Registration contextRegistration;
    private boolean fetchedOnce;

    /**
     * @param statusValues      status names offered in the filter (empty for no filter)
     * @param statusLabelPrefix i18n prefix of a status label: {@code prefix + "." + NAME}
     */
    protected StudioRecordListView(TeacherContextHolder contextHolder, String titleKey, String subtitleKey,
                                   String createKey, String searchKey, VaadinIcon emptyIcon,
                                   String emptyTitleKey, String emptyMessageKey,
                                   List<String> statusValues, String statusLabelPrefix) {
        this.contextHolder = contextHolder;
        this.titleKey = titleKey;
        this.subtitleKey = subtitleKey;
        this.createKey = createKey;
        this.searchKey = searchKey;
        this.emptyIcon = emptyIcon;
        this.emptyTitleKey = emptyTitleKey;
        this.emptyMessageKey = emptyMessageKey;

        status.setLabel(I18n.t("edyra.studio.list.status"));
        status.setItems(statusValues);
        status.setItemLabelGenerator(value -> I18n.t(statusLabelPrefix + "." + value));
        status.setClearButtonVisible(true);
        status.setVisible(!statusValues.isEmpty());
        status.addValueChangeListener(event -> loadPage(0));

        above.setWidthFull();
        above.setVisible(false);
    }

    /**
     * Fetches one page of the records matching the filters (blank search and null status mean no filter). Blocking.
     * Throw to signal a failure.
     */
    protected abstract StudioPageDto<T> fetch(String search, String status, int page, int size);

    /**
     * The card of one record.
     */
    protected abstract StudioRecordCard card(T item);

    /**
     * Opens the dialog that creates a record; call {@link #reload()} once it saved.
     */
    protected abstract void create();

    /**
     * A block shown between the toolbar and the cards (for example lessons still to fill in); hidden when null.
     */
    protected void setAboveList(Component content) {
        above.removeAll();
        above.setVisible(content != null);
        if (content != null) {
            above.add(content);
        }
    }

    /**
     * Called each time the list is (re)loaded, so a subclass can refresh its own extra blocks.
     */
    protected void onReload() {
    }

    /**
     * For a list that has nothing to create (the subjects).
     */
    protected final void hideCreateButton() {
        createButton.setVisible(false);
    }

    /**
     * Shows a short success message.
     */
    protected static void notifySuccess(String message) {
        Notification.show(message, 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    /**
     * Shows a failure message for a call made from a card action.
     */
    protected static void notifyFailure(Throwable failure) {
        Notification.show(StudioCalls.userMessage(failure), 5000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    /**
     * Fetches the current page again with the current filters.
     */
    protected final void reload() {
        refresh();
    }

    // ── AbstractPaginatedView contract ────────────────────────────────────────

    @Override
    protected PaginatedResponseDto<T> fetchPage(int page, int size) {
        TeacherContextResult context = contextHolder.current();
        if (context == null) {
            contextHolder.load();
            return null;
        }
        if (!context.isLinked()) {
            return null;
        }
        fetchedOnce = true;
        onReload();
        StudioPageDto<T> result = fetch(blankToNull(searchField.getValue()), blankToNull(status.getValue()),
                page, size);
        if (result == null) {
            return null;
        }
        return PaginatedResponseDto.<T>builder()
                .content(result.getContent() == null ? List.of() : result.getContent())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .pageNumber(result.getPage())
                .pageSize(result.getSize())
                .build();
    }

    @Override
    protected Component renderItem(T item) {
        return card(item);
    }

    @Override
    protected boolean matchesSearch(T item, String search) {
        return true; // the search is applied by the server
    }

    @Override
    protected void onSearchChanged() {
        loadPage(0);
    }

    @Override
    protected void openCreateDialog() {
        create();
    }

    @Override
    protected Component buildPreToolbarContent() {
        return new TeacherContextPanel(contextHolder);
    }

    @Override
    protected Component buildAdditionalToolbar() {
        return above;
    }

    @Override
    protected List<Component> buildToolbarFilters() {
        return List.of(status);
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"studio-record-list"};
    }

    @Override
    protected String extractErrorMessage(Exception e) {
        return StudioCalls.userMessage(e);
    }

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
        return emptyTitleKey;
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return emptyMessageKey;
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return emptyIcon;
    }

    // ── teacher context ───────────────────────────────────────────────────────

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);
        UI ui = event.getUI();
        ui.getPushConfiguration().setPushMode(PushMode.AUTOMATIC);
        contextRegistration = contextHolder.addResultListener(result -> ui.access(() -> {
            if (isAttached() && result.isLinked()) {
                loadPage(0);
            }
        }));
        TeacherContextResult current = contextHolder.current();
        if (current == null) {
            contextHolder.load();
        } else if (current.isLinked() && !fetchedOnce) {
            loadPage(0);
        }
    }

    @Override
    protected void onDetach(DetachEvent event) {
        if (contextRegistration != null) {
            contextRegistration.remove();
            contextRegistration = null;
        }
        super.onDetach(event);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
