package eu.isygoit.ui.edyra.pilot.views.calendar.component;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.contextmenu.SubMenu;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Daily timetable grid – one column for the day, time labels on the left.
 * Uses the same CSS as the weekly timetable.
 */
@CssImport("./styles/time-grid.css")
@CssImport("./styles/split/18-calendar.css")
public class DailyTableGrid<E> extends VerticalLayout {

    private final DailyTableGridConfig<E> config;
    private final Div gridContainer = new Div();
    private LocalDate currentDate;
    private List<E> events;
    private final List<LocalTime> timeSlots = new ArrayList<>();

    public DailyTableGrid(DailyTableGridConfig<E> config) {
        this.config = config;
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("calendar-view-container");

        // Build time slots
        int startHour = config.getStartHour();
        int endHour = config.getEndHour();
        int step = config.getStepMinutes();
        for (int h = startHour; h < endHour; h++) {
            for (int m = 0; m < 60; m += step) {
                timeSlots.add(LocalTime.of(h, m));
            }
        }
        timeSlots.add(LocalTime.of(endHour, 0));

        gridContainer.setWidthFull();
        gridContainer.addClassName("timetable-grid");
        add(gridContainer);
    }

    public void setDate(LocalDate date, List<E> events) {
        this.currentDate = date;
        this.events = events != null ? events : Collections.emptyList();
        buildGrid();
    }

