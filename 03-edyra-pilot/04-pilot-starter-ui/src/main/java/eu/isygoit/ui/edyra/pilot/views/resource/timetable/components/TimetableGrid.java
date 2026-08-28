package eu.isygoit.ui.edyra.pilot.views.resource.timetable.components;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.TimetableService;
import eu.isygoit.ui.edyra.pilot.views.resource.timetable.TimetableView;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TimetableGrid extends VerticalLayout {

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
        for (int h = 8; h <= 17; h++) {
            timeSlots.add(LocalTime.of(h, 0));
            timeSlots.add(LocalTime.of(h, 30));
        }
        timeSlots.add(LocalTime.of(18, 0)); // pour compléter la dernière demi-heure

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

        // En-tête des jours
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.addClassName("timetable-grid-header");
        Span emptyCorner = new Span("");
        emptyCorner.setWidth("80px");
        emptyCorner.getStyle().set("flex-shrink", "0");
        header.add(emptyCorner);
        for (DayOfWeek day : days) {
            Span dayLabel = new Span(I18n.t("timetable.day." + day.name().toLowerCase()));
            dayLabel.setWidthFull();
            dayLabel.addClassName(LumoUtility.TextAlignment.CENTER);
            dayLabel.addClassName(LumoUtility.FontWeight.SEMIBOLD);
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

            Span timeLabel = new Span(start.toString());
            timeLabel.setWidth("80px");
            timeLabel.getStyle().set("flex-shrink", "0");
            timeLabel.addClassName(LumoUtility.FontSize.XSMALL);
            timeLabel.addClassName(LumoUtility.TextColor.SECONDARY);
            if (start.getMinute() == 30) {
                timeLabel.addClassName("half-hour-label");
            }
            row.add(timeLabel);

            for (DayOfWeek day : days) {
                Div cell = new Div();
                cell.setWidthFull();
                cell.addClassName("timetable-grid-cell");
                cell.getStyle().set("border", "1px solid var(--lumo-contrast-10pct)");

                TimetableSlotDto slot;
                if (slotMap.containsKey(day)) {
                    slot = slotMap.get(day).get(start);
                } else {
                    slot = null;
                }

                if (slot != null) {
                    // Cellule occupée
                    cell.addClassName("timetable-grid-cell--occupied");
                    // Vérifier si le slot dure plus d'une heure
                    if (slot.getDurationMinutes() > 60) {
                        cell.addClassName("timetable-grid-cell--multi-hour");
                    }

                    VerticalLayout content = new VerticalLayout();
                    content.setPadding(false);
                    content.setSpacing(false);
                    content.setSizeFull();
                    content.addClassName("timetable-slot-content");

                    // Titre avec tooltip
                    String tooltip = slot.getSubjectName() + "\n" +
                            slot.getTeacherName() + " - " + slot.getRoomName() +
                            (slot.getDescription() != null ? "\n" + slot.getDescription() : "");
                    Span subject = new Span(slot.getSubjectName());
                    subject.addClassName(LumoUtility.FontWeight.SEMIBOLD);
                    subject.addClassName(LumoUtility.FontSize.XSMALL);
                    subject.getElement().setAttribute("title", tooltip);
                    content.add(subject);

                    Span teacher = new Span(slot.getTeacherName());
                    teacher.addClassName(LumoUtility.FontSize.XXSMALL);
                    teacher.addClassName(LumoUtility.TextColor.SECONDARY);
                    content.add(teacher);

                    Span room = new Span(slot.getRoomName());
                    room.addClassName(LumoUtility.FontSize.XXSMALL);
                    room.addClassName(LumoUtility.TextColor.SECONDARY);
                    content.add(room);

                    // Affichage de la plage horaire
                    if (slot.getDurationMinutes() > 60) {
                        Span timeRange = new Span(slot.getStartTime() + " - " + slot.getEndTime());
                        timeRange.addClassName("timetable-slot-time-range");
                        content.add(timeRange);
                    }

                    // Actions
                    HorizontalLayout actions = new HorizontalLayout();
                    actions.setSpacing(true);
                    actions.setVisible(false);
                    actions.addClassName("timetable-slot-actions");

                    // Vérifier si modifiable (si l'emploi du temps est actif)
                    boolean isEditable = currentTimetable.getEndDate() == null;
                    if (isEditable) {
                        Button editBtn = new Button(new Icon(VaadinIcon.EDIT));
                        editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
                        editBtn.addClickListener(e -> parentView.openUpdateSlotDialog(slot));

                        Button deleteBtn = new Button(new Icon(VaadinIcon.TRASH));
                        deleteBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
                        deleteBtn.addClickListener(e -> parentView.deleteSlot(slot));

                        actions.add(editBtn, deleteBtn);
                    }

                    content.add(actions);

                    // Survol pour afficher les actions
                    cell.addAttachListener(event -> {
                        cell.getElement().executeJs(
                                "this.addEventListener('mouseenter', function() { " +
                                        "const actions = this.querySelector('.timetable-slot-actions');" +
                                        "if (actions) actions.style.display = 'flex'; });" +
                                        "this.addEventListener('mouseleave', function() { " +
                                        "const actions = this.querySelector('.timetable-slot-actions');" +
                                        "if (actions) actions.style.display = 'none'; });"
                        );
                    });

                    cell.add(content);

                    // Clic pour modifier (si modifiable)
                    if (isEditable) {
                        cell.addClickListener(e -> parentView.openUpdateSlotDialog(slot));
                    }
                } else {
                    // Cellule vide
                    cell.addClassName("timetable-grid-cell--empty");
                    // Si l'emploi du temps est actif, on permet l'ajout
                    if (currentTimetable.getEndDate() == null) {
                        cell.addClickListener(e -> parentView.openCreateSlotDialog(day, start));
                        Span plus = new Span("+");
                        plus.addClassName(LumoUtility.FontSize.LARGE);
                        plus.addClassName(LumoUtility.TextColor.SECONDARY);
                        plus.setVisible(false);
                        cell.add(plus);
                        cell.addAttachListener(event -> {
                            cell.getElement().executeJs(
                                    "this.addEventListener('mouseenter', function() { this.querySelector('span').style.display = 'block'; });" +
                                            "this.addEventListener('mouseleave', function() { this.querySelector('span').style.display = 'none'; });"
                            );
                        });
                    }
                }

                row.add(cell);
            }
            gridContainer.add(row);
        }
    }
}