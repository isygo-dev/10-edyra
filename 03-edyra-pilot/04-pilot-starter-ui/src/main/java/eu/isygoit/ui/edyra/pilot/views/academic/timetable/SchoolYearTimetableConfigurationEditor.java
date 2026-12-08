package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.api.InstitutionProfileServiceApi;
import eu.isygoit.api.TimeTableConfigurationServiceApi;
import eu.isygoit.dto.data.InstitutionProfileDto;
import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.data.TimeTableConfigurationDto.*;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;

/**
 * Edits or displays the school-wide timetable configuration associated with a school year.
 */
@Slf4j
public final class SchoolYearTimetableConfigurationEditor extends VerticalLayout {

    private static final String KEY = "timetable.configuration.";
    private static final List<DayOfWeek> WEEK_ORDER = List.of(
            DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);

    private final TimeTableConfigurationServiceApi configurationService;
    private final InstitutionProfileServiceApi institutionProfileService;
    private final boolean readOnly;
    private final TextField name = new TextField(I18n.t(KEY + "field.name"));
    private final ComboBox<String> timeZone = new ComboBox<>(I18n.t(KEY + "field.timeZone"));
    private final IntegerField slotDuration = new IntegerField(I18n.t(KEY + "field.slotDuration"));
    private final IntegerField maxDailyAssessments = new IntegerField(I18n.t(KEY + "field.maxDailyAssessments"));
    private final VerticalLayout days = new VerticalLayout();
    private final VerticalLayout exceptions = new VerticalLayout();
    private final DatePicker exceptionDate = new DatePicker(I18n.t(KEY + "field.date"));
    private final ComboBox<CalendarExceptionType> exceptionType =
            new ComboBox<>(I18n.t(KEY + "field.exceptionType"));
    private final TimePicker exceptionStart = new TimePicker(I18n.t(KEY + "field.start"));
    private final TimePicker exceptionEnd = new TimePicker(I18n.t(KEY + "field.end"));
    private final TextField exceptionDescription = new TextField(I18n.t(KEY + "field.description"));
    private final VerticalLayout exceptionRows = new VerticalLayout();
    private final Paragraph emptyExceptions = new Paragraph(I18n.t(KEY + "exception.empty"));
    private final List<DayEditor> dayEditors = new ArrayList<>();
    private final List<ExceptionEditor> exceptionEditors = new ArrayList<>();
    private TimeTableConfigurationDto configuration;
    private LocalDate schoolYearStart;
    private LocalDate schoolYearEnd;
    private boolean loadFailed;
    private boolean rendering;

    public SchoolYearTimetableConfigurationEditor(TimeTableConfigurationServiceApi configurationService,
                                                  InstitutionProfileServiceApi institutionProfileService,
                                                  String schoolYearCode, String schoolYearName,
                                                  LocalDate schoolYearStart, LocalDate schoolYearEnd,
                                                  boolean readOnly) {
        this.configurationService = configurationService;
        this.institutionProfileService = institutionProfileService;
        this.readOnly = readOnly;
        this.schoolYearStart = schoolYearStart;
        this.schoolYearEnd = schoolYearEnd;

        setPadding(false);
        setSpacing(true);
        setWidthFull();
        addClassName("timetable-configuration-view");
        buildFields();

        if (readOnly && (schoolYearCode == null || schoolYearCode.isBlank())) {
            showEmpty();
        } else if (schoolYearCode == null || schoolYearCode.isBlank()) {
            render(defaultConfiguration(schoolYearName));
        } else {
            load(schoolYearCode, schoolYearName);
        }
    }

    private static boolean isTimed(CalendarExceptionType type) {
        return type == CalendarExceptionType.SPECIAL_HOURS
                || type == CalendarExceptionType.PARTIAL_CLOSURE;
    }

    private static Object displayArgument(Object argument) {
        if (argument instanceof String text) {
            try {
                return dayLabel(DayOfWeek.valueOf(text));
            } catch (IllegalArgumentException notADay) {
                return text;
            }
        }
        return argument;
    }

    private static String dayLabel(DayOfWeek day) {
        return switch (day) {
            case SUNDAY -> I18n.t("timetable.day.sunday");
            case MONDAY -> I18n.t("timetable.day.monday");
            case TUESDAY -> I18n.t("timetable.day.tuesday");
            case WEDNESDAY -> I18n.t("timetable.day.wednesday");
            case THURSDAY -> I18n.t("timetable.day.thursday");
            case FRIDAY -> I18n.t("timetable.day.friday");
            case SATURDAY -> I18n.t("timetable.day.saturday");
        };
    }