    private void buildGrid() {
        gridContainer.removeAll();

        if (events.isEmpty()) {
            Div empty = new Div();
            empty.setText("Aucun événement pour ce jour");
            empty.addClassName("calendar-day-no-events");
            gridContainer.add(empty);
            return;
        }

        // Filter events for the selected date
        List<E> dayEvents = events.stream()
                .filter(e -> {
                    // Assumes date extractor is not used; we use start time's date
                    LocalTime start = config.getStartTimeExtractor().apply(e);
                    // We assume events are already filtered by date before calling setDate
                    // but we can also check if start is not null and the date matches
                    return true; // we trust caller
                })
                .sorted(Comparator.comparing(e -> config.getStartTimeExtractor().apply(e)))
                .collect(Collectors.toList());

        if (dayEvents.isEmpty()) {
            Div empty = new Div();
            empty.setText("Aucun événement pour ce jour");
            empty.addClassName("calendar-day-no-events");
            gridContainer.add(empty);
            return;
        }

        // We'll build a grid with 2 columns: time labels and the day column
        // We need row definitions for each time slot
        int totalRows = timeSlots.size(); // includes end marker
        StringBuilder rowTemplate = new StringBuilder("auto ");
        for (int i = 0; i < totalRows - 1; i++) {
            rowTemplate.append(timeSlots.get(i).getMinute() == 0 ? "var(--tt-row-full) " : "var(--tt-row-half) ");
        }
        rowTemplate.append("var(--tt-row-end)");
        gridContainer.getStyle().set("grid-template-columns", "64px 1fr");
        gridContainer.getStyle().set("grid-template-rows", rowTemplate.toString().trim());

        // Map events to row indices and spans
        Map<Integer, E> slotMap = new HashMap<>();
        Set<String> coveredRows = new HashSet<>();
        List<LocalTime> bookableStarts = timeSlots.subList(0, timeSlots.size() - 1);
        Map<LocalTime, Integer> rowIndexByTime = new HashMap<>();
        for (int i = 0; i < bookableStarts.size(); i++) {
            rowIndexByTime.put(bookableStarts.get(i), i);
        }

        for (E evt : dayEvents) {
            LocalTime start = config.getStartTimeExtractor().apply(evt);
            Integer rowIndex = rowIndexByTime.get(start);
            if (rowIndex != null) {
                slotMap.put(rowIndex, evt);
                int span = spanFor(evt);
                for (int r = rowIndex; r < rowIndex + span; r++) {
                    coveredRows.add("day-" + r);
                }
            }
        }

        // Header: corner and day label
        Div corner = new Div();
        corner.addClassName("timetable-grid-header");
        placeInGrid(corner, 1, 1, 1, 1);
        gridContainer.add(corner);

        Span dayLabel = new Span(currentDate.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH)));
        dayLabel.addClassName("timetable-grid-header");
        dayLabel.addClassName("timetable-grid-header-day");
        dayLabel.addClassName("text-center");
        dayLabel.addClassName("font-semibold");
        if (currentDate.equals(LocalDate.now())) {
            dayLabel.addClassName("timetable-grid-header-day--today");
        }
        placeInGrid(dayLabel, 1, 2, 1, 1);
        gridContainer.add(dayLabel);

        // Build time labels and cells
        for (int rowIndex = 0; rowIndex < bookableStarts.size(); rowIndex++) {
            LocalTime start = bookableStarts.get(rowIndex);
            // Time label
            Span timeLabel = new Span(start.getMinute() == 0 ? formatHour(start) : "");
            timeLabel.addClassName("timetable-time-label");
            timeLabel.addClassName("text-xs");
            timeLabel.addClassName("text-secondary");
            placeInGrid(timeLabel, rowIndex + 2, 1, 1, 1);
            gridContainer.add(timeLabel);

            // Cell (background + event chip if any)
            Div cell = new Div();
            cell.addClassName("timetable-bg-cell");
            cell.addClassName(start.getMinute() == 0 ? "hour-full" : "hour-half");
            if (currentDate.equals(LocalDate.now())) {
                cell.addClassName("timetable-grid-col-today");
            }
            placeInGrid(cell, rowIndex + 2, 2, 1, 1);

            // Check if this row is covered by an event
            boolean isCovered = coveredRows.contains("day-" + rowIndex);
            if (slotMap.containsKey(rowIndex)) {
                // We'll add the event chip later; for now, we just add an empty cell that will be overlapped
                // Actually, we need to add the chip on top, so we add chip separately
                // We'll add the cell first, then later add chips on top using absolute positioning or grid overlap
                // To keep it simple, we add chip as a separate component that spans rows.
                // We'll add chips after all cells are placed.
            } else {
                // Empty cell – clickable to create new event
                if (config.getIsEditable().test(null) && config.getOnEventEdit() != null) {
                    cell.addClassName("timetable-grid-cell--empty");
                    cell.addClickListener(e -> {
                        // Create new event at this day and time
                        // We'll use the day from currentDate and time from start
                        // This requires a callback to open a create dialog
                        // We can use onEventEdit with a special evt or pass day/time
                        // For simplicity, we'll use onEventEdit with a null or a new placeholder
                        // But better: we need a separate onEmptyCellClick.
                        // We'll add a new handler in config: Consumer<LocalTime> onEmptyCellClick
                        // For now, we can fire onEventEdit with a null or we can just show a notification.
                        // We'll update config to include onEmptyCellClick.
                        // I'll add that later.
                    });
                }
            }
            gridContainer.add(cell);
        }

        // Now add event chips on top (spanning rows)
        for (Map.Entry<Integer, E> entry : slotMap.entrySet()) {
            int rowIndex = entry.getKey();
            E evt = entry.getValue();
            int span = spanFor(evt);
            Component chip = buildSlotChip(evt, span);
            placeInGrid(chip, rowIndex + 2, 2, span, 1);
            gridContainer.add(chip);
        }

        // Now indicator
        if (config.isShowNowIndicator()) {
            installNowIndicator();
        }
    }

    private int spanFor(E evt) {
        LocalTime start = config.getStartTimeExtractor().apply(evt);
        LocalTime end = config.getEndTimeExtractor().apply(evt);
        int durationMinutes = (int) Duration.between(start, end).toMinutes();
        return Math.max(1, (int) Math.round((double) durationMinutes / config.getStepMinutes()));
    }

    private Component buildSlotChip(E evt, int span) {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(false);
        content.setSizeFull();
        content.addClassName("timetable-slot-content");
        content.addClassName("timetable-slot-chip");
        if (span > 1) {
            content.addClassName("timetable-grid-cell--multi-hour");
        }

        // Color from palette
        Object key = config.getCategoryKeyExtractor() != null ? config.getCategoryKeyExtractor().apply(evt) : null;
        List<String[]> palette = config.getPalette();
        int idx = key != null ? Math.floorMod(key.hashCode(), palette.size()) : 0;
        String[] colors = palette.get(idx);
        content.getStyle().set("--slot-bg", colors[0]);
        content.getStyle().set("--slot-accent", colors[1]);

        // Populate content
        if (config.getSlotContentPopulator() != null) {
            config.getSlotContentPopulator().accept(content, evt);
        } else {
            // Default: title + time
            Span title = new Span(config.getTitleExtractor().apply(evt));
            title.addClassName("timetable-slot-title");
            content.add(title);
            Span time = new Span(
                    config.getStartTimeExtractor().apply(evt).format(DateTimeFormatter.ofPattern("HH:mm")) +
                            " – " + config.getEndTimeExtractor().apply(evt).format(DateTimeFormatter.ofPattern("HH:mm"))
            );
            time.addClassName("timetable-slot-time-range");
            content.add(time);
        }

        // Actions menu
        if (config.getIsEditable().test(evt)) {
            MenuBar menu = buildActionsMenu(evt);
            content.add(menu);
        }

        // Tooltip
        String tooltip = buildTooltipText(evt);
        Tooltip.forComponent(content).setText(tooltip);

        // Click on slot
        if (config.getOnEventClick() != null) {
            content.addClickListener(e -> config.getOnEventClick().accept(evt));
        }

        return content;
    }

    private MenuBar buildActionsMenu(E evt) {
        MenuBar menuBar = new MenuBar();
        menuBar.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE, MenuBarVariant.LUMO_ICON, MenuBarVariant.LUMO_SMALL);
        menuBar.addClassName("timetable-slot-actions");
        menuBar.getElement().executeJs("this.addEventListener('click', (e) => e.stopPropagation());");

        MenuItem rootItem = menuBar.addItem(new Icon(VaadinIcon.ELLIPSIS_DOTS_V));
        SubMenu subMenu = rootItem.getSubMenu();

        if (config.getOnEventEdit() != null) {
            subMenu.addItem("Modifier", e -> config.getOnEventEdit().accept(evt));
        }
        if (config.getOnEventDelete() != null) {
            MenuItem deleteItem = subMenu.addItem("Supprimer", e -> config.getOnEventDelete().accept(evt));
            deleteItem.getStyle().set("color", "var(--lumo-error-text-color)");
        }
        return menuBar;
    }

    private String buildTooltipText(E evt) {
        StringBuilder sb = new StringBuilder();
        sb.append(config.getTitleExtractor().apply(evt));
        String desc = config.getDescriptionExtractor().apply(evt);
        if (desc != null && !desc.isBlank()) {
            sb.append("\n").append(desc);
        }
        sb.append("\n").append(config.getStartTimeExtractor().apply(evt))
                .append(" – ").append(config.getEndTimeExtractor().apply(evt));
        return sb.toString();
    }

    private String formatHour(LocalTime time) {
        return time.getHour() + "h";
    }

    private void placeInGrid(Component component, int rowStart, int colStart, int rowSpan, int colSpan) {
        component.getElement().getStyle().set("grid-row", rowStart + (rowSpan > 1 ? " / span " + rowSpan : ""));
        component.getElement().getStyle().set("grid-column", colStart + (colSpan > 1 ? " / span " + colSpan : ""));
    }

    private void installNowIndicator() {
        // Simplified version – just a red line across the day column
        // Could be implemented with JS similar to weekly, but for one column it's easier
        // We'll add a simple JS to draw a line at the current time.
        // For brevity, we skip full implementation; we can copy from WeeklyTableGrid.
        // In practice, we'd add a div with position absolute.
        // We'll implement using a similar JS logic.
        int startMinutes = config.getStartHour() * 60;
        gridContainer.getElement().executeJs(
                "const el = this; if (el._nowInterval) clearInterval(el._nowInterval);" +
                        "const update = () => {" +
                        "  const cell = el.querySelector('.timetable-bg-cell');" +
                        "  if (!cell) return;" +
                        "  const now = new Date(); const totalMin = now.getHours()*60 + now.getMinutes();" +
                        "  const startMin = " + startMinutes + ";" +
                        "  const endMin = " + (config.getEndHour()*60) + ";" +
                        "  if (totalMin < startMin || totalMin > endMin) {" +
                        "    let ind = el.querySelector('.timetable-now-indicator'); if(ind) ind.style.display='none'; return;" +
                        "  }" +
                        "  const fraction = (totalMin - startMin) / (endMin - startMin);" +
                        "  const rect = cell.getBoundingClientRect(); const totalHeight = el.scrollHeight;" +
                        "  const top = rect.top + fraction * totalHeight;" +
                        "  let ind = el.querySelector('.timetable-now-indicator');" +
                        "  if(!ind){ ind=document.createElement('div'); ind.className='timetable-now-indicator';" +
                        "    ind.innerHTML='<span class=\"timetable-now-dot\"></span>'; el.appendChild(ind); }" +
                        "  ind.style.display='block'; ind.style.top=top+'px'; ind.style.left=rect.left+'px';" +
                        "  ind.style.width=rect.width+'px';" +
                        "}; update(); el._nowInterval = setInterval(update, 60000);"
        );
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (currentDate != null && events != null) {
            buildGrid();
        }
    }
}