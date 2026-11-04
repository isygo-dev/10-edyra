package eu.isygoit.ui.edyra.pilot.views.academic.room.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.dto.data.RoomAvailabilityPeriodDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

final class AvailabilityClosuresDialog extends PilotActionDialog {

    private final List<RoomAvailabilityPeriodDto> periods = new ArrayList<>();
    private final List<LocalDate> dates = new ArrayList<>();
    private final BiConsumer<List<RoomAvailabilityPeriodDto>, List<LocalDate>> onSave;
    private final ComboBox<DayOfWeek> day = new ComboBox<>(I18n.t("room.field.availability.day"));
    private final TimePicker start = new TimePicker(I18n.t("room.field.availability.start"));
    private final TimePicker end = new TimePicker(I18n.t("room.field.availability.end"));
    private final DatePicker validFrom = new DatePicker(I18n.t("room.field.availability.valid.from"));
    private final DatePicker validUntil = new DatePicker(I18n.t("room.field.availability.valid.until"));
    private final Button savePeriod = new Button(I18n.t("room.availability.period.add"),
            event -> savePeriod());
    private final Button cancelPeriodEdit = new Button(I18n.t("common.cancel"),
            event -> clearPeriodEditor());
    private final Span periodError = errorText();
    private final Grid<RoomAvailabilityPeriodDto> periodGrid = new Grid<>();
    private final TextField closedDateInput = new TextField(I18n.t("room.closed.date.input"));
    private final DatePicker closedDatePicker = new DatePicker(I18n.t("room.closed.date.calendar"));
    private final Button saveClosedDate = new Button(I18n.t("room.closed.date.add"),
            event -> saveClosedDate());
    private final Button cancelClosedDateEdit = new Button(I18n.t("common.cancel"),
            event -> clearClosedDateEditor());
    private final Span closedDateError = errorText();
    private final Grid<LocalDate> closedDateGrid = new Grid<>();
    private RoomAvailabilityPeriodDto editingPeriod;
    private LocalDate editingClosedDate;

    AvailabilityClosuresDialog(List<RoomAvailabilityPeriodDto> availabilityPeriods,
                               List<LocalDate> closedDates,
                               BiConsumer<List<RoomAvailabilityPeriodDto>, List<LocalDate>> onSave) {
        super(I18n.t("room.availability.dialog.title"));
        this.periods.addAll(AbstractRoomFormDialog.copyAvailabilityPeriods(availabilityPeriods));
        this.dates.addAll(closedDates);
        this.onSave = onSave;

        setWidth("min(1100px, 96vw)");
        setCloseOnOutsideClick(false);
        setOkButtonText(I18n.t("room.availability.dialog.save"));

        configureAvailabilityEditor();
        configureClosedDateEditor();

        VerticalLayout content = new VerticalLayout(
                new Span(I18n.t("room.field.availability.periods")),
                createAvailabilityForm(), periodError, periodGrid,
                new Span(I18n.t("room.field.closed.dates")),
                createClosedDateForm(), closedDateError, closedDateGrid);
        content.setPadding(false);
        content.setWidthFull();
        addContent(content);
        refreshPeriodGrid();
        refreshClosedDateGrid();
    }

    private void configureAvailabilityEditor() {
        day.setItems(DayOfWeek.values());
        day.setItemLabelGenerator(value -> I18n.t("timetable.day." + value.name()));
        day.setRequired(true);
        start.setRequired(true);
        end.setRequired(true);
        cancelPeriodEdit.setVisible(false);

        periodGrid.addColumn(period -> I18n.t("timetable.day." + period.getDayOfWeek().name()))
                .setHeader(I18n.t("room.field.availability.day"));
        periodGrid.addColumn(period -> period.getStartTime().toString())
                .setHeader(I18n.t("room.field.availability.start"));
        periodGrid.addColumn(period -> period.getEndTime().toString())
                .setHeader(I18n.t("room.field.availability.end"));
        periodGrid.addColumn(period -> period.getValidFrom() == null ? "" : period.getValidFrom().toString())
                .setHeader(I18n.t("room.field.availability.valid.from"));
        periodGrid.addColumn(period -> period.getValidUntil() == null ? "" : period.getValidUntil().toString())
                .setHeader(I18n.t("room.field.availability.valid.until"));
        periodGrid.addComponentColumn(this::periodActions)
                .setHeader(I18n.t("room.availability.actions"));
        periodGrid.setWidthFull();
        periodGrid.setHeight("16rem");
    }

