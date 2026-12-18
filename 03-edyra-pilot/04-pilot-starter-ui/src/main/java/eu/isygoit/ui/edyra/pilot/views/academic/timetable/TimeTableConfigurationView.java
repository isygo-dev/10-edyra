package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import eu.isygoit.enums.PlanGenerationLevel;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.*;
import eu.isygoit.dto.data.InstitutionProfileDto;
import eu.isygoit.dto.data.SchoolSiteMinDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.data.TimeTablePlanRunDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.PageHeader;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;

/**
 * School-wide or per-site timetable configuration: the recurring weekly grid (opening hours, breaks, slot length)
 * and dated calendar exceptions that the Plan request factory turns into a Plan request.
 *
 * <p>Every edit is validated live by {@link TimetableConfigurationValidator}, which mirrors the server rules, so the
 * user sees the full list of problems (and the resulting weekly totals) before saving or sending the data to Plan;
 * Save and Simulate are blocked while an error remains. The server stays the authority and its message is surfaced
 * when it still refuses a save. UI thread only.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/timetable-configuration", layout = EdyraPilotMainLayout.class)
@PermitAll
public class TimeTableConfigurationView extends ManagementVerticalView
        implements HasDynamicTitle {

    private static final String KEY = TimetableConfigurationValidator.KEY;
    private static final List<DayOfWeek> WEEK_ORDER = List.of(
            DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);
    private static final int[] SLOT_PRESETS = {40, 45, 50, 55, 60};

    private final TimeTableConfigurationServiceApi configurationService;
    private final SchoolYearServiceApi schoolYearService;
    private final SchoolSiteServiceApi schoolSiteService;
    private final InstitutionProfileServiceApi institutionProfileService;
    private final TeachingPlanningSection teachingPlanningSection;
    private final Button saveButton = new Button(I18n.t("timetable.configuration.save"), VaadinIcon.CHECK.create());
    private final Button simulateButton = new Button(I18n.t("timetable.planning.generation.start"),
            VaadinIcon.CALENDAR.create());
    private final TextField schoolYearField = new TextField(I18n.t("timetable.configuration.field.schoolYear"));
    private final ComboBox<SchoolSiteMinDto> siteCombo =
            new ComboBox<>(I18n.t("timetable.configuration.field.site"));
    private final TextField nameField = new TextField(I18n.t("timetable.configuration.field.name"));
    private final ComboBox<String> timeZoneField = new ComboBox<>(I18n.t("timetable.configuration.field.timeZone"));
    private final IntegerField slotDurationField =
            new IntegerField(I18n.t("timetable.configuration.field.slotDuration"));
    private final IntegerField maxDailyAssessmentsField =
            new IntegerField(I18n.t("timetable.configuration.field.maxDailyAssessments"));
    private final VerticalLayout dayEditors = new VerticalLayout();
    private final VerticalLayout exceptionList = new VerticalLayout();
    private final Paragraph exceptionEmpty = new Paragraph(I18n.t("timetable.configuration.exception.empty"));
    private final DatePicker exceptionDate = new DatePicker(I18n.t("timetable.configuration.field.date"));
    private final ComboBox<TimeTableConfigurationDto.CalendarExceptionType> exceptionType =
            new ComboBox<>(I18n.t("timetable.configuration.field.exceptionType"));
    private final TimePicker exceptionStart = new TimePicker(I18n.t("timetable.configuration.field.start"));
    private final TimePicker exceptionEnd = new TimePicker(I18n.t("timetable.configuration.field.end"));
    private final TextField exceptionDescription = new TextField(I18n.t("timetable.configuration.field.description"));
    private final Stat activeDaysStat = new Stat("timetable.configuration.stat.activeDays");
    private final Stat teachingHoursStat = new Stat("timetable.configuration.stat.teachingHours");
    private final Stat slotsStat = new Stat("timetable.configuration.stat.slots");
    private final Stat slotLengthStat = new Stat("timetable.configuration.stat.slotLength");
    private final Span statusBadge = new Span();
    private final Div issuePanel = new Div();
    private final Div footerErrorPanel = new Div();
    private final Paragraph footerErrorMessage = new Paragraph();
    private final Paragraph defaultsNotice = new Paragraph();
    private final List<DayEditor> weeklyEditors = new ArrayList<>();
    private final List<ExceptionEditor> calendarEditors = new ArrayList<>();
    // Vaadin 24 has no slider component: a native range input (1 to 4) does the job
    private final Input generationLevelSlider = new Input();
    private final Span generationLevelLabel = new Span(I18n.t("timetable.configuration.generation.level"));
    private final Span generationLevelName = new Span();
    private final Paragraph generationLevelHelp = new Paragraph();
    private final IntegerField generationMaxTimeMinutes = new IntegerField();
    private final Paragraph generationTimeBudgetHelp = new Paragraph();
    private final Checkbox generationReproducible =
            new Checkbox(I18n.t("timetable.configuration.generation.reproducible"));
    // plan core load metric of the teachers' daily limit; empty = deployment default (TICKS)
    private final ComboBox<String> teacherLoadMetric =
            new ComboBox<>(I18n.t("timetable.configuration.generation.teacherLoadMetric"));
    private final Checkbox generationUnlimited =
            new Checkbox(I18n.t("timetable.configuration.generation.unlimited"));
    // "what will be sent": the same description is repeated on the run once it is submitted
    private final Div generationSummary = new Div();
    private TimeTableServiceApi planLimitsService;
    private Integer planMaxSeconds;
    private TimetableAccordionSection scopeSection;
    private TimetableAccordionSection weeklySection;
    private TimetableAccordionSection exceptionSection;
    private List<SchoolYearMinDto> schoolYears = List.of();
    private InstitutionProfileDto institutionProfile;
    private LocalDate yearStart;
    private LocalDate yearEnd;
    private String schoolYear;
    private String previousSchoolYear;
    private TimeTableConfigurationDto configuration;
    private String savedFingerprint;
    private SchoolSiteMinDto activeSite;
    private TimetableConfigurationValidator.Result lastResult;
    private boolean loading;
    private boolean rendering;
    private boolean institutionProfileLoadFailed;

    @Autowired
    public TimeTableConfigurationView(TimeTableConfigurationServiceApi configurationService,
                                      SchoolYearServiceApi schoolYearService,
                                      SchoolSiteServiceApi schoolSiteService,
                                      InstitutionProfileServiceApi institutionProfileService,
                                      SchoolLevelServiceApi schoolLevelService,
                                      TeachingGroupServiceApi teachingGroupService,
                                      TeachingRequirementServiceApi teachingRequirementService,
                                      SchoolClassServiceApi schoolClassService,
                                      SubjectServiceApi subjectService,
                                      TeacherServiceApi teacherService,
                                      TeacherPlanningProfileServiceApi teacherPlanningProfileService,
                                      RoomServiceApi roomService,
                                      TimeTableServiceApi timeTableService,
                                      StudentServiceApi studentService) {
        this.configurationService = configurationService;
        this.schoolYearService = schoolYearService;
        this.schoolSiteService = schoolSiteService;
        this.institutionProfileService = institutionProfileService;
        this.planLimitsService = timeTableService;
        this.teachingPlanningSection = new TeachingPlanningSection(
                teachingGroupService, teachingRequirementService, schoolClassService, schoolLevelService, subjectService,
                teacherService, teacherPlanningProfileService, roomService, timeTableService, studentService);
        this.teachingPlanningSection.setErrorReporter(this::showError);
        this.teachingPlanningSection.setRunSelectionHandler(this::applyRunParameters);
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");
        addClassName("timetable-configuration-view");
        add(new PageHeader("timetable.configuration.title", "timetable.configuration.description"));
        defaultsNotice.addClassName("timetable-defaults-notice");
        defaultsNotice.setVisible(false);
        add(defaultsNotice, buildSummaryStrip(), buildIssuePanel());
        buildScopeFields();
        buildWeeklyCalendar();
        buildExceptions();
        teachingPlanningSection.setGenerationOptions(buildGeneration());
        add(teachingPlanningSection, buildErrorFooter(), buildActionBar());
        refreshDerived();
    }

    /**
     * Time zones of the school sites first (they are the likely answer), then every IANA zone.
     */
    private static List<String> zoneOptions(List<SchoolSiteMinDto> sites) {
        java.util.LinkedHashSet<String> zones = new java.util.LinkedHashSet<>();
        if (sites != null) {
            sites.stream().map(SchoolSiteMinDto::getTimeZone).filter(zone -> zone != null && !zone.isBlank())
                    .sorted().forEach(zones::add);
        }
        ZoneId.getAvailableZoneIds().stream().sorted().forEach(zones::add);
        return List.copyOf(zones);
    }

    private static boolean isTimed(TimeTableConfigurationDto.CalendarExceptionType type) {
        return type == TimeTableConfigurationDto.CalendarExceptionType.SPECIAL_HOURS
                || type == TimeTableConfigurationDto.CalendarExceptionType.PARTIAL_CLOSURE;
    }

    // ------------------------------------------------------------------ layout

    private static boolean isValidTimeZone(String value) {
        return value != null && ZoneId.getAvailableZoneIds().contains(value.trim());
    }

    private static String referenceLabel(String name, String code) {
        if (name == null || name.isBlank()) {
            return code == null ? "" : code.trim();
        }
        String label = name.trim();
        if (code == null || code.isBlank() || label.equalsIgnoreCase(code.trim())) {
            return label;
        }
        return label + " (" + code.trim() + ")";
    }

    private static String formatDuration(int minutes) {
        return minutes <= 0 ? "0h" : minutes % 60 == 0 ? (minutes / 60) + "h"
                : (minutes / 60) + "h" + String.format("%02d", minutes % 60);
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

    private static TimePicker timePicker(String labelKey) {
        return new TimePicker(I18n.t(labelKey));
    }

    private static void setInputTooltip(Component component, String descriptionKey) {
        Tooltip.forComponent(component)
                .setText(I18n.t("timetable.configuration.tooltip." + descriptionKey));
    }

    // ------------------------------------------------------------------ loading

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
            showError(I18n.t("timetable.configuration.schoolYear.required"));
            return;
        }
        schoolYearField.setValue(schoolYear);
        loadReferenceData();
    }

    private Component buildSummaryStrip() {
        statusBadge.addClassName("timetable-status");
        Div strip = new Div(activeDaysStat, teachingHoursStat, slotsStat, slotLengthStat, statusBadge);
        strip.addClassName("timetable-summary");
        return strip;
    }

    private Component buildIssuePanel() {
        issuePanel.addClassName("timetable-issues");
        issuePanel.setVisible(false);
        return issuePanel;
    }

    private Component buildActionBar() {
        Button backButton = new Button(I18n.t("timetable.configuration.back"), VaadinIcon.ARROW_LEFT.create(),
                event -> navigateBack());
        backButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        saveButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        saveButton.addClickListener(event -> saveConfiguration());
        simulateButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        simulateButton.addClickListener(event -> startSimulation());
        Div spacer = new Div();
        spacer.addClassName("timetable-action-bar__spacer");
        Div bar = new Div(backButton, spacer, saveButton, simulateButton);
        bar.addClassName("timetable-action-bar");
        return bar;
    }

    private Component buildErrorFooter() {
        footerErrorPanel.addClassName("timetable-error-footer");
        footerErrorPanel.getElement().setAttribute("role", "alert");
        footerErrorPanel.getElement().setAttribute("aria-live", "assertive");
        footerErrorPanel.setVisible(false);
        Span title = new Span(I18n.t("timetable.configuration.error.footer.title"));
        title.addClassName("timetable-error-footer__title");
        footerErrorMessage.addClassName("timetable-error-footer__message");
        Button dismiss = new Button(VaadinIcon.CLOSE.create(), event -> footerErrorPanel.setVisible(false));
        dismiss.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        dismiss.setAriaLabel(I18n.t("timetable.configuration.error.footer.dismiss"));
        Div heading = new Div(title, dismiss);
        heading.addClassName("timetable-error-footer__heading");
        footerErrorPanel.add(heading, footerErrorMessage);
        return footerErrorPanel;
    }

    // ------------------------------------------------------------------ exceptions

    private void buildScopeFields() {
        schoolYearField.setReadOnly(true);
        setInputTooltip(schoolYearField, "schoolYear");
        siteCombo.setItemLabelGenerator(site -> site == null ? I18n.t("timetable.configuration.site.global")
                : referenceLabel(site.getName(), site.getCode()));
        setInputTooltip(siteCombo, "site");
        siteCombo.setClearButtonVisible(true);
        siteCombo.setPlaceholder(I18n.t("timetable.configuration.site.global"));
        siteCombo.addValueChangeListener(event -> onSiteChanged(event.getValue()));
        nameField.setRequiredIndicatorVisible(true);
        setInputTooltip(nameField, "name");
        nameField.setValueChangeMode(com.vaadin.flow.data.value.ValueChangeMode.LAZY);
        nameField.addValueChangeListener(event -> onFormChanged());
        timeZoneField.setRequiredIndicatorVisible(true);
        setInputTooltip(timeZoneField, "timeZone");
        timeZoneField.setItems(ZoneId.getAvailableZoneIds().stream().sorted().toList());
        timeZoneField.setAllowCustomValue(false);
        timeZoneField.setPlaceholder(I18n.t("timetable.configuration.timeZone.placeholder"));
        timeZoneField.addValueChangeListener(event -> onFormChanged());
        maxDailyAssessmentsField.setMin(1);
        maxDailyAssessmentsField.setStep(1);
        maxDailyAssessmentsField.setStepButtonsVisible(true);
        setInputTooltip(maxDailyAssessmentsField, "maxDailyAssessments");
        maxDailyAssessmentsField.addValueChangeListener(event -> onFormChanged());
        maxDailyAssessmentsField.setVisible(siteCombo.getValue() == null);
        for (Component field : List.of(schoolYearField, siteCombo, nameField, timeZoneField,
                maxDailyAssessmentsField)) {
            field.getElement().getClassList().add("timetable-field");
        }
        Div scope = new Div(schoolYearField, siteCombo, nameField, timeZoneField, maxDailyAssessmentsField);
        scope.addClassName("timetable-field-grid");
        scopeSection = section("timetable.configuration.section.institution", "institution",
                TimetableAccordionSection.Requirement.REQUIRED, scope);
        add(scopeSection);
    }

    private void buildWeeklyCalendar() {
        setInputTooltip(slotDurationField, "slotDuration");
        slotDurationField.setMin(1);
        slotDurationField.setMax(1440);
        slotDurationField.setStep(1);
        slotDurationField.setStepButtonsVisible(true);
        slotDurationField.setRequiredIndicatorVisible(true);
        slotDurationField.addValueChangeListener(event -> onFormChanged());
        Div presets = new Div();
        presets.addClassName("timetable-presets");
        presets.add(new Span(I18n.t("timetable.configuration.slot.presets")));
        for (int minutes : SLOT_PRESETS) {
            Button preset = new Button(String.valueOf(minutes), event -> slotDurationField.setValue(minutes));
            preset.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_CONTRAST);
            preset.addClassName("timetable-preset");
            preset.addClassName("timetable-preset--" + minutes);
            presets.add(preset);
        }
        Button copyHours = new Button(I18n.t("timetable.configuration.week.copyHours"),
                VaadinIcon.COPY_O.create(), event -> copyHoursToOtherActiveDays());
        copyHours.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        Div toolbar = new Div(slotDurationField, presets, copyHours);
        toolbar.addClassName("timetable-week-toolbar");

        dayEditors.setPadding(false);
        dayEditors.setSpacing(false);
        dayEditors.addClassName("timetable-days");
        for (DayOfWeek day : WEEK_ORDER) {
            DayEditor editor = new DayEditor(day);
            weeklyEditors.add(editor);
            dayEditors.add(editor.component());
        }
        VerticalLayout content = new VerticalLayout(toolbar, dayEditors);
        content.setPadding(false);
        weeklySection = section("timetable.configuration.weekly.title", "weekly",
                TimetableAccordionSection.Requirement.REQUIRED, content);
        add(weeklySection);
    }

    private void buildExceptions() {
        exceptionList.setPadding(false);
        exceptionList.setSpacing(false);
        exceptionList.addClassName("timetable-exceptions");
        exceptionEmpty.addClassName("timetable-exceptions__empty");
        exceptionType.setItems(TimeTableConfigurationDto.CalendarExceptionType.values());
        exceptionType.setValue(TimeTableConfigurationDto.CalendarExceptionType.HOLIDAY);
        exceptionType.setItemLabelGenerator(type -> I18n.t("timetable.configuration.exceptionType." + type.name()));
        setInputTooltip(exceptionDate, "exception.date");
        setInputTooltip(exceptionType, "exception.type");
        setInputTooltip(exceptionStart, "exception.start");
        setInputTooltip(exceptionEnd, "exception.end");
        setInputTooltip(exceptionDescription, "exception.description");
        exceptionType.addValueChangeListener(event -> updateAddFormTimes());
        updateAddFormTimes();
        Button addException = new Button(I18n.t("timetable.configuration.exception.add"),
                VaadinIcon.PLUS.create(), event -> addException());
        addException.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        Div form = new Div(exceptionDate, exceptionType, exceptionStart, exceptionEnd, exceptionDescription,
                addException);
        form.addClassName("timetable-exception-form");
        VerticalLayout content = new VerticalLayout(form, exceptionEmpty, exceptionList);
        content.setPadding(false);
        exceptionSection = section("timetable.configuration.exceptions.title", "exceptions",
                TimetableAccordionSection.Requirement.OPTIONAL, content);
        add(exceptionSection);
    }

    /**
     * The demand level, per-run search budget override and reproducible search, in a card of their own at the end
     * of the page.
     */
    private Component buildGeneration() {
        generationLevelSlider.setType("range");
        generationLevelSlider.getElement().setAttribute("min", "1");
        generationLevelSlider.getElement().setAttribute("max", "4");
        generationLevelSlider.getElement().setAttribute("step", "1");
        generationLevelSlider.getElement().setAttribute("aria-label",
                I18n.t("timetable.configuration.generation.level"));
        generationLevelSlider.setWidthFull();
        generationLevelSlider.setValueChangeMode(ValueChangeMode.ON_CHANGE);
        generationLevelSlider.setValue("2");
        generationLevelSlider.addValueChangeListener(event -> {
            showGenerationLevel();
            onFormChanged();
        });
        generationLevelName.addClassName("timetable-section-title");
        generationLevelHelp.addClassName("timetable-defaults-notice");
        // the search time is typed in minutes (the level's own time is the placeholder); 1 to 60 min
        generationMaxTimeMinutes.setLabel(I18n.t("timetable.configuration.generation.timeBudget"));
        generationMaxTimeMinutes.setMin(1);
        generationMaxTimeMinutes.setMax(60);
        generationMaxTimeMinutes.setStep(5);
        generationMaxTimeMinutes.setStepButtonsVisible(true);
        generationMaxTimeMinutes.setClearButtonVisible(true);
        generationMaxTimeMinutes.setWidth("16em");
        generationMaxTimeMinutes.setSuffixComponent(new Span(I18n.t("timetable.generation.unit.minutes")));
        generationMaxTimeMinutes.addValueChangeListener(event -> refreshGenerationSummary());
        generationTimeBudgetHelp.setText(I18n.t("timetable.configuration.generation.timeBudget.help"));
        generationTimeBudgetHelp.addClassName("timetable-defaults-notice");
        generationUnlimited.addValueChangeListener(event -> {
            generationMaxTimeMinutes.setEnabled(!event.getValue());
            refreshGenerationSummary();
        });
        generationReproducible.addValueChangeListener(event -> {
            refreshGenerationSummary();
            onFormChanged();
        });
        teacherLoadMetric.setItems("TICKS", "NET_TICKS", "NET_TICKS_SPLIT");
        teacherLoadMetric.setItemLabelGenerator(value -> I18n.t("timetable.configuration.generation.teacherLoadMetric."
                + value.toLowerCase(java.util.Locale.ROOT)));
        teacherLoadMetric.setAllowCustomValue(false);
        teacherLoadMetric.setClearButtonVisible(true);
        teacherLoadMetric.setPlaceholder(I18n.t("timetable.configuration.generation.teacherLoadMetric.default"));
        teacherLoadMetric.addValueChangeListener(event -> onFormChanged());
        generationSummary.addClassName("timetable-generation-summary");
        generationSummary.getElement().setAttribute("role", "status");
        generationSummary.getElement().setAttribute("aria-live", "polite");
        loadPlanMaxSeconds();
        VerticalLayout content = new VerticalLayout(
                GenerationHelp.labelWithHelp(generationLevelLabel, "timetable.generation.help.level"),
                generationLevelSlider, generationLevelName, generationLevelHelp,
                GenerationHelp.labelWithHelp(generationUnlimited, "timetable.generation.help.unlimited"),
                GenerationHelp.labelWithHelp(generationMaxTimeMinutes, "timetable.generation.help.time"),
                generationTimeBudgetHelp,
                GenerationHelp.labelWithHelp(generationReproducible, "timetable.generation.help.reproducible"),
                GenerationHelp.labelWithHelp(teacherLoadMetric, "timetable.generation.help.teacherLoadMetric"),
                new H4(I18n.t("timetable.generation.summary.title")), generationSummary);
        content.setPadding(false);
        showGenerationLevel();
        return content;
    }

    /**
     * Longest search Plan accepts, shown in the "unlimited time" lines; unknown (null) when Plan does not answer.
     */
    private void loadPlanMaxSeconds() {
        try {
            planMaxSeconds = planLimitsService == null ? null : planLimitsService.planMaxTimeSeconds();
        } catch (RuntimeException failure) {
            log.warn("The maximum search time of Plan could not be read: {}", failure.getMessage());
            planMaxSeconds = null;
        }
    }

    /**
     * Description of what the next generation will send; the run repeats it once submitted.
     */
    private void refreshGenerationSummary() {
        generationSummary.removeAll();
        Integer minutes = generationMaxTimeMinutes.getValue();
        teachingPlanningSection.setGenerationParameters(minutes == null ? null : minutes * 60,
                generationUnlimited.getValue());
        com.vaadin.flow.component.html.UnorderedList list = new com.vaadin.flow.component.html.UnorderedList();
        for (String line : PlanGenerationSummary.lines(PlanGenerationLevel.of(generationLevel()),
                minutes == null ? null : minutes * 60, generationUnlimited.getValue(), planMaxSeconds,
                generationReproducible.getValue())) {
            list.add(new com.vaadin.flow.component.html.ListItem(line));
        }
        generationSummary.add(list);
    }

    private void applyRunParameters(TimeTablePlanRunDto run) {
        if (run == null || (run.getGenerationLevel() == null && run.getMaxTimeSeconds() == null
                && run.getUnlimitedTime() == null && run.getReproducible() == null)) {
            return;
        }
        rendering = true;
        try {
            if (run.getGenerationLevel() != null) {
                generationLevelSlider.setValue(String.valueOf(Math.max(1, Math.min(4, run.getGenerationLevel()))));
            }
            if (run.getReproducible() != null) {
                generationReproducible.setValue(run.getReproducible());
            }
            if (run.getUnlimitedTime() != null) {
                boolean unlimited = run.getUnlimitedTime();
                generationUnlimited.setValue(unlimited);
                generationMaxTimeMinutes.setEnabled(!unlimited);
                if (unlimited || run.getMaxTimeSeconds() == null) {
                    generationMaxTimeMinutes.clear();
                } else {
                    generationMaxTimeMinutes.setValue(toMinutes(run.getMaxTimeSeconds()));
                }
            } else if (run.getMaxTimeSeconds() != null) {
                generationUnlimited.setValue(false);
                generationMaxTimeMinutes.setEnabled(true);
                generationMaxTimeMinutes.setValue(toMinutes(run.getMaxTimeSeconds()));
            }
            showGenerationLevel();
        } finally {
            rendering = false;
        }
        refreshDerived();
    }

    private static int toMinutes(int seconds) {
        return Math.max(1, Math.min(60, (int) Math.ceil(seconds / 60.0)));
    }

    /**
     * The level chosen on the slider, 1 to 4; 2 (balanced) when the value is missing or unreadable.
     */
    private int generationLevel() {
        try {
            int level = Integer.parseInt(generationLevelSlider.getValue());
            return level < 1 || level > 4 ? 2 : level;
        } catch (NumberFormatException e) {
            return 2;
        }
    }

    private void showGenerationLevel() {
        int level = generationLevel();
        generationLevelName.setText(I18n.t("timetable.configuration.generation.level." + level));
        generationLevelHelp.setText(I18n.t("timetable.configuration.generation.level." + level + ".help"));
        PlanGenerationLevel described = PlanGenerationLevel.of(level);
        generationMaxTimeMinutes.setPlaceholder(PlanGenerationSummary.duration(described.defaultSeconds()));
        refreshGenerationSummary();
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
            timeZoneField.setItems(zoneOptions(sites));
            SchoolYearMinDto current = schoolYears.stream()
                    .filter(year -> Objects.equals(year.getCode(), schoolYear)).findFirst().orElse(null);
            schoolYearField.setValue(current == null || current.getName() == null || current.getName().isBlank()
                    ? schoolYear : current.getName() + " (" + schoolYear + ")");
            yearStart = current == null ? null : current.getStartDate();
            yearEnd = current == null ? null : current.getEndDate();
            exceptionDate.setMin(yearStart);
            exceptionDate.setMax(yearEnd);
            activeSite = null;
        } catch (Exception exception) {
            log.error("Failed to load timetable configuration scope data for school year {}", schoolYear, exception);
            showError(PlanErrorMessages.detail(exception)
                    .map(detail -> I18n.t("timetable.configuration.scope.load.error.detail", detail))
                    .orElseGet(() -> I18n.t("timetable.configuration.scope.load.error")));
            return;
        } finally {
            loading = false;
        }
        loadConfiguration();
        teachingPlanningSection.setScope(schoolYear, null);
    }

    // ------------------------------------------------------------------ validation and state

    private void onSiteChanged(SchoolSiteMinDto requested) {
        if (loading || schoolYear == null || Objects.equals(requested, activeSite)) {
            return;
        }
        if (!isDirty()) {
            applySite(requested);
            return;
        }
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(I18n.t("timetable.configuration.discard.title"));
        dialog.add(new Paragraph(I18n.t("timetable.configuration.discard.message")));
        Button discard = new Button(I18n.t("timetable.configuration.discard.confirm"), event -> {
            dialog.close();
            applySite(requested);
        });
        discard.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        Button keep = new Button(I18n.t("timetable.configuration.discard.cancel"), event -> {
            dialog.close();
            loading = true;
            try {
                siteCombo.setValue(activeSite);
            } finally {
                loading = false;
            }
        });
        dialog.getFooter().add(keep, discard);
        dialog.setCloseOnOutsideClick(false);
        dialog.open();
    }

    private void applySite(SchoolSiteMinDto site) {
        activeSite = site;
        maxDailyAssessmentsField.setVisible(site == null);
        loadConfiguration();
        teachingPlanningSection.setScope(schoolYear, site == null ? null : site.getCode());
    }

    private void loadConfiguration() {
        try {
            String site = siteCombo.getValue() == null ? null : siteCombo.getValue().getCode();
            var response = configurationService.findByScope(schoolYear, site);
            configuration = response == null ? null : response.getBody();
            boolean isNewConfiguration = configuration == null;
            TimeTableConfigurationDto previousConfiguration = null;
            if (configuration == null) {
                loadInstitutionProfile();
                previousConfiguration = findPreviousConfiguration(site);
                configuration = previousConfiguration == null
                        ? defaultConfiguration(site)
                        : copyPreviousConfiguration(previousConfiguration, site);
            }
            defaultsNotice.setVisible(isNewConfiguration);
            if (isNewConfiguration) {
                defaultsNotice.setText(I18n.t(institutionProfileLoadFailed && previousConfiguration == null
                        ? "timetable.configuration.defaults.profileUnavailable"
                        : "timetable.configuration.defaults.notice"));
            }
            if (isNewConfiguration && siteCombo.getValue() != null
                    && siteCombo.getValue().getTimeZone() != null && !siteCombo.getValue().getTimeZone().isBlank()) {
                configuration.setTimeZone(siteCombo.getValue().getTimeZone());
            }
            teachingPlanningSection.setProposalContext(isNewConfiguration, previousSchoolYear,
                    previousConfiguration != null, configuration.getSlotDurationMinutes());
            renderConfiguration();
            // A proposal that was never saved always counts as unsaved.
            savedFingerprint = isNewConfiguration ? null : fingerprint(collect());
            refreshDerived();
        } catch (Exception exception) {
            log.error("Failed to load timetable configuration for school year {} and site {}",
                    schoolYear, siteCombo.getValue() == null ? null : siteCombo.getValue().getCode(), exception);
            showError(PlanErrorMessages.detail(exception)
                    .map(detail -> I18n.t("timetable.configuration.load.error.detail", detail))
                    .orElseGet(() -> I18n.t("timetable.configuration.load.error")));
        }
    }

    private void renderConfiguration() {
        rendering = true;
        try {
            nameField.setValue(configuration.getName() == null ? "" : configuration.getName());
            timeZoneField.setValue(configuration.getTimeZone());
            slotDurationField.setValue(configuration.getSlotDurationMinutes());
            maxDailyAssessmentsField.setValue(configuration.getMaxDailyAssessments());
            generationLevelSlider.setValue(String.valueOf(configuration.getGenerationLevel() == null
                    ? 2 : configuration.getGenerationLevel()));
            generationReproducible.setValue(Boolean.TRUE.equals(configuration.getGenerationReproducible()));
            teacherLoadMetric.setValue(configuration.getTeacherLoadMetric());
            showGenerationLevel();
            Map<DayOfWeek, TimeTableConfigurationDto.DaySchedule> schedules = new EnumMap<>(DayOfWeek.class);
            if (configuration.getDaySchedules() != null) {
                configuration.getDaySchedules().forEach(schedule -> schedules.put(schedule.getDayOfWeek(), schedule));
            }
            for (DayEditor editor : weeklyEditors) {
                editor.setValue(schedules.get(editor.day));
            }
            calendarEditors.clear();
            exceptionList.removeAll();
            if (configuration.getExceptions() != null) {
                configuration.getExceptions().stream()
                        .sorted(Comparator.comparing(TimeTableConfigurationDto.CalendarException::getExceptionDate,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                        .forEach(this::appendException);
            }
        } finally {
            rendering = false;
        }
        refreshDerived();
    }

    private void updateAddFormTimes() {
        boolean timed = isTimed(exceptionType.getValue());
        exceptionStart.setEnabled(timed);
        exceptionEnd.setEnabled(timed);
        if (!timed) {
            exceptionStart.clear();
            exceptionEnd.clear();
        }
    }

    private void addException() {
        if (exceptionDate.getValue() == null || exceptionType.getValue() == null) {
            showError(I18n.t("timetable.configuration.exception.required"));
            return;
        }
        boolean duplicate = calendarEditors.stream()
                .anyMatch(editor -> exceptionDate.getValue().equals(editor.date.getValue()));
        if (duplicate) {
            showError(I18n.t(KEY + "exception.date.duplicate", exceptionDate.getValue()));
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
        onFormChanged();
    }

    private void appendException(TimeTableConfigurationDto.CalendarException exception) {
        ExceptionEditor editor = new ExceptionEditor(exception);
        calendarEditors.add(editor);
        exceptionList.add(editor.component());
    }

    /**
     * Applies the form to the working DTO (also used for the live draft) and returns it.
     */
    private TimeTableConfigurationDto collect() {
        TimeTableConfigurationDto request = configuration == null ? new TimeTableConfigurationDto() : configuration;
        request.setName(nameField.getValue() == null ? "" : nameField.getValue().trim());
        request.setSchoolYear(schoolYear);
        request.setSite(siteCombo.getValue() == null ? null : siteCombo.getValue().getCode());
        request.setTimeZone(timeZoneField.getValue() == null ? "" : timeZoneField.getValue().trim());
        request.setSlotDurationMinutes(slotDurationField.getValue());
        if (siteCombo.getValue() == null) {
            request.setMaxDailyAssessments(maxDailyAssessmentsField.getValue());
        }
        request.setGenerationLevel(generationLevel());
        request.setGenerationReproducible(generationReproducible.getValue());
        request.setTeacherLoadMetric(teacherLoadMetric.getValue());
        request.setDaySchedules(weeklyEditors.stream().map(DayEditor::toDto).toList());
        request.setExceptions(calendarEditors.stream().map(ExceptionEditor::toDto).toList());
        return request;
    }

    private String fingerprint(TimeTableConfigurationDto dto) {
        return dto.getName() + "|" + dto.getTimeZone() + "|" + dto.getSlotDurationMinutes()
                + "|" + dto.getMaxDailyAssessments()
                + "|" + dto.getGenerationLevel() + "|" + dto.getGenerationReproducible()
                + "|" + dto.getTeacherLoadMetric()
                + "|" + dto.getDaySchedules() + "|" + dto.getExceptions();
    }

    private boolean isDirty() {
        return configuration != null && !Objects.equals(savedFingerprint, fingerprint(collect()));
    }

    // ------------------------------------------------------------------ save and send to Plan

    private void onFormChanged() {
        if (rendering) {
            return;
        }
        refreshDerived();
    }

    /**
     * Re-validates the draft and refreshes every derived element: totals, day summaries, issues, status.
     */
    private void refreshDerived() {
        TimeTableConfigurationDto draft = collect();
        SchoolYearMinDto year = schoolYears.stream()
                .filter(item -> Objects.equals(item.getCode(), schoolYear)).findFirst().orElse(null);
        lastResult = TimetableConfigurationValidator.validate(draft,
                year == null ? null : year.getStartDate(), year == null ? null : year.getEndDate());
        TimetableConfigurationValidator.Stats stats = lastResult.stats();
        activeDaysStat.setValue(String.valueOf(stats.activeDays()));
        teachingHoursStat.setValue(formatDuration(stats.weeklyTeachingMinutes()));
        slotsStat.setValue(String.valueOf(stats.weeklySlots()));
        slotLengthStat.setValue(draft.getSlotDurationMinutes() == null ? "—"
                : I18n.t("timetable.configuration.unit.minutes", draft.getSlotDurationMinutes()));
        for (DayEditor editor : weeklyEditors) {
            editor.refresh(draft.getSlotDurationMinutes(), hasError(TimetableConfigurationValidator.dayScope(editor.day)));
        }
        for (int index = 0; index < calendarEditors.size(); index++) {
            calendarEditors.get(index).markInvalid(hasError(TimetableConfigurationValidator.exceptionScope(index)));
        }
        exceptionEmpty.setVisible(calendarEditors.isEmpty());
        exceptionList.setVisible(!calendarEditors.isEmpty());
        renderIssues(lastResult);
        renderStatus(lastResult);
    }

    private boolean hasError(String scope) {
        return lastResult.issues().stream().anyMatch(issue ->
                issue.severity() == TimetableConfigurationValidator.Severity.ERROR && issue.scope().equals(scope));
    }

    private void renderIssues(TimetableConfigurationValidator.Result result) {
        issuePanel.removeAll();
        issuePanel.removeClassNames("is-error", "is-warning", "is-ok");
        if (result.issues().isEmpty()) {
            issuePanel.setVisible(false);
            return;
        }
        issuePanel.setVisible(true);
        issuePanel.addClassName(result.hasErrors() ? "is-error" : "is-warning");
        if (result.hasErrors()) {
            if (result.issues().stream().anyMatch(issue -> issue.scope().equals(TimetableConfigurationValidator.GENERAL))) {
                scopeSection.setOpened(true);
                weeklySection.setOpened(true);
            }
            if (result.issues().stream().anyMatch(issue -> issue.scope().startsWith("day:"))) {
                weeklySection.setOpened(true);
            }
            if (result.issues().stream().anyMatch(issue -> issue.scope().startsWith("exception:"))) {
                exceptionSection.setOpened(true);
            }
        }
        Span title = new Span(result.hasErrors()
                ? I18n.t(KEY + "errorCount", result.errorCount())
                : I18n.t(KEY + "warningOnly", result.warningCount()));
        title.addClassName("timetable-issues__title");
        issuePanel.add(title);
        for (TimetableConfigurationValidator.Issue issue : result.issues()) {
            boolean error = issue.severity() == TimetableConfigurationValidator.Severity.ERROR;
            Icon icon = (error ? VaadinIcon.EXCLAMATION_CIRCLE : VaadinIcon.WARNING).create();
            icon.addClassName("timetable-issue__icon");
            Span text = new Span(issueMessage(issue));
            Div row = new Div(icon, text);
            row.addClassNames("timetable-issue", error ? "timetable-issue--error" : "timetable-issue--warning");
            issuePanel.add(row);
        }
    }

    // ------------------------------------------------------------------ defaults and previous year

    private String issueMessage(TimetableConfigurationValidator.Issue issue) {
        Object[] args = issue.args().stream().map(this::displayArgument).toArray();
        return I18n.t(KEY + issue.key(), args);
    }

    private Object displayArgument(Object argument) {
        if (argument instanceof String text) {
            try {
                return dayLabel(DayOfWeek.valueOf(text));
            } catch (IllegalArgumentException notADay) {
                return text;
            }
        }
        return argument instanceof LocalDate date ? date.toString() : argument;
    }

    private void renderStatus(TimetableConfigurationValidator.Result result) {
        statusBadge.removeClassNames("is-saved", "is-dirty", "is-invalid");
        if (result.hasErrors()) {
            statusBadge.setText(I18n.t("timetable.configuration.status.invalid"));
            statusBadge.addClassName("is-invalid");
        } else if (isDirty()) {
            statusBadge.setText(I18n.t("timetable.configuration.status.unsaved"));
            statusBadge.addClassName("is-dirty");
        } else {
            statusBadge.setText(I18n.t("timetable.configuration.status.saved"));
            statusBadge.addClassName("is-saved");
        }
        saveButton.setEnabled(!result.hasErrors());
    }

    private boolean saveConfiguration() {
        TimeTableConfigurationDto request = collect();
        refreshDerived();
        if (lastResult.hasErrors()) {
            showValidationErrors();
            return false;
        }
        try {
            var response = configurationService.saveAggregate(request);
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("The server returned no saved timetable configuration.");
            }
            configuration = response.getBody();
            renderConfiguration();
            savedFingerprint = fingerprint(collect());
            refreshDerived();
            AppNotifications.success(I18n.t("timetable.configuration.save.success"));
            return true;
        } catch (Exception exception) {
            log.error("Failed to save timetable configuration for school year {}", schoolYear, exception);
            showError(PlanErrorMessages.detail(exception)
                    .map(detail -> I18n.t("timetable.configuration.save.error.detail", detail))
                    .orElseGet(() -> I18n.t("timetable.configuration.save.error")));
            return false;
        }
    }

    private void startSimulation() {
        if (siteCombo.getValue() != null) {
            showError(I18n.t("timetable.planning.generation.schoolwide.only"));
            return;
        }
        TimeTableConfigurationDto draft = collect();
        refreshDerived();
        if (lastResult.hasErrors()) {
            showValidationErrors();
            return;
        }
        if (generationMaxTimeMinutes.isInvalid()) {
            showError(I18n.t("timetable.configuration.generation.timeBudget.invalid"));
            return;
        }
        if (saveConfiguration()) {
            Integer minutes = generationMaxTimeMinutes.getValue();
            teachingPlanningSection.startGeneration(simulateButton,
                    generationUnlimited.getValue() || minutes == null ? null : minutes * 60,
                    generationUnlimited.getValue());
        }
    }

    private void showValidationErrors() {
        String details = lastResult.issues().stream()
                .filter(issue -> issue.severity() == TimetableConfigurationValidator.Severity.ERROR)
                .map(this::issueMessage)
                .collect(java.util.stream.Collectors.joining("\n"));
        showError(I18n.t(KEY + "blocked", lastResult.errorCount()) + "\n" + details);
    }

    private void copyHoursToOtherActiveDays() {
        DayEditor source = weeklyEditors.stream()
                .filter(editor -> editor.isActive() && editor.start.getValue() != null && editor.end.getValue() != null)
                .findFirst().orElse(null);
        if (source == null) {
            showError(I18n.t("timetable.configuration.week.copyHours.none"));
            return;
        }
        TimeTableConfigurationDto.DaySchedule template = source.toDto();
        int copied = 0;
        rendering = true;
        try {
            for (DayEditor editor : weeklyEditors) {
                if (editor != source && editor.isActive()) {
                    editor.apply(template);
                    copied++;
                }
            }
        } finally {
            rendering = false;
        }
        refreshDerived();
        AppNotifications.success(I18n.t("timetable.configuration.week.copyHours.done", copied, dayLabel(source.day)));
    }

    // ------------------------------------------------------------------ helpers

    private TimeTableConfigurationDto defaultConfiguration(String site) {
        TimeTableConfigurationDto defaults = new TimeTableConfigurationDto();
        defaults.setName(I18n.t("timetable.configuration.defaults.name", schoolYear));
        defaults.setSchoolYear(schoolYear);
        defaults.setSite(site);
        defaults.setTimeZone(defaultTimeZone());
        defaults.setSlotDurationMinutes(55);
        TimetableConfigurationDefaults.Hours hours = TimetableConfigurationDefaults
                .parseOpeningHours(institutionProfile == null ? null : institutionProfile.getOpeningHours())
                .orElse(new TimetableConfigurationDefaults.Hours(
                        LocalTime.of(8, 30), LocalTime.of(15, 45)));
        List<TimeTableConfigurationDto.DaySchedule> schedules =
                TimetableConfigurationDefaults.defaultWeek(hours.start(), hours.end());
        boolean hasUsableDay = schedules.stream()
                .anyMatch(day -> TimetableConfigurationValidator.dayStats(day, defaults.getSlotDurationMinutes())
                        .slots() > 0);
        if (!hasUsableDay) {
            schedules = TimetableConfigurationDefaults.defaultWeek(
                    LocalTime.of(8, 30), LocalTime.of(15, 45));
        }
        defaults.setDaySchedules(schedules);
        defaults.setExceptions(new ArrayList<>());
        return defaults;
    }

    private String defaultTimeZone() {
        String siteTimeZone = siteCombo.getValue() == null ? null : siteCombo.getValue().getTimeZone();
        if (isValidTimeZone(siteTimeZone)) {
            return siteTimeZone.trim();
        }
        String institutionTimeZone = institutionProfile == null ? null : institutionProfile.getTimezone();
        if (isValidTimeZone(institutionTimeZone)) {
            return institutionTimeZone.trim();
        }
        return siteCombo.getListDataView().getItems()
                .map(SchoolSiteMinDto::getTimeZone)
                .filter(TimeTableConfigurationView::isValidTimeZone)
                .findFirst()
                .orElse("Africa/Tunis");
    }

    private void loadInstitutionProfile() {
        institutionProfile = null;
        institutionProfileLoadFailed = false;
        try {
            var response = institutionProfileService.findAllList();
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("The server returned no institution profile.");
            }
            institutionProfile = response.getBody().stream().findFirst().orElse(null);
        } catch (Exception exception) {
            institutionProfileLoadFailed = true;
            log.warn("Could not load institution defaults for timetable configuration", exception);
        }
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
        if (site == null) {
            proposal.setMaxDailyAssessments(previous.getMaxDailyAssessments());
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
        footerErrorMessage.setText(message);
        footerErrorPanel.setVisible(true);
        AppNotifications.error(message);
    }

    private TimetableAccordionSection section(String titleKey, String helpKey,
                                              TimetableAccordionSection.Requirement requirement,
                                              Component content) {
        TimetableAccordionSection section = new TimetableAccordionSection(I18n.t(titleKey),
                I18n.t("timetable.configuration.section.help." + helpKey), requirement, content);
        section.setOpened(true);
        return section;
    }

    /**
     * A labelled figure of the summary strip.
     */
    private static final class Stat extends Div {
        private final Span value = new Span("—");

        private Stat(String labelKey) {
            value.addClassName("timetable-stat__value");
            Span label = new Span(I18n.t(labelKey));
            label.addClassName("timetable-stat__label");
            addClassName("timetable-stat");
            add(value, label);
        }

        private void setValue(String text) {
            value.setText(text);
        }
    }

    // ------------------------------------------------------------------ day editor

    private final class DayEditor {
        private final DayOfWeek day;
        private final Checkbox active = new Checkbox();
        private final TimePicker start = timePicker("timetable.configuration.day.start");
        private final TimePicker end = timePicker("timetable.configuration.day.end");
        private final TimetableDayTimeline timeline = new TimetableDayTimeline();
        private final Span summary = new Span();
        private final VerticalLayout breakRows = new VerticalLayout();
        private final List<BreakEditor> breaks = new ArrayList<>();
        private final Div body = new Div();
        private final Div card = new Div();

        private DayEditor(DayOfWeek day) {
            this.day = day;
            active.setLabel(dayLabel(day));
            setInputTooltip(active, "day.active");
            setInputTooltip(start, "day.start");
            setInputTooltip(end, "day.end");
            breakRows.setPadding(false);
            breakRows.setSpacing(false);
            Button addBreak = new Button(I18n.t("timetable.configuration.break.add"),
                    VaadinIcon.PLUS.create(), event -> {
                addBreak(null);
                onFormChanged();
            });
            addBreak.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            active.addClassName("timetable-day__toggle");
            Div hours = new Div(start, end);
            hours.addClassName("timetable-day__hours");
            timeline.addClassName("timetable-day__timeline");
            summary.addClassName("timetable-day__summary");
            Div head = new Div(active, hours, timeline, summary);
            head.addClassName("timetable-day__head");
            body.add(breakRows, addBreak);
            body.addClassName("timetable-day__body");
            card.add(head, body);
            card.addClassName("timetable-day");
            active.addValueChangeListener(event -> {
                if (!rendering) {
                    if (!Boolean.TRUE.equals(event.getValue())) {
                        start.clear();
                        end.clear();
                        breaks.clear();
                        breakRows.removeAll();
                    } else if (start.isEmpty() && end.isEmpty()) {
                        start.setValue(LocalTime.of(8, 30));
                        end.setValue(LocalTime.of(15, 45));
                    }
                }
                updateActiveState();
                onFormChanged();
            });
            start.addValueChangeListener(event -> onFormChanged());
            end.addValueChangeListener(event -> onFormChanged());
            updateActiveState();
        }

        private Component component() {
            return card;
        }

        private boolean isActive() {
            return Boolean.TRUE.equals(active.getValue());
        }

        private void setValue(TimeTableConfigurationDto.DaySchedule schedule) {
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

        /**
         * Copies hours and breaks of another day (used by "copy hours to other active days").
         */
        private void apply(TimeTableConfigurationDto.DaySchedule template) {
            start.setValue(template.getStartTime());
            end.setValue(template.getEndTime());
            breaks.clear();
            breakRows.removeAll();
            if (template.getBreaks() != null) {
                template.getBreaks().forEach(period ->
                        addBreak(breakDto(period.getType(), period.getStartTime(), period.getEndTime())));
            }
        }

        private void addBreak(TimeTableConfigurationDto.BreakPeriod value) {
            BreakEditor editor = new BreakEditor(value);
            breaks.add(editor);
            breakRows.add(editor.component());
        }

        private void updateActiveState() {
            boolean enabled = isActive();
            start.setEnabled(enabled);
            end.setEnabled(enabled);
            body.setVisible(enabled);
            card.getClassNames().set("is-inactive", !enabled);
        }

        private void refresh(Integer slotMinutes, boolean invalid) {
            TimeTableConfigurationDto.DaySchedule draft = toDto();
            timeline.update(draft.getStartTime(), draft.getEndTime(), draft.getBreaks());
            if (!isActive()) {
                summary.setText(I18n.t("timetable.configuration.day.closed"));
            } else {
                TimetableConfigurationValidator.DayStats stats =
                        TimetableConfigurationValidator.dayStats(draft, slotMinutes);
                summary.setText(stats.teachingMinutes() == 0 ? "—"
                        : I18n.t("timetable.configuration.day.summary",
                        formatDuration(stats.teachingMinutes()), stats.slots()));
            }
            card.getClassNames().set("is-invalid", invalid);
        }

        private TimeTableConfigurationDto.DaySchedule toDto() {
            return new TimeTableConfigurationDto.DaySchedule(
                    null, "DEFAULT", day, isActive(),
                    start.getValue(), end.getValue(),
                    breaks.stream().map(BreakEditor::toDto).toList());
        }

        private final class BreakEditor {
            private final TimePicker breakStart = timePicker("timetable.configuration.break.start");
            private final TimePicker breakEnd = timePicker("timetable.configuration.break.end");
            private final ComboBox<TimeTableConfigurationDto.BreakType> type =
                    new ComboBox<>(I18n.t("timetable.configuration.break.type"));
            private final Div row = new Div();

            private BreakEditor(TimeTableConfigurationDto.BreakPeriod value) {
                type.setItems(TimeTableConfigurationDto.BreakType.values());
                type.setValue(value == null ? TimeTableConfigurationDto.BreakType.RECESS : value.getType());
                type.setItemLabelGenerator(breakType ->
                        I18n.t("timetable.configuration.breakType." + breakType.name()));
                setInputTooltip(type, "break.type");
                setInputTooltip(breakStart, "break.start");
                setInputTooltip(breakEnd, "break.end");
                if (value != null) {
                    breakStart.setValue(value.getStartTime());
                    breakEnd.setValue(value.getEndTime());
                }
                Button remove = new Button(VaadinIcon.TRASH.create(), event -> removeBreak());
                remove.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR,
                        ButtonVariant.LUMO_ICON);
                remove.setAriaLabel(I18n.t("timetable.configuration.break.remove"));
                row.add(type, breakStart, breakEnd, remove);
                row.addClassName("timetable-break-row");
                type.addValueChangeListener(event -> onFormChanged());
                breakStart.addValueChangeListener(event -> onFormChanged());
                breakEnd.addValueChangeListener(event -> onFormChanged());
            }

            private void removeBreak() {
                breaks.remove(this);
                breakRows.remove(row);
                onFormChanged();
            }

            private Component component() {
                return row;
            }

            private TimeTableConfigurationDto.BreakPeriod toDto() {
                return breakDto(type.getValue(), breakStart.getValue(), breakEnd.getValue());
            }
        }
    }

    // ------------------------------------------------------------------ exception editor

    private final class ExceptionEditor {
        private final DatePicker date = new DatePicker(I18n.t("timetable.configuration.field.date"));
        private final ComboBox<TimeTableConfigurationDto.CalendarExceptionType> type =
                new ComboBox<>(I18n.t("timetable.configuration.field.exceptionType"));
        private final TimePicker start = timePicker("timetable.configuration.field.start");
        private final TimePicker end = timePicker("timetable.configuration.field.end");
        private final TextField description =
                new TextField(I18n.t("timetable.configuration.field.description"));
        private final Div row = new Div();

        private ExceptionEditor(TimeTableConfigurationDto.CalendarException exception) {
            date.setMin(yearStart);
            date.setMax(yearEnd);
            date.setValue(exception.getExceptionDate());
            type.setItems(TimeTableConfigurationDto.CalendarExceptionType.values());
            type.setValue(exception.getType());
            type.setItemLabelGenerator(value ->
                    I18n.t("timetable.configuration.exceptionType." + value.name()));
            start.setValue(exception.getStartTime());
            end.setValue(exception.getEndTime());
            description.setValue(exception.getDescription() == null ? "" : exception.getDescription());
            setInputTooltip(date, "exception.date");
            setInputTooltip(type, "exception.type");
            setInputTooltip(start, "exception.start");
            setInputTooltip(end, "exception.end");
            setInputTooltip(description, "exception.description");
            Button remove = new Button(VaadinIcon.TRASH.create(), event -> removeException());
            remove.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_ICON);
            remove.setAriaLabel(I18n.t("timetable.configuration.exception.remove"));
            row.add(date, type, start, end, description, remove);
            row.addClassName("timetable-exception-row");
            updateTimes();
            date.addValueChangeListener(event -> onFormChanged());
            description.addValueChangeListener(event -> onFormChanged());
            start.addValueChangeListener(event -> onFormChanged());
            end.addValueChangeListener(event -> onFormChanged());
            type.addValueChangeListener(event -> {
                updateTimes();
                onFormChanged();
            });
        }

        private void updateTimes() {
            boolean timed = isTimed(type.getValue());
            start.setEnabled(timed);
            end.setEnabled(timed);
            if (!timed) {
                start.clear();
                end.clear();
            }
        }

        private void markInvalid(boolean invalid) {
            row.getClassNames().set("is-invalid", invalid);
        }

        private void removeException() {
            calendarEditors.remove(this);
            exceptionList.remove(row);
            onFormChanged();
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
