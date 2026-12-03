package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.PlanRunUnplannedTaskDto;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.time.WeeklyTableGrid;
import eu.isygoit.ui.common.time.WeeklyTableGridConfig;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUiPalette;
import org.springframework.util.StringUtils;

import java.time.DayOfWeek;
import java.util.*;

final class TimetablePlanResultsPanel extends VerticalLayout {

    private final VerticalLayout content = new VerticalLayout();
    private final Paragraph status = new Paragraph();
    private final Button retryButton = new Button(I18n.t("timetable.planning.generation.results.retry"));

    TimetablePlanResultsPanel() {
        setPadding(false);
        setSpacing(true);
        setWidthFull();
        addClassName("timetable-plan-results");
        content.setPadding(false);
        content.setSpacing(true);
        content.setWidthFull();
        content.addClassName("timetable-plan-results__content");
        retryButton.setVisible(false);
        add(status, retryButton, content);
    }

    private static WeeklyTableGridConfig<TimetableSlotDto> readOnlyGridConfig() {
        return WeeklyTableGridConfig.<TimetableSlotDto>builder()
                .withDayOfWeekExtractor(TimetableSlotDto::getDayOfWeek)
                .withStartTimeExtractor(TimetableSlotDto::getStartTime)
                .withEndTimeExtractor(TimetableSlotDto::getEndTime)
                .withDescriptionExtractor(TimetableSlotDto::getDescription)
                .withTitleExtractor(slot -> StringUtils.hasText(slot.getTitle())
                        ? slot.getTitle() : slot.getSubject())
                .withLocationExtractor(TimetableSlotDto::getLocation)
                .withCategoryKeyExtractor(slot -> StringUtils.hasText(slot.getSubject())
                        ? slot.getSubject() : slot.getDescription())
                .withOwnerExtractor(TimetableSlotDto::getOwner)
                .withIsEditable(slot -> false)
                .withDaysOfWeek(List.of(
                        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY,
                        DayOfWeek.SATURDAY, DayOfWeek.SUNDAY))
                .withDayLabelExtractor(day -> I18n.t("timetable.day." + day.name()))
                .withStartHour(7)
                .withEndHour(20)
                .withStepMinutes(5)
                .withPalette(PilotUiPalette.calendarEventPalette())
                .withShowNowIndicator(true)
                // the grid draws nothing inside a card on its own (only the tooltip): fill it like the timetable view
                .withSlotContentPopulator(TimetablePlanResultsPanel::populateSlot)
                .build();
    }

    private static void populateSlot(Component content, TimetableSlotDto slot) {
        HasComponents host = (HasComponents) content;
        String title = StringUtils.hasText(slot.getTitle()) ? slot.getTitle()
                : Objects.toString(slot.getSubject(), "");
        Span subject = new Span(title);
        subject.addClassName("timetable-slot-title");
        host.add(subject);

        String meta = (Objects.toString(slot.getLocation(), "") + " · "
                + Objects.toString(slot.getOwner(), "")).replaceAll("^\\s*·\\s*|\\s*·\\s*$", "").trim();
        if (!meta.isEmpty()) {
            Span metaSpan = new Span(meta);
            metaSpan.addClassName("timetable-slot-meta");
            host.add(metaSpan);
        }
        if (slot.getStartTime() != null && slot.getEndTime() != null) {
            Span range = new Span(slot.getStartTime() + " – " + slot.getEndTime());
            range.addClassName("timetable-slot-time-range");
            host.add(range);
        }
    }

    private static String reasonKey(String reasonCode) {
        String suffix = switch (Objects.toString(reasonCode, "")) {
            case "NO_ELIGIBLE_RESOURCE" -> "noEligibleResource";
            case "PREDECESSOR_NOT_SELECTED" -> "predecessorNotSelected";
            case "OUTSIDE_WINDOW" -> "outsideWindow";
            default -> "notSelected";
        };
        return "timetable.planning.generation.unplanned.reason." + suffix;
    }

    private static String reasonFixKey(String reasonCode) {
        String suffix = switch (Objects.toString(reasonCode, "")) {
            case "NO_ELIGIBLE_RESOURCE" -> "resources";
            case "PREDECESSOR_NOT_SELECTED" -> "predecessor";
            case "OUTSIDE_WINDOW" -> "availability";
            default -> "capacity";
        };
        return "timetable.planning.generation.unplanned.fix." + suffix;
    }

    private static void addQualitySummary(VerticalLayout target, Map<String, Object> quality) {
        if (quality == null || quality.isEmpty()) {
            return;
        }
        target.add(new Paragraph(I18n.t("timetable.planning.generation.quality.summary",
                number(quality.get("scheduledSlots")),
                number(quality.get("totalGapMinutes")),
                number(quality.get("dailyLoadImbalanceMinutes")),
                percentage(quality.get("preferenceSatisfactionRate")),
                number(quality.get("softViolationCount")))));
    }

