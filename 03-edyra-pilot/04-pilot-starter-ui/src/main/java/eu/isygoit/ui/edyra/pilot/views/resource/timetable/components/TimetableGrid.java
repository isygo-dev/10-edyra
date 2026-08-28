package eu.isygoit.ui.edyra.pilot.views.resource.timetable.components;

import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.contextmenu.SubMenu;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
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
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Grille hebdomadaire des emplois du temps, avec un rendu inspiré du
 * calendrier hebdomadaire de Microsoft Teams :
 * - événements en "chips" arrondies, colorées par catégorie (matière)
 * - mise en évidence de la colonne du jour courant
 * - ligne indicatrice de l'heure actuelle, mise à jour côté client
 * - actions (modifier / supprimer) regroupées dans un menu "..." au survol,
 *   au lieu de deux boutons distincts
 */
public class TimetableGrid extends VerticalLayout {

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

        // Génération des plages horaires toutes les 30 minutes (8h00 - 18h00)
        for (int h = 0; h <= 22; h++) {
            timeSlots.add(LocalTime.of(h, 0));
            timeSlots.add(LocalTime.of(h, 30));
        }
        timeSlots.add(LocalTime.of(23, 0)); // pour compléter la dernière demi-heure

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

        DayOfWeek[] days = {DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY};
        DayOfWeek today = LocalDate.now().getDayOfWeek();

        // Regrouper les créneaux par jour et heure de début
        Map<DayOfWeek, Map<LocalTime, TimetableSlotDto>> slotMap =
                currentTimetable.getSlots().stream()
                        .collect(Collectors.groupingBy(
                                TimetableSlotDto::getDayOfWeek,
                                Collectors.toMap(
                                        TimetableSlotDto::getStartTime,
                                        s -> s,
                                        (a, b) -> a
                                )
                        ));

        // En-tête des jours, avec surbrillance du jour courant (comme Teams)
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.addClassName("timetable-grid-header");
        Span emptyCorner = new Span("");
        emptyCorner.setWidth("64px");
        emptyCorner.getStyle().set("flex-shrink", "0");
        header.add(emptyCorner);
        for (DayOfWeek day : days) {
            Span dayLabel = new Span(I18n.t("timetable.day." + day.name().toLowerCase()));
            dayLabel.setWidthFull();
            dayLabel.addClassName("timetable-grid-header-day");
            dayLabel.addClassName(LumoUtility.TextAlignment.CENTER);
            dayLabel.addClassName(LumoUtility.FontWeight.SEMIBOLD);
            if (day == today) {
                dayLabel.addClassName("timetable-grid-header-day--today");
            }
            header.add(dayLabel);
        }
        gridContainer.add(header);

        // Lignes horaires
        for (LocalTime start : timeSlots) {
            HorizontalLayout row = new HorizontalLayout();
            row.setWidthFull();
            row.addClassName("timetable-grid-row");
            if (start.getMinute() == 0) {
                row.addClassName("hour-full");
            } else {
                row.addClassName("hour-half");
            }

            // Comme Teams, le libellé n'apparaît qu'au sommet de chaque heure pleine
            Span timeLabel = new Span(start.getMinute() == 0 ? formatHour(start) : "");
            timeLabel.setWidth("64px");
            timeLabel.getStyle().set("flex-shrink", "0");
            timeLabel.addClassName("timetable-time-label");
            timeLabel.addClassName(LumoUtility.FontSize.XSMALL);
            timeLabel.addClassName(LumoUtility.TextColor.SECONDARY);
            row.add(timeLabel);

            for (DayOfWeek day : days) {
                Div cell = new Div();
                cell.setWidthFull();
                cell.addClassName("timetable-grid-cell");
                if (day == today) {
                    cell.addClassName("timetable-grid-col-today");
                }

                TimetableSlotDto slot = slotMap.containsKey(day) ? slotMap.get(day).get(start) : null;

                if (slot != null) {
                    buildOccupiedCell(cell, slot);
                } else {
                    buildEmptyCell(cell, day, start);
                }

                row.add(cell);
            }
            gridContainer.add(row);
        }

