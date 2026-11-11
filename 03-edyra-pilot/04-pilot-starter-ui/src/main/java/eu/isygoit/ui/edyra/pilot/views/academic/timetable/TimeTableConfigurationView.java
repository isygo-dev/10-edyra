package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolSiteServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.api.TeacherPlanningProfileServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.api.TeachingGroupServiceApi;
import eu.isygoit.api.TeachingRequirementServiceApi;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.api.TimeTableConfigurationServiceApi;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.data.SchoolSiteMinDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/timetable-configuration", layout = EdyraPilotMainLayout.class)
@PermitAll
public class TimeTableConfigurationView extends ManagementVerticalView
        implements HasDynamicTitle {

    private static final List<DayOfWeek> WEEK_ORDER = List.of(
            DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);

    private final TimeTableConfigurationServiceApi configurationService;
    private final SchoolYearServiceApi schoolYearService;
    private final SchoolSiteServiceApi schoolSiteService;
    private final TeachingPlanningSection teachingPlanningSection;
    private final Button simulateButton = new Button(I18n.t("timetable.planning.generation.start"),
            VaadinIcon.CALENDAR.create());
    private final TextField schoolYearField = new TextField(I18n.t("timetable.configuration.field.schoolYear"));
    private final ComboBox<SchoolSiteMinDto> siteCombo =
            new ComboBox<>(I18n.t("timetable.configuration.field.site"));
    private final TextField nameField = new TextField(I18n.t("timetable.configuration.field.name"));
    private final TextField timeZoneField = new TextField(I18n.t("timetable.configuration.field.timeZone"));
    private final IntegerField slotDurationField =
            new IntegerField(I18n.t("timetable.configuration.field.slotDuration"));
    private final VerticalLayout dayEditors = new VerticalLayout();
    private final VerticalLayout exceptionEditors = new VerticalLayout();
    private final DatePicker exceptionDate = new DatePicker(I18n.t("timetable.configuration.field.date"));
    private final ComboBox<TimeTableConfigurationDto.CalendarExceptionType> exceptionType =
            new ComboBox<>(I18n.t("timetable.configuration.field.exceptionType"));
    private final TimePicker exceptionStart = new TimePicker(I18n.t("timetable.configuration.field.start"));
    private final TimePicker exceptionEnd = new TimePicker(I18n.t("timetable.configuration.field.end"));
    private final TextArea exceptionDescription =
            new TextArea(I18n.t("timetable.configuration.field.description"));
    private final List<DayEditor> weeklyEditors = new ArrayList<>();
    private final List<ExceptionEditor> calendarEditors = new ArrayList<>();
    private List<SchoolYearMinDto> schoolYears = List.of();
    private String schoolYear;
    private String previousSchoolYear;
    private TimeTableConfigurationDto configuration;
    private boolean loading;

    @Autowired
    public TimeTableConfigurationView(TimeTableConfigurationServiceApi configurationService,
                                      SchoolYearServiceApi schoolYearService,
                                      SchoolSiteServiceApi schoolSiteService,
                                      SchoolLevelServiceApi schoolLevelService,
                                      TeachingGroupServiceApi teachingGroupService,
                                      TeachingRequirementServiceApi teachingRequirementService,
                                      SchoolClassServiceApi schoolClassService,
                                      SubjectServiceApi subjectService,
                                      TeacherServiceApi teacherService,
                                      TeacherPlanningProfileServiceApi teacherPlanningProfileService,
                                      RoomServiceApi roomService,
                                      TimeTableServiceApi timeTableService) {
        this.configurationService = configurationService;
        this.schoolYearService = schoolYearService;
        this.schoolSiteService = schoolSiteService;
        this.teachingPlanningSection = new TeachingPlanningSection(
                teachingGroupService, teachingRequirementService, schoolClassService, schoolLevelService, subjectService,
                teacherService, teacherPlanningProfileService, roomService, timeTableService);
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");
        addClassName("timetable-configuration-view");
        add(new H2(I18n.t("timetable.configuration.title")),
                new Paragraph(I18n.t("timetable.configuration.description")),
                new Paragraph(I18n.t("timetable.configuration.defaults.notice")));
        buildScopeFields();
        buildWeeklyCalendar();
        buildExceptions();
        add(teachingPlanningSection);
        Button backButton = new Button(I18n.t("timetable.configuration.back"), VaadinIcon.ARROW_LEFT.create(),
                event -> navigateBack());
        Button saveButton = new Button(I18n.t("timetable.configuration.save"), VaadinIcon.CHECK.create(),
                event -> saveConfiguration());
        simulateButton.addClickListener(event -> startSimulation());
        saveButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        simulateButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout actions = new HorizontalLayout(backButton, saveButton, simulateButton);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);
        add(actions);
    }

    @Override
    public String getPageTitle() {
        return I18n.t("timetable.configuration.title");
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        schoolYear = attachEvent.getUI().getInternals().getActiveViewLocation()
                .getQueryParameters().getSingleParameter("schoolYear").orElse(null);
        if (schoolYear == null || schoolYear.isBlank()) {
            Notification.show(I18n.t("timetable.configuration.schoolYear.required"),
                    5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }
        schoolYearField.setValue(schoolYear);
        loadReferenceData();
    }

    private void buildScopeFields() {
        schoolYearField.setReadOnly(true);
        siteCombo.setItemLabelGenerator(site -> site == null ? I18n.t("timetable.configuration.site.global")
                : site.getName() == null ? site.getCode() : site.getName());
        siteCombo.setClearButtonVisible(true);
        siteCombo.setPlaceholder(I18n.t("timetable.configuration.site.global"));
        siteCombo.addValueChangeListener(event -> {
            if (!loading && schoolYear != null) {
                loadConfiguration();
                teachingPlanningSection.setScope(schoolYear,
                        event.getValue() == null ? null : event.getValue().getCode());
            }
        });
        nameField.setRequiredIndicatorVisible(true);
        timeZoneField.setRequiredIndicatorVisible(true);
        slotDurationField.setMin(1);
        slotDurationField.setMax(1440);
        slotDurationField.setStepButtonsVisible(true);
        HorizontalLayout scope = new HorizontalLayout(schoolYearField, siteCombo);
        scope.setWidthFull();
        scope.setAlignItems(FlexComponent.Alignment.END);
        HorizontalLayout settings = new HorizontalLayout(nameField, timeZoneField);
        settings.setWidthFull();
        settings.setAlignItems(FlexComponent.Alignment.END);
        VerticalLayout content = new VerticalLayout(scope, settings);
        content.setPadding(false);
        add(section("timetable.configuration.section.institution", "institution",
                TimetableAccordionSection.Requirement.REQUIRED, content));
    }

    private void buildWeeklyCalendar() {
        dayEditors.setPadding(false);
        dayEditors.setSpacing(false);
        for (DayOfWeek day : WEEK_ORDER) {
            DayEditor editor = new DayEditor(day);
            weeklyEditors.add(editor);
            dayEditors.add(editor.component());
        }
        VerticalLayout content = new VerticalLayout(slotDurationField, dayEditors);
        content.setPadding(false);
        add(section("timetable.configuration.weekly.title", "weekly",
                TimetableAccordionSection.Requirement.REQUIRED, content));
    }

    private void buildExceptions() {
        exceptionEditors.setPadding(false);
        exceptionEditors.setSpacing(true);
        exceptionType.setItems(TimeTableConfigurationDto.CalendarExceptionType.values());
        exceptionType.setValue(TimeTableConfigurationDto.CalendarExceptionType.HOLIDAY);
        exceptionType.setItemLabelGenerator(type ->
                I18n.t("timetable.configuration.exceptionType." + type.name()));
        exceptionDescription.setWidth("240px");
        Button addException = new Button(
                I18n.t("timetable.configuration.exception.add"), VaadinIcon.PLUS.create(), event -> addException());
        HorizontalLayout editor = new HorizontalLayout(
                exceptionDate, exceptionType, exceptionStart, exceptionEnd, exceptionDescription, addException);
        editor.setWidthFull();
        editor.setAlignItems(FlexComponent.Alignment.END);
        exceptionEditors.add(editor);
        add(section("timetable.configuration.exceptions.title", "exceptions",
                TimetableAccordionSection.Requirement.OPTIONAL, exceptionEditors));
    }

    private void loadReferenceData() {
        loading = true;
        try {
            List<SchoolYearMinDto> years = schoolYearService.findAllList().getBody();
            schoolYears = years == null ? List.of() : years;
            boolean yearExists = schoolYears.stream()
                    .anyMatch(year -> Objects.equals(year.getCode(), schoolYear));
            if (!yearExists) {
                throw new IllegalStateException("The selected school year is not available.");
            }
            previousSchoolYear = findPreviousSchoolYear();
            List<SchoolSiteMinDto> sites = schoolSiteService.findAllList().getBody();
            siteCombo.setItems(sites == null ? List.of() : sites);
            siteCombo.clear();
        } catch (Exception exception) {
            log.error("Failed to load timetable configuration scope data for school year {}", schoolYear, exception);
            showError(I18n.t("timetable.configuration.scope.load.error"));
            return;
        } finally {
            loading = false;
        }
        loadConfiguration();
        teachingPlanningSection.setScope(schoolYear, null);
    }

    private void loadConfiguration() {
        try {
            String site = siteCombo.getValue() == null ? null : siteCombo.getValue().getCode();
            var response = configurationService.findByScope(schoolYear, site);
            configuration = response == null ? null : response.getBody();
            boolean isNewConfiguration = configuration == null;
            TimeTableConfigurationDto previousConfiguration = null;
            if (configuration == null) {
                previousConfiguration = findPreviousConfiguration(site);
                configuration = previousConfiguration == null
                        ? defaultConfiguration(site)
                        : copyPreviousConfiguration(previousConfiguration, site);
            }
            teachingPlanningSection.setProposalContext(isNewConfiguration, previousSchoolYear,
                    previousConfiguration != null, configuration.getSlotDurationMinutes());
            renderConfiguration();
        } catch (Exception exception) {
            log.error("Failed to load timetable configuration for school year {} and site {}",
                    schoolYear, siteCombo.getValue() == null ? null : siteCombo.getValue().getCode(), exception);
            showError(I18n.t("timetable.configuration.load.error"));
        }
    }

    private void renderConfiguration() {
        nameField.setValue(configuration.getName() == null ? "" : configuration.getName());
        timeZoneField.setValue(configuration.getTimeZone() == null ? "" : configuration.getTimeZone());
        slotDurationField.setValue(configuration.getSlotDurationMinutes());
        Map<DayOfWeek, TimeTableConfigurationDto.DaySchedule> schedules = new EnumMap<>(DayOfWeek.class);
        if (configuration.getDaySchedules() != null) {
            configuration.getDaySchedules().forEach(schedule -> schedules.put(schedule.getDayOfWeek(), schedule));
        }
        for (DayEditor editor : weeklyEditors) {
            editor.setValue(schedules.get(editor.day));
        }
        calendarEditors.clear();
        exceptionEditors.getChildren()
                .filter(component -> component instanceof HorizontalLayout)
                .skip(1)
                .toList()
                .forEach(exceptionEditors::remove);
        if (configuration.getExceptions() != null) {
            configuration.getExceptions().stream()
                    .sorted(Comparator.comparing(TimeTableConfigurationDto.CalendarException::getExceptionDate,
                            Comparator.nullsLast(Comparator.naturalOrder())))
                    .forEach(this::appendException);
        }
    }

    private void addException() {
        if (exceptionDate.getValue() == null || exceptionType.getValue() == null) {
            showError(I18n.t("timetable.configuration.exception.required"));
            return;
        }
        TimeTableConfigurationDto.CalendarException exception =
                new TimeTableConfigurationDto.CalendarException(
                        null, exceptionDate.getValue(), exceptionType.getValue(),
                        exceptionStart.getValue(), exceptionEnd.getValue(), exceptionDescription.getValue());
        appendException(exception);
        exceptionDate.clear();
        exceptionStart.clear();
        exceptionEnd.clear();
        exceptionDescription.clear();
    }

    private void appendException(TimeTableConfigurationDto.CalendarException exception) {
        ExceptionEditor editor = new ExceptionEditor(exception);
        calendarEditors.add(editor);
        exceptionEditors.add(editor.component());
    }

    private boolean saveConfiguration() {
        try {
            TimeTableConfigurationDto request = configuration == null
                    ? new TimeTableConfigurationDto() : configuration;
            request.setName(nameField.getValue().trim());
            request.setSchoolYear(schoolYear);
            request.setSite(siteCombo.getValue() == null ? null : siteCombo.getValue().getCode());
            request.setTimeZone(timeZoneField.getValue().trim());
            request.setSlotDurationMinutes(slotDurationField.getValue());
            request.setDaySchedules(weeklyEditors.stream().map(DayEditor::toDto).toList());
            request.setExceptions(calendarEditors.stream().map(ExceptionEditor::toDto).toList());
            var response = configurationService.saveAggregate(request);
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("The server returned no saved timetable configuration.");
            }
            configuration = response.getBody();
            renderConfiguration();
            Notification.show(I18n.t("timetable.configuration.save.success"))
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            return true;
        } catch (Exception exception) {
            log.error("Failed to save timetable configuration for school year {}", schoolYear, exception);
            showError(I18n.t("timetable.configuration.save.error"));
            return false;
        }
    }

    private void startSimulation() {
        if (siteCombo.getValue() != null) {
            showError(I18n.t("timetable.planning.generation.schoolwide.only"));
            return;
        }
        if (saveConfiguration()) {
            teachingPlanningSection.startGeneration(simulateButton);
        }
    }

    private TimeTableConfigurationDto defaultConfiguration(String site) {
        TimeTableConfigurationDto defaults = new TimeTableConfigurationDto();
        defaults.setName(I18n.t("timetable.configuration.defaults.name", schoolYear));
        defaults.setSchoolYear(schoolYear);
        defaults.setSite(site);
        defaults.setTimeZone("Africa/Tunis");
        defaults.setSlotDurationMinutes(55);
        defaults.setDaySchedules(WEEK_ORDER.stream()
                .map(day -> {
                    boolean active = day != DayOfWeek.SUNDAY && day != DayOfWeek.SATURDAY;
                    List<TimeTableConfigurationDto.BreakPeriod> breaks = active
                            ? List.of(
                            breakDto(TimeTableConfigurationDto.BreakType.RECESS,
                                    LocalTime.of(10, 0), LocalTime.of(10, 15)),
                            breakDto(TimeTableConfigurationDto.BreakType.LUNCH,
                                    LocalTime.of(11, 45), LocalTime.of(13, 30)))
                            : List.of();
                    return new TimeTableConfigurationDto.DaySchedule(
                            null, "DEFAULT", day, active,
                            active ? LocalTime.of(8, 30) : null,
                            active ? LocalTime.of(15, 45) : null,
                            breaks);
                })
                .toList());
        defaults.setExceptions(new ArrayList<>());
        return defaults;
    }

    private String findPreviousSchoolYear() {
        SchoolYearMinDto currentYear = schoolYears.stream()
                .filter(year -> Objects.equals(year.getCode(), schoolYear))
                .findFirst()
                .orElse(null);
        if (currentYear == null || currentYear.getStartDate() == null) {
            return null;
        }
        return schoolYears.stream()
                .filter(year -> !Objects.equals(year.getCode(), schoolYear))
                .filter(year -> year.getCode() != null && year.getEndDate() != null
                        && !year.getEndDate().isAfter(currentYear.getStartDate()))
                .max(Comparator.comparing(SchoolYearMinDto::getEndDate))
                .map(SchoolYearMinDto::getCode)
                .orElse(null);
    }

    private TimeTableConfigurationDto findPreviousConfiguration(String site) {
        if (previousSchoolYear == null) {
            return null;
        }
        var response = configurationService.findByScope(previousSchoolYear, site);
        TimeTableConfigurationDto previous = response == null ? null : response.getBody();
        if (previous == null && site != null) {
            var schoolWideResponse = configurationService.findByScope(previousSchoolYear, null);
            previous = schoolWideResponse == null ? null : schoolWideResponse.getBody();
        }
        return previous;
    }

    private TimeTableConfigurationDto copyPreviousConfiguration(
            TimeTableConfigurationDto previous, String site) {
        TimeTableConfigurationDto proposal = defaultConfiguration(site);
        if (previous.getTimeZone() != null && !previous.getTimeZone().isBlank()) {
            proposal.setTimeZone(previous.getTimeZone());
        }
        if (previous.getSlotDurationMinutes() != null) {
            proposal.setSlotDurationMinutes(previous.getSlotDurationMinutes());
        }
        if (previous.getDaySchedules() != null && !previous.getDaySchedules().isEmpty()) {
            proposal.setDaySchedules(previous.getDaySchedules().stream()
                .map(day -> new TimeTableConfigurationDto.DaySchedule(
                        null,
                        day.getWeekPattern() == null ? "DEFAULT" : day.getWeekPattern(),
                        day.getDayOfWeek(),
                        day.getActive(),
                        day.getStartTime(),
                        day.getEndTime(),
                        day.getBreaks() == null ? List.of() : day.getBreaks().stream()
                                .map(period -> breakDto(period.getType(), period.getStartTime(), period.getEndTime()))
                                .toList()))
                .toList());
        }
        proposal.setExceptions(new ArrayList<>());
        return proposal;
    }

    private void navigateBack() {
        String year = UriUtils.encodeQueryParam(schoolYear, StandardCharsets.UTF_8);
        getUI().ifPresent(ui -> ui.navigate("edyra-pilot/timetables?schoolYear=" + year));
    }

    private void showError(String message) {
        Notification.show(message, 5000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    private TimetableAccordionSection section(String titleKey, String helpKey,
                                               TimetableAccordionSection.Requirement requirement,
                                               Component content) {
        return new TimetableAccordionSection(I18n.t(titleKey),
                I18n.t("timetable.configuration.section.help." + helpKey), requirement, content);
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

    private static TimeTableConfigurationDto.BreakPeriod breakDto(
            TimeTableConfigurationDto.BreakType type, LocalTime start, LocalTime end) {
        return new TimeTableConfigurationDto.BreakPeriod(start, end, type);
    }

    private final class DayEditor {
        private final DayOfWeek day;
        private final Checkbox active = new Checkbox(I18n.t("timetable.configuration.day.active"));
        private final TimePicker start = new TimePicker(I18n.t("timetable.configuration.day.start"));
        private final TimePicker end = new TimePicker(I18n.t("timetable.configuration.day.end"));
        private final VerticalLayout breakRows = new VerticalLayout();
        private final List<BreakEditor> breaks = new ArrayList<>();
        private final Details details;

        private DayEditor(DayOfWeek day) {
            this.day = day;
            breakRows.setPadding(false);
            breakRows.setSpacing(false);
            Button addBreak = new Button(
                    I18n.t("timetable.configuration.break.add"), VaadinIcon.PLUS.create(), event -> addBreak(null));
            HorizontalLayout hours = new HorizontalLayout(active, start, end);
            hours.setAlignItems(FlexComponent.Alignment.END);
            VerticalLayout content = new VerticalLayout(hours, breakRows, addBreak);
            content.setPadding(true);
            content.setSpacing(true);
            details = new Details(dayLabel(day), content);
            details.setOpened(true);
            details.addClassName("timetable-day-accordion");
            active.addValueChangeListener(event -> {
                if (!Boolean.TRUE.equals(event.getValue())) {
                    start.clear();
                    end.clear();
                    breaks.clear();
                    breakRows.removeAll();
                }
                updateActiveState();
            });
            updateActiveState();
        }

        private Component component() {
            return details;
        }

        private void setValue(TimeTableConfigurationDto.DaySchedule schedule) {
            breaks.clear();
            breakRows.removeAll();
            if (schedule == null) {
                active.setValue(false);
                start.clear();
                end.clear();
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

        private void addBreak(TimeTableConfigurationDto.BreakPeriod value) {
            BreakEditor editor = new BreakEditor(value);
            breaks.add(editor);
            breakRows.add(editor.component());
        }

        private void updateActiveState() {
            start.setEnabled(Boolean.TRUE.equals(active.getValue()));
            end.setEnabled(Boolean.TRUE.equals(active.getValue()));
            breakRows.setEnabled(Boolean.TRUE.equals(active.getValue()));
        }

        private TimeTableConfigurationDto.DaySchedule toDto() {
            return new TimeTableConfigurationDto.DaySchedule(
                    null, "DEFAULT", day, Boolean.TRUE.equals(active.getValue()),
                    start.getValue(), end.getValue(),
                    breaks.stream().map(BreakEditor::toDto).toList());
        }

        private final class BreakEditor {
            private final TimePicker breakStart = new TimePicker(I18n.t("timetable.configuration.break.start"));
            private final TimePicker breakEnd = new TimePicker(I18n.t("timetable.configuration.break.end"));
            private final ComboBox<TimeTableConfigurationDto.BreakType> type =
                    new ComboBox<>(I18n.t("timetable.configuration.break.type"));
            private final HorizontalLayout row;

            private BreakEditor(TimeTableConfigurationDto.BreakPeriod value) {
                type.setItems(TimeTableConfigurationDto.BreakType.values());
                type.setValue(value == null ? TimeTableConfigurationDto.BreakType.RECESS : value.getType());
                type.setItemLabelGenerator(breakType ->
                        I18n.t("timetable.configuration.breakType." + breakType.name()));
                if (value != null) {
                    breakStart.setValue(value.getStartTime());
                    breakEnd.setValue(value.getEndTime());
                }
                Button remove = new Button(VaadinIcon.TRASH.create(), event -> removeBreak());
                row = new HorizontalLayout(breakStart, breakEnd, type, remove);
                row.setAlignItems(FlexComponent.Alignment.END);
            }

            private void removeBreak() {
                breaks.remove(this);
                breakRows.remove(row);
            }

            private Component component() {
                return row;
            }

            private TimeTableConfigurationDto.BreakPeriod toDto() {
                return breakDto(type.getValue(), breakStart.getValue(), breakEnd.getValue());
            }
        }
    }

    private final class ExceptionEditor {
        private final DatePicker date = new DatePicker(I18n.t("timetable.configuration.field.date"));
        private final ComboBox<TimeTableConfigurationDto.CalendarExceptionType> type =
                new ComboBox<>(I18n.t("timetable.configuration.field.exceptionType"));
        private final TimePicker start = new TimePicker(I18n.t("timetable.configuration.field.start"));
        private final TimePicker end = new TimePicker(I18n.t("timetable.configuration.field.end"));
        private final TextField description =
                new TextField(I18n.t("timetable.configuration.field.description"));
        private final HorizontalLayout row;

        private ExceptionEditor(TimeTableConfigurationDto.CalendarException exception) {
            date.setValue(exception.getExceptionDate());
            type.setItems(TimeTableConfigurationDto.CalendarExceptionType.values());
            type.setValue(exception.getType());
            type.setItemLabelGenerator(value ->
                    I18n.t("timetable.configuration.exceptionType." + value.name()));
            start.setValue(exception.getStartTime());
            end.setValue(exception.getEndTime());
            description.setValue(exception.getDescription() == null ? "" : exception.getDescription());
            Button remove = new Button(VaadinIcon.TRASH.create(), event -> removeException());
            row = new HorizontalLayout(date, type, start, end, description, remove);
            row.setAlignItems(FlexComponent.Alignment.END);
            row.setWidthFull();
        }

        private void removeException() {
            calendarEditors.remove(this);
            exceptionEditors.remove(row);
        }

        private Component component() {
            return row;
        }

        private TimeTableConfigurationDto.CalendarException toDto() {
            return new TimeTableConfigurationDto.CalendarException(
                    null, date.getValue(), type.getValue(), start.getValue(), end.getValue(), description.getValue());
        }
    }
}
