package eu.isygoit.ui.edyra.studio.views.academic.room.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.RoomAvailabilityPeriodDto;
import eu.isygoit.dto.data.RoomClosedDateDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogTabs;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;

final class AvailabilityClosuresDialog extends AbstractEditionDialog {

    private final List<RoomAvailabilityPeriodDto> periods = new ArrayList<>();
    private final List<RoomClosedDateDto> dates = new ArrayList<>();
    private final BiConsumer<List<RoomAvailabilityPeriodDto>, List<RoomClosedDateDto>> onSave;
    private final ComboBox<SchoolYearMinDto> periodSchoolYear =
            new ComboBox<>(I18n.t("room.field.schoolYear"));
    private final ComboBox<SchoolYearMinDto> closedDateSchoolYear =
            new ComboBox<>(I18n.t("room.field.schoolYear"));
    private final ComboBox<DayOfWeek> day = new ComboBox<>(I18n.t("room.field.availability.day"));
    private final TimePicker start = new TimePicker(I18n.t("room.field.availability.start"));
    private final TimePicker end = new TimePicker(I18n.t("room.field.availability.end"));
    private final DatePicker validFrom = new DatePicker(I18n.t("room.field.availability.valid.from"));
    private final DatePicker validUntil = new DatePicker(I18n.t("room.field.availability.valid.until"));
    private final Span periodError = errorText();
    private final Grid<RoomAvailabilityPeriodDto> periodGrid = new Grid<>();
    private final VerticalLayout periodEmptyState = emptyState(
            "room.availability.empty.periods", "room.availability.empty.periods.hint");
    private final MaskedDatePicker closedDatePicker =
            new MaskedDatePicker(I18n.t("room.closed.date.input"));
    private final Span closedDateError = errorText();
    private final Grid<RoomClosedDateDto> closedDateGrid = new Grid<>();
    private final VerticalLayout closedDateEmptyState = emptyState(
            "room.closed.dates.empty", "room.closed.dates.empty.hint");
    private RoomAvailabilityPeriodDto editingPeriod;    private final Button savePeriod = new Button(I18n.t("room.availability.period.add"),
            event -> savePeriod());
    private RoomClosedDateDto editingClosedDate;
    AvailabilityClosuresDialog(List<RoomAvailabilityPeriodDto> availabilityPeriods,
                               List<RoomClosedDateDto> closedDates,
                               BiConsumer<List<RoomAvailabilityPeriodDto>, List<RoomClosedDateDto>> onSave) {
        super(I18n.t("room.availability.dialog.title"));
        this.periods.addAll(AbstractRoomFormDialog.copyAvailabilityPeriods(availabilityPeriods));
        this.dates.addAll(closedDates.stream()
                .map(date -> new RoomClosedDateDto(date.getSchoolYear(), date.getDate())).toList());
        this.onSave = onSave;

        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_L);
        setCloseOnOutsideClick(false);
        setOkButtonText(I18n.t("room.availability.dialog.save"));

        List<SchoolYearMinDto> schoolYears = SpringContextUtil.getBean(SchoolYearServiceApi.class)
                .findAllList().getBody();
        periodSchoolYear.setItems(schoolYears == null ? List.of() : schoolYears);
        closedDateSchoolYear.setItems(schoolYears == null ? List.of() : schoolYears);
        periodSchoolYear.setItemLabelGenerator(this::schoolYearLabel);
        closedDateSchoolYear.setItemLabelGenerator(this::schoolYearLabel);
        periodSchoolYear.setRequired(true);
        closedDateSchoolYear.setRequired(true);
        configureAvailabilityEditor();
        configureClosedDateEditor();

