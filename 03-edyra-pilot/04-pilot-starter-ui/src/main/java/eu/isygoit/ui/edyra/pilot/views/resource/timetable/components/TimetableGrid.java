package eu.isygoit.ui.edyra.pilot.views.resource.timetable.components;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.contextmenu.SubMenu;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.TimetableService;
import eu.isygoit.ui.edyra.pilot.views.resource.timetable.TimetableView;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Grille hebdomadaire des emplois du temps, avec un rendu inspiré du
 * calendrier hebdomadaire de Microsoft Teams, construite sur une vraie
 * grille CSS (et non plus une pile de lignes flex) afin que :
 * - chaque créneau occupe visuellement toute sa durée (grid-row en span),
 *   au lieu d'une seule case quelle que soit la durée ;
 * - les lignes de demi-heure restent visibles mais plus discrètes que
 *   les lignes d'heure pleine ;
 * - chaque créneau porte une infobulle Vaadin détaillée (matière,
 *   enseignant, salle, horaires, description).
 */
public class TimetableGrid extends VerticalLayout {

    private static final int SLOT_MINUTES = 30;

    /** Palette façon catégories Outlook/Teams : {fond pastel, couleur d'accent}. */
    private static final String[][] CATEGORY_PALETTE = {
            {"#E3F2FD", "#1976D2"}, // bleu
            {"#F3E5F5", "#8E24AA"}, // violet
            {"#E8F5E9", "#2E7D32"}, // vert
            {"#FFF3E0", "#EF6C00"}, // orange
            {"#FCE4EC", "#C2185B"}, // rose
            {"#E0F7FA", "#00838F"}, // sarcelle
            {"#FFF8E1", "#F9A825"}, // jaune
            {"#EDE7F6", "#5E35B1"}, // indigo
    };

    private static final DayOfWeek[] DAYS = {DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY};

    private final TimetableView parentView;
    private final TimetableService service;

    private TimetableDto currentTimetable;
    private final Div gridContainer = new Div();
    private final List<LocalTime> timeSlots = new ArrayList<>();

    public TimetableGrid(TimetableView parentView, TimetableService service) {
        this.parentView = parentView;
        this.service = service;
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("timetable-grid-wrapper");

        // Génération des plages horaires toutes les 30 minutes
        for (int h = 7; h <= 19; h++) {
            timeSlots.add(LocalTime.of(h, 0));
            timeSlots.add(LocalTime.of(h, 30));
        }
        timeSlots.add(LocalTime.of(20, 0)); // repère de clôture, sans créneau réservable

        gridContainer.setWidthFull();
        gridContainer.addClassName("timetable-grid");
        add(gridContainer);
    }

    public void setTimetable(TimetableDto timetable) {
        this.currentTimetable = timetable;
        buildGrid();
    }

