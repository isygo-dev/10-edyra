package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.shared.Registration;
import eu.isygoit.api.*;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinConfirmActionDialog;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.academic.room.dialog.UpdateRoomDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog.TeachingRequirementEditorDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

@Slf4j
public class TeachingPlanningSection extends VerticalLayout {

    private static final int PLAN_POLL_INTERVAL_MILLIS = 5_000;

    private final TeachingGroupServiceApi groupService;
    private final TeachingRequirementServiceApi requirementService;
    private final SchoolClassServiceApi schoolClassService;
    private final SchoolLevelServiceApi schoolLevelService;
    private final SubjectServiceApi subjectService;
    private final TeacherServiceApi teacherService;
    private final TeacherPlanningProfileServiceApi profileService;
    private final RoomServiceApi roomService;
    private final ResourceServiceApi resourceService = SpringContextUtil.getBean(ResourceServiceApi.class);
    private final TimeTableServiceApi timetableService;
    private final Button refreshPlanButton =
            new Button(I18n.t("timetable.planning.generation.refresh"), VaadinIcon.REFRESH.create());
    // stops a calculation that is still running (the run then leaves the queue and no longer blocks a new generation)
    private final Button cancelPlanButton =
            new Button(I18n.t("timetable.planning.generation.cancel"), VaadinIcon.CLOSE_CIRCLE_O.create());
    private final Button precheckPlanButton =
            new Button(I18n.t("timetable.planning.generation.precheck"), VaadinIcon.CHECK.create());
    // opens the full explanation (what is in conflict and how to fix it) of a failed generation
    private final Button planDetailButton =
            new Button(I18n.t("timetable.planning.generation.detail"), VaadinIcon.SEARCH.create());
    // lists the calculations of the school year; a running one can be resumed (its status is fetched again)
    private final Button historyPlanButton =
            new Button(I18n.t("timetable.planning.generation.history"), VaadinIcon.TIME_BACKWARD.create());
    private final Button comparePlanButton =
            new Button(I18n.t("timetable.planning.generation.compare"), VaadinIcon.EXCHANGE.create());
    private final Paragraph planStatus = new Paragraph(I18n.t("timetable.planning.generation.idle"));
    private final TimetablePlanResultsPanel planResults = new TimetablePlanResultsPanel();
    private final Div generationOptions = new Div();
    private final ProgressBar generationProgressBar = new ProgressBar();
    private final Span generationProgressLabel =
            new Span(I18n.t("timetable.planning.generation.progress"));
    private final Div generationProgress = new Div(generationProgressLabel, generationProgressBar);
    private final TextField groupName = new TextField(I18n.t("timetable.planning.group.name"));
    private final ComboBox<TeachingGroupDto.Type> groupType =
            new ComboBox<>(I18n.t("timetable.planning.group.type"));
    private final MultiSelectComboBox<SchoolClassMinDto> groupClasses =
            new MultiSelectComboBox<>(I18n.t("timetable.planning.group.classes"));
    private final MultiSelectComboBox<StudentLookupDto> groupStudents =
            new MultiSelectComboBox<>(I18n.t("timetable.planning.group.students"));
    private final StudentServiceApi studentService;
    private final Div groupsCards = cardList();
    private final Div requirementsCards = cardList();
    private final Paragraph proposalSummary = new Paragraph();
    private final TeachingRequirementEditorDialog requirementDialog;
    private final Button applyProposalButton =
            new Button(I18n.t("timetable.planning.requirement.proposal.apply"), VaadinIcon.CHECK.create());
    private final Div roomsCards = cardList();
    private final ComboBox<TeacherMinDto> profileTeacher =
            new ComboBox<>(I18n.t("timetable.planning.profile.teacher"));
    private final NumberField maxWeeklyHours =
            new NumberField(I18n.t("timetable.planning.profile.maxWeeklyHours"));
    private final NumberField maxDailyHours =
            new NumberField(I18n.t("timetable.planning.profile.maxDailyHours"));
    private final IntegerField maxDaysPerWeek =
            new IntegerField(I18n.t("timetable.planning.profile.maxDaysPerWeek"));
    private final IntegerField maxConsecutiveSessions =
            new IntegerField(I18n.t("timetable.planning.profile.maxConsecutiveSessions"));
    private final ComboBox<String> profileWeekPattern =
            new ComboBox<>(I18n.t("timetable.planning.profile.weekPattern"));
    private final MultiSelectComboBox<DayOfWeek> workingDays =
            new MultiSelectComboBox<>(I18n.t("timetable.planning.profile.workingDays"));
    private final Div profilesCards = cardList();
    private final ComboBox<String> ruleWeekPattern =
            new ComboBox<>(I18n.t("timetable.planning.profile.weekPattern"));
    private final ComboBox<DayOfWeek> ruleDay =
            new ComboBox<>(I18n.t("timetable.planning.profile.rule.day"));
    private final TimePicker ruleStart = new TimePicker(I18n.t("timetable.planning.profile.rule.start"));
    private final TimePicker ruleEnd = new TimePicker(I18n.t("timetable.planning.profile.rule.end"));
    private final ComboBox<TeacherPlanningProfileDto.TimeRuleType> ruleType =
            new ComboBox<>(I18n.t("timetable.planning.profile.rule.type"));
    private final IntegerField ruleWeight =
            new IntegerField(I18n.t("timetable.planning.profile.rule.weight"));
    private final Div weeklyRuleCards = cardList();
    private final DatePicker unavailabilityStartDate =
            new DatePicker(I18n.t("timetable.planning.profile.unavailability.from"));
    private final DatePicker unavailabilityEndDate =
            new DatePicker(I18n.t("timetable.planning.profile.unavailability.until"));
    private final TimePicker unavailabilityStartTime =
            new TimePicker(I18n.t("timetable.planning.profile.rule.start"));
    private final TimePicker unavailabilityEndTime =
            new TimePicker(I18n.t("timetable.planning.profile.rule.end"));
    private final Div datedUnavailabilityCards = cardList();
    private final List<TeachingRequirementDto> proposedRequirements = new ArrayList<>();
    /**
     * Students of the classes selected for the group, one entry per student (a student may be in several).
     */
    private final List<StudentLookupDto> studentOptions = new ArrayList<>();
    private List<SchoolClassMinDto> classes = new ArrayList<>();
    private List<SubjectMinDto> subjects = new ArrayList<>();
    private List<TeacherMinDto> teachers = new ArrayList<>();
    private List<SchoolLevelMinDto> schoolLevels = new ArrayList<>();
    private List<ResourceMinDto> equipment = new ArrayList<>();
    private List<RoomMinDto> rooms = new ArrayList<>();
    private List<TeachingGroupDto> groups = new ArrayList<>();
    private List<TeachingRequirementDto> requirements = new ArrayList<>();
    private List<TeacherPlanningProfileDto> profiles = new ArrayList<>();
    private List<TeacherPlanningProfileDto.WeeklyRule> weeklyRules = new ArrayList<>();
    private List<TeacherPlanningProfileDto.DatedUnavailability> datedUnavailabilities = new ArrayList<>();
    private CollapsibleFormCard groupFormCard;
    private CollapsibleFormCard profileFormCard;
    private TeachingGroupDto editingGroup;
    private TeacherPlanningProfileDto editingProfile;
    private String schoolYear;
    private String previousSchoolYear;
    private boolean newConfiguration;
    private boolean previousConfigurationExists;
    private boolean proposalInitialized;
    private int proposalWithoutWeeklyHours;
    private int proposalSessionDuration = 55;
    private String site;
    private String generationClientRef;
    // search time / unlimited choice of the options panel, so the precheck verifies the request that will be sent
    private Integer plannedMaxTimeSeconds;
    private boolean plannedUnlimitedTime;
    private Long planRunId;
    private TimeTablePlanRunDto currentPlanRun;
    private Long resultsRunId;
    private Long historyRestoreRequestedRunId;
    private Long planRestoreInFlightRunId;
    private boolean planRefreshInFlight;
    private boolean planResultsLoading;
    private Registration planPollRegistration;
    private UI planPollUi;
    private int previousPollInterval = -1;
    private TimetableAccordionSection planningAccordion;
    private Button activeGenerationButton;
    private Consumer<String> errorReporter = AppNotifications::error;
    private Consumer<TimeTablePlanRunDto> runSelectionHandler = ignored -> {
    };

    public TeachingPlanningSection(TeachingGroupServiceApi groupService,
                                   TeachingRequirementServiceApi requirementService,
                                   SchoolClassServiceApi schoolClassService,
                                   SchoolLevelServiceApi schoolLevelService,
                                   SubjectServiceApi subjectService,
                                   TeacherServiceApi teacherService,
                                   TeacherPlanningProfileServiceApi profileService,
                                   RoomServiceApi roomService,
                                   TimeTableServiceApi timetableService,
                                   StudentServiceApi studentService) {
        this.studentService = studentService;
        this.groupService = groupService;
        this.requirementService = requirementService;
        this.schoolClassService = schoolClassService;
        this.schoolLevelService = schoolLevelService;
        this.subjectService = subjectService;
        this.teacherService = teacherService;
        this.profileService = profileService;
        this.roomService = roomService;
        this.timetableService = timetableService;
        this.requirementDialog = new TeachingRequirementEditorDialog(
                () -> schoolYear, this::saveRequirement, message -> showError(message));

        refreshPlanButton.addClickListener(event -> refreshPlan());
        cancelPlanButton.setVisible(false);
        cancelPlanButton.addClickListener(event -> confirmCancelPlan());
        planDetailButton.setVisible(false);
        planDetailButton.addClickListener(event -> {
            if (currentPlanRun != null) {
                showPlanError(currentPlanRun.getMessage());
            }
        });
        comparePlanButton.setVisible(false);
        cancelPlanButton.setVisible(false);
        comparePlanButton.addClickListener(event -> {
            if (planRunId != null) {
                new TimetablePlanComparisonDialog(timetableService, planRunId).open();
            }
        });
        historyPlanButton.setVisible(false);
        historyPlanButton.addClickListener(event -> {
            if (StringUtils.hasText(schoolYear)) {
                new TimetablePlanHistoryDialog(timetableService, schoolYear, planRunId, this::resumePlanRun).open();
            }
        });
        precheckPlanButton.addClickListener(event -> {
            if (StringUtils.hasText(schoolYear)) {
                new TimetablePlanPrecheckDialog(timetableService, schoolYear, plannedMaxTimeSeconds,
                        plannedUnlimitedTime).open();
            }
        });
        planResults.setRetryHandler(() -> loadPlanResults(planRunId));
        planResults.setVisible(false);
        generationOptions.setWidthFull();
        generationProgressBar.setIndeterminate(true);
        generationProgressBar.setWidthFull();
        generationProgressBar.getElement().setAttribute("aria-label",
                I18n.t("timetable.planning.generation.progress"));
        generationProgressBar.addClassName("timetable-generation-progress__bar");
        generationProgressLabel.addClassName("timetable-generation-progress__label");
        generationProgress.addClassName("timetable-generation-progress");
        generationProgress.getElement().setAttribute("role", "status");
        generationProgress.getElement().setAttribute("aria-live", "polite");
        setCalculationInProgress(false);
        applyProposalButton.addClickListener(event -> confirmApplyProposal());
        proposalSummary.setVisible(false);
        applyProposalButton.setVisible(false);
        refreshPlanButton.setEnabled(false);
        setWidthFull();
        setPadding(false);
        setSpacing(false);
        planningAccordion = section("timetable.planning.title", "planning",
                TimetableAccordionSection.Requirement.NONE, buildContent());
        add(planningAccordion);
    }

    private static boolean isGenerationFailure(TimeTablePlanRunDto run) {
        return Set.of("INFEASIBLE", "FAILED", "CANCELLED", "APPLY_FAILED")
                .contains(Objects.toString(run.getStatus(), "").toUpperCase(Locale.ROOT))
                || "INFEASIBLE".equalsIgnoreCase(run.getResultStatus())
                || "NO_RESULT".equalsIgnoreCase(run.getResultStatus());
    }