    private static void setTooltip(Component component, String key) {
        Tooltip.forComponent(component).setText(I18n.t(KEY + "tooltip." + key));
    }

    private static TimePicker timePicker(String labelKey) {
        return new TimePicker(I18n.t(labelKey));
    }

    private void buildFields() {
        name.setWidthFull();
        name.setRequiredIndicatorVisible(true);
        timeZone.setWidthFull();
        timeZone.setItems(ZoneId.getAvailableZoneIds().stream().sorted().toList());
        timeZone.setAllowCustomValue(false);
        timeZone.setRequiredIndicatorVisible(true);
        timeZone.setPlaceholder(I18n.t(KEY + "timeZone.placeholder"));
        slotDuration.setMin(1);
        slotDuration.setMax(1440);
        slotDuration.setStep(1);
        slotDuration.setStepButtonsVisible(true);
        slotDuration.setRequiredIndicatorVisible(true);
        maxDailyAssessments.setMin(1);
        maxDailyAssessments.setStep(1);
        maxDailyAssessments.setStepButtonsVisible(true);
        if (readOnly) {
            name.setReadOnly(true);
            timeZone.setReadOnly(true);
            slotDuration.setReadOnly(true);
            maxDailyAssessments.setReadOnly(true);
        }
        setTooltip(name, "name");
        setTooltip(timeZone, "timeZone");
        setTooltip(slotDuration, "slotDuration");
        setTooltip(maxDailyAssessments, "maxDailyAssessments");

        Div scope = new Div(name, timeZone, slotDuration, maxDailyAssessments);
        scope.addClassName("timetable-field-grid");
        add(scope);

        days.setPadding(false);
        days.setSpacing(false);
        days.addClassName("timetable-days");
        for (DayOfWeek day : WEEK_ORDER) {
            DayEditor editor = new DayEditor(day);
            dayEditors.add(editor);
            days.add(editor.component());
        }
        add(days);

        exceptions.setPadding(false);
        exceptions.setSpacing(true);
        exceptions.addClassName("timetable-exceptions");
        emptyExceptions.addClassName("timetable-exceptions__empty");
        exceptionRows.setPadding(false);
        exceptionRows.setSpacing(false);
        exceptionRows.addClassName("timetable-exceptions");
        exceptionType.setItems(CalendarExceptionType.values());
        exceptionType.setItemLabelGenerator(value -> I18n.t(KEY + "exceptionType." + value.name()));
        exceptionType.setValue(CalendarExceptionType.HOLIDAY);
        exceptionType.addValueChangeListener(event -> updateAddExceptionTimes());
        setTooltip(exceptionDate, "exception.date");
        setTooltip(exceptionType, "exception.type");
        setTooltip(exceptionStart, "exception.start");
        setTooltip(exceptionEnd, "exception.end");
        setTooltip(exceptionDescription, "exception.description");
        updateAddExceptionTimes();

        if (!readOnly) {
            Button addException = new Button(I18n.t(KEY + "exception.add"),
                    VaadinIcon.PLUS.create(), event -> addException());
            addException.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            Div form = new Div(exceptionDate, exceptionType, exceptionStart, exceptionEnd,
                    exceptionDescription, addException);
            form.addClassName("timetable-exception-form");
            exceptions.add(form, emptyExceptions, exceptionRows);
        } else {
            exceptions.add(emptyExceptions, exceptionRows);
        }
        add(exceptions);
        updateExceptionDateBounds();
    }

    private void load(String schoolYearCode, String schoolYearName) {
        try {
            ResponseEntity<TimeTableConfigurationDto> response =
                    configurationService.findByScope(schoolYearCode, null);
            configuration = response == null ? null : response.getBody();
            if (configuration == null && readOnly) {
                showEmpty();
            } else {
                render(configuration == null ? defaultConfiguration(schoolYearName) : configuration);
            }
        } catch (Exception exception) {
            loadFailed = true;
            log.error("Failed to load timetable configuration for school year {}", schoolYearCode, exception);
            if (readOnly) {
                removeAll();
                add(new Paragraph(I18n.t(KEY + "load.error")));
            } else {
                render(defaultConfiguration(schoolYearName));
            }
        }
    }

