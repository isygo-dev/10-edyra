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
import java.time.temporal.ChronoUnit;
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

        // Génération des plages horaires (8h-18h par tranche de 30 min)
        for (int h = 8; h < 18; h++) {
            timeSlots.add(LocalTime.of(h, 0));
            timeSlots.add(LocalTime.of(h, 30));
        }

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

        // Créer une map pour accéder aux créneaux par jour
        Map<DayOfWeek, List<TimetableSlotDto>> slotsByDay = currentTimetable.getSlots().stream()
                .collect(Collectors.groupingBy(TimetableSlotDto::getDayOfWeek));

        // Construire une grille CSS
        gridContainer.getStyle().set("display", "grid");
        gridContainer.getStyle().set("grid-template-columns", "80px repeat(" + days.length + ", 1fr)");
        gridContainer.getStyle().set("grid-auto-rows", "30px"); // 30px par demi-heure

        // En-tête
        Div header = new Div();
        header.getStyle().set("display", "contents");
        // Cellule vide pour le coin
        Div corner = new Div();
        corner.setText("");
        corner.getStyle().set("grid-column", "1");
        corner.getStyle().set("grid-row", "1");
        corner.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        header.add(corner);

        for (int i = 0; i < days.length; i++) {
            Div dayHeader = new Div();
            dayHeader.setText(I18n.t("timetable.day." + days[i].name().toLowerCase()));
            dayHeader.getStyle().set("grid-column", String.valueOf(i + 2));
            dayHeader.getStyle().set("grid-row", "1");
            dayHeader.addClassName(LumoUtility.TextAlignment.CENTER);
            dayHeader.addClassName(LumoUtility.FontWeight.SEMIBOLD);
            dayHeader.addClassName(LumoUtility.Background.CONTRAST_5);
            dayHeader.getStyle().set("padding", "4px");
            dayHeader.getStyle().set("border-bottom", "1px solid var(--lumo-contrast-10pct)");
            header.add(dayHeader);
        }
        gridContainer.add(header);

        // Pour chaque créneau horaire, créer une ligne
        for (int rowIndex = 0; rowIndex < timeSlots.size(); rowIndex++) {
            LocalTime start = timeSlots.get(rowIndex);
            int row = rowIndex + 2; // +2 car row 1 est l'en-tête

            // Cellule d'heure
            Div timeCell = new Div();
            timeCell.setText(start.toString());
            timeCell.getStyle().set("grid-column", "1");
            timeCell.getStyle().set("grid-row", String.valueOf(row));
            timeCell.addClassName(LumoUtility.FontSize.XSMALL);
            timeCell.addClassName(LumoUtility.TextColor.SECONDARY);
            timeCell.getStyle().set("padding", "2px 4px");
            timeCell.getStyle().set("border-right", "1px solid var(--lumo-contrast-10pct)");
            gridContainer.add(timeCell);

            // Pour chaque jour
            for (int dayIndex = 0; dayIndex < days.length; dayIndex++) {
                DayOfWeek day = days[dayIndex];
                int col = dayIndex + 2;

                // Chercher un créneau qui commence à cette heure ou qui est en cours
                TimetableSlotDto slot = null;
                if (slotsByDay.containsKey(day)) {
                    for (TimetableSlotDto s : slotsByDay.get(day)) {
                        if (s.getStartTime().equals(start)) {
                            slot = s;
                            break;
                        }
                    }
                }

                if (slot != null) {
                    // Calculer le nombre de lignes à occuper (durée en minutes / 30)
                    long durationMinutes = ChronoUnit.MINUTES.between(slot.getStartTime(), slot.getEndTime());
                    int rowSpan = (int) Math.ceil(durationMinutes / 30.0);
                    if (rowSpan < 1) rowSpan = 1;

                    Div cell = new Div();
                    cell.getStyle().set("grid-column", String.valueOf(col));
                    cell.getStyle().set("grid-row", row + " / span " + rowSpan);
                    cell.addClassName("timetable-grid-cell");
                    cell.addClassName("timetable-grid-cell--occupied");
                    cell.getStyle().set("border", "1px solid var(--lumo-contrast-10pct)");
                    cell.getStyle().set("background", "var(--lumo-primary-color-10pct)");
                    cell.getStyle().set("cursor", "pointer");
                    cell.getStyle().set("overflow", "hidden");
                    cell.getStyle().set("position", "relative");

                    // Contenu
                    VerticalLayout content = new VerticalLayout();
                    content.setPadding(false);
                    content.setSpacing(false);
                    content.setSizeFull();
                    content.addClassName("timetable-slot-content");

                    Span subject = new Span(slot.getSubjectName());
                    subject.addClassName(LumoUtility.FontWeight.SEMIBOLD);
                    subject.addClassName(LumoUtility.FontSize.XSMALL);
                    content.add(subject);

                    Span teacher = new Span(slot.getTeacherName());
                    teacher.addClassName(LumoUtility.FontSize.XXSMALL);
                    teacher.addClassName(LumoUtility.TextColor.SECONDARY);
                    content.add(teacher);

                    Span room = new Span(slot.getRoomName());
                    room.addClassName(LumoUtility.FontSize.XXSMALL);
                    room.addClassName(LumoUtility.TextColor.SECONDARY);
                    content.add(room);

                    // Tooltip avec détails
                    String tooltip = slot.getSubjectName() + "\n" +
                            "Enseignant: " + slot.getTeacherName() + "\n" +
                            "Salle: " + slot.getRoomName() + "\n" +
                            "Horaire: " + slot.getStartTime() + " - " + slot.getEndTime();
                    if (slot.getDescription() != null && !slot.getDescription().isEmpty()) {
                        tooltip += "\n" + slot.getDescription();
                    }
                    cell.getElement().setAttribute("title", tooltip);

                    // Boutons d'action
                    HorizontalLayout actions = new HorizontalLayout();
                    actions.setSpacing(true);
                    actions.setVisible(false);
                    actions.addClassName("timetable-slot-actions");

                    Button editBtn = new Button(new Icon(VaadinIcon.EDIT));
                    editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
                    TimetableSlotDto finalSlot = slot;
                    editBtn.addClickListener(e -> parentView.openUpdateSlotDialog(finalSlot));

                    Button deleteBtn = new Button(new Icon(VaadinIcon.TRASH));
                    deleteBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
                    deleteBtn.addClickListener(e -> parentView.deleteSlot(finalSlot));

                    actions.add(editBtn, deleteBtn);
                    content.add(actions);

                    cell.add(content);
                    cell.addClickListener(e -> parentView.openUpdateSlotDialog(finalSlot));

                    // Gérer le survol pour les actions
                    cell.addAttachListener(event -> {
                        cell.getElement().executeJs(
                                "this.addEventListener('mouseenter', function() { this.querySelector('.timetable-slot-actions').style.display = 'flex'; });" +
                                        "this.addEventListener('mouseleave', function() { this.querySelector('.timetable-slot-actions').style.display = 'none'; });"
                        );
                    });

                    gridContainer.add(cell);
                } else {
                    // Cellule vide (pas de créneau à cette heure)
                    Div emptyCell = new Div();
                    emptyCell.getStyle().set("grid-column", String.valueOf(col));
                    emptyCell.getStyle().set("grid-row", String.valueOf(row));
                    emptyCell.addClassName("timetable-grid-cell");
                    emptyCell.addClassName("timetable-grid-cell--empty");
                    emptyCell.getStyle().set("border", "1px solid var(--lumo-contrast-10pct)");
                    emptyCell.getStyle().set("cursor", "pointer");
                    emptyCell.getStyle().set("position", "relative");
                    emptyCell.addClickListener(e -> parentView.openCreateSlotDialog(day, start));

                    // Ajouter un "+" au survol
                    Span plus = new Span("+");
                    plus.addClassName(LumoUtility.FontSize.LARGE);
                    plus.addClassName(LumoUtility.TextColor.SECONDARY);
                    plus.setVisible(false);
                    emptyCell.add(plus);
                    emptyCell.addAttachListener(event -> {
                        emptyCell.getElement().executeJs(
                                "this.addEventListener('mouseenter', function() { this.querySelector('span').style.display = 'block'; });" +
                                        "this.addEventListener('mouseleave', function() { this.querySelector('span').style.display = 'none'; });"
                        );
                    });

                    gridContainer.add(emptyCell);
                }
            }
        }
    }
}