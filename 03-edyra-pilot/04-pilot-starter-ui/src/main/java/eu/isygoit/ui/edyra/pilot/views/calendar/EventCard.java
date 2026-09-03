package eu.isygoit.ui.edyra.pilot.views.calendar;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.CalendarService;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.UpdateEventDialog;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Enhanced event card with modern design and tooltip.
 */
public class EventCard extends BaseCard<CalendarView, Void> {

    private final CalendarEventDto event;
    private final CalendarService service;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public EventCard(CalendarEventDto event, CalendarService service, Runnable onRefresh) {
        super(null, null);
        this.event = event;
        this.service = service;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("event-card-body");
        add(bodyContainer);

        setWidthFull();
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "event-card-modern";
    }

    @Override
    protected com.vaadin.flow.component.Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.setWidthFull();

        // Color indicator
        Div colorIndicator = new Div();
        colorIndicator.setWidth("4px");
        colorIndicator.setHeight("100%");
        colorIndicator.getStyle().set("background-color", event.getColor() != null ? event.getColor() : "#1976D2");
        colorIndicator.getStyle().set("border-radius", "4px");
        colorIndicator.getStyle().set("margin-right", "var(--lumo-space-s)");

        // Title
        Span titleSpan = new Span(event.getTitle());
        titleSpan.getStyle().set("font-weight", "600");
        titleSpan.getStyle().set("font-size", "var(--lumo-font-size-m)");

        // Status chip
        String statusLabel = I18n.t("calendar.status." + event.getStatus().name());
        Span statusChip = buildStatusChip(statusLabel, statusLabel);
        applyChipColor(statusChip, getChipColorForStatus(event.getStatus()));

        // Time
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        String timeStr = event.getStartTime().format(timeFormatter) + " – " + event.getEndTime().format(timeFormatter);
        Span timeSpan = new Span(timeStr);
        timeSpan.getStyle().set("font-size", "var(--lumo-font-size-s)");
        timeSpan.getStyle().set("color", "var(--lumo-secondary-text-color)");

        HorizontalLayout left = new HorizontalLayout(colorIndicator, titleSpan, statusChip);
        left.setAlignItems(Alignment.CENTER);
        left.setSpacing(true);
        left.setFlexGrow(1, titleSpan);

        titleRow.add(left, timeSpan);
        titleRow.expand(left);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("calendar.edit.tooltip"), () -> {
            new UpdateEventDialog(service, event, onRefresh).open();
        });
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("calendar.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> {
            new PinBaseActionDialog(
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
                        service.deleteById(event.getId());
                        append(I18n.t("calendar.delete.dialog.success"));
                        return true;
                    } catch (Exception ex) {
                        append(I18n.t("calendar.delete.dialog.error", ex.getMessage()));
                        return false;
                    }
                }
            }.open();
        });
        return List.of(editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Location
        if (event.getLocation() != null && !event.getLocation().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.MAP_MARKER, event.getLocation()));
        }

        // Description
        if (event.getDescription() != null && !event.getDescription().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.FILE_TEXT, event.getDescription()));
        }

        // Participants
        if (event.getParticipants() != null && !event.getParticipants().isEmpty()) {
            String participants = String.join(", ", event.getParticipants());
            bodyContainer.add(createInfoRow(VaadinIcon.USERS, participants));
        }

        // Reminders
        if (event.getReminders() != null && !event.getReminders().isEmpty()) {
            String reminders = String.join(", ", event.getReminders());
            bodyContainer.add(createInfoRow(VaadinIcon.BELL, reminders));
        }

        // Tooltip on the whole card
        Tooltip.forComponent(this).setText(buildTooltipText());
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String text) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");
        row.add(icon.create());
        Span textSpan = new Span(text);
        textSpan.getStyle().set("font-size", "var(--lumo-font-size-s)");
        textSpan.getStyle().set("color", "var(--lumo-secondary-text-color)");
        row.add(textSpan);
        row.expand(textSpan);
        return row;
    }

    private String buildTooltipText() {
        StringBuilder sb = new StringBuilder();
        sb.append(event.getTitle());
        if (event.getDescription() != null && !event.getDescription().isBlank()) {
            sb.append("\n").append(event.getDescription());
        }
        sb.append("\n").append(event.getStartTime().toLocalTime())
                .append(" – ").append(event.getEndTime().toLocalTime());
        if (event.getLocation() != null && !event.getLocation().isBlank()) {
            sb.append("\n📍 ").append(event.getLocation());
        }
        if (event.getParticipants() != null && !event.getParticipants().isEmpty()) {
            sb.append("\n👥 ").append(String.join(", ", event.getParticipants()));
        }
        return sb.toString();
    }

    private ChipColor getChipColorForStatus(CalendarEventDto.EventStatus status) {
        return switch (status) {
            case SCHEDULED -> ChipColor.SUCCESS;
            case CANCELLED -> ChipColor.ERROR;
            case POSTPONED -> ChipColor.WARNING;
            case COMPLETED -> ChipColor.NEUTRAL;
        };
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}