    private static String generationStateKey(TimeTablePlanRunDto run) {
        String status = Objects.toString(run.getStatus(), "").toUpperCase(Locale.ROOT);
        if ("SUCCEEDED".equals(status)) {
            if ("NO_RESULT".equalsIgnoreCase(run.getResultStatus())) {
                return "timetable.planning.generation.state.noResult";
            }
            if ("INFEASIBLE".equalsIgnoreCase(run.getResultStatus())) {
                return "timetable.planning.generation.state.infeasible";
            }
            return run.getAppliedAt() == null
                    ? "timetable.planning.generation.state.noDrafts"
                    : "timetable.planning.generation.state.completed";
        }
        PlanRunStatus parsed = PlanRunStatus.parse(status);
        return parsed == null
                ? "timetable.planning.generation.state.unknown"
                : "timetable.planning.generation.state." + parsed.stateKey();
    }

    /**
     * Label of a run status for lists (same keys as the status line, resolved from the run).
     */
    static String statusLabel(TimeTablePlanRunDto run) {
        return I18n.t(generationStateKey(run));
    }

    private static void setInputTooltip(Component component, String descriptionKey) {
        Tooltip.forComponent(component)
                .setText(I18n.t("timetable.planning.tooltip." + descriptionKey));
    }

    private static String roomLabel(RoomMinDto room) {
        return referenceLabel(room.getName(), room.getCode());
    }

    private static void configureLimit(IntegerField field) {
        field.setMin(1);
        field.setStepButtonsVisible(true);
    }

    private static void configureHours(NumberField field) {
        field.setMin(1.0 / 60.0);
        field.setMax(Integer.MAX_VALUE / 60.0);
        field.setStep(0.01);
        field.setStepButtonsVisible(true);
    }

    static int sessionsPerWeek(Integer weeklyHours) {
        if (!hasUsableWeeklyHours(weeklyHours)) {
            return 1;
        }
        return weeklyHours;
    }

    private static boolean hasUsableWeeklyHours(Integer weeklyHours) {
        return weeklyHours != null && weeklyHours >= 1 && weeklyHours <= 40;
    }

    private static String studentLabel(StudentLookupDto student) {
        String name = (java.util.Objects.toString(student.getLastName(), "") + " "
                + java.util.Objects.toString(student.getFirstName(), "")).trim();
        return name.isEmpty() ? student.getCode() : name + " (" + student.getCode() + ")";
    }