        installNowIndicator();
    }

    private void buildOccupiedCell(Div cell, TimetableSlotDto slot) {
        cell.addClassName("timetable-grid-cell--occupied");
        if (slot.getDurationMinutes() > 60) {
            cell.addClassName("timetable-grid-cell--multi-hour");
        }

        String[] colors = categoryColors(slot);
        cell.getStyle().set("--slot-bg", colors[0]);
        cell.getStyle().set("--slot-accent", colors[1]);

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(false);
        content.setSizeFull();
        content.addClassName("timetable-slot-content");

        String tooltip = slot.getSubjectName() + "\n" +
                slot.getTeacherName() + " - " + slot.getRoomName() +
                (slot.getDescription() != null ? "\n" + slot.getDescription() : "");

        Span subject = new Span(slot.getSubjectName());
        subject.addClassName("timetable-slot-title");
        subject.getElement().setAttribute("title", tooltip);
        content.add(subject);

        boolean compact = slot.getDurationMinutes() <= 30;
        if (!compact) {
            Span meta = new Span(slot.getRoomName() + " · " + slot.getTeacherName());
            meta.addClassName("timetable-slot-meta");
            content.add(meta);
        }

        if (slot.getDurationMinutes() > 60) {
            Span timeRange = new Span(slot.getStartTime() + " – " + slot.getEndTime());
            timeRange.addClassName("timetable-slot-time-range");
            content.add(timeRange);
        }

        boolean isEditable = currentTimetable.getEndDate() == null;
        if (isEditable) {
            content.add(buildActionsMenu(slot));
        }

        cell.add(content);

        if (isEditable) {
            cell.addClickListener(e -> parentView.openUpdateSlotDialog(slot));
        }
    }

    /**
     * Menu "..." façon Teams regroupant les actions du créneau, affiché au
     * survol de la cellule (voir CSS), à la place des deux boutons séparés.
     */
    private MenuBar buildActionsMenu(TimetableSlotDto slot) {
        MenuBar menuBar = new MenuBar();
        menuBar.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE, MenuBarVariant.LUMO_ICON, MenuBarVariant.LUMO_SMALL);
        menuBar.addClassName("timetable-slot-actions");
        // Empêche l'ouverture du menu de déclencher aussi le clic de la cellule (modification)
        menuBar.getElement().executeJs("this.addEventListener('click', (e) => e.stopPropagation());");

        MenuItem rootItem = menuBar.addItem(new Icon(VaadinIcon.ELLIPSIS_DOTS_V));
        SubMenu subMenu = rootItem.getSubMenu();
        subMenu.addItem(I18n.t("timetable.slot.action.edit"), e -> parentView.openUpdateSlotDialog(slot));
        MenuItem deleteItem = subMenu.addItem(I18n.t("timetable.slot.action.delete"), e -> parentView.deleteSlot(slot));
        deleteItem.getStyle().set("color", "var(--lumo-error-text-color)");

        return menuBar;
    }

    private void buildEmptyCell(Div cell, DayOfWeek day, LocalTime start) {
        cell.addClassName("timetable-grid-cell--empty");
        if (currentTimetable.getEndDate() == null) {
            cell.addClickListener(e -> parentView.openCreateSlotDialog(day, start));
            Span plus = new Span("+");
            plus.addClassName("timetable-empty-plus");
            cell.add(plus);
        }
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
     * dans le calendrier hebdomadaire de Teams : positionnée en fonction de
     * l'heure du navigateur, limitée à la colonne du jour courant, et
     * rafraîchie toutes les minutes tant que la grille reste affichée.
     */
    private void installNowIndicator() {
        gridContainer.getElement().executeJs(
                "const el = this;" +
                        "if (el._nowInterval) { clearInterval(el._nowInterval); }" +
                        "const update = () => {" +
                        "  const rows = Array.from(el.querySelectorAll('.timetable-grid-row'));" +
                        "  if (!rows.length) return;" +
                        "  let indicator = el.querySelector('.timetable-now-indicator');" +
                        "  const now = new Date();" +
                        "  const totalMin = now.getHours() * 60 + now.getMinutes();" +
                        "  const startMin = 8 * 60, endMin = 18 * 60;" +
                        "  const jsDay = now.getDay();" + // 0=dim..6=sam
                        "  const colIndex = jsDay === 0 ? -1 : jsDay - 1;" + // lun=0 ... sam=5, dim caché
                        "  if (totalMin < startMin || totalMin > endMin || colIndex < 0) {" +
                        "    if (indicator) indicator.style.display = 'none';" +
                        "    return;" +
                        "  }" +
                        "  const firstRow = rows[0];" +
                        "  let totalHeight = 0;" +
                        "  rows.forEach(r => totalHeight += r.offsetHeight);" +
                        "  const fraction = (totalMin - startMin) / (endMin - startMin);" +
                        "  const top = firstRow.offsetTop + fraction * totalHeight;" +
                        "  const gutterWidth = firstRow.children[0] ? firstRow.children[0].offsetWidth : 64;" +
                        "  const dayCells = firstRow.children.length - 1;" +
                        "  const colWidth = dayCells > 0 ? (firstRow.offsetWidth - gutterWidth) / dayCells : 0;" +
                        "  if (!indicator) {" +
                        "    indicator = document.createElement('div');" +
                        "    indicator.className = 'timetable-now-indicator';" +
                        "    indicator.innerHTML = '<span class=\"timetable-now-dot\"></span>';" +
                        "    el.appendChild(indicator);" +
                        "  }" +
                        "  indicator.style.display = 'block';" +
                        "  indicator.style.top = top + 'px';" +
                        "  indicator.style.left = (gutterWidth + colIndex * colWidth) + 'px';" +
                        "  indicator.style.width = colWidth + 'px';" +
                        "};" +
                        "update();" +
                        "el._nowInterval = setInterval(update, 60000);"
        );
    }
}