    private static String number(Object value) {
        return value instanceof Number number ? number.toString() : "0";
    }

    private static String percentage(Object value) {
        return value instanceof Number number
                ? String.format(Locale.ROOT, "%.0f%%", number.doubleValue() * 100) : "—";
    }

    void setRetryHandler(Runnable retryHandler) {
        retryButton.addClickListener(event -> retryHandler.run());
    }

    void showLoading() {
        status.setText(I18n.t("timetable.planning.generation.results.loading"));
        retryButton.setVisible(false);
        content.removeAll();
    }

    void showError(String detail) {
        String message = I18n.t("timetable.planning.generation.results.error");
        if (StringUtils.hasText(detail)) {
            message += ": " + detail.trim();
        }
        status.setText(message);
        retryButton.setVisible(true);
        content.removeAll();
    }

    void showResults(List<TimetableDto> timetables) {
        showResults(timetables, List.of());
    }

    void showResults(List<TimetableDto> timetables, List<PlanRunUnplannedTaskDto> unplannedTasks) {
        List<TimetableDto> presentTimetables = timetables == null ? List.of() : timetables;
        List<PlanRunUnplannedTaskDto> presentUnplanned = unplannedTasks == null ? List.of() : unplannedTasks;
        if (presentTimetables.isEmpty() && presentUnplanned.isEmpty()) {
            status.setText(I18n.t("timetable.planning.generation.results.empty"));
            retryButton.setVisible(false);
            content.removeAll();
            return;
        }

        status.setText("");
        retryButton.setVisible(false);
        content.removeAll();
        if (!presentUnplanned.isEmpty()) {
            content.add(new H4(I18n.t("timetable.planning.generation.unplanned.title",
                    presentUnplanned.size())));
            for (PlanRunUnplannedTaskDto task : presentUnplanned) {
                if (task == null) {
                    continue;
                }
                String reason = reasonKey(task.reasonCode());
                content.add(new Paragraph(I18n.t("timetable.planning.generation.unplanned.task",
                        Objects.toString(task.taskId(), ""), I18n.t(reason))));
                content.add(new Paragraph(I18n.t(reasonFixKey(task.reasonCode()))));
            }
        }
        if (presentTimetables.isEmpty()) {
            return;
        }
        Map<String, List<TimetableDto>> byClass = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (TimetableDto timetable : presentTimetables) {
            if (timetable == null) {
                continue;
            }
            String classCode = timetable.getSchoolClass();
            String key = StringUtils.hasText(classCode) ? classCode : timetable.getName();
            byClass.computeIfAbsent(Objects.toString(key, ""), ignored -> new ArrayList<>()).add(timetable);
        }
        if (byClass.isEmpty()) {
            status.setText(I18n.t("timetable.planning.generation.results.empty"));
            return;
        }

        Accordion accordion = new Accordion();
        accordion.setWidthFull();
        int index = 0;
        for (Map.Entry<String, List<TimetableDto>> entry : byClass.entrySet()) {
            List<TimetableDto> classTimetables = entry.getValue();
            classTimetables.sort(Comparator.comparing(
                    timetable -> Objects.toString(timetable.getName(), ""), String.CASE_INSENSITIVE_ORDER));
            TimetableDto representative = classTimetables.get(0);
            String className = StringUtils.hasText(representative.getSchoolClassName())
                    ? representative.getSchoolClassName().trim()
                    : entry.getKey();
            String classCode = representative.getSchoolClass();
            String label = StringUtils.hasText(classCode) && !classCode.equalsIgnoreCase(className)
                    ? className + " (" + classCode + ")" : className;

            VerticalLayout classContent = new VerticalLayout();
            classContent.setPadding(false);
            classContent.setSpacing(true);
            classContent.setWidthFull();
            for (TimetableDto timetable : classTimetables) {
                if (classTimetables.size() > 1 && StringUtils.hasText(timetable.getName())) {
                    classContent.add(new Paragraph(timetable.getName()));
                }
                addQualitySummary(classContent, timetable.getQualityJson());
                WeeklyTableGrid<TimetableSlotDto> grid = new WeeklyTableGrid<>(readOnlyGridConfig());
                grid.setItems(timetable.getSlots(), false);
                grid.addClassName("timetable-plan-results__grid");
                classContent.add(grid);
            }

            AccordionPanel panel = accordion.add(label, classContent);
            panel.setOpened(index++ == 0);
        }
        content.add(accordion);
    }
}