    private static IEnumRoomType.Types parseRoomType(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return IEnumRoomType.Types.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException unknown) {
            return null;
        }
    }

    private static String requirementKey(String classCode, String subjectCode) {
        return normalizeCode(classCode) + "|" + normalizeCode(subjectCode);
    }

    private static String normalizeCode(String code) {
        return StringUtils.hasText(code) ? code.trim().toLowerCase(Locale.ROOT) : null;
    }

    private static String classLabel(SchoolClassMinDto schoolClass) {
        return referenceLabel(schoolClass.getName(), schoolClass.getCode());
    }

    private static String teacherLabel(TeacherMinDto teacher) {
        if (teacher == null) {
            return "";
        }
        String code = teacher.getCode() == null ? "" : teacher.getCode();
        if (teacher.getStaffRef() == null) {
            return code;
        }
        String name = ((teacher.getStaffRef().getFirstName() == null ? "" :
                teacher.getStaffRef().getFirstName()) + " "
                + (teacher.getStaffRef().getLastName() == null ? "" :
                teacher.getStaffRef().getLastName())).trim();
        return referenceLabel(name, code);
    }

    private static String groupLabel(TeachingGroupDto group) {
        return referenceLabel(group.getName(), group.getCode());
    }

    private static String referenceLabel(String name, String code) {
        if (!StringUtils.hasText(name)) {
            return StringUtils.hasText(code) ? code.trim() : "";
        }
        String label = name.trim();
        if (!StringUtils.hasText(code) || label.equalsIgnoreCase(code.trim())) {
            return label;
        }
        return label + " (" + code.trim() + ")";
    }

    private static List<String> parseCodes(String value) {
        if (!StringUtils.hasText(value)) {
            return new ArrayList<>();
        }
        return java.util.Arrays.stream(value.split("[,;\\s]+"))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
    }

    private static String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private static <T> List<T> requiredBody(ResponseEntity<List<T>> response, String resource) {
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("The server returned no " + resource + ".");
        }
        return response.getBody();
    }

    private static <T> T requireBody(ResponseEntity<T> response, String operation) {
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("The server returned no result for " + operation + ".");
        }
        return response.getBody();
    }

    private static void requireSuccess(ResponseEntity<?> response, String operation) {
        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("The server returned an error for " + operation + ".");
        }
    }

    private static Div cardList() {
        Div list = new Div();
        list.addClassName("timetable-planning-card-list");
        return list;
    }

    private static Div planningCard(String title, List<Component> tags, Component actions) {
        Div card = new Div();
        card.addClassName("timetable-planning-card");
        Span heading = new Span(valueOrDash(title));
        heading.addClassName("timetable-planning-card__title");
        card.add(heading);
        if (!tags.isEmpty()) {
            Div tagList = new Div();
            tagList.addClassName("timetable-planning-card__tags");
            tagList.add(tags.toArray(Component[]::new));
            card.add(tagList);
        }
        if (actions != null) {
            card.add(actions);
        }
        return card;
    }

    private static Span cardTag(String label, String value) {
        Span tag = new Span();
        tag.addClassName("timetable-planning-card__tag");
        Span tagLabel = new Span(label + ": ");
        tagLabel.addClassName("timetable-planning-card__tag-label");
        tag.add(tagLabel, new Span(valueOrDash(value)));
        return tag;
    }

    private static Div cardActions(Button... buttons) {
        Div actions = new Div();
        actions.addClassName("timetable-planning-card__actions");
        actions.add(buttons);
        return actions;
    }

    private static Button smallAction(String label, VaadinIcon icon, Runnable action) {
        Button button = label == null
                ? new Button(icon.create(), event -> action.run())
                : new Button(label, icon.create(), event -> action.run());
        button.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        return button;
    }

    private static String valueOrDash(String value) {
        return StringUtils.hasText(value) ? value : "—";
    }

    private static <T> List<T> withItem(List<T> items, T item) {
        if (item == null || items.contains(item)) {
            return items;
        }
        List<T> result = new ArrayList<>(items);
        result.add(item);
        return result;
    }

    private static boolean isPlanTerminal(TimeTablePlanRunDto run) {
        if (run == null) {
            return false;
        }
        return run.getAppliedAt() != null || PlanRunStatus.isTerminal(run.getStatus());
    }

    private static boolean isForceRequired(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof feign.FeignException feign && feign.status() == 409) {
                return true;
            }
        }
        return false;
    }

    /**
     * Picks a run of the history back up: its status is fetched from Plan again (and polled while it is running).
     */
    void resumePlanRun(TimeTablePlanRunDto selectedRun) {
        if (selectedRun == null || selectedRun.getId() == null || !StringUtils.hasText(schoolYear)) {
            return;
        }
        Long runId = selectedRun.getId();
        stopPlanPolling();
        planRunId = runId;
        currentPlanRun = null;
        resultsRunId = null;
        historyRestoreRequestedRunId = runId;
        planRestoreInFlightRunId = null;
        planResultsLoading = false;
        planRefreshInFlight = false;
        planResults.setVisible(false);
        rememberPlanRunInUrl(runId);
        setCalculationInProgress(true);
        if (isPlanTerminal(selectedRun)) {
            updatePlanRun(selectedRun);
        } else {
            refreshPlan(false);
        }
    }

    public void setSchoolYear(String schoolYear) {
        setScope(schoolYear, null);
    }

    public void setErrorReporter(Consumer<String> errorReporter) {
        this.errorReporter = Objects.requireNonNull(errorReporter);
    }

    public void setScope(String schoolYear, String site) {
        boolean yearChanged = !Objects.equals(this.schoolYear, schoolYear);
        boolean scopeChanged = yearChanged || !Objects.equals(this.site, site);
        if (!scopeChanged) {
            return;
        }
        setCalculationInProgress(false);
        if (activeGenerationButton != null) {
            activeGenerationButton.setEnabled(true);
            activeGenerationButton = null;
        }
        stopPlanPolling();
        this.schoolYear = schoolYear;
        this.site = site;
        planRunId = readPlanRunId();
        currentPlanRun = null;
        resultsRunId = null;
        historyRestoreRequestedRunId = null;
        planRestoreInFlightRunId = null;
        planRefreshInFlight = false;
        planResultsLoading = false;
        planResults.setVisible(false);
        generationClientRef = null;
        planStatus.setText(I18n.t("timetable.planning.generation.idle"));
        planStatus.addClassName("timetable-plan-status");
        planStatus.removeClassNames("is-error", "is-success", "is-pending");
        planDetailButton.setVisible(false);
        comparePlanButton.setVisible(false);
        cancelPlanButton.setVisible(false);
        precheckPlanButton.setVisible(false);
        historyPlanButton.setVisible(false);
        refreshPlanButton.setEnabled(false);
        if (!StringUtils.hasText(schoolYear)) {
            return;
        }
        precheckPlanButton.setVisible(true);
        historyPlanButton.setVisible(true);
        if (scopeChanged) {
            loadData();
        }
        if (planRunId != null) {
            refreshPlan(true);
        }
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (planRunId != null && currentPlanRun != null && !isPlanTerminal(currentPlanRun)) {
            setCalculationInProgress(true);
            startPlanPolling();
            refreshPlan(true);
        }
    }

    @Override
    protected void onDetach(DetachEvent detachEvent) {
        stopPlanPolling();
        super.onDetach(detachEvent);
    }

    public void setProposalContext(boolean newConfiguration, String previousSchoolYear,
                                   boolean previousConfigurationExists, Integer slotDurationMinutes) {
        boolean contextChanged = this.newConfiguration != newConfiguration
                || !Objects.equals(this.previousSchoolYear, previousSchoolYear)
                || this.previousConfigurationExists != previousConfigurationExists;
        this.newConfiguration = newConfiguration;
        this.previousSchoolYear = previousSchoolYear;
        this.previousConfigurationExists = previousConfigurationExists;
        this.proposalSessionDuration = slotDurationMinutes == null || slotDurationMinutes < 1
                ? 55 : slotDurationMinutes;
        if (contextChanged) {
            proposedRequirements.clear();
            proposalInitialized = false;
            proposalWithoutWeeklyHours = 0;
        }
    }

    private VerticalLayout buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);
        content.add(new Paragraph(I18n.t("timetable.planning.description")),
                section("timetable.planning.groups.title", "classes",
                        TimetableAccordionSection.Requirement.OPTIONAL, buildGroupsPanel()),
                section("timetable.planning.requirements.title", "requirements",
                        TimetableAccordionSection.Requirement.REQUIRED, buildRequirementsPanel()),
                section("timetable.planning.profiles.title", "teachers",
                        TimetableAccordionSection.Requirement.OPTIONAL, buildProfilesPanel()),
                section("timetable.planning.rooms.title", "rooms",
                        TimetableAccordionSection.Requirement.OPTIONAL, buildRoomsPanel()),
                section("timetable.configuration.generation.title", "simulation",
                        TimetableAccordionSection.Requirement.NONE, buildGenerationPanel()));
        return content;
    }

    private VerticalLayout buildGenerationPanel() {
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(true);
        HorizontalLayout actions = new HorizontalLayout(
                precheckPlanButton, historyPlanButton, refreshPlanButton, cancelPlanButton, planDetailButton,
                comparePlanButton);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);
        panel.add(new Paragraph(I18n.t("timetable.planning.generation.description")),
                generationOptions, generationProgress, actions, planStatus, planResults);
        return panel;
    }

    /**
     * The search time choice of the options panel, kept so the precheck verifies the request that will be sent.
     */
    void setGenerationParameters(Integer maxTimeSeconds, boolean unlimitedTime) {
        this.plannedMaxTimeSeconds = maxTimeSeconds;
        this.plannedUnlimitedTime = unlimitedTime;
    }

    public void setGenerationOptions(Component options) {
        generationOptions.removeAll();
        generationOptions.add(Objects.requireNonNull(options));
    }

    void setRunSelectionHandler(Consumer<TimeTablePlanRunDto> handler) {
        runSelectionHandler = Objects.requireNonNull(handler);
    }

    private void setCalculationInProgress(boolean inProgress) {
        generationProgress.setVisible(inProgress);
    }

    private TimetableAccordionSection section(String titleKey, String helpKey,
                                              TimetableAccordionSection.Requirement requirement,
                                              Component content) {
        return new TimetableAccordionSection(I18n.t(titleKey),
                I18n.t("timetable.configuration.section.help." + helpKey), requirement, content);
    }

    public void startGeneration(Button generateButton) {
        startGeneration(generateButton, null);
    }

    public void startGeneration(Button generateButton, Integer maxTimeSeconds) {
        startGeneration(generateButton, maxTimeSeconds, false);
    }

    /**
     * @param unlimitedTime no time limit chosen: the search may run up to the maximum the Plan service accepts
     */
    public void startGeneration(Button generateButton, Integer maxTimeSeconds, boolean unlimitedTime) {
        if (!StringUtils.hasText(schoolYear)) {
            return;
        }
        planningAccordion.setOpened(true);
        if (!proposedRequirements.isEmpty()) {
            // Suggestions are shown in the list but only exist in this screen until they are saved.
            showError(I18n.t("timetable.planning.generation.proposal.pending", proposedRequirements.size()));
            return;
        }
        activeGenerationButton = generateButton;
        generateButton.setEnabled(false);
        setCalculationInProgress(true);
        if (!StringUtils.hasText(generationClientRef)) {
            generationClientRef = UUID.randomUUID().toString();
        }
        UI ui = UI.getCurrent();
        TimeTablePlanGenerationRequestDto request =
                new TimeTablePlanGenerationRequestDto(schoolYear, site, generationClientRef);
        request.setMaxTimeSeconds(unlimitedTime ? null : maxTimeSeconds);
        request.setUnlimitedTime(unlimitedTime);
        ContextAwareAsync.supplyAsync(() -> timetableService.generatePlan(request))
                .whenComplete((run, failure) -> ui.access(() -> {
                    if (failure != null) {
                        if (activeGenerationButton == generateButton) {
                            activeGenerationButton = null;
                            generateButton.setEnabled(true);
                            setCalculationInProgress(false);
                        }
                        log.error("Failed to submit timetable generation for school year {}", schoolYear, failure);
                        showPlanError(failure);
                        return;
                    }
                    updatePlanRun(run);
                    if (run != null && run.getId() != null) {
                        generationClientRef = null;
                    }
                }));
    }

    private void confirmCancelPlan() {
        Long runId = planRunId;
        if (runId == null || currentPlanRun == null || isPlanTerminal(currentPlanRun)) {
            return;
        }
        if (PlanRunStatus.isRunning(currentPlanRun.getStatus())) {
            // Plan is already computing: the job can only be stopped, which needs an explicit confirmation
            confirmForcedCancel(runId);
            return;
        }
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(I18n.t("timetable.planning.generation.cancel.title"));
        dialog.add(new Paragraph(I18n.t("timetable.planning.generation.cancel.confirm")));
        Button keep = new Button(I18n.t("timetable.planning.generation.cancel.keep"), event -> dialog.close());
        Button stop = new Button(I18n.t("timetable.planning.generation.cancel"), VaadinIcon.CLOSE_CIRCLE_O.create());
        stop.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_ERROR,
                com.vaadin.flow.component.button.ButtonVariant.LUMO_PRIMARY);
        stop.addClickListener(event -> {
            stop.setEnabled(false);
            UI ui = getUI().orElse(null);
            if (ui == null) {
                dialog.close();
                return;
            }
            ContextAwareAsync.supplyAsync(() -> timetableService.cancelPlan(runId, false))
                    .whenComplete((run, failure) -> ui.access(() -> {
                        dialog.close();
                        if (!isAttached() || !Objects.equals(planRunId, runId)) {
                            return;
                        }
                        if (failure != null && isForceRequired(failure)) {
                            // the job started since the last status read
                            confirmForcedCancel(runId);
                            return;
                        }
                        if (failure != null) {
                            log.error("Failed to cancel timetable Plan run {}", runId, failure);
                            showPlanError(failure);
                            return;
                        }
                        updatePlanRun(run);
                    }));
        });
        dialog.getFooter().add(keep, stop);
        dialog.open();
    }

    /**
     * Cancellation of a calculation Plan is already running: only a stop can end it, so the user must type the
     * 9-digit confirmation code (the common PIN confirmation dialog) before the forced cancellation is sent.
     */
    private void confirmForcedCancel(Long runId) {
        if (runId == null) {
            return;
        }
        TimeTablePlanRunDto[] cancelled = new TimeTablePlanRunDto[1];
        PinConfirmActionDialog dialog = new PinConfirmActionDialog(
                new PinConfirmActionDialog.Texts(
                        I18n.t("timetable.planning.generation.cancel.force.title"),
                        I18n.t("timetable.planning.generation.cancel.force.message"),
                        I18n.t("timetable.planning.generation.cancel.force.button"),
                        I18n.t("timetable.planning.generation.cancel.force.invalid"),
                        I18n.t("timetable.planning.generation.cancel.force.success"),
                        detail -> I18n.t("timetable.planning.generation.cancel.force.error", detail)),
                () -> {
                    cancelled[0] = timetableService.cancelPlan(runId, true);
                    return cancelled[0];
                },
                () -> {
                    if (isAttached() && Objects.equals(planRunId, runId)) {
                        updatePlanRun(cancelled[0]);
                    }
                },
                null,
                "timetable-dialog",
                true,
                com.vaadin.flow.component.button.ButtonVariant.LUMO_ERROR);
        dialog.open();
    }

    private void refreshPlan() {
        refreshPlan(false);
    }

    private void refreshPlan(boolean automatic) {
        if (planRunId == null || planRefreshInFlight) {
            return;
        }
        Long requestedRunId = planRunId;
        UI ui = getUI().orElse(null);
        if (ui == null) {
            return;
        }
        planRefreshInFlight = true;
        refreshPlanButton.setEnabled(false);
        ContextAwareAsync.supplyAsync(() -> timetableService.getPlanRun(requestedRunId))
                .whenComplete((run, failure) -> ui.access(() -> {
                    planRefreshInFlight = false;
                    if (!Objects.equals(planRunId, requestedRunId) || !isAttached()) {
                        return;
                    }
                    if (failure != null) {
                        log.error("Failed to refresh timetable Plan run {}", requestedRunId, failure);
                        refreshPlanButton.setEnabled(currentPlanRun == null
                                || !isPlanTerminal(currentPlanRun));
                        if (automatic) {
                            planStatus.setText(I18n.t("timetable.planning.generation.poll.error"));
                            planStatus.removeClassNames("is-success", "is-pending");
                            planStatus.addClassName("is-error");
                        } else {
                            showPlanError(failure);
                        }
                        return;
                    }
                    updatePlanRun(run);
                }));
    }

    private void updatePlanRun(TimeTablePlanRunDto run) {
        if (run == null || run.getId() == null) {
            setCalculationInProgress(false);
            if (activeGenerationButton != null) {
                activeGenerationButton.setEnabled(true);
                activeGenerationButton = null;
            }
            planStatus.setText(I18n.t("timetable.planning.generation.unavailable"));
            showError(I18n.t("timetable.planning.generation.unavailable"));
            return;
        }
        TimeTablePlanRunDto previousRun = currentPlanRun;
        boolean selectedRunChanged = previousRun == null || !Objects.equals(previousRun.getId(), run.getId());
        boolean justApplied = previousRun != null && previousRun.getAppliedAt() == null
                && run.getAppliedAt() != null;
        planRunId = run.getId();
        currentPlanRun = run;
        if (selectedRunChanged) {
            runSelectionHandler.accept(run);
        }
        rememberPlanRunInUrl(run.getId());
        boolean failed = isGenerationFailure(run);
        String message = StringUtils.hasText(run.getMessage()) ? run.getMessage().trim() : null;
        String details = (message != null && !failed ? " — " + message : "") + progressDetails(run.getProgress());
        // same wording as the "what will be sent" summary shown before the request was submitted
        String parameters = PlanGenerationSummary.runLine(run);
        planStatus.setText(I18n.t("timetable.planning.generation.status")
                + ": " + I18n.t(generationStateKey(run)) + details
                + (parameters.isEmpty() ? "" : "\n" + parameters));
        planStatus.getStyle().set("white-space", "pre-line");
        planStatus.removeClassNames("is-error", "is-success", "is-pending");
        if (failed) {
            planStatus.addClassName("is-error");
        } else if (run.getAppliedAt() != null) {
            planStatus.addClassName("is-success");
        } else {
            planStatus.addClassName("is-pending");
        }
        planDetailButton.setVisible(failed && message != null);
        boolean terminal = isPlanTerminal(run);
        comparePlanButton.setVisible(terminal && run.getId() != null);
        setCalculationInProgress(!terminal);
        if (terminal && activeGenerationButton != null) {
            activeGenerationButton.setEnabled(true);
            activeGenerationButton = null;
        }
        refreshPlanButton.setEnabled(!terminal);
        cancelPlanButton.setVisible(!terminal);
        cancelPlanButton.setEnabled(!terminal);
        comparePlanButton.setEnabled(terminal);
        if (terminal) {
            stopPlanPolling();
        } else {
            startPlanPolling();
        }
        if (failed && message != null && previousRun != null && !isPlanTerminal(previousRun)) {
            showPlanError(message);
        }
        if (Objects.equals(historyRestoreRequestedRunId, run.getId()) && terminal) {
            historyRestoreRequestedRunId = null;
            PlanRunStatus status = PlanRunStatus.parse(run.getStatus());
            if (status == PlanRunStatus.SUCCEEDED || status == PlanRunStatus.APPLY_FAILED) {
                prepareHistoryRestore(run.getId());
                return;
            }
        }
        if (run.getAppliedAt() != null) {
            planResults.setVisible(true);
            loadPlanResults(run.getId());
            if (justApplied) {
                AppNotifications.success(I18n.t("timetable.planning.generation.saved")
                        + " (" + run.getGeneratedTimetableCount() + ")");
            }
        } else if (run.getUnplannedTasks() != null && !run.getUnplannedTasks().isEmpty()) {
            planResults.setVisible(true);
            if (!Objects.equals(resultsRunId, run.getId())) {
                planResults.showResults(List.of(), run.getUnplannedTasks());
            }
        } else if (PlanRunStatus.parse(run.getStatus()) == PlanRunStatus.APPLY_FAILED) {
            planResults.setVisible(true);
            loadPlanResults(run.getId());
        } else if (!Objects.equals(resultsRunId, run.getId())) {
            planResults.setVisible(false);
        }
    }

    private void loadPlanResults(Long runId) {
        if (runId == null || planResultsLoading || Objects.equals(resultsRunId, runId)) {
            return;
        }

        UI ui = getUI().orElse(null);
        if (ui == null) {
            return;
        }
        planResultsLoading = true;
        planResults.setVisible(true);
        planResults.showLoading();
        ContextAwareAsync.supplyAsync(() -> timetableService.planTimetables(runId))
                .whenComplete((timetables, failure) -> ui.access(() -> {
                    planResultsLoading = false;
                    if (!Objects.equals(planRunId, runId) || !isAttached()) {
                        return;
                    }
                    if (failure != null) {
                        log.error("Failed to load timetables for Plan run {}", runId, failure);
                        planResults.showError(PlanErrorMessages.detail(failure).orElse(null));
                        return;
                    }
                    resultsRunId = runId;
                    boolean recoveredApplyFailure = currentPlanRun != null
                            && Objects.equals(currentPlanRun.getId(), runId)
                            && PlanRunStatus.parse(currentPlanRun.getStatus()) == PlanRunStatus.APPLY_FAILED;
                    List<eu.isygoit.dto.data.PlanRunUnplannedTaskDto> unplanned = currentPlanRun != null
                            && Objects.equals(currentPlanRun.getId(), runId)
                            ? currentPlanRun.getUnplannedTasks() : List.of();
                    planResults.showResults(timetables, unplanned);
                    if (recoveredApplyFailure) {
                        refreshPlan(true);
                    }
                }));
    }

    private void prepareHistoryRestore(Long runId) {
        UI ui = getUI().orElse(null);
        if (runId == null || ui == null || Objects.equals(planRestoreInFlightRunId, runId)) {
            return;
        }
        planRestoreInFlightRunId = runId;
        planResults.setVisible(true);
        planResults.showLoading();
        ContextAwareAsync.supplyAsync(() -> timetableService.planTimetables(runId))
                .whenComplete((existingDrafts, failure) -> ui.access(() -> {
                    if (!isAttached() || !Objects.equals(planRunId, runId)
                            || !Objects.equals(planRestoreInFlightRunId, runId)) {
                        return;
                    }
                    if (failure != null) {
                        failHistoryRestore(runId, failure);
                        return;
                    }
                    List<TimetableDto> drafts = existingDrafts == null ? List.of() : existingDrafts;
                    if (!drafts.isEmpty()) {
                        planRestoreInFlightRunId = null;
                        resultsRunId = runId;
                        List<PlanRunUnplannedTaskDto> unplanned = currentPlanRun == null
                                ? List.of() : currentPlanRun.getUnplannedTasks();
                        planResults.showResults(drafts, unplanned);
                        confirmHistoryRestoreReplacement(runId);
                    } else {
                        submitHistoryRestore(runId, false);
                    }
                }));
    }

    private void confirmHistoryRestoreReplacement(Long runId) {
        AtomicReference<List<TimetableDto>> restored = new AtomicReference<>(List.of());
        PinConfirmActionDialog dialog = new PinConfirmActionDialog(
                new PinConfirmActionDialog.Texts(
                        I18n.t("timetable.planning.generation.restore.confirm.title"),
                        I18n.t("timetable.planning.generation.restore.confirm.message"),
                        I18n.t("timetable.planning.generation.restore.confirm.button"),
                        I18n.t("timetable.planning.generation.restore.confirm.invalid"),
                        I18n.t("timetable.planning.generation.restore.confirm.success"),
                        detail -> I18n.t("timetable.planning.generation.restore.confirm.error", detail)),
                () -> {
                    List<TimetableDto> timetables = timetableService.restorePlanTimetables(runId, true);
                    restored.set(timetables);
                    return timetables;
                },
                () -> {
                    completeHistoryRestore(runId, restored.get(), false);
                    refreshPlan(false);
                },
                null,
                "timetable-dialog",
                true,
                ButtonVariant.LUMO_ERROR);
        dialog.open();
    }

    private void submitHistoryRestore(Long runId, boolean replaceExisting) {
        UI ui = getUI().orElse(null);
        if (runId == null || ui == null) {
            return;
        }
        planRestoreInFlightRunId = runId;
        planResults.showLoading();
        ContextAwareAsync.supplyAsync(() -> timetableService.restorePlanTimetables(runId, replaceExisting))
                .whenComplete((restored, failure) -> ui.access(() -> {
                    if (!isAttached() || !Objects.equals(planRunId, runId)
                            || !Objects.equals(planRestoreInFlightRunId, runId)) {
                        return;
                    }
                    planRestoreInFlightRunId = null;
                    if (failure != null) {
                        failHistoryRestore(runId, failure);
                        return;
                    }
                    completeHistoryRestore(runId, restored, true);
                    refreshPlan(false);
                }));
    }

    private void completeHistoryRestore(Long runId, List<TimetableDto> restored, boolean notify) {
        planRestoreInFlightRunId = null;
        resultsRunId = runId;
        List<PlanRunUnplannedTaskDto> unplanned = currentPlanRun != null
                && Objects.equals(currentPlanRun.getId(), runId)
                ? currentPlanRun.getUnplannedTasks() : List.of();
        List<TimetableDto> timetables = restored == null ? List.of() : restored;
        planResults.showResults(timetables, unplanned);
        if (notify) {
            AppNotifications.success(I18n.t("timetable.planning.generation.restore.success",
                    timetables.size()));
        }
    }

    private void failHistoryRestore(Long runId, Throwable failure) {
        planRestoreInFlightRunId = null;
        log.error("Failed to restore timetables for historical Plan run {}", runId, failure);
        String detail = PlanErrorMessages.detail(failure)
                .orElse(I18n.t("timetable.planning.generation.restore.error"));
        planResults.showError(detail);
        AppNotifications.error(detail);
    }

    private String progressDetails(TimeTablePlanRunDto.Progress progress) {
        if (progress == null) {
            return "";
        }
        StringBuilder details = new StringBuilder(" — ")
                .append(progress.phase() == null ? "Planning" : progress.phase())
                .append(": ").append(progress.solutions()).append(" solutions");
        if (progress.objective() != null) {
            details.append(", objective ").append(progress.objective());
        }
        if (progress.bound() != null) {
            details.append(", bound ").append(progress.bound());
        }
        if (progress.gap() != null) {
            details.append(", gap ").append(progress.gap() * 100.0).append('%');
        }
        details.append(", ").append(progress.elapsedMs()).append(" ms");
        return details.toString();
    }

    private void startPlanPolling() {
        if (planPollRegistration != null || planRunId == null || !isAttached()) {
            return;
        }
        UI ui = getUI().orElse(null);
        if (ui == null) {
            return;
        }
        planPollUi = ui;
        previousPollInterval = ui.getPollInterval();
        planPollRegistration = ui.addPollListener(event -> refreshPlan(true));
        ui.setPollInterval(PLAN_POLL_INTERVAL_MILLIS);
    }

    private void stopPlanPolling() {
        if (planPollRegistration == null) {
            return;
        }
        planPollRegistration.remove();
        planPollRegistration = null;
        if (planPollUi != null) {
            if (planPollUi.getPollInterval() == PLAN_POLL_INTERVAL_MILLIS) {
                planPollUi.setPollInterval(previousPollInterval);
            }
            planPollUi = null;
        }
    }

    private Long readPlanRunId() {
        UI ui = UI.getCurrent();
        if (ui == null) {
            return null;
        }
        String value = ui.getInternals().getActiveViewLocation()
                .getQueryParameters().getSingleParameter("planRunId").orElse(null);
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            log.warn("Ignoring invalid timetable Plan run id in URL: {}", value);
            return null;
        }
    }

    private void rememberPlanRunInUrl(Long runId) {
        getUI().ifPresent(ui -> ui.getPage().executeJs(
                "const url = new URL(window.location.href); " +
                        "url.searchParams.set('planRunId', $0); " +
                        "window.history.replaceState(window.history.state, '', url);",
                runId.toString()));
    }

    private void showPlanError(Throwable failure) {
        showPlanError(PlanErrorMessages.detail(failure).orElse(null));
    }

    private void showPlanError(String detail) {
        if (!StringUtils.hasText(detail)) {
            showError(I18n.t("timetable.planning.generation.error"));
            return;
        }
        PlanErrorMessages.Report report = PlanErrorMessages.report(detail);
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(I18n.t("timetable.planning.generation.error.title"));
        dialog.setWidth("min(760px, 92vw)");
        dialog.addClassName("timetable-error-dialog");

        Div content = new Div();
        content.addClassName("timetable-error");
        String summaryText = StringUtils.hasText(report.summary()) ? report.summary() : detail;
        Icon alert = VaadinIcon.EXCLAMATION_CIRCLE.create();
        alert.addClassName("timetable-error__icon");
        Span summary = new Span(summaryText);
        summary.addClassName("timetable-error__summary-text");
        Div summaryBlock = new Div(alert, summary);
        summaryBlock.addClassName("timetable-error__summary");
        content.add(summaryBlock);
        for (PlanErrorMessages.Section section : report.sections()) {
            Div block = new Div();
            block.addClassNames("timetable-error__section",
                    section.remedy() ? "timetable-error__section--fix" : "timetable-error__section--facts");
            if (StringUtils.hasText(section.title())) {
                Icon marker = (section.remedy() ? VaadinIcon.LIGHTBULB : VaadinIcon.SEARCH).create();
                marker.addClassName("timetable-error__section-icon");
                Span title = new Span(section.title());
                title.addClassName("timetable-error__section-title");
                Div heading = new Div(marker, title);
                heading.addClassName("timetable-error__heading");
                block.add(heading);
            }
            UnorderedList list = new UnorderedList();
            list.addClassName("timetable-error__list");
            section.items().forEach(item -> list.add(new ListItem(item)));
            block.add(list);
            content.add(block);
        }
        dialog.add(content);
        Button close = new Button(I18n.t("common.close"), event -> dialog.close());
        close.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.getFooter().add(close);
        dialog.open();
    }

    private VerticalLayout buildGroupsPanel() {
        setInputTooltip(groupName, "group.name");
        setInputTooltip(groupType, "group.type");
        setInputTooltip(groupClasses, "group.classes");
        setInputTooltip(groupStudents, "group.students");
        groupName.setRequiredIndicatorVisible(true);
        groupType.setItems(TeachingGroupDto.Type.values());
        groupType.setItemLabelGenerator(value -> I18n.t("timetable.planning.group.type." + value.name()));
        groupType.setRequiredIndicatorVisible(true);
        groupClasses.setItemLabelGenerator(TeachingPlanningSection::classLabel);
        groupClasses.setRequiredIndicatorVisible(true);
        groupClasses.addValueChangeListener(event -> refreshStudentOptions());
        groupStudents.setItemLabelGenerator(TeachingPlanningSection::studentLabel);
        groupStudents.setSelectedItemsOnTop(true);
        groupStudents.setHelperText(I18n.t("timetable.planning.group.students.hint"));
        groupStudents.setWidthFull();
        Button allStudents = new Button(I18n.t("timetable.planning.group.students.all"), VaadinIcon.USERS.create(),
                event -> groupStudents.setValue(new java.util.LinkedHashSet<>(studentOptions)));
        allStudents.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);

        Button save = new Button(I18n.t("timetable.planning.group.save"), VaadinIcon.CHECK.create(),
                event -> saveGroup());
        Button clear = new Button(I18n.t("timetable.planning.group.new"), VaadinIcon.PLUS.create(),
                event -> clearGroupForm());
        HorizontalLayout studentsRow = new HorizontalLayout(groupStudents, allStudents);
        studentsRow.addClassName("timetable-input-row");
        studentsRow.setWidthFull();
        studentsRow.setAlignItems(FlexComponent.Alignment.END);
        studentsRow.setFlexGrow(1, groupStudents);

        HorizontalLayout formRow = new HorizontalLayout(groupName, groupType, groupClasses);
        formRow.addClassName("timetable-input-row");
        formRow.setWidthFull();
        formRow.setAlignItems(FlexComponent.Alignment.END);
        formRow.setFlexGrow(1, groupName);
        formRow.setFlexGrow(1, groupClasses);

        VerticalLayout form = new VerticalLayout(formRow, studentsRow, new HorizontalLayout(save, clear));
        form.setPadding(false);
        form.setSpacing(true);
        groupFormCard = new CollapsibleFormCard(I18n.t("timetable.planning.group.form.title"), form);
        VerticalLayout panel = new VerticalLayout(groupFormCard, groupsCards);
        panel.setPadding(false);
        panel.setSpacing(true);
        return panel;
    }

    private VerticalLayout buildRequirementsPanel() {
        Button create = new Button(I18n.t("timetable.planning.requirement.new"), VaadinIcon.PLUS.create(),
                event -> requirementDialog.openForCreate());
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        VerticalLayout panel = new VerticalLayout(
                proposalSummary, applyProposalButton, create, requirementsCards);
        panel.setPadding(false);
        panel.setSpacing(true);
        return panel;
    }

    private VerticalLayout buildProfilesPanel() {
        setInputTooltip(profileTeacher, "profile.teacher");
        setInputTooltip(maxWeeklyHours, "profile.maxWeeklyHours");
        setInputTooltip(maxDailyHours, "profile.maxDailyHours");
        setInputTooltip(maxDaysPerWeek, "profile.maxDaysPerWeek");
        setInputTooltip(maxConsecutiveSessions, "profile.maxConsecutiveSessions");
        setInputTooltip(profileWeekPattern, "profile.weekPattern");
        setInputTooltip(workingDays, "profile.workingDays");
        setInputTooltip(ruleWeekPattern, "profile.rule.weekPattern");
        setInputTooltip(ruleDay, "profile.rule.day");
        setInputTooltip(ruleStart, "profile.rule.start");
        setInputTooltip(ruleEnd, "profile.rule.end");
        setInputTooltip(ruleType, "profile.rule.type");
        setInputTooltip(ruleWeight, "profile.rule.weight");
        setInputTooltip(unavailabilityStartDate, "profile.unavailability.from");
        setInputTooltip(unavailabilityEndDate, "profile.unavailability.until");
        setInputTooltip(unavailabilityStartTime, "profile.unavailability.start");
        setInputTooltip(unavailabilityEndTime, "profile.unavailability.end");
        profileTeacher.setItemLabelGenerator(TeachingPlanningSection::teacherLabel);
        profileTeacher.setRequiredIndicatorVisible(true);
        configureHours(maxWeeklyHours);
        configureHours(maxDailyHours);
        configureLimit(maxDaysPerWeek);
        maxDaysPerWeek.setMax(7);
        configureLimit(maxConsecutiveSessions);
        profileWeekPattern.setItems("DEFAULT", "A", "B");
        profileWeekPattern.setItemLabelGenerator(this::weekPatternLabel);
        profileWeekPattern.setValue("DEFAULT");
        profileWeekPattern.addValueChangeListener(event -> refreshWorkingDays());
        workingDays.setItems(EnumSet.allOf(DayOfWeek.class));
        workingDays.setItemLabelGenerator(day -> I18n.t("timetable.day." + day.name()));
        workingDays.setHelperText(I18n.t("timetable.planning.profile.workingDays.hint"));
        workingDays.setValue(EnumSet.allOf(DayOfWeek.class));
        ruleWeekPattern.setItems("DEFAULT", "A", "B");
        ruleWeekPattern.setItemLabelGenerator(this::weekPatternLabel);
        ruleWeekPattern.setValue("DEFAULT");
        ruleDay.setItems(DayOfWeek.values());
        ruleDay.setItemLabelGenerator(day -> I18n.t("timetable.day." + day.name()));
        ruleType.setItems(TeacherPlanningProfileDto.TimeRuleType.values());
        ruleType.setItemLabelGenerator(type ->
                I18n.t("timetable.planning.profile.rule.type." + type.name()));
        ruleWeight.setMin(-100);
        ruleWeight.setMax(100);
        ruleWeight.setStepButtonsVisible(true);
        Button save = new Button(I18n.t("timetable.planning.profile.save"),
                VaadinIcon.CHECK.create(), event -> saveProfile());
        Button clear = new Button(I18n.t("timetable.planning.profile.new"),
                VaadinIcon.PLUS.create(), event -> clearProfileForm());
        Button addRule = new Button(I18n.t("timetable.planning.profile.rule.add"),
                VaadinIcon.PLUS.create(), event -> addWeeklyRule());
        Button addUnavailability = new Button(I18n.t("timetable.planning.profile.unavailability.add"),
                VaadinIcon.PLUS.create(), event -> addDatedUnavailability());
        HorizontalLayout limits = new HorizontalLayout(
                maxWeeklyHours, maxDailyHours, maxDaysPerWeek, maxConsecutiveSessions);
        limits.addClassName("timetable-input-row");
        limits.setWidthFull();
        limits.setAlignItems(FlexComponent.Alignment.END);
        HorizontalLayout dayPattern = new HorizontalLayout(profileWeekPattern, workingDays);
        dayPattern.addClassName("timetable-input-row");
        dayPattern.setWidthFull();
        dayPattern.setAlignItems(FlexComponent.Alignment.END);
        dayPattern.setFlexGrow(1, workingDays);

        HorizontalLayout ruleInput = new HorizontalLayout(ruleWeekPattern, ruleDay, ruleStart,
                ruleEnd, ruleType, ruleWeight, addRule);
        ruleInput.addClassName("timetable-input-row");
        ruleInput.setWidthFull();
        ruleInput.setAlignItems(FlexComponent.Alignment.END);
        HorizontalLayout datedInput = new HorizontalLayout(unavailabilityStartDate, unavailabilityEndDate,
                unavailabilityStartTime, unavailabilityEndTime, addUnavailability);
        datedInput.addClassName("timetable-input-row");
        datedInput.setWidthFull();
        datedInput.setAlignItems(FlexComponent.Alignment.END);

        VerticalLayout form = new VerticalLayout(
                profileTeacher, limits, dayPattern,
                new com.vaadin.flow.component.html.H3(I18n.t("timetable.planning.profile.rules.title")),
                ruleInput, new Paragraph(I18n.t("timetable.planning.profile.preferences.hint")),
                weeklyRuleCards,
                new com.vaadin.flow.component.html.H3(
                        I18n.t("timetable.planning.profile.unavailability.title")),
                datedInput, datedUnavailabilityCards, new HorizontalLayout(save, clear));
        form.setPadding(false);
        form.setSpacing(true);
        profileFormCard = new CollapsibleFormCard(I18n.t("timetable.planning.profile.form.title"), form);
        VerticalLayout panel = new VerticalLayout(profileFormCard, profilesCards);
        panel.setPadding(false);
        panel.setSpacing(true);
        return panel;
    }

    private VerticalLayout buildRoomsPanel() {
        VerticalLayout panel = new VerticalLayout(
                new Paragraph(I18n.t("timetable.planning.rooms.description")),
                roomsCards,
                new Paragraph(I18n.t("timetable.planning.rooms.availability.hint")));
        panel.setPadding(false);
        panel.setSpacing(true);
        return panel;
    }

    private void refreshGroupCards() {
        groupsCards.removeAll();
        for (TeachingGroupDto group : groups) {
            List<Component> tags = new ArrayList<>();
            if (group.getType() != null) {
                tags.add(cardTag(I18n.t("timetable.planning.group.type"),
                        I18n.t("timetable.planning.group.type." + group.getType().name())));
            }
            String classNames = formatCodes(group.getSchoolClasses(), true);
            if (StringUtils.hasText(classNames)) {
                tags.add(cardTag(I18n.t("timetable.planning.group.classes"), classNames));
            }
            tags.add(cardTag(I18n.t("timetable.planning.group.members"),
                    Integer.toString(group.getStudents() == null ? 0 : group.getStudents().size())));

            Button edit = smallAction(I18n.t("timetable.planning.action.edit"),
                    VaadinIcon.EDIT, () -> editGroup(group));
            Button delete = smallAction(null, VaadinIcon.TRASH, () -> confirmDeleteGroup(group));
            delete.setAriaLabel(I18n.t("timetable.planning.action.delete"));
            groupsCards.add(planningCard(groupLabel(group), tags, cardActions(edit, delete)));
        }
    }

    private void refreshRoomCards() {
        roomsCards.removeAll();
        for (RoomMinDto room : rooms) {
            List<Component> tags = new ArrayList<>();
            if (room.getType() != null) {
                tags.add(cardTag(I18n.t("room.field.type"), I18n.t("room.type." + room.getType().name())));
            }
            if (room.getCapacity() != null) {
                tags.add(cardTag(I18n.t("room.field.capacity"), room.getCapacity().toString()));
            }
            tags.add(cardTag(I18n.t("room.field.accessible"),
                    Boolean.TRUE.equals(room.getAccessible()) ? I18n.t("common.yes") : I18n.t("common.no")));
            Button edit = smallAction(I18n.t("timetable.planning.action.edit"),
                    VaadinIcon.EDIT, () -> editRoom(room));
            roomsCards.add(planningCard(roomLabel(room), tags, cardActions(edit)));
        }
    }

    private void refreshProfileCards() {
        profilesCards.removeAll();
        for (TeacherPlanningProfileDto profile : profiles) {
            List<Component> tags = List.of(
                    cardTag(I18n.t("timetable.planning.profile.maxWeeklyHours"),
                            TeachingTimeLimitUnits.formatHours(profile.getMaxWeeklyMinutes())),
                    cardTag(I18n.t("timetable.planning.profile.maxDailyHours"),
                            TeachingTimeLimitUnits.formatHours(profile.getMaxDailyMinutes())));
            Button edit = smallAction(I18n.t("timetable.planning.action.edit"),
                    VaadinIcon.EDIT, () -> editProfile(profile));
            Button delete = smallAction(null, VaadinIcon.TRASH, () -> confirmDeleteProfile(profile));
            delete.setAriaLabel(I18n.t("timetable.planning.action.delete"));
            profilesCards.add(planningCard(teacherLabel(profile.getTeacher()), tags, cardActions(edit, delete)));
        }
    }

    private void refreshWeeklyRuleCards() {
        weeklyRuleCards.removeAll();
        for (TeacherPlanningProfileDto.WeeklyRule rule : weeklyRules) {
            List<Component> tags = new ArrayList<>();
            tags.add(cardTag(I18n.t("timetable.planning.profile.rule.day"),
                    rule.getDayOfWeek() == null ? "—" : I18n.t("timetable.day." + rule.getDayOfWeek().name())));
            tags.add(cardTag(I18n.t("timetable.planning.profile.rule.time"),
                    Objects.toString(rule.getStartTime(), "—") + "–" + Objects.toString(rule.getEndTime(), "—")));
            tags.add(cardTag(I18n.t("timetable.planning.profile.rule.type"),
                    rule.getType() == null ? "—"
                            : I18n.t("timetable.planning.profile.rule.type." + rule.getType().name())));
            if (rule.getWeight() != null) {
                tags.add(cardTag(I18n.t("timetable.planning.profile.rule.weight"),
                        rule.getWeight().toString()));
            }
            Button delete = smallAction(null, VaadinIcon.TRASH, () -> {
                weeklyRules.remove(rule);
                refreshWeeklyRuleCards();
            });
            delete.setAriaLabel(I18n.t("timetable.planning.action.delete"));
            weeklyRuleCards.add(planningCard(weekPatternLabel(rule.getWeekPattern()),
                    tags, cardActions(delete)));
        }
    }

    private void refreshDatedUnavailabilityCards() {
        datedUnavailabilityCards.removeAll();
        for (TeacherPlanningProfileDto.DatedUnavailability item : datedUnavailabilities) {
            String period = Objects.toString(item.getDateFrom(), "—") + " – "
                    + Objects.toString(item.getDateUntil(), "—");
            String time = item.getStartTime() == null
                    ? I18n.t("timetable.planning.profile.unavailability.allDay")
                    : item.getStartTime() + "–" + Objects.toString(item.getEndTime(), "—");
            Button delete = smallAction(null, VaadinIcon.TRASH, () -> {
                datedUnavailabilities.remove(item);
                refreshDatedUnavailabilityCards();
            });
            delete.setAriaLabel(I18n.t("timetable.planning.action.delete"));
            datedUnavailabilityCards.add(planningCard(period,
                    List.of(cardTag(I18n.t("timetable.planning.profile.rule.time"), time)),
                    cardActions(delete)));
        }
    }

    private void editRoom(RoomMinDto room) {
        try {
            RoomDto fullRoom = requireBody(roomService.findById(room.getId()), "load room");
            new UpdateRoomDialog(roomService, fullRoom, this::loadData).open();
        } catch (Exception exception) {
            log.error("Failed to load room {} for timetable configuration", room.getCode(), exception);
            showError(I18n.t("timetable.planning.save.error"), exception);
        }
    }

    private void loadData() {
        loadTeacherChoices();
        loadSchoolLevelChoices();
        loadRoomEquipment();
        try {
            List<SchoolClassMinDto> allClasses = requiredBody(schoolClassService.findAllList(), "school classes");
            classes = allClasses.stream()
                    .filter(item -> item.getSchoolYear() != null
                            && item.getSchoolYear().equalsIgnoreCase(schoolYear))
                    .filter(item -> item.getStatus() == null || item.getStatus() == IEnumClassStatus.Types.ACTIVE)
                    .sorted(Comparator.comparing(SchoolClassMinDto::getCode,
                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .toList();
            subjects = requiredBody(subjectService.findAllList(), "subjects").stream()
                    .filter(item -> item.getStatus() == null || item.getStatus() == IEnumSubjectStatus.Types.ACTIVE)
                    .toList();
            rooms = requiredBody(roomService.findAllList(), "rooms").stream()
                    .filter(item -> item.getStatus() == null
                            || item.getStatus() == eu.isygoit.enums.IEnumRoomStatus.Types.AVAILABLE)
                    .sorted(Comparator.comparing(RoomMinDto::getName,
                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .toList();
            groups = requiredBody(groupService.findAllList(), "teaching groups").stream()
                    .filter(item -> item.getSchoolYear() != null
                            && item.getSchoolYear().equalsIgnoreCase(schoolYear))
                    .sorted(Comparator.comparing(TeachingGroupDto::getName,
                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .toList();
            List<TeachingRequirementDto> allRequirements =
                    requiredBody(requirementService.findAllList(), "teaching requirements");
            requirements = new ArrayList<>(allRequirements.stream()
                    .filter(item -> item.getSchoolYear() != null
                            && item.getSchoolYear().equalsIgnoreCase(schoolYear))
                    .sorted(Comparator.comparing(TeachingRequirementDto::getName,
                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .toList());
            profiles = requiredBody(profileService.findAllList(), "teacher planning profiles").stream()
                    .filter(item -> item.getSchoolYear() != null
                            && item.getSchoolYear().equalsIgnoreCase(schoolYear))
                    // `teachers` only holds active teachers: the profile of an inactive one is not planned.
                    .filter(item -> findTeacher(item.getTeacher()) != null)
                    .sorted(Comparator.comparing(item -> teacherLabel(findTeacher(item.getTeacher())),
                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .toList();
            if (newConfiguration && !proposalInitialized) {
                proposedRequirements.addAll(createDefaultProposal(allRequirements));
                proposalInitialized = true;
            } else {
                removeCoveredProposalRequirements();
            }
            requirements.addAll(proposedRequirements);
            refreshChoices();
            refreshGroupCards();
            refreshRequirementCards();
            refreshProfileCards();
            refreshRoomCards();
            updateProposalControls();
        } catch (Exception exception) {
            log.error("Failed to load teaching planning data for school year {}", schoolYear, exception);
            showError(PlanErrorMessages.detail(exception)
                    .map(detail -> I18n.t("timetable.planning.load.error.detail", detail))
                    .orElseGet(() -> I18n.t("timetable.planning.load.error")), exception);
        }
    }

    private List<TeachingRequirementDto> createDefaultProposal(
            List<TeachingRequirementDto> allRequirements) {
        Map<String, Set<String>> subjectLevels = new HashMap<>();
        Map<String, Map<String, Integer>> weeklyHoursBySubjectLevel = new HashMap<>();
        for (SubjectMinDto subject : subjects) {
            if (subject.getId() == null || (subject.getStatus() != null
                    && subject.getStatus() != IEnumSubjectStatus.Types.ACTIVE)) {
                continue;
            }
            SubjectDto details = requireBody(subjectService.findById(subject.getId()), "load subject levels");
            Set<String> levels = details.getSubjectForLevels() == null ? Set.of()
                    : details.getSubjectForLevels().stream()
                    .map(level -> normalizeCode(level.getSchoolLevel()))
                    .filter(Objects::nonNull)
                    .collect(java.util.stream.Collectors.toSet());
            String subjectCode = normalizeCode(subject.getCode());
            subjectLevels.put(subjectCode, levels);
            if (details.getSubjectForLevels() != null) {
                Map<String, Integer> levelHours = new HashMap<>();
                details.getSubjectForLevels().stream()
                        .filter(level -> StringUtils.hasText(level.getSchoolLevel())
                                && level.getWeeklyHours() != null && level.getWeeklyHours() > 0)
                        .forEach(level -> levelHours.put(normalizeCode(level.getSchoolLevel()),
                                level.getWeeklyHours()));
                weeklyHoursBySubjectLevel.put(subjectCode, levelHours);
            }
        }

        List<SchoolClassMinDto> activeClasses = classes.stream()
                .filter(schoolClass -> schoolClass.getStatus() == null
                        || schoolClass.getStatus() == IEnumClassStatus.Types.ACTIVE)
                .filter(schoolClass -> StringUtils.hasText(schoolClass.getSchoolLevel()))
                .toList();
        Map<String, List<TeachingRequirementDto>> previousRequirements = new HashMap<>();
        if (previousConfigurationExists && StringUtils.hasText(previousSchoolYear)) {
            Map<String, Integer> levelOrders = new HashMap<>();
            schoolLevels.stream()
                    .filter(level -> StringUtils.hasText(level.getCode()) && level.getOrderIndex() != null)
                    .forEach(level -> levelOrders.put(normalizeCode(level.getCode()), level.getOrderIndex()));
            List<SchoolLevelMinDto> activeLevels = activeClasses.stream()
                    .map(SchoolClassMinDto::getSchoolLevel).distinct()
                    .map(this::findSchoolLevel).filter(Objects::nonNull).toList();
            for (TeachingRequirementDto previous : allRequirements) {
                if (!previousSchoolYear.equalsIgnoreCase(previous.getSchoolYear())
                        || !StringUtils.hasText(previous.getSchoolLevel())
                        || !StringUtils.hasText(previous.getSubject())) {
                    continue;
                }
                Integer previousOrder = levelOrders.get(normalizeCode(previous.getSchoolLevel()));
                if (previousOrder == null) {
                    continue;
                }
                List<SchoolLevelMinDto> nextLevels = activeLevels.stream()
                        .filter(level -> Objects.equals(levelOrders.get(normalizeCode(level.getCode())),
                                previousOrder + 1))
                        .toList();
                List<SchoolLevelMinDto> sameLevels = activeLevels.stream()
                        .filter(level -> Objects.equals(levelOrders.get(normalizeCode(level.getCode())),
                                previousOrder))
                        .toList();
                SchoolLevelMinDto target = nextLevels.size() == 1 ? nextLevels.get(0)
                        : nextLevels.isEmpty() && sameLevels.size() == 1 ? sameLevels.get(0) : null;
                if (target == null) {
                    continue;
                }
                previousRequirements.computeIfAbsent(
                                requirementKey(target.getCode(), previous.getSubject()), key -> new ArrayList<>())
                        .add(previous);
            }
        }

        Set<String> coveredPairs = new HashSet<>();
        for (TeachingRequirementDto current : requirements) {
            if (StringUtils.hasText(current.getSchoolLevel())) {
                coveredPairs.add(requirementKey(current.getSchoolLevel(), current.getSubject()));
            }
        }

        List<TeachingRequirementDto> proposal = new ArrayList<>();
        List<SchoolLevelMinDto> activeLevels = activeClasses.stream()
                .map(SchoolClassMinDto::getSchoolLevel).distinct()
                .map(this::findSchoolLevel).filter(Objects::nonNull).toList();
        List<SubjectMinDto> activeSubjects = subjects.stream()
                .filter(subject -> subject.getStatus() == null
                        || subject.getStatus() == IEnumSubjectStatus.Types.ACTIVE)
                .toList();

        for (SchoolLevelMinDto level : activeLevels) {
            Set<String> levelSubjects = subjectLevels.entrySet().stream()
                    .filter(entry -> entry.getValue().contains(normalizeCode(level.getCode())))
                    .map(Map.Entry::getKey)
                    .collect(java.util.stream.Collectors.toSet());
            for (SubjectMinDto subject : activeSubjects) {
                String key = requirementKey(level.getCode(), subject.getCode());
                if (!levelSubjects.contains(normalizeCode(subject.getCode())) || coveredPairs.contains(key)) {
                    continue;
                }
                List<TeachingRequirementDto> previous =
                        previousRequirements.getOrDefault(key, List.of());
                if (previous.isEmpty()) {
                    TeachingRequirementDto suggested = defaultRequirement(level, subject);
                    Integer weeklyHours = weeklyHoursBySubjectLevel
                            .getOrDefault(normalizeCode(subject.getCode()), Map.of())
                            .get(normalizeCode(level.getCode()));
                    if (!hasUsableWeeklyHours(weeklyHours)) {
                        proposalWithoutWeeklyHours++;
                    }
                    suggested.setSessionsPerWeek(sessionsPerWeek(weeklyHours));
                    proposal.add(suggested);
                } else {
                    proposal.add(copyRequirement(previous.get(0), level, subject));
                }
            }
        }
        return proposal;
    }

    private TeachingRequirementDto defaultRequirement(SchoolLevelMinDto level, SubjectMinDto subject) {
        TeachingRequirementDto proposal = new TeachingRequirementDto();
        proposal.setName(I18n.t("timetable.planning.requirement.proposal.name",
                subject.getName(), referenceLabel(level.getName(), level.getCode())));
        proposal.setSchoolYear(schoolYear);
        proposal.setSchoolLevel(level.getCode());
        proposal.setSubject(subject.getCode());
        proposal.setSessionsPerWeek(1);
        proposal.setSessionDurationMinutes(proposalSessionDuration);
        proposal.setConsecutiveSlots(1);
        proposal.setMaxSessionsPerDay(1);
        proposal.setRequiresAccessibleRoom(false);
        proposal.setRequiredEquipmentCodes(List.of());
        proposal.setCandidateTeacherCodes(List.of());
        return proposal;
    }

    private TeachingRequirementDto copyRequirement(
            TeachingRequirementDto source, SchoolLevelMinDto level, SubjectMinDto subject) {
        TeachingRequirementDto proposal = defaultRequirement(level, subject);
        proposal.setSessionsPerWeek(source.getSessionsPerWeek() == null || source.getSessionsPerWeek() < 1
                ? 1 : source.getSessionsPerWeek());
        proposal.setSessionDurationMinutes(source.getSessionDurationMinutes() == null
                || source.getSessionDurationMinutes() < 1
                ? proposalSessionDuration : source.getSessionDurationMinutes());
        proposal.setConsecutiveSlots(source.getConsecutiveSlots());
        proposal.setPreferredPeriod(source.getPreferredPeriod());
        proposal.setMaxSessionsPerDay(source.getMaxSessionsPerDay());
        proposal.setRequiredRoomType(source.getRequiredRoomType());
        proposal.setRequiresAccessibleRoom(Boolean.TRUE.equals(source.getRequiresAccessibleRoom()));
        proposal.setRequiredEquipmentCodes(source.getRequiredEquipmentCodes() == null
                ? List.of() : List.copyOf(source.getRequiredEquipmentCodes()));
        return proposal;
    }

    private void removeCoveredProposalRequirements() {
        Set<String> currentPairs = new HashSet<>();
        requirements.stream()
                .filter(requirement -> requirement.getId() != null)
                .forEach(requirement -> currentPairs.add(
                        requirementKey(requirement.getSchoolLevel(), requirement.getSubject())));
        proposedRequirements.removeIf(requirement ->
                currentPairs.contains(requirementKey(requirement.getSchoolLevel(), requirement.getSubject())));
    }

    private void refreshRequirementCards() {
        requirementsCards.removeAll();
        for (TeachingRequirementDto requirement : requirements) {
            List<Component> tags = new ArrayList<>();
            if (isProposal(requirement)) {
                tags.add(cardTag(I18n.t("timetable.planning.requirement.proposal.source"),
                        I18n.t("timetable.planning.requirement.proposal.tag")));
            }
            tags.add(cardTag(I18n.t("timetable.planning.requirement.target"),
                    valueOrDash(requirementTargetLabel(requirement))));
            tags.add(cardTag(I18n.t("timetable.planning.requirement.subject"),
                    valueOrDash(subjectLabel(requirement.getSubject()))));
            tags.add(cardTag(I18n.t("timetable.planning.requirement.sessions"),
                    Objects.toString(requirement.getSessionsPerWeek(), "0")));
            tags.add(cardTag(I18n.t("timetable.planning.requirement.duration"),
                    Objects.toString(requirement.getSessionDurationMinutes(), "0")));
            tags.add(cardTag(I18n.t("timetable.planning.requirement.candidates"),
                    valueOrDash(teacherLabels(requirement.getCandidateTeacherCodes()))));
            tags.add(cardTag(I18n.t("timetable.planning.requirement.accessibleRoom"),
                    Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom())
                            ? I18n.t("common.yes") : I18n.t("common.no")));
            IEnumRoomType.Types requiredType = parseRoomType(requirement.getRequiredRoomType());
            if (requiredType != null) {
                tags.add(cardTag(I18n.t("timetable.planning.requirement.roomType"),
                        I18n.t("room.type." + requiredType.name())));
            }

            Button edit = smallAction(I18n.t("timetable.planning.action.edit"),
                    VaadinIcon.EDIT, () -> editRequirement(requirement));
            Button delete = smallAction(null, VaadinIcon.TRASH,
                    () -> confirmDeleteRequirement(requirement));
            delete.setAriaLabel(I18n.t("timetable.planning.action.delete"));
            requirementsCards.add(planningCard(
                    referenceLabel(requirement.getName(), requirement.getCode()), tags, cardActions(edit, delete)));
        }
    }

    private void refreshStudentOptions() {
        Set<String> keptCodes = groupStudents.getValue().stream().map(StudentLookupDto::getCode)
                .collect(java.util.stream.Collectors.toSet());
        studentOptions.clear();
        List<String> classCodes = groupClasses.getValue().stream().map(SchoolClassMinDto::getCode)
                .filter(StringUtils::hasText).sorted().toList();
        if (!classCodes.isEmpty()) {
            try {
                List<StudentLookupDto> found = studentService.lookupByClasses(classCodes);
                Set<String> seen = new HashSet<>();
                if (found != null) {
                    found.stream().filter(student -> student.getCode() != null && seen.add(student.getCode()))
                            .forEach(studentOptions::add);
                }
            } catch (Exception exception) {
                log.error("Failed to load the students of classes {}", classCodes, exception);
                showError(I18n.t("timetable.planning.group.students.load.error"), exception);
            }
        }
        groupStudents.setItems(studentOptions);
        groupStudents.setValue(studentOptions.stream()
                .filter(student -> keptCodes.contains(student.getCode()))
                .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new)));
    }

    private void loadTeacherChoices() {
        try {
            teachers = requiredBody(teacherService.findAllList(), "teachers").stream()
                    .filter(item -> item.getStatus() == null
                            || item.getStatus() == eu.isygoit.enums.IEnumTeacherStatus.Types.ACTIVE)
                    .toList();
        } catch (Exception exception) {
            teachers = new ArrayList<>();
            log.error("Failed to load candidate teacher choices for school year {}", schoolYear, exception);
            showError(I18n.t("timetable.planning.load.error"), exception);
        }
    }

    private void loadSchoolLevelChoices() {
        try {
            schoolLevels = requiredBody(schoolLevelService.findAllList(), "school levels").stream()
                    .filter(item -> item.getStatus() == null
                            || item.getStatus() == eu.isygoit.enums.IEnumEnabledBinaryStatus.Types.ENABLED)
                    .toList();
        } catch (Exception exception) {
            schoolLevels = new ArrayList<>();
            log.error("Failed to load school level choices for school year {}", schoolYear, exception);
            showError(I18n.t("timetable.planning.load.error"), exception);
        }
    }

    private void loadRoomEquipment() {
        try {
            Set<IEnumResourceCategory.Types> categories = Set.of(
                    IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE,
                    IEnumResourceCategory.Types.MATERIEL_PEDAGOGIQUE,
                    IEnumResourceCategory.Types.INFORMATIQUE,
                    IEnumResourceCategory.Types.AUDIOVISUEL,
                    IEnumResourceCategory.Types.MOBILIER);
            equipment = requiredBody(resourceService.findAllList(), "room equipment").stream()
                    .filter(resource -> resource.getRoomId() != null)
                    .filter(resource -> categories.contains(resource.getCategory()))
                    .filter(resource -> resource.getStatus() == IEnumResourceStatus.Types.AVAILABLE
                            || resource.getStatus() == IEnumResourceStatus.Types.ASSIGNED)
                    .sorted(Comparator.comparing(ResourceMinDto::getName,
                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .toList();
        } catch (Exception exception) {
            equipment = new ArrayList<>();
            log.error("Failed to load room equipment choices for school year {}", schoolYear, exception);
            showError(I18n.t("timetable.planning.load.error"), exception);
        }
    }

    private void updateProposalControls() {
        boolean hasProposal = !proposedRequirements.isEmpty();
        proposalSummary.setVisible(hasProposal);
        applyProposalButton.setVisible(hasProposal);
        if (hasProposal) {
            proposalSummary.setText(I18n.t("timetable.planning.requirement.proposal.summary",
                    String.valueOf(proposedRequirements.size()),
                    String.valueOf(proposalWithoutWeeklyHours)));
            applyProposalButton.setText(I18n.t("timetable.planning.requirement.proposal.apply",
                    String.valueOf(proposedRequirements.size())));
        }
    }

    private boolean isProposal(TeachingRequirementDto requirement) {
        return requirement != null && proposedRequirements.stream().anyMatch(proposal -> proposal == requirement);
    }

    private void refreshChoices() {
        groupClasses.setItems(classes);
        requirementDialog.setOptions(schoolLevels, subjects, equipment, teachers, this::teacherLabel);
        profileTeacher.setItems(teachers);
    }

    private void saveGroup() {
        if (!StringUtils.hasText(groupName.getValue()) || groupType.getValue() == null
                || groupClasses.getValue() == null || groupClasses.getValue().isEmpty()) {
            showError(I18n.t("timetable.planning.group.required"));
            return;
        }
        try {
            TeachingGroupDto request = editingGroup == null ? new TeachingGroupDto() : editingGroup;
            request.setName(groupName.getValue().trim());
            request.setSchoolYear(schoolYear);
            request.setType(groupType.getValue());
            request.setSchoolClasses(groupClasses.getValue().stream()
                    .map(SchoolClassMinDto::getCode).filter(StringUtils::hasText).sorted().toList());
            request.setStudents(groupStudents.getValue().stream().map(StudentLookupDto::getCode)
                    .filter(StringUtils::hasText).sorted().toList());
            if (editingGroup == null) {
                requireBody(groupService.create(request), "create teaching group");
            } else {
                requireBody(groupService.update(request.getId(), request), "update teaching group");
            }
            clearGroupForm();
            groupFormCard.close();
            loadData();
            showSuccess(I18n.t("timetable.planning.save.success"));
        } catch (Exception exception) {
            log.error("Failed to save teaching group for school year {}", schoolYear, exception);
            showError(I18n.t("timetable.planning.save.error"), exception);
        }
    }

    private void editGroup(TeachingGroupDto group) {
        editingGroup = group;
        groupFormCard.open(I18n.t("timetable.planning.form.editing", groupLabel(group)));
        groupName.setValue(group.getName() == null ? "" : group.getName());
        groupType.setValue(group.getType());
        Set<String> selectedCodes = group.getSchoolClasses() == null
                ? Set.of() : Set.copyOf(group.getSchoolClasses());
        groupClasses.setValue(classes.stream()
                .filter(schoolClass -> selectedCodes.contains(schoolClass.getCode()))
                .collect(java.util.stream.Collectors.toSet()));
        Set<String> memberCodes = group.getStudents() == null ? Set.of() : Set.copyOf(group.getStudents());
        groupStudents.setValue(studentOptions.stream()
                .filter(student -> memberCodes.contains(student.getCode()))
                .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new)));
    }

    private void clearGroupForm() {
        editingGroup = null;
        groupName.clear();
        groupType.clear();
        groupClasses.clear();
        groupStudents.clear();
    }

    private boolean saveRequirement(TeachingRequirementDto request) {
        boolean proposalEdit = isProposal(request);
        try {
            if (proposalEdit) {
                refreshRequirementCards();
                showSuccess(I18n.t("timetable.planning.requirement.proposal.updated"));
                return true;
            }
            if (request.getId() == null) {
                requireBody(requirementService.create(request), "create teaching requirement");
            } else {
                requireBody(requirementService.update(request.getId(), request), "update teaching requirement");
            }
            loadData();
            showSuccess(I18n.t("timetable.planning.save.success"));
            return true;
        } catch (Exception exception) {
            log.error("Failed to save teaching requirement for school year {}", schoolYear, exception);
            showError(I18n.t("timetable.planning.save.error"), exception);
            return false;
        }
    }

    private void editRequirement(TeachingRequirementDto requirement) {
        requirementDialog.openForEdit(requirement);
    }

    private void saveProfile() {
        if (profileTeacher.getValue() == null || !StringUtils.hasText(schoolYear)) {
            showError(I18n.t("timetable.planning.profile.required"));
            return;
        }
        if (workingDays.getValue() == null || workingDays.getValue().isEmpty()) {
            showError(I18n.t("timetable.planning.profile.workingDays.required"));
            return;
        }
        try {
            TeacherPlanningProfileDto request = editingProfile == null
                    ? new TeacherPlanningProfileDto() : editingProfile;
            request.setTeacher(profileTeacher.getValue().getCode());
            request.setSchoolYear(schoolYear);
            request.setMaxWeeklyMinutes(TeachingTimeLimitUnits.toMinutes(maxWeeklyHours.getValue()));
            request.setMaxDailyMinutes(TeachingTimeLimitUnits.toMinutes(maxDailyHours.getValue()));
            request.setMaxDaysPerWeek(maxDaysPerWeek.getValue());
            request.setMaxConsecutiveSessions(maxConsecutiveSessions.getValue());
            String pattern = profileWeekPattern.getValue();
            if (!StringUtils.hasText(pattern)) {
                showError(I18n.t("timetable.planning.profile.required"));
                return;
            }
            List<TeacherPlanningProfileDto.WorkingDay> updatedWorkingDays = new ArrayList<>();
            if (request.getWorkingDays() != null) {
                request.getWorkingDays().stream()
                        .filter(day -> !pattern.equals(day.getWeekPattern()))
                        .forEach(updatedWorkingDays::add);
            }
            Set<DayOfWeek> selectedDays = workingDays.getValue() == null
                    ? Set.of() : workingDays.getValue();
            for (DayOfWeek day : DayOfWeek.values()) {
                updatedWorkingDays.add(new TeacherPlanningProfileDto.WorkingDay(
                        pattern, day, selectedDays.contains(day)));
            }
            request.setWorkingDays(updatedWorkingDays);
            request.setWeeklyRules(new ArrayList<>(weeklyRules));
            request.setDatedUnavailabilities(new ArrayList<>(datedUnavailabilities));
            if (editingProfile == null) {
                requireBody(profileService.create(request), "create teacher planning profile");
            } else {
                requireBody(profileService.update(request.getId(), request),
                        "update teacher planning profile");
            }
            clearProfileForm();
            profileFormCard.close();
            loadData();
            showSuccess(I18n.t("timetable.planning.save.success"));
        } catch (Exception exception) {
            log.error("Failed to save teacher planning profile for school year {}", schoolYear, exception);
            showError(I18n.t("timetable.planning.save.error"), exception);
        }
    }

    private void editProfile(TeacherPlanningProfileDto profile) {
        editingProfile = profile;
        profileFormCard.open(I18n.t("timetable.planning.form.editing", teacherLabel(findTeacher(profile.getTeacher()))));
        profileTeacher.setValue(findTeacher(profile.getTeacher()));
        maxWeeklyHours.setValue(TeachingTimeLimitUnits.toHours(profile.getMaxWeeklyMinutes()));
        maxDailyHours.setValue(TeachingTimeLimitUnits.toHours(profile.getMaxDailyMinutes()));
        maxDaysPerWeek.setValue(profile.getMaxDaysPerWeek());
        maxConsecutiveSessions.setValue(profile.getMaxConsecutiveSessions());
        weeklyRules = profile.getWeeklyRules() == null
                ? new ArrayList<>() : new ArrayList<>(profile.getWeeklyRules());
        datedUnavailabilities = profile.getDatedUnavailabilities() == null
                ? new ArrayList<>() : new ArrayList<>(profile.getDatedUnavailabilities());
        refreshWeeklyRuleCards();
        refreshDatedUnavailabilityCards();
        profileWeekPattern.setValue("DEFAULT");
        refreshWorkingDays();
    }

    private void clearProfileForm() {
        editingProfile = null;
        profileTeacher.clear();
        maxWeeklyHours.clear();
        maxDailyHours.clear();
        maxDaysPerWeek.clear();
        maxConsecutiveSessions.clear();
        profileWeekPattern.setValue("DEFAULT");
        workingDays.setValue(EnumSet.allOf(DayOfWeek.class));
        weeklyRules = new ArrayList<>();
        datedUnavailabilities = new ArrayList<>();
        refreshWeeklyRuleCards();
        refreshDatedUnavailabilityCards();
        ruleWeekPattern.setValue("DEFAULT");
        ruleDay.clear();
        ruleStart.clear();
        ruleEnd.clear();
        ruleType.clear();
        ruleWeight.clear();
        unavailabilityStartDate.clear();
        unavailabilityEndDate.clear();
        unavailabilityStartTime.clear();
        unavailabilityEndTime.clear();
    }

    private void refreshWorkingDays() {
        String pattern = profileWeekPattern.getValue();
        if (!StringUtils.hasText(pattern)) {
            workingDays.clear();
            return;
        }
        List<TeacherPlanningProfileDto.WorkingDay> profileDays =
                editingProfile == null ? null : editingProfile.getWorkingDays();
        boolean hasPatternRules = profileDays != null && profileDays.stream()
                .anyMatch(day -> pattern.equals(day.getWeekPattern())
                        || (!"DEFAULT".equals(pattern) && "DEFAULT".equals(day.getWeekPattern())));
        Set<DayOfWeek> selected = !hasPatternRules
                ? EnumSet.allOf(DayOfWeek.class)
                : profileDays.stream()
                .filter(day -> pattern.equals(day.getWeekPattern())
                        || (!"DEFAULT".equals(pattern) && "DEFAULT".equals(day.getWeekPattern())
                        && profileDays.stream().noneMatch(rule -> pattern.equals(rule.getWeekPattern())
                        && rule.getDayOfWeek() == day.getDayOfWeek())))
                .filter(day -> Boolean.TRUE.equals(day.getWorking()))
                .map(TeacherPlanningProfileDto.WorkingDay::getDayOfWeek)
                .collect(java.util.stream.Collectors.toCollection(() -> EnumSet.noneOf(DayOfWeek.class)));
        workingDays.setValue(selected);
    }

    private void addWeeklyRule() {
        if (!StringUtils.hasText(ruleWeekPattern.getValue()) || ruleDay.getValue() == null
                || ruleStart.getValue() == null || ruleEnd.getValue() == null
                || !ruleStart.getValue().isBefore(ruleEnd.getValue()) || ruleType.getValue() == null
                || (ruleType.getValue() == TeacherPlanningProfileDto.TimeRuleType.PREFERRED
                && ruleWeight.getValue() == null)) {
            showError(I18n.t("timetable.planning.profile.rule.invalid",
                    Objects.toString(ruleWeekPattern.getValue(), "-"),
                    Objects.toString(ruleDay.getValue(), "-"),
                    Objects.toString(ruleStart.getValue(), "-"),
                    Objects.toString(ruleEnd.getValue(), "-"),
                    Objects.toString(ruleType.getValue(), "-"),
                    Objects.toString(ruleWeight.getValue(), "-")));
            return;
        }
        weeklyRules.add(new TeacherPlanningProfileDto.WeeklyRule(
                ruleWeekPattern.getValue(), ruleDay.getValue(), ruleStart.getValue(), ruleEnd.getValue(),
                ruleType.getValue(), ruleType.getValue() == TeacherPlanningProfileDto.TimeRuleType.PREFERRED
                ? ruleWeight.getValue() : null));
        refreshWeeklyRuleCards();
        ruleDay.clear();
        ruleStart.clear();
        ruleEnd.clear();
        ruleType.clear();
        ruleWeight.clear();
    }

    private void addDatedUnavailability() {
        LocalDate from = unavailabilityStartDate.getValue();
        LocalDate until = unavailabilityEndDate.getValue();
        LocalTime start = unavailabilityStartTime.getValue();
        LocalTime end = unavailabilityEndTime.getValue();
        if (from == null || until == null || from.isAfter(until)
                || ((start == null) != (end == null))
                || (start != null && !start.isBefore(end))) {
            showError(I18n.t("timetable.planning.profile.unavailability.invalid",
                    Objects.toString(from, "-"), Objects.toString(until, "-"),
                    Objects.toString(start, "-"), Objects.toString(end, "-")));
            return;
        }
        datedUnavailabilities.add(new TeacherPlanningProfileDto.DatedUnavailability(from, until, start, end));
        refreshDatedUnavailabilityCards();
        unavailabilityStartDate.clear();
        unavailabilityEndDate.clear();
        unavailabilityStartTime.clear();
        unavailabilityEndTime.clear();
    }

    private void confirmDeleteProfile(TeacherPlanningProfileDto profile) {
        confirmDelete(I18n.t("timetable.planning.profile.delete.confirm"), () -> {
            requireSuccess(profileService.delete(profile.getId()), "delete teacher planning profile");
            clearProfileForm();
            loadData();
            showSuccess(I18n.t("timetable.planning.delete.success"));
        });
    }

    private void confirmDeleteGroup(TeachingGroupDto group) {
        confirmDelete(I18n.t("timetable.planning.group.delete.confirm"), () -> {
            requireSuccess(groupService.delete(group.getId()), "delete teaching group");
            clearGroupForm();
            loadData();
            showSuccess(I18n.t("timetable.planning.delete.success"));
        });
    }

    private void confirmDeleteRequirement(TeachingRequirementDto requirement) {
        if (isProposal(requirement)) {
            confirmDelete(I18n.t("timetable.planning.requirement.delete.confirm"), () -> {
                proposedRequirements.removeIf(proposal -> proposal == requirement);
                requirements.removeIf(item -> item == requirement);
                refreshRequirementCards();
                updateProposalControls();
            });
            return;
        }
        confirmDelete(I18n.t("timetable.planning.requirement.delete.confirm"), () -> {
            requireSuccess(requirementService.delete(requirement.getId()), "delete teaching requirement");
            loadData();
            showSuccess(I18n.t("timetable.planning.delete.success"));
        });
    }

    private void confirmApplyProposal() {
        if (proposedRequirements.isEmpty()) {
            return;
        }
        int proposalCount = proposedRequirements.size();
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(I18n.t("timetable.planning.requirement.proposal.confirm.title"));
        dialog.add(new Paragraph(I18n.t("timetable.planning.requirement.proposal.confirm", proposalCount)));
        Button cancel = new Button(I18n.t("timetable.planning.action.cancel"), event -> dialog.close());
        Button apply = new Button(I18n.t("timetable.planning.requirement.proposal.confirm.apply"),
                VaadinIcon.CHECK.create());
        apply.addClickListener(event -> {
            apply.setEnabled(false);
            for (TeachingRequirementDto proposal : List.copyOf(proposedRequirements)) {
                try {
                    requireBody(requirementService.create(proposal), "save proposed teaching requirement");
                    proposedRequirements.removeIf(item -> item == proposal);
                } catch (Exception exception) {
                    log.error("Failed to save timetable proposal for school year {}", schoolYear, exception);
                    dialog.close();
                    loadData();
                    showError(I18n.t("timetable.planning.requirement.proposal.apply.error"), exception);
                    return;
                }
            }
            dialog.close();
            loadData();
            showSuccess(I18n.t("timetable.planning.requirement.proposal.saved", proposalCount));
        });
        HorizontalLayout actions = new HorizontalLayout(cancel, apply);
        actions.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        dialog.add(actions);
        dialog.open();
    }

    private void confirmDelete(String message, Runnable deleteAction) {
        Dialog dialog = new Dialog();
        dialog.add(new Paragraph(message));
        Button cancel = new Button(I18n.t("timetable.planning.action.cancel"), event -> dialog.close());
        Button delete = new Button(I18n.t("timetable.planning.action.delete"), event -> {
            try {
                deleteAction.run();
                dialog.close();
            } catch (Exception exception) {
                log.error("Failed to delete teaching planning data", exception);
                showError(I18n.t("timetable.planning.delete.error"), exception);
            }
        });
        HorizontalLayout actions = new HorizontalLayout(cancel, delete);
        actions.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        dialog.add(actions);
        dialog.open();
    }

    private String requirementTargetLabel(TeachingRequirementDto requirement) {
        SchoolLevelMinDto level = findSchoolLevel(requirement.getSchoolLevel());
        return level == null ? Objects.toString(requirement.getSchoolLevel(), "")
                : referenceLabel(level.getName(), level.getCode());
    }

    private TeacherMinDto findTeacher(String code) {
        return teachers.stream().filter(teacher -> Objects.equals(teacher.getCode(), code))
                .findFirst().orElse(null);
    }

    private SchoolClassMinDto findClass(String code) {
        return classes.stream().filter(schoolClass -> Objects.equals(schoolClass.getCode(), code))
                .findFirst().orElse(null);
    }

    private SchoolLevelMinDto findSchoolLevel(String code) {
        return schoolLevels.stream().filter(level -> Objects.equals(
                normalizeCode(level.getCode()), normalizeCode(code))).findFirst().orElse(null);
    }

    private String teacherLabel(String code) {
        TeacherMinDto teacher = findTeacher(code);
        return teacher == null ? Objects.toString(code, "") : teacherLabel(teacher);
    }

    private SubjectMinDto findSubject(String code) {
        return subjects.stream().filter(subject -> Objects.equals(subject.getCode(), code))
                .findFirst().orElse(null);
    }

    private TeachingGroupDto findGroup(String code) {
        return groups.stream().filter(group -> Objects.equals(group.getCode(), code))
                .findFirst().orElse(null);
    }

    private String subjectLabel(String code) {
        SubjectMinDto subject = findSubject(code);
        return subject == null ? Objects.toString(code, "") : referenceLabel(subject.getName(), subject.getCode());
    }

    private String teacherLabels(List<String> codes) {
        if (codes == null || codes.isEmpty()) {
            return "";
        }
        return codes.stream().map(code -> {
            TeacherMinDto teacher = findTeacher(code);
            return teacher == null ? code : teacherLabel(teacher);
        }).collect(java.util.stream.Collectors.joining(", "));
    }

    private String formatCodes(List<String> codes, boolean resolveClassNames) {
        if (codes == null || codes.isEmpty()) {
            return "";
        }
        return codes.stream().map(code -> {
            SchoolClassMinDto schoolClass = resolveClassNames ? findClass(code) : null;
            return schoolClass == null ? code : classLabel(schoolClass);
        }).collect(java.util.stream.Collectors.joining(", "));
    }

    private String weekPatternLabel(String pattern) {
        return I18n.t("timetable.planning.profile.weekPattern." + pattern);
    }

    private void showSuccess(String message) {
        AppNotifications.success(message);
    }

    private void showError(String message) {
        errorReporter.accept(message);
    }

    private void showError(String message, Throwable failure) {
        String detail = PlanErrorMessages.detail(failure)
                .filter(value -> !message.contains(value))
                .orElse(null);
        showError(detail == null ? message : message + "\n"
                + I18n.t("timetable.configuration.error.detail", detail));
    }
}