        VerticalLayout content = StudioDialogLayout.stack();
        content.setWidthFull();
        content.setPadding(false);
        content.add(createHero(), createTabs());
        addContent(content);
        refreshPeriodGrid();
        refreshClosedDateGrid();
    }

    private Component createHero() {
        Icon icon = VaadinIcon.CALENDAR.create();
        icon.setSize("1.5rem");
        icon.addClassName("wams-dlg-hero__icon");

        Span title = new Span(I18n.t("room.availability.hero.title"));
        title.addClassName("wams-dlg-hero__name");
        Span subtitle = new Span(I18n.t("room.availability.hero.subtitle"));
        subtitle.addClassName("wams-dlg-hero__subtitle");
        VerticalLayout info = new VerticalLayout(title, subtitle);
        info.setPadding(false);
        info.setSpacing(false);
        info.addClassName("wams-dlg-hero__info");

        HorizontalLayout hero = new HorizontalLayout(icon, info);
        hero.setAlignItems(HorizontalLayout.Alignment.CENTER);
        hero.setWidthFull();
        hero.addClassName("wams-dlg-hero");
        return hero;
    }

    private TabSheet createTabs() {
        TabSheet tabs = StudioDialogTabs.create();
        tabs.add(I18n.t("room.availability.tab.periods"), createAvailabilityTab());
        tabs.add(I18n.t("room.availability.tab.closures"), createClosuresTab());
        return tabs;
    }

    private Component createAvailabilityTab() {
        VerticalLayout tab = StudioDialogLayout.stack();
        tab.add(availabilityEditorSection(), periodSummarySection());
        return tab;
    }

    private Component availabilityEditorSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("room.availability.section.period.editor"), VaadinIcon.CLOCK);
        section.add(StudioDialogLayout.help(I18n.t("room.availability.period.help")),
                StudioDialogLayout.help(I18n.t("room.availability.legacy.help")),
                createAvailabilityForm(), periodError);
        return section;
    }

    private Component periodSummarySection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("room.availability.section.period.summary"), VaadinIcon.LIST);
        section.add(periodEmptyState, periodGrid);
        return section;
    }

    private Component createClosuresTab() {
        VerticalLayout tab = StudioDialogLayout.stack();
        tab.add(closureEditorSection(), closureSummarySection());
        return tab;
    }    private final Button cancelPeriodEdit = new Button(I18n.t("common.cancel"),
            event -> clearPeriodEditor());

    private Component closureEditorSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("room.closed.dates.section.editor"), VaadinIcon.CALENDAR);
        section.add(StudioDialogLayout.help(I18n.t("room.closed.dates.help")),
                StudioDialogLayout.help(I18n.t("room.availability.legacy.help")),
                createClosedDateForm(), closedDateError);
        return section;
    }

    private Component closureSummarySection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("room.closed.dates.section.summary"), VaadinIcon.LIST);
        section.add(closedDateEmptyState, closedDateGrid);
        return section;
    }

    private void configureAvailabilityEditor() {
        day.setItems(DayOfWeek.values());
        day.setItemLabelGenerator(value -> I18n.t("timetable.day." + value.name()));
        day.setRequired(true);
        start.setRequired(true);
        end.setRequired(true);
        validFrom.setPlaceholder(I18n.t("room.availability.validity.placeholder"));
        validUntil.setPlaceholder(I18n.t("room.availability.validity.placeholder"));
        savePeriod.setIcon(VaadinIcon.PLUS.create());
        cancelPeriodEdit.setIcon(VaadinIcon.CLOSE.create());
        cancelPeriodEdit.setVisible(false);

        periodGrid.addColumn(period -> I18n.t("timetable.day." + period.getDayOfWeek().name()))
                .setHeader(I18n.t("room.field.availability.day"));
        periodGrid.addColumn(period -> period.getStartTime().toString())
                .setHeader(I18n.t("room.field.availability.start"));
        periodGrid.addColumn(period -> period.getEndTime().toString())
                .setHeader(I18n.t("room.field.availability.end"));
        periodGrid.addColumn(period -> period.getSchoolYear() == null ? "" : period.getSchoolYear())
                .setHeader(I18n.t("room.field.schoolYear"));
        periodGrid.addColumn(period -> period.getValidFrom() == null ? "" : period.getValidFrom().toString())
                .setHeader(I18n.t("room.field.availability.valid.from"));
        periodGrid.addColumn(period -> period.getValidUntil() == null ? "" : period.getValidUntil().toString())
                .setHeader(I18n.t("room.field.availability.valid.until"));
        periodGrid.addComponentColumn(this::periodActions)
                .setHeader(I18n.t("room.availability.actions"));
        periodGrid.setWidthFull();
        periodGrid.setAllRowsVisible(true);
        periodGrid.setMaxHeight("18rem");
    }

    private Component createAvailabilityForm() {
        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(day, start, end, periodSchoolYear);

        FormLayout validityForm = StudioDialogLayout.responsiveForm();
        validityForm.add(validFrom, validUntil);
        Details validity = new Details(
                I18n.t("room.availability.validity.title"), validityForm);

        HorizontalLayout actions = new HorizontalLayout(savePeriod, cancelPeriodEdit);
        actions.setAlignItems(HorizontalLayout.Alignment.CENTER);
        actions.addClassName("wams-dlg-row");

        VerticalLayout editor = new VerticalLayout(form, validity, actions);
        editor.setPadding(false);
        editor.setSpacing(true);
        editor.setWidthFull();
        return editor;
    }

    private Component periodActions(RoomAvailabilityPeriodDto period) {
        Button edit = new Button(VaadinIcon.EDIT.create(), event -> editPeriod(period));
        edit.setAriaLabel(I18n.t("room.availability.period.edit"));
        Button remove = new Button(VaadinIcon.TRASH.create(), event -> removePeriod(period));
        remove.setAriaLabel(I18n.t("room.availability.period.remove"));
        styleGridAction(edit);
        styleGridAction(remove);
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

        SchoolYearMinDto selectedYear = periodSchoolYear.getValue();
        if (selectedYear == null || selectedYear.getCode() == null || selectedYear.getCode().isBlank()) {
            showError(periodError, I18n.t("room.error.schoolYear.required"));
            return;
        }
        RoomAvailabilityPeriodDto candidate =
                new RoomAvailabilityPeriodDto(selectedDay, startTime, endTime, from, until,
                        selectedYear.getCode());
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
        periodSchoolYear.setValue(findSchoolYear(period.getSchoolYear()));
        start.setValue(period.getStartTime());
        end.setValue(period.getEndTime());
        validFrom.setValue(period.getValidFrom());
        validUntil.setValue(period.getValidUntil());
        savePeriod.setText(I18n.t("room.availability.period.update"));
        savePeriod.setIcon(VaadinIcon.CHECK.create());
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
        periodSchoolYear.clear();
        savePeriod.setText(I18n.t("room.availability.period.add"));
        savePeriod.setIcon(VaadinIcon.PLUS.create());
        cancelPeriodEdit.setVisible(false);
        clearError(periodError);
    }

    private void refreshPeriodGrid() {
        periodGrid.setItems(List.copyOf(periods));
        periodGrid.setVisible(!periods.isEmpty());
        periodEmptyState.setVisible(periods.isEmpty());
    }

    private void configureClosedDateEditor() {
        saveClosedDate.setIcon(VaadinIcon.PLUS.create());
        cancelClosedDateEdit.setIcon(VaadinIcon.CLOSE.create());
        cancelClosedDateEdit.setVisible(false);

        closedDateGrid.addColumn(date -> date.getDate() == null ? "" : date.getDate().toString())
                .setHeader(I18n.t("room.closed.date.input"));
        closedDateGrid.addColumn(date -> date.getSchoolYear() == null ? "" : date.getSchoolYear())
                .setHeader(I18n.t("room.field.schoolYear"));
        closedDateGrid.addComponentColumn(this::closedDateActions)
                .setHeader(I18n.t("room.availability.actions"));
        closedDateGrid.setWidthFull();
        closedDateGrid.setAllRowsVisible(true);
        closedDateGrid.setMaxHeight("18rem");
    }

    private Component createClosedDateForm() {
        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(closedDatePicker, closedDateSchoolYear);

        HorizontalLayout actions = new HorizontalLayout(saveClosedDate, cancelClosedDateEdit);
        actions.setAlignItems(HorizontalLayout.Alignment.CENTER);
        actions.addClassName("wams-dlg-row");

        VerticalLayout editor = new VerticalLayout(form, actions);
        editor.setPadding(false);
        editor.setSpacing(true);
        editor.setWidthFull();
        return editor;
    }    private final Button saveClosedDate = new Button(I18n.t("room.closed.date.add"),
            event -> saveClosedDate());

    private Component closedDateActions(RoomClosedDateDto date) {
        Button edit = new Button(VaadinIcon.EDIT.create(), event -> editClosedDate(date));
        edit.setAriaLabel(I18n.t("room.closed.date.edit"));
        Button remove = new Button(VaadinIcon.TRASH.create(), event -> removeClosedDate(date));
        remove.setAriaLabel(I18n.t("room.closed.date.remove"));
        styleGridAction(edit);
        styleGridAction(remove);
        return new HorizontalLayout(edit, remove);
    }

    private void saveClosedDate() {
        LocalDate selectedDate = closedDatePicker.getValue();
        SchoolYearMinDto selectedYear = closedDateSchoolYear.getValue();
        if (selectedDate == null) {
            showError(closedDateError, I18n.t("room.error.closed.date.format"));
            return;
        }
        if (selectedYear == null || selectedYear.getCode() == null || selectedYear.getCode().isBlank()) {
            showError(closedDateError, I18n.t("room.error.schoolYear.required"));
            return;
        }

        RoomClosedDateDto candidate = new RoomClosedDateDto(selectedYear.getCode(), selectedDate);
        if (dates.contains(candidate) && !candidate.equals(editingClosedDate)) {
            showError(closedDateError, I18n.t("room.error.closed.date.duplicate"));
            return;
        }
        if (editingClosedDate != null) {
            dates.remove(editingClosedDate);
        }
        dates.add(candidate);
        dates.sort(Comparator.comparing(RoomClosedDateDto::getSchoolYear,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(RoomClosedDateDto::getDate, Comparator.nullsLast(Comparator.naturalOrder())));
        clearClosedDateEditor();
        refreshClosedDateGrid();
    }

    private void editClosedDate(RoomClosedDateDto date) {
        editingClosedDate = date;
        closedDatePicker.setValue(date.getDate());
        closedDateSchoolYear.setValue(findSchoolYear(date.getSchoolYear()));
        saveClosedDate.setText(I18n.t("room.closed.date.update"));
        saveClosedDate.setIcon(VaadinIcon.CHECK.create());
        cancelClosedDateEdit.setVisible(true);
        clearError(closedDateError);
    }

    private void removeClosedDate(RoomClosedDateDto date) {
        dates.remove(date);
        if (date.equals(editingClosedDate)) {
            clearClosedDateEditor();
        }
        refreshClosedDateGrid();
    }

    private void clearClosedDateEditor() {
        editingClosedDate = null;
        closedDatePicker.clear();
        closedDateSchoolYear.clear();
        saveClosedDate.setText(I18n.t("room.closed.date.add"));
        saveClosedDate.setIcon(VaadinIcon.PLUS.create());
        cancelClosedDateEdit.setVisible(false);
        clearError(closedDateError);
    }

    private void refreshClosedDateGrid() {
        closedDateGrid.setItems(List.copyOf(dates));
        closedDateGrid.setVisible(!dates.isEmpty());
        closedDateEmptyState.setVisible(dates.isEmpty());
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
            AbstractRoomFormDialog.validateAvailabilityPeriods(periods, true);
        } catch (IllegalArgumentException exception) {
            append(exception.getMessage());
            return false;
        }
        if (dates.stream().anyMatch(date -> date == null || date.getDate() == null
                || date.getSchoolYear() == null || date.getSchoolYear().isBlank())) {
            append(I18n.t("room.error.schoolYear.required"));
            return false;
        }
        onSave.accept(AbstractRoomFormDialog.copyAvailabilityPeriods(periods),
                dates.stream().map(date -> new RoomClosedDateDto(date.getSchoolYear(), date.getDate())).toList());
        append(I18n.t("room.availability.dialog.saved"));
        return true;
    }

    private boolean hasPeriodEditorInput() {
        return day.getValue() != null || start.getValue() != null || end.getValue() != null
                || validFrom.getValue() != null || validUntil.getValue() != null
                || periodSchoolYear.getValue() != null;
    }    private final Button cancelClosedDateEdit = new Button(I18n.t("common.cancel"),
            event -> clearClosedDateEditor());

    private boolean hasClosedDateEditorInput() {
        return closedDatePicker.getValue() != null || closedDatePicker.isInvalid()
                || closedDateSchoolYear.getValue() != null;
    }

    private Span errorText() {
        Span error = new Span();
        error.addClassNames("wams-dlg-note", "wams-dlg-note--error");
        error.setVisible(false);
        return error;
    }

    private VerticalLayout emptyState(String titleKey, String hintKey) {
        Span title = new Span(I18n.t(titleKey));
        title.addClassName("wams-dlg-empty");
        Span hint = new Span(I18n.t(hintKey));
        hint.addClassName("wams-dlg-note");
        VerticalLayout empty = new VerticalLayout(title, hint);
        empty.setPadding(false);
        empty.setSpacing(false);
        empty.setAlignItems(VerticalLayout.Alignment.CENTER);
        empty.addClassName("wams-dlg-empty--boxed");
        return empty;
    }

    private void styleGridAction(Button button) {
        button.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
    }

    private void showError(Span error, String message) {
        error.setText(message);
        error.setVisible(true);
    }

    private void clearError(Span error) {
        error.setText("");
        error.setVisible(false);
    }

    private String schoolYearLabel(SchoolYearMinDto schoolYear) {
        return schoolYear.getName() == null || schoolYear.getName().isBlank()
                ? schoolYear.getCode() : schoolYear.getName() + " (" + schoolYear.getCode() + ")";
    }

    private SchoolYearMinDto findSchoolYear(String code) {
        return periodSchoolYear.getListDataView().getItems()
                .filter(year -> code != null && code.equalsIgnoreCase(year.getCode()))
                .findFirst().orElse(null);
    }










}