    private void buildGrid() {
        gridContainer.removeAll();
        if (currentTimetable == null || currentTimetable.getSlots() == null) {
            Div empty = new Div();
            empty.setText(I18n.t("timetable.grid.empty"));
            empty.addClassName(LumoUtility.TextColor.SECONDARY);
            empty.addClassName(LumoUtility.Padding.LARGE);
            gridContainer.add(empty);
            return;
        }

        DayOfWeek today = LocalDate.now().getDayOfWeek();

        // Le dernier repère horaire ne sert qu'à afficher le libellé de clôture (ex. "23h") :
        // aucun créneau ne peut y démarrer.
        List<LocalTime> bookableStarts = timeSlots.subList(0, timeSlots.size() - 1);
        LocalTime endMarker = timeSlots.get(timeSlots.size() - 1);

        Map<LocalTime, Integer> rowIndexByTime = new HashMap<>();
        for (int i = 0; i < bookableStarts.size(); i++) {
            rowIndexByTime.put(bookableStarts.get(i), i);
        }

        // Créneaux indexés par jour + ligne de départ, et ensemble des lignes couvertes
        // par un créneau qui s'étend sur plusieurs blocs de 30 minutes.
        Map<DayOfWeek, Map<Integer, TimetableSlotDto>> slotsByDayRow = new HashMap<>();
        Set<String> coveredRows = new HashSet<>(); // clé "JOUR-indexDeLigne"
        for (TimetableSlotDto slot : currentTimetable.getSlots()) {
            Integer rowIndex = rowIndexByTime.get(slot.getStartTime());
            if (rowIndex == null) {
                continue; // créneau en dehors de la plage affichée
            }
            slotsByDayRow.computeIfAbsent(slot.getDayOfWeek(), d -> new HashMap<>()).put(rowIndex, slot);
            int span = spanFor(slot);
            for (int r = rowIndex; r < rowIndex + span; r++) {
                coveredRows.add(slot.getDayOfWeek().name() + "-" + r);
            }
        }

        // ─── Colonnes fixes + une hauteur de ligne par bloc de 30 minutes ───
        // Les hauteurs pointent vers des variables CSS (voir edyra-pilot.css) afin que
        // les media queries responsives puissent les redéfinir sans reconstruire la grille.
        StringBuilder rowTemplate = new StringBuilder("auto "); // ligne 1 : en-tête des jours
        for (LocalTime start : bookableStarts) {
            rowTemplate.append(start.getMinute() == 0 ? "var(--tt-row-full) " : "var(--tt-row-half) ");
        }
        rowTemplate.append("var(--tt-row-end)"); // ligne de clôture
        gridContainer.getStyle().set("grid-template-columns", "64px repeat(6, 1fr)");
        gridContainer.getStyle().set("grid-template-rows", rowTemplate.toString().trim());

        buildHeader(today);

        for (int rowIndex = 0; rowIndex < bookableStarts.size(); rowIndex++) {
            LocalTime start = bookableStarts.get(rowIndex);
            buildTimeLabel(start, rowIndex, false);

            for (int dayIndex = 0; dayIndex < DAYS.length; dayIndex++) {
                DayOfWeek day = DAYS[dayIndex];
                boolean isStart = slotsByDayRow.containsKey(day) && slotsByDayRow.get(day).containsKey(rowIndex);
                boolean isCovered = coveredRows.contains(day.name() + "-" + rowIndex);

                // On pose toujours une cellule de fond : c'est elle qui porte les lignes de la grille
                // (pleine heure bien visible, demi-heure plus discrète) et le clic "+" quand elle est libre.
                buildBackgroundCell(day, dayIndex, rowIndex, start, today, isStart || isCovered);

                if (isStart) {
                    TimetableSlotDto slot = slotsByDayRow.get(day).get(rowIndex);
                    buildSlotChip(slot, dayIndex, rowIndex, spanFor(slot));
                }
            }
        }

        buildTimeLabel(endMarker, bookableStarts.size(), true);
        installNowIndicator();
    }

    private int spanFor(TimetableSlotDto slot) {
        return Math.max(1, (int) Math.round(slot.getDurationMinutes() / (double) SLOT_MINUTES));
    }

    private void buildHeader(DayOfWeek today) {
        Div corner = new Div();
        corner.addClassName("timetable-grid-header");
        placeInGrid(corner, 1, 1, 1, 1);
        gridContainer.add(corner);

        for (int dayIndex = 0; dayIndex < DAYS.length; dayIndex++) {
            DayOfWeek day = DAYS[dayIndex];
            Span dayLabel = new Span(I18n.t("timetable.day." + day.name().toLowerCase()));
            dayLabel.addClassName("timetable-grid-header");
            dayLabel.addClassName("timetable-grid-header-day");
            dayLabel.addClassName(LumoUtility.TextAlignment.CENTER);
            dayLabel.addClassName(LumoUtility.FontWeight.SEMIBOLD);
            if (day == today) {
                dayLabel.addClassName("timetable-grid-header-day--today");
            }
            placeInGrid(dayLabel, 1, dayIndex + 2, 1, 1);
            gridContainer.add(dayLabel);
        }
    }

    private void buildTimeLabel(LocalTime time, int rowIndex, boolean isClosingLabel) {
        Span timeLabel = new Span(time.getMinute() == 0 ? formatHour(time) : "");
        timeLabel.addClassName("timetable-time-label");
        if (isClosingLabel) {
            timeLabel.addClassName("timetable-time-label--end");
        }
        timeLabel.addClassName(LumoUtility.FontSize.XSMALL);
        timeLabel.addClassName(LumoUtility.TextColor.SECONDARY);
        placeInGrid(timeLabel, rowIndex + 2, 1, 1, 1);
        gridContainer.add(timeLabel);
    }