    private FormLayout createAvailabilityForm() {
        FormLayout form = PilotDialogLayout.responsiveForm();
        form.add(day, start, end, validFrom, validUntil, savePeriod, cancelPeriodEdit);
        return form;
    }

    private Component periodActions(RoomAvailabilityPeriodDto period) {
        Button edit = new Button(VaadinIcon.EDIT.create(), event -> editPeriod(period));
        edit.setAriaLabel(I18n.t("room.availability.period.edit"));
        Button remove = new Button(VaadinIcon.TRASH.create(), event -> removePeriod(period));
        remove.setAriaLabel(I18n.t("room.availability.period.remove"));
        return new HorizontalLayout(edit, remove);
    }

    private void savePeriod() {
        DayOfWeek selectedDay = day.getValue();
        LocalTime startTime = start.getValue();
        LocalTime endTime = end.getValue();
        LocalDate from = validFrom.getValue();
        LocalDate until = validUntil.getValue();
        if (selectedDay == null || startTime == null || endTime == null || !startTime.isBefore(endTime)
                || (from != null && until != null && from.isAfter(until))) {
            showError(periodError, I18n.t("room.error.availability.invalid"));
            return;
        }

        RoomAvailabilityPeriodDto candidate =
                new RoomAvailabilityPeriodDto(selectedDay, startTime, endTime, from, until);
        int editingIndex = periods.indexOf(editingPeriod);
        for (int i = 0; i < periods.size(); i++) {
            if (i != editingIndex && AbstractRoomFormDialog.overlaps(periods.get(i), candidate)) {
                showError(periodError, I18n.t("room.error.availability.overlap"));
                return;
            }
        }

        if (editingIndex >= 0) {
            periods.set(editingIndex, candidate);
        } else {
            periods.add(candidate);
        }
        clearPeriodEditor();
        refreshPeriodGrid();
    }

    private void editPeriod(RoomAvailabilityPeriodDto period) {
        editingPeriod = period;
        day.setValue(period.getDayOfWeek());
        start.setValue(period.getStartTime());
        end.setValue(period.getEndTime());
        validFrom.setValue(period.getValidFrom());
        validUntil.setValue(period.getValidUntil());
        savePeriod.setText(I18n.t("room.availability.period.update"));
        cancelPeriodEdit.setVisible(true);
        clearError(periodError);
    }

    private void removePeriod(RoomAvailabilityPeriodDto period) {
        periods.remove(period);
        if (period == editingPeriod) {
            clearPeriodEditor();
        }
        refreshPeriodGrid();
    }

    private void clearPeriodEditor() {
        editingPeriod = null;
        day.clear();
        start.clear();
        end.clear();
        validFrom.clear();
        validUntil.clear();
        savePeriod.setText(I18n.t("room.availability.period.add"));
        cancelPeriodEdit.setVisible(false);
        clearError(periodError);
    }

    private void refreshPeriodGrid() {
        periodGrid.setItems(List.copyOf(periods));
    }

    private void configureClosedDateEditor() {
        closedDateInput.setPlaceholder(I18n.t("room.field.closed.dates.placeholder"));
        closedDateInput.addValueChangeListener(event -> {
            if (event.getValue() != null && !event.getValue().isBlank()) {
                closedDatePicker.clear();
            }
        });
        closedDatePicker.addValueChangeListener(event -> {
            if (event.getValue() != null) {
                closedDateInput.clear();
            }
        });
        cancelClosedDateEdit.setVisible(false);

        closedDateGrid.addColumn(LocalDate::toString)
                .setHeader(I18n.t("room.field.closed.dates"));
        closedDateGrid.addComponentColumn(this::closedDateActions)
                .setHeader(I18n.t("room.availability.actions"));
        closedDateGrid.setWidthFull();
        closedDateGrid.setHeight("12rem");
    }

    private FormLayout createClosedDateForm() {
        FormLayout form = PilotDialogLayout.responsiveForm();
        form.add(closedDateInput, closedDatePicker, saveClosedDate, cancelClosedDateEdit);
        return form;
    }

    private Component closedDateActions(LocalDate date) {
        Button edit = new Button(VaadinIcon.EDIT.create(), event -> editClosedDate(date));
        edit.setAriaLabel(I18n.t("room.closed.date.edit"));
        Button remove = new Button(VaadinIcon.TRASH.create(), event -> removeClosedDate(date));
        remove.setAriaLabel(I18n.t("room.closed.date.remove"));
        return new HorizontalLayout(edit, remove);
    }

    private void saveClosedDate() {
        LocalDate selectedDate;
        if (closedDatePicker.getValue() != null) {
            selectedDate = closedDatePicker.getValue();
        } else {
            String manualDate = closedDateInput.getValue();
            if (manualDate == null || manualDate.isBlank()) {
                showError(closedDateError, I18n.t("room.error.closed.date.format"));
                return;
            }
            try {
                selectedDate = LocalDate.parse(manualDate.trim());
            } catch (java.time.DateTimeException exception) {
                showError(closedDateError, I18n.t("room.error.closed.date.format"));
                return;
            }
        }

        if (dates.contains(selectedDate) && !selectedDate.equals(editingClosedDate)) {
            showError(closedDateError, I18n.t("room.error.closed.date.duplicate"));
            return;
        }
        if (editingClosedDate != null) {
            dates.remove(editingClosedDate);
        }
        dates.add(selectedDate);
        dates.sort(LocalDate::compareTo);
        clearClosedDateEditor();
        refreshClosedDateGrid();
    }

    private void editClosedDate(LocalDate date) {
        editingClosedDate = date;
        closedDateInput.setValue(date.toString());
        saveClosedDate.setText(I18n.t("room.closed.date.update"));
        cancelClosedDateEdit.setVisible(true);
        clearError(closedDateError);
    }

    private void removeClosedDate(LocalDate date) {
        dates.remove(date);
        if (date.equals(editingClosedDate)) {
            clearClosedDateEditor();
        }
        refreshClosedDateGrid();
    }

    private void clearClosedDateEditor() {
        editingClosedDate = null;
        closedDateInput.clear();
        closedDatePicker.clear();
        saveClosedDate.setText(I18n.t("room.closed.date.add"));
        cancelClosedDateEdit.setVisible(false);
        clearError(closedDateError);
    }

    private void refreshClosedDateGrid() {
        closedDateGrid.setItems(List.copyOf(dates));
    }

    @Override
    protected boolean onOk() {
        if (editingPeriod != null || hasPeriodEditorInput()) {
            clearError(periodError);
            savePeriod();
            if (periodError.isVisible()) {
                append(periodError.getText());
                return false;
            }
        }
        if (editingClosedDate != null || hasClosedDateEditorInput()) {
            clearError(closedDateError);
            saveClosedDate();
            if (closedDateError.isVisible()) {
                append(closedDateError.getText());
                return false;
            }
        }
        try {
            AbstractRoomFormDialog.validateAvailabilityPeriods(periods);
        } catch (IllegalArgumentException exception) {
            append(exception.getMessage());
            return false;
        }
        onSave.accept(AbstractRoomFormDialog.copyAvailabilityPeriods(periods), List.copyOf(dates));
        append(I18n.t("room.availability.dialog.saved"));
        return true;
    }

    private boolean hasPeriodEditorInput() {
        return day.getValue() != null || start.getValue() != null || end.getValue() != null
                || validFrom.getValue() != null || validUntil.getValue() != null;
    }

    private boolean hasClosedDateEditorInput() {
        return closedDatePicker.getValue() != null
                || (closedDateInput.getValue() != null && !closedDateInput.getValue().isBlank());
    }

    private Span errorText() {
        Span error = new Span();
        error.getStyle().set("color", "var(--lumo-error-text-color)");
        error.setVisible(false);
        return error;
    }

    private void showError(Span error, String message) {
        error.setText(message);
        error.setVisible(true);
    }

    private void clearError(Span error) {
        error.setText("");
        error.setVisible(false);
    }
}
