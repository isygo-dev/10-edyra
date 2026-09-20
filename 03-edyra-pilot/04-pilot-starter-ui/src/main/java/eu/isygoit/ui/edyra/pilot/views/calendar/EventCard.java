package eu.isygoit.ui.edyra.pilot.views.calendar;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.edyra.mock.CalendarMockService;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.UpdateEventDialog;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Enhanced event card with modern design and tooltip.
 * <p>
 * Depends directly on {@link CalendarMockService} so that create/update/delete
 * behave consistently across the calendar UI.
 */
public class EventCard extends BaseCard<CalendarView, Void> {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final CalendarEventDto event;
    private final CalendarEventServiceApi service;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public EventCard(CalendarEventDto event, CalendarEventServiceApi service, Runnable onRefresh) {
        super(null, null);
        this.event = event;
        this.service = service;
        this.onRefresh = onRefresh;

        bodyContainer.addClassName("card__meta");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    /* ==================================================================
     * Small formatters
     * ================================================================== */

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String statusCss(IEnumTimeSlotStatus.Types status) {
        if (status == null) return "default";
        return switch (status) {
            case SCHEDULED -> "scheduled";
            case CANCELLED -> "cancelled";
            case POSTPONED -> "postponed";
        };
    }

    /* ==================================================================
     * Header
     * ================================================================== */

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        Div colorIndicator = new Div();
        colorIndicator.addClassName("card__row-icon");
        colorIndicator.addClassName("event-color-" + statusCss(event.getStatus()));

        Span titleSpan = new Span(nz(event.getTitle()));
        titleSpan.addClassName("card__title");

        // Enum name → CSS token (space-free, stable); translated label → visible text
        IEnumTimeSlotStatus.Types status = event.getStatus();
        String statusKey = status != null ? status.name() : "";
        String statusLabel = status != null
                ? I18n.t("calendar.status." + status.name())
                : "-";
        Span statusChip = buildStatusChip(statusLabel, statusKey);

        // Time range
        String timeStr = "-";
        if (event.getStartTime() != null && event.getEndTime() != null) {
            timeStr = event.getStartTime().format(TIME_FMT)
                    + " – " + event.getEndTime().format(TIME_FMT);
        } else if (event.getStartTime() != null) {
            timeStr = event.getStartTime().format(TIME_FMT);
        }
        Span timeSpan = new Span(timeStr);
        timeSpan.addClassName("card__value");

        HorizontalLayout left = new HorizontalLayout(colorIndicator, titleSpan, statusChip);
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);

        titleRow.add(left, timeSpan);
        titleRow.expand(left);
        return titleRow;
    }

    /* ==================================================================
     * Action buttons
     * ================================================================== */

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("calendar.edit.tooltip"),
                () -> new UpdateEventDialog(service, event, onRefresh).open());

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("calendar.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> new PinBaseActionDialog(
                I18n.t("calendar.delete.dialog.title"),
                I18n.t("calendar.delete.dialog.confirmation", event.getTitle()),
                onRefresh, true
        ) {
            @Override
            protected boolean onOk() {
                if (!validatePin()) {
                    append(I18n.t("calendar.delete.dialog.invalid.code"));
                    return false;
                }
                try {
                    service.delete(event.getId());
                    append(I18n.t("calendar.delete.dialog.success"));
                    return true;
                } catch (Exception ex) {
                    append(I18n.t("calendar.delete.dialog.error", ex.getMessage()));
                    return false;
                }
            }
        }.open());

        return List.of(editBtn, deleteBtn);
    }

    /* ==================================================================
     * Body
     * ================================================================== */

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        if (event.getLocation() != null && !event.getLocation().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.MAP_MARKER, event.getLocation()));
        }
        if (event.getDescription() != null && !event.getDescription().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.FILE_TEXT, event.getDescription()));
        }
        if (event.getParticipants() != null && !event.getParticipants().isEmpty()) {
            bodyContainer.add(createInfoRow(VaadinIcon.USERS,
                    String.join(", ", event.getParticipants())));
        }
        if (event.getReminders() != null && !event.getReminders().isEmpty()) {
            bodyContainer.add(createInfoRow(VaadinIcon.BELL,
                    String.join(", ", event.getReminders())));
        }

        // Tooltip on the whole card
        Tooltip.forComponent(this).setText(buildTooltipText());
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String text) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("meta-row");
        row.add(icon.create());
        Span textSpan = new Span(text);
        textSpan.addClassName("card__row-value");
        row.add(textSpan);
        row.expand(textSpan);
        return row;
    }

    private String buildTooltipText() {
        StringBuilder sb = new StringBuilder();
        sb.append(nz(event.getTitle()));
        if (event.getDescription() != null && !event.getDescription().isBlank()) {
            sb.append("\n").append(event.getDescription());
        }
        if (event.getStartTime() != null) {
            sb.append("\n").append(event.getStartTime().toLocalTime());
            if (event.getEndTime() != null) {
                sb.append(" – ").append(event.getEndTime().toLocalTime());
            }
        }
        if (event.getLocation() != null && !event.getLocation().isBlank()) {
            sb.append("\n📍 ").append(event.getLocation());
        }
        if (event.getParticipants() != null && !event.getParticipants().isEmpty()) {
            sb.append("\n👥 ").append(String.join(", ", event.getParticipants()));
        }
        return sb.toString();
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }
}