    private void buildBackgroundCell(DayOfWeek day, int dayIndex, int rowIndex, LocalTime start,
                                     DayOfWeek today, boolean occupied) {
        Div cell = new Div();
        cell.addClassName("timetable-bg-cell");
        cell.addClassName(start.getMinute() == 0 ? "hour-full" : "hour-half");
        if (day == today) {
            cell.addClassName("timetable-grid-col-today");
        }
        placeInGrid(cell, rowIndex + 2, dayIndex + 2, 1, 1);

        if (!occupied && currentTimetable.getEndDate() == null) {
            cell.addClassName("timetable-grid-cell--empty");
            cell.addClickListener(e -> parentView.openCreateSlotDialog(day, start));
            Span plus = new Span("+");
            plus.addClassName("timetable-empty-plus");
            cell.add(plus);
        }

        gridContainer.add(cell);
    }

    private void buildSlotChip(TimetableSlotDto slot, int dayIndex, int rowIndex, int span) {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(false);
        content.setSizeFull();
        content.addClassName("timetable-slot-content");
        content.addClassName("timetable-slot-chip");
        if (span > 1) {
            content.addClassName("timetable-grid-cell--multi-hour");
        }

        String[] colors = categoryColors(slot);
        content.getStyle().set("--slot-bg", colors[0]);
        content.getStyle().set("--slot-accent", colors[1]);

        Span subject = new Span(slot.getSubjectName());
        subject.addClassName("timetable-slot-title");
        content.add(subject);

        if (span > 1) {
            Span meta = new Span(slot.getRoomName() + " · " + slot.getTeacherName());
            meta.addClassName("timetable-slot-meta");
            content.add(meta);
        }

        if (span > 2) {
            Span timeRange = new Span(slot.getStartTime() + " – " + slot.getEndTime());
            timeRange.addClassName("timetable-slot-time-range");
            content.add(timeRange);
        }

        boolean isEditable = currentTimetable.getEndDate() == null;
        if (isEditable) {
            content.add(buildActionsMenu(slot));
        }

        // Infobulle Vaadin détaillée : remplace l'ancien attribut "title" natif, plus lent
        // et beaucoup moins soigné visuellement.
        Tooltip.forComponent(content).setText(buildTooltipText(slot));

        placeInGrid(content, rowIndex + 2, dayIndex + 2, span, 1);

        if (isEditable) {
            content.getElement().addEventListener("click", e -> parentView.openUpdateSlotDialog(slot));
        }

        gridContainer.add(content);
    }

    private String buildTooltipText(TimetableSlotDto slot) {
        StringBuilder sb = new StringBuilder();
        sb.append(slot.getSubjectName())
                .append(" • ").append(slot.getTeacherName())
                .append(" • ").append(slot.getRoomName())
                .append(" • ").append(slot.getStartTime()).append("–").append(slot.getEndTime());
        if (slot.getDescription() != null && !slot.getDescription().isBlank()) {
            sb.append(" — ").append(slot.getDescription());
        }
        return sb.toString();
    }

    /**
     * Menu "..." façon Teams regroupant les actions du créneau, affiché au
     * survol de la cellule (voir CSS), à la place des deux boutons séparés.
     */
    private MenuBar buildActionsMenu(TimetableSlotDto slot) {
        MenuBar menuBar = new MenuBar();
        menuBar.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE, MenuBarVariant.LUMO_ICON, MenuBarVariant.LUMO_SMALL);
        menuBar.addClassName("timetable-slot-actions");
        // Empêche l'ouverture du menu de déclencher aussi le clic du créneau (modification)
        menuBar.getElement().executeJs("this.addEventListener('click', (e) => e.stopPropagation());");