    private TimeTableConfigurationDto defaultConfiguration(String schoolYearName) {
        TimeTableConfigurationDto defaults = new TimeTableConfigurationDto();
        defaults.setName(I18n.t(KEY + "defaults.name",
                schoolYearName == null || schoolYearName.isBlank() ? "-" : schoolYearName));
        InstitutionProfileDto profile = loadInstitutionProfile();
        defaults.setTimeZone(defaultTimeZone(profile));
        defaults.setSlotDurationMinutes(55);
        TimetableConfigurationDefaults.Hours hours = TimetableConfigurationDefaults
                .parseOpeningHours(profile == null ? null : profile.getOpeningHours())
                .orElse(new TimetableConfigurationDefaults.Hours(
                        LocalTime.of(8, 30), LocalTime.of(15, 45)));
        defaults.setDaySchedules(TimetableConfigurationDefaults.defaultWeek(hours.start(), hours.end()));
        defaults.setExceptions(new ArrayList<>());
        return defaults;
    }

    private InstitutionProfileDto loadInstitutionProfile() {
        try {
            ResponseEntity<List<InstitutionProfileDto>> response = institutionProfileService.findAllList();
            if (response != null && response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null && !response.getBody().isEmpty()) {
                return response.getBody().get(0);
            }
        } catch (Exception exception) {
            log.warn("Could not load institution profile for timetable defaults", exception);
        }
        return null;
    }

    private String defaultTimeZone(InstitutionProfileDto profile) {
        if (profile != null) {
            String value = profile.getTimezone();
            if (value != null && ZoneId.getAvailableZoneIds().contains(value.trim())) {
                return value.trim();
            }
        }
        return "Africa/Tunis";
    }

