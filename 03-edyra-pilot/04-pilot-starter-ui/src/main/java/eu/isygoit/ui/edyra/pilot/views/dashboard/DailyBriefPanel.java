package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.DailyBriefServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.DailyBriefDto;
import eu.isygoit.dto.data.DailyBriefItemDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import com.vaadin.flow.shared.Registration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletionException;

@Slf4j
public class DailyBriefPanel extends VerticalLayout {

    private final UI ui;
    private final DailyBriefServiceApi dailyBriefService;
    private final Div errorMessage = new Div();
    private final Div staleMessage = new Div();
    private final Div itemContainer = new Div();
    private final Span refreshedAt = new Span();
    private final Button refreshButton = new Button(VaadinIcon.REFRESH.create());
    private DailyBriefDto lastBrief;
    private Registration pollRegistration;

    public DailyBriefPanel(UI ui, DailyBriefServiceApi dailyBriefService) {
        this.ui = ui;
        this.dailyBriefService = dailyBriefService;

        setWidthFull();
        setPadding(false);
        setSpacing(true);
        addClassName("daily-brief");

        H3 title = new H3(I18n.t("edyra.pilot.brief.title"));
        title.addClassName("daily-brief__title");
        Paragraph subtitle = new Paragraph(I18n.t("edyra.pilot.brief.subtitle"));
        subtitle.addClassName("daily-brief__subtitle");

        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshButton.setAriaLabel(I18n.t("edyra.pilot.brief.refresh"));
        refreshButton.addClickListener(event -> refresh());
        refreshedAt.addClassName("daily-brief__refreshed");

        HorizontalLayout header = new HorizontalLayout(new VerticalLayout(title, subtitle), refreshButton);
        header.setWidthFull();
        header.setPadding(false);
        header.setSpacing(true);
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.addClassName("daily-brief__header");
        header.addClassName("admin-section__header");
        subtitle.addClassName("administration-subtitle");

        errorMessage.setWidthFull();
        errorMessage.addClassName("daily-brief__message");
        errorMessage.addClassName("daily-brief__message--error");
        errorMessage.setVisible(false);
        staleMessage.setWidthFull();
        staleMessage.addClassName("daily-brief__message");
        staleMessage.addClassName("daily-brief__message--stale");
        staleMessage.setVisible(false);
        itemContainer.setWidthFull();
        itemContainer.addClassName("daily-brief__items");
        add(header, refreshedAt, errorMessage, staleMessage, itemContainer);
        refresh();
    }

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);
        UI attachedUi = event.getUI();
        attachedUi.setPollInterval(60_000);
        pollRegistration = attachedUi.addPollListener(poll -> updateFreshness());
    }

    @Override
    protected void onDetach(DetachEvent event) {
        if (pollRegistration != null) {
            pollRegistration.remove();
            pollRegistration = null;
        }
        event.getUI().setPollInterval(-1);
        super.onDetach(event);
    }

    private void refresh() {
        refreshButton.setEnabled(false);
        errorMessage.removeAll();
        errorMessage.setVisible(false);

        ContextAwareAsync.supplyAsync(() -> dailyBriefService.getDailyBrief(LocalDate.now()))
                .thenApply(this::requireSuccessfulResponse)
                .whenComplete((brief, failure) -> ui.access(() -> {
                    refreshButton.setEnabled(true);
                    if (failure != null) {
                        showLoadFailure(unwrap(failure));
                        return;
                    }
                    lastBrief = brief;
                    renderBrief(brief);
                    errorMessage.removeAll();
                    errorMessage.setVisible(false);
                    updateFreshness();
                    refreshedAt.setText(I18n.t("edyra.pilot.brief.refreshed",
                            LocaleAwareDateFormat.format(brief.getGeneratedAt())));
                }));
    }

    private DailyBriefDto requireSuccessfulResponse(ResponseEntity<DailyBriefDto> response) {
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null || response.getBody().getItems() == null) {
            throw new IllegalStateException("Daily brief response was empty or unsuccessful");
        }
        return response.getBody();
    }

    private void showLoadFailure(Throwable failure) {
        log.error("Failed to load the director daily brief", failure);
        String messageKey = isForbidden(failure)
                ? "edyra.pilot.brief.access.denied" : "edyra.pilot.brief.load.error";
        errorMessage.removeAll();
        errorMessage.add(new Span(I18n.t(messageKey)));
        errorMessage.setVisible(true);
        updateFreshness();
        Notification.show(I18n.t(messageKey), 5000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    private boolean isForbidden(Throwable failure) {
        return failure instanceof feign.FeignException feignFailure
                && feignFailure.status() == 403
                || failure instanceof org.springframework.web.client.HttpClientErrorException httpFailure
                && httpFailure.getStatusCode().value() == 403;
    }

    private void renderBrief(DailyBriefDto brief) {
        List<DailyBriefItemDto> items = brief.getItems();
        if (items.isEmpty()) {
            itemContainer.removeAll();
            Paragraph empty = new Paragraph(I18n.t("edyra.pilot.brief.empty"));
            empty.addClassName("daily-brief__empty");
            itemContainer.add(empty);
            return;
        }

        itemContainer.removeAll();
        for (DailyBriefItemDto item : items) {
            itemContainer.add(renderItem(item));
        }
    }

    private Div renderItem(DailyBriefItemDto item) {
        Div row = new Div();
        row.addClassName("daily-brief__item");
        row.addClassName("daily-brief__item--" + cssSafe(item.getPriority()));

        Span type = new Span(I18n.t("edyra.pilot.brief.type." + item.getSourceType()));
        type.addClassName("daily-brief__type");
        Span reference = new Span(I18n.t("edyra.pilot.brief.reference") + ": "
                + (item.getSourceCode() == null ? "" : item.getSourceCode()));
        reference.addClassName("daily-brief__reference");
        Span title = new Span(displayTitle(item));
        title.addClassName("daily-brief__item-title");

        Span statusTag = tag(I18n.t(statusKey(item)), "daily-brief__status");
        statusTag.addClassName("daily-brief__status--" + cssSafe(item.getStatus()));
        Span priorityTag = tag(I18n.t(priorityKey(item)), "daily-brief__priority");
        priorityTag.addClassName("daily-brief__priority--" + cssSafe(priorityValue(item)));
        HorizontalLayout badges = new HorizontalLayout(statusTag, priorityTag);
        badges.setPadding(false);
        badges.setSpacing(true);
        badges.addClassName("daily-brief__badges");

        Div metadata = new Div();
        metadata.addClassName("daily-brief__metadata");
        addMetadata(metadata, "edyra.pilot.brief.responsible", item.getResponsible());
        addMetadata(metadata, "edyra.pilot.brief.target", formatTarget(item.getTargetDate(), item.getTargetTime()));

        Button openButton = new Button(I18n.t("edyra.pilot.brief.open"), VaadinIcon.EXTERNAL_LINK.create());
        openButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        openButton.setEnabled(item.getSourceRoute() != null && item.getSourceId() != null);
        openButton.addClickListener(event -> ui.navigate(item.getSourceRoute()
                + "?briefId=" + item.getSourceId()));

        HorizontalLayout typeLine = new HorizontalLayout(type, reference);
        typeLine.setPadding(false);
        typeLine.setSpacing(true);
        VerticalLayout content = new VerticalLayout(typeLine, title, badges, metadata);
        content.setPadding(false);
        content.setSpacing(false);
        content.addClassName("daily-brief__item-content");
        HorizontalLayout layout = new HorizontalLayout(content, openButton);
        layout.setWidthFull();
        layout.setPadding(false);
        layout.setSpacing(true);
        layout.setAlignItems(Alignment.CENTER);
        layout.setJustifyContentMode(JustifyContentMode.BETWEEN);
        row.add(layout);
        return row;
    }

    private Span tag(String text, String className) {
        Span tag = new Span(text);
        tag.addClassName("daily-brief__tag");
        tag.addClassName(className);
        return tag;
    }

    private void addMetadata(Div container, String labelKey, String value) {
        if (value == null || value.isBlank()) return;
        Span item = new Span(I18n.t(labelKey) + ": " + value);
        item.addClassName("daily-brief__metadata-item");
        container.add(item);
    }

    private String statusKey(DailyBriefItemDto item) {
        String status = item.getStatus() == null ? "UNKNOWN" : item.getStatus();
        return switch (item.getSourceType()) {
            case "INCIDENT" -> "incident.status." + status;
            case "ABSENCE" -> "attendance.status." + status;
            case "HEALTH_FOLLOW_UP" -> "health.status." + status;
            case "MILESTONE" -> "edyra.pilot.brief.status." + status;
            default -> "edyra.pilot.brief.status." + status;
        };
    }

    private String displayTitle(DailyBriefItemDto item) {
        if ("ABSENCE".equals(item.getSourceType())) {
            String key = "ABSENT".equals(item.getStatus())
                    ? "edyra.pilot.brief.title.absence"
                    : "edyra.pilot.brief.title.late";
            return I18n.t(key);
        }
        if ("HEALTH_FOLLOW_UP".equals(item.getSourceType())) {
            return I18n.t("edyra.pilot.brief.title.healthFollowUp");
        }
        return item.getTitle() == null ? "" : item.getTitle();
    }

    private String priorityKey(DailyBriefItemDto item) {
        String priority = priorityValue(item);
        return item.getSourceType().equals("INCIDENT")
                ? "incident.severity." + priority
                : item.getSourceType().equals("CALENDAR_EVENT")
                ? "calendar.priority." + priority
                : "edyra.pilot.brief.priority." + priority;
    }

    private String priorityValue(DailyBriefItemDto item) {
        return item.getPriority() == null
                ? ("CALENDAR_EVENT".equals(item.getSourceType()) ? "NORMAL" : "MEDIUM")
                : item.getPriority();
    }

    private String formatTarget(LocalDate date, LocalTime time) {
        if (date == null) return null;
        String formatted = LocaleAwareDateFormat.format(date);
        return time == null ? formatted : formatted + " " + time;
    }

    private String cssSafe(String value) {
        return value == null ? "unknown" : value.toLowerCase().replaceAll("[^a-z0-9_-]", "");
    }

    private void updateFreshness() {
        if (lastBrief == null || lastBrief.getGeneratedAt() == null) {
            staleMessage.setVisible(false);
            return;
        }
        LocalDateTime staleAt = lastBrief.getGeneratedAt().plusMinutes(15);
        boolean stale = LocalDateTime.now().isAfter(staleAt);
        staleMessage.removeAll();
        if (stale) {
            staleMessage.add(new Span(I18n.t("edyra.pilot.brief.stale",
                    LocaleAwareDateFormat.format(lastBrief.getGeneratedAt()))));
        }
        staleMessage.setVisible(stale);
    }

    private Throwable unwrap(Throwable failure) {
        Throwable cause = failure;
        while ((cause instanceof CompletionException || cause.getCause() != null)
                && cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause;
    }
}