        MenuItem rootItem = menuBar.addItem(new Icon(VaadinIcon.ELLIPSIS_DOTS_V));
        SubMenu subMenu = rootItem.getSubMenu();
        subMenu.addItem(I18n.t("timetable.slot.action.edit"), e -> parentView.openUpdateSlotDialog(slot));
        MenuItem deleteItem = subMenu.addItem(I18n.t("timetable.slot.action.delete"), e -> parentView.deleteSlot(slot));
        deleteItem.getStyle().set("color", "var(--lumo-error-text-color)");

        return menuBar;
    }

    private void placeInGrid(Component component, int rowStart, int colStart, int rowSpan, int colSpan) {
        component.getElement().getStyle().set("grid-row", rowStart + (rowSpan > 1 ? " / span " + rowSpan : ""));
        component.getElement().getStyle().set("grid-column", colStart + (colSpan > 1 ? " / span " + colSpan : ""));
    }

    private String[] categoryColors(TimetableSlotDto slot) {
        Object key = slot.getSubjectId() != null ? slot.getSubjectId() : slot.getSubjectName();
        int idx = key != null ? Math.floorMod(key.hashCode(), CATEGORY_PALETTE.length) : 0;
        return CATEGORY_PALETTE[idx];
    }

    private String formatHour(LocalTime time) {
        return time.getHour() + "h";
    }

    /**
     * Ajoute (ou met à jour) la ligne rouge indiquant l'heure actuelle, comme
     * dans le calendrier hebdomadaire de Teams : limitée à la colonne du jour
     * courant, et rafraîchie toutes les minutes. Les bornes sont déduites de
     * la plage réellement affichée (timeSlots), et non plus figées à 8h-18h.
     */
    private void installNowIndicator() {
        int startMinutes = timeSlots.get(0).getHour() * 60 + timeSlots.get(0).getMinute();

        gridContainer.getElement().executeJs(
                "const el = this;" +
                        "if (el._nowInterval) { clearInterval(el._nowInterval); }" +
                        "const update = () => {" +
                        "  const dayCells = Array.from(el.querySelectorAll('.timetable-bg-cell'))" +
                        "      .filter(c => getComputedStyle(c).gridColumnStart === '2');" + // colonne du lundi, sert de référence
                        "  if (!dayCells.length) return;" +
                        "  let indicator = el.querySelector('.timetable-now-indicator');" +
                        "  const now = new Date();" +
                        "  const totalMin = now.getHours() * 60 + now.getMinutes();" +
                        "  const startMin = " + startMinutes + ";" +
                        "  const endMin = startMin + dayCells.length * 30;" +
                        "  const jsDay = now.getDay();" + // 0=dim..6=sam
                        "  const colIndex = jsDay === 0 ? -1 : jsDay - 1;" + // lun=0 ... sam=5, dim caché
                        "  if (totalMin < startMin || totalMin > endMin || colIndex < 0) {" +
                        "    if (indicator) indicator.style.display = 'none';" +
                        "    return;" +
                        "  }" +
                        "  const firstCell = dayCells[0];" +
                        "  let totalHeight = 0;" +
                        "  dayCells.forEach(c => totalHeight += c.offsetHeight);" +
                        "  const fraction = (totalMin - startMin) / (endMin - startMin);" +
                        "  const top = firstCell.offsetTop + fraction * totalHeight;" +
                        "  const gridRect = el.getBoundingClientRect();" +
                        "  const firstColRect = firstCell.getBoundingClientRect();" +
                        "  const colWidth = firstColRect.width;" +
                        "  const gutter = firstColRect.left - gridRect.left;" +
                        "  if (!indicator) {" +
                        "    indicator = document.createElement('div');" +
                        "    indicator.className = 'timetable-now-indicator';" +
                        "    indicator.innerHTML = '<span class=\"timetable-now-dot\"></span>';" +
                        "    el.appendChild(indicator);" +
                        "  }" +
                        "  indicator.style.display = 'block';" +
                        "  indicator.style.top = top + 'px';" +
                        "  indicator.style.left = (gutter + colIndex * colWidth) + 'px';" +
                        "  indicator.style.width = colWidth + 'px';" +
                        "};" +
                        "update();" +
                        "el._nowInterval = setInterval(update, 60000);"
        );
    }
}