    private void render(TimeTableConfigurationDto source) {
        configuration = source;
        rendering = true;
        try {
            name.setValue(source.getName() == null ? "" : source.getName());
            timeZone.setValue(source.getTimeZone());
            slotDuration.setValue(source.getSlotDurationMinutes());
            maxDailyAssessments.setValue(source.getMaxDailyAssessments());
            Map<DayOfWeek, DaySchedule> scheduleByDay = new EnumMap<>(DayOfWeek.class);
            if (source.getDaySchedules() != null) {
                source.getDaySchedules().stream()
                        .filter(Objects::nonNull)
                        .filter(schedule -> schedule.getDayOfWeek() != null)
                        .forEach(schedule -> scheduleByDay.put(schedule.getDayOfWeek(), schedule));
            }
            dayEditors.forEach(editor -> editor.setValue(scheduleByDay.get(editor.day)));

            exceptionEditors.clear();
            exceptionRows.removeAll();
            if (source.getExceptions() != null) {
                source.getExceptions().stream()
                        .filter(Objects::nonNull)
                        .sorted(Comparator.comparing(CalendarException::getExceptionDate,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                        .forEach(this::appendException);
            }
            emptyExceptions.setVisible(exceptionEditors.isEmpty());
        } finally {
            rendering = false;
        }
    }

    private void showEmpty() {
        removeAll();
        add(new Paragraph(I18n.t("school.year.timetable.configuration.empty")));
    }

    private void addException() {
        if (exceptionDate.getValue() == null || exceptionType.getValue() == null) {
            return;
        }
        boolean duplicate = exceptionEditors.stream()
                .anyMatch(editor -> exceptionDate.getValue().equals(editor.date.getValue()));
        if (duplicate) {
            return;
        }
        appendException(new CalendarException(null, exceptionDate.getValue(), exceptionType.getValue(),
                exceptionStart.getValue(), exceptionEnd.getValue(), exceptionDescription.getValue()));
        exceptionDate.clear();
        exceptionStart.clear();
        exceptionEnd.clear();
        exceptionDescription.clear();
        emptyExceptions.setVisible(false);
    }

    private void appendException(CalendarException value) {
        ExceptionEditor editor = new ExceptionEditor(value);
        exceptionEditors.add(editor);
        exceptionRows.add(editor.component());
    }

    private void updateAddExceptionTimes() {
        boolean timed = isTimed(exceptionType.getValue());
        exceptionStart.setEnabled(timed && !readOnly);
        exceptionEnd.setEnabled(timed && !readOnly);
        if (!timed) {
            exceptionStart.clear();
            exceptionEnd.clear();
        }
    }

    private void updateExceptionDateBounds() {
        exceptionDate.setMin(schoolYearStart);
        exceptionDate.setMax(schoolYearEnd);
        exceptionEditors.forEach(editor -> {
            editor.date.setMin(schoolYearStart);
            editor.date.setMax(schoolYearEnd);
        });
    }

    public void setSchoolYearDates(LocalDate start, LocalDate end) {
        schoolYearStart = start;
        schoolYearEnd = end;
        updateExceptionDateBounds();
    }

    public boolean isReadyToSave() {
        return !loadFailed;
    }

    public String validationError(LocalDate start, LocalDate end) {
        if (loadFailed) {
            return I18n.t(KEY + "load.error");
        }
        TimetableConfigurationValidator.Result result =
                TimetableConfigurationValidator.validate(collect(null), start, end);
        return result.issues().stream()
                .filter(issue -> issue.severity() == TimetableConfigurationValidator.Severity.ERROR)
                .map(issue -> {
                    Object[] args = issue.args().stream()
                            .map(SchoolYearTimetableConfigurationEditor::displayArgument)
                            .toArray();
                    return I18n.t(KEY + "validation." + issue.key(), args);
                })
                .reduce((first, second) -> first + "\n" + second)
                .orElse(null);
    }

    public TimeTableConfigurationDto configurationForYear(String schoolYearCode) {
        TimeTableConfigurationDto result = collect(schoolYearCode);
        result.setSite(null);
        return result;
    }

    private TimeTableConfigurationDto collect(String schoolYearCode) {
        TimeTableConfigurationDto result = configuration == null
                ? new TimeTableConfigurationDto() : configuration;
        result.setName(name.getValue() == null ? "" : name.getValue().trim());
        result.setTimeZone(timeZone.getValue() == null ? "" : timeZone.getValue().trim());
        result.setSlotDurationMinutes(slotDuration.getValue());
        result.setMaxDailyAssessments(maxDailyAssessments.getValue());
        result.setSchoolYear(schoolYearCode);
        result.setSite(null);
        result.setDaySchedules(dayEditors.stream().map(DayEditor::toDto).toList());
        result.setExceptions(exceptionEditors.stream().map(ExceptionEditor::toDto).toList());
        return result;
    }

    private final class DayEditor {
        private final DayOfWeek day;
        private final Checkbox active = new Checkbox();
        private final TimePicker start = timePicker(KEY + "day.start");
        private final TimePicker end = timePicker(KEY + "day.end");
        private final VerticalLayout breakRows = new VerticalLayout();
        private final List<BreakEditor> breaks = new ArrayList<>();
        private final Div card = new Div();
        private final Div body = new Div();

        private DayEditor(DayOfWeek day) {
            this.day = day;
            active.setLabel(dayLabel(day));
            setTooltip(active, "day.active");
            setTooltip(start, "day.start");
            setTooltip(end, "day.end");
            breakRows.setPadding(false);
            breakRows.setSpacing(false);
            Button addBreak = new Button(I18n.t(KEY + "break.add"),
                    VaadinIcon.PLUS.create(), event -> addBreak(null));
            addBreak.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            addBreak.setVisible(!readOnly);

            Div hours = new Div(start, end);
            hours.addClassName("timetable-day__hours");
            Div head = new Div(active, hours);
            head.addClassName("timetable-day__head");
            body.add(breakRows, addBreak);
            body.addClassName("timetable-day__body");
            card.add(head, body);
            card.addClassName("timetable-day");
            active.setEnabled(!readOnly);
            active.addValueChangeListener(event -> updateActiveState());
            updateActiveState();
        }

        private Component component() {
            return card;
        }

        private void setValue(DaySchedule schedule) {
            breaks.clear();
            breakRows.removeAll();
            if (schedule == null) {
                active.setValue(false);
                start.clear();
                end.clear();
                updateActiveState();
                return;
            }
            active.setValue(Boolean.TRUE.equals(schedule.getActive()));
            start.setValue(schedule.getStartTime());
            end.setValue(schedule.getEndTime());
            if (schedule.getBreaks() != null) {
                schedule.getBreaks().forEach(this::addBreak);
            }
            updateActiveState();
        }

        private void addBreak(BreakPeriod value) {
            BreakEditor editor = new BreakEditor(value);
            breaks.add(editor);
            breakRows.add(editor.component());
        }

        private void updateActiveState() {
            boolean enabled = Boolean.TRUE.equals(active.getValue()) && !readOnly;
            start.setEnabled(enabled);
            end.setEnabled(enabled);
            body.setVisible(Boolean.TRUE.equals(active.getValue()));
            card.getClassNames().set("is-inactive", !Boolean.TRUE.equals(active.getValue()));
        }

        private DaySchedule toDto() {
            return new DaySchedule(null, "DEFAULT", day, Boolean.TRUE.equals(active.getValue()),
                    start.getValue(), end.getValue(), breaks.stream().map(BreakEditor::toDto).toList());
        }

        private final class BreakEditor {
            private final TimePicker breakStart = timePicker(KEY + "break.start");
            private final TimePicker breakEnd = timePicker(KEY + "break.end");
            private final ComboBox<BreakType> type = new ComboBox<>(I18n.t(KEY + "break.type"));
            private final Div row = new Div();

            private BreakEditor(BreakPeriod value) {
                type.setItems(BreakType.values());
                type.setItemLabelGenerator(item -> I18n.t(KEY + "breakType." + item.name()));
                type.setValue(value == null ? BreakType.RECESS : value.getType());
                setTooltip(type, "break.type");
                setTooltip(breakStart, "break.start");
                setTooltip(breakEnd, "break.end");
                if (value != null) {
                    breakStart.setValue(value.getStartTime());
                    breakEnd.setValue(value.getEndTime());
                }
                Button remove = new Button(VaadinIcon.TRASH.create(), event -> remove());
                remove.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR,
                        ButtonVariant.LUMO_ICON);
                remove.setAriaLabel(I18n.t(KEY + "break.remove"));
                remove.setVisible(!readOnly);
                breakStart.setReadOnly(readOnly);
                breakEnd.setReadOnly(readOnly);
                type.setReadOnly(readOnly);
                row.add(type, breakStart, breakEnd, remove);
                row.addClassName("timetable-break-row");
            }

            private void remove() {
                breaks.remove(this);
                breakRows.remove(row);
            }

            private Component component() {
                return row;
            }

            private BreakPeriod toDto() {
                return new BreakPeriod(breakStart.getValue(), breakEnd.getValue(), type.getValue());
            }
        }
    }

    private final class ExceptionEditor {
        private final DatePicker date = new DatePicker(I18n.t(KEY + "field.date"));
        private final ComboBox<CalendarExceptionType> type = new ComboBox<>(I18n.t(KEY + "field.exceptionType"));
        private final TimePicker start = timePicker(KEY + "field.start");
        private final TimePicker end = timePicker(KEY + "field.end");
        private final TextField description = new TextField(I18n.t(KEY + "field.description"));
        private final Div row = new Div();

        private ExceptionEditor(CalendarException value) {
            date.setMin(schoolYearStart);
            date.setMax(schoolYearEnd);
            date.setValue(value.getExceptionDate());
            type.setItems(CalendarExceptionType.values());
            type.setItemLabelGenerator(item -> I18n.t(KEY + "exceptionType." + item.name()));
            type.setValue(value.getType());
            start.setValue(value.getStartTime());
            end.setValue(value.getEndTime());
            description.setValue(value.getDescription() == null ? "" : value.getDescription());
            setTooltip(date, "exception.date");
            setTooltip(type, "exception.type");
            setTooltip(start, "exception.start");
            setTooltip(end, "exception.end");
            setTooltip(description, "exception.description");

            Button remove = new Button(VaadinIcon.TRASH.create(), event -> remove());
            remove.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_ICON);
            remove.setAriaLabel(I18n.t(KEY + "exception.remove"));
            remove.setVisible(!readOnly);
            date.setReadOnly(readOnly);
            type.setReadOnly(readOnly);
            start.setReadOnly(readOnly);
            end.setReadOnly(readOnly);
            description.setReadOnly(readOnly);
            row.add(date, type, start, end, description, remove);
            row.addClassName("timetable-exception-row");
            updateTimes();
            type.addValueChangeListener(event -> {
                updateTimes();
                if (!isTimed(event.getValue()) && !rendering) {
                    start.clear();
                    end.clear();
                }
            });
        }

        private void updateTimes() {
            boolean timed = isTimed(type.getValue());
            start.setEnabled(timed && !readOnly);
            end.setEnabled(timed && !readOnly);
        }

        private void remove() {
            exceptionEditors.remove(this);
            exceptionRows.remove(row);
            emptyExceptions.setVisible(exceptionEditors.isEmpty());
        }

        private Component component() {
            return row;
        }

        private CalendarException toDto() {
            return new CalendarException(null, date.getValue(), type.getValue(),
                    start.getValue(), end.getValue(), description.getValue());
        }
    }
}
