package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.api.TeacherPlanningProfileServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.api.TeachingGroupServiceApi;
import eu.isygoit.api.TeachingRequirementServiceApi;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.dto.data.TeacherMinDto;
import eu.isygoit.dto.data.TeacherPlanningProfileDto;
import eu.isygoit.dto.data.TeachingGroupDto;
import eu.isygoit.dto.data.TeachingRequirementDto;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.data.TimeTablePlanRunDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.StudentLookupDto;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.async.ContextAwareAsync;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import java.util.function.Consumer;

@Slf4j
public class TeachingPlanningSection extends VerticalLayout {

    private final TeachingGroupServiceApi groupService;
    private final TeachingRequirementServiceApi requirementService;
    private final SchoolClassServiceApi schoolClassService;
    private final SchoolLevelServiceApi schoolLevelService;
    private final SubjectServiceApi subjectService;
    private final TeacherServiceApi teacherService;
    private final TeacherPlanningProfileServiceApi profileService;
    private final RoomServiceApi roomService;
    private final TimeTableServiceApi timetableService;

    private final Button refreshPlanButton =
            new Button(I18n.t("timetable.planning.generation.refresh"), VaadinIcon.REFRESH.create());
    private final Paragraph planStatus = new Paragraph(I18n.t("timetable.planning.generation.idle"));

    private final TextField groupName = new TextField(I18n.t("timetable.planning.group.name"));
    private final ComboBox<TeachingGroupDto.Type> groupType =
            new ComboBox<>(I18n.t("timetable.planning.group.type"));
    private final MultiSelectComboBox<SchoolClassMinDto> groupClasses =
            new MultiSelectComboBox<>(I18n.t("timetable.planning.group.classes"));
    private final MultiSelectComboBox<StudentLookupDto> groupStudents =
            new MultiSelectComboBox<>(I18n.t("timetable.planning.group.students"));
    private final StudentServiceApi studentService;
    private final Grid<TeachingGroupDto> groupsGrid = new Grid<>(TeachingGroupDto.class, false);

    private final TextField requirementName = new TextField(I18n.t("timetable.planning.requirement.name"));
    private final ComboBox<SchoolClassMinDto> requirementClass =
            new ComboBox<>(I18n.t("timetable.planning.requirement.class"));
    private final ComboBox<TeachingGroupDto> requirementGroup =
            new ComboBox<>(I18n.t("timetable.planning.requirement.group"));
    private final ComboBox<SubjectMinDto> requirementSubject =
            new ComboBox<>(I18n.t("timetable.planning.requirement.subject"));
    private final IntegerField sessionsPerWeek =
            new IntegerField(I18n.t("timetable.planning.requirement.sessions"));
    private final IntegerField sessionDuration =
            new IntegerField(I18n.t("timetable.planning.requirement.duration"));
    private final IntegerField consecutiveSlots =
            new IntegerField(I18n.t("timetable.planning.requirement.consecutive"));
    private final ComboBox<TeachingRequirementDto.PreferredPeriod> preferredPeriod =
            new ComboBox<>(I18n.t("timetable.planning.requirement.period"));
    private final IntegerField maxSessionsPerDay =
            new IntegerField(I18n.t("timetable.planning.requirement.maxPerDay"));
    private final ComboBox<IEnumRoomType.Types> requiredRoomType =
            new ComboBox<>(I18n.t("timetable.planning.requirement.roomType"));
    private final MultiSelectComboBox<String> requiredRoomFeatures =
            new MultiSelectComboBox<>(I18n.t("timetable.planning.requirement.roomFeatures"));
    /** Selectable room features: the canonical ones, every feature already used by a requirement, and new ones. */
    private final java.util.TreeSet<String> roomFeatureOptions = new java.util.TreeSet<>(ROOM_FEATURES);
    private final Checkbox requiresAccessibleRoom =
            new Checkbox(I18n.t("timetable.planning.requirement.accessibleRoom"));
    private final MultiSelectComboBox<TeacherMinDto> candidateTeachers =
            new MultiSelectComboBox<>(I18n.t("timetable.planning.requirement.candidates"));
    private final Grid<TeachingRequirementDto> requirementsGrid =
            new Grid<>(TeachingRequirementDto.class, false);
    private final Paragraph proposalSummary = new Paragraph();
    private final Button applyProposalButton =
            new Button(I18n.t("timetable.planning.requirement.proposal.apply"), VaadinIcon.CHECK.create());
    private final ComboBox<RoomMinDto> roomPicker =
            new ComboBox<>(I18n.t("timetable.planning.room.select"));
    private final Checkbox roomAccessible =
            new Checkbox(I18n.t("room.field.accessible"));
    private final Grid<RoomMinDto> roomsGrid = new Grid<>(RoomMinDto.class, false);

    private final ComboBox<TeacherMinDto> profileTeacher =
            new ComboBox<>(I18n.t("timetable.planning.profile.teacher"));
    private final IntegerField maxWeeklyMinutes =
            new IntegerField(I18n.t("timetable.planning.profile.maxWeeklyMinutes"));
    private final IntegerField maxDailyMinutes =
            new IntegerField(I18n.t("timetable.planning.profile.maxDailyMinutes"));
    private final IntegerField maxDaysPerWeek =
            new IntegerField(I18n.t("timetable.planning.profile.maxDaysPerWeek"));
    private final IntegerField maxConsecutiveSessions =
            new IntegerField(I18n.t("timetable.planning.profile.maxConsecutiveSessions"));
    private final ComboBox<String> profileWeekPattern =
            new ComboBox<>(I18n.t("timetable.planning.profile.weekPattern"));
    private final MultiSelectComboBox<DayOfWeek> workingDays =
            new MultiSelectComboBox<>(I18n.t("timetable.planning.profile.workingDays"));
    private final Grid<TeacherPlanningProfileDto> profilesGrid =
            new Grid<>(TeacherPlanningProfileDto.class, false);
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
    private final Grid<TeacherPlanningProfileDto.WeeklyRule> weeklyRulesGrid =
            new Grid<>(TeacherPlanningProfileDto.WeeklyRule.class, false);
    private final DatePicker unavailabilityStartDate =
            new DatePicker(I18n.t("timetable.planning.profile.unavailability.from"));
    private final DatePicker unavailabilityEndDate =
            new DatePicker(I18n.t("timetable.planning.profile.unavailability.until"));
    private final TimePicker unavailabilityStartTime =
            new TimePicker(I18n.t("timetable.planning.profile.rule.start"));
    private final TimePicker unavailabilityEndTime =
            new TimePicker(I18n.t("timetable.planning.profile.rule.end"));
    private final Grid<TeacherPlanningProfileDto.DatedUnavailability> datedUnavailabilitiesGrid =
            new Grid<>(TeacherPlanningProfileDto.DatedUnavailability.class, false);

    private List<SchoolClassMinDto> classes = new ArrayList<>();
    private List<SubjectMinDto> subjects = new ArrayList<>();
    private List<TeacherMinDto> teachers = new ArrayList<>();
    private List<RoomMinDto> rooms = new ArrayList<>();
    private List<TeachingGroupDto> groups = new ArrayList<>();
    private List<TeachingRequirementDto> requirements = new ArrayList<>();
    private final List<TeachingRequirementDto> proposedRequirements = new ArrayList<>();
    private List<TeacherPlanningProfileDto> profiles = new ArrayList<>();
    private List<TeacherPlanningProfileDto.WeeklyRule> weeklyRules = new ArrayList<>();
    private List<TeacherPlanningProfileDto.DatedUnavailability> datedUnavailabilities = new ArrayList<>();
    private TeachingGroupDto editingGroup;
    private TeachingRequirementDto editingRequirement;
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
    private Long planRunId;
    private boolean loadingRequirementTarget;
    private TimetableAccordionSection planningAccordion;
    private Consumer<String> errorReporter = AppNotifications::error;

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

        refreshPlanButton.addClickListener(event -> refreshPlan());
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
        this.schoolYear = schoolYear;
        this.site = site;
        planRunId = null;
        generationClientRef = null;
        planStatus.setText(I18n.t("timetable.planning.generation.idle"));
        planStatus.addClassName("timetable-plan-status");
        planStatus.removeClassNames("is-error", "is-success", "is-pending");
        refreshPlanButton.setEnabled(false);
        if (!StringUtils.hasText(schoolYear)) {
            return;
        }
        if (scopeChanged) {
            loadData();
        }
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
        return switch (status) {
            case "QUEUED", "SUBMITTED", "PENDING" ->
                    "timetable.planning.generation.state.queued";
            case "RUNNING", "IN_PROGRESS" ->
                    "timetable.planning.generation.state.running";
            case "INFEASIBLE" -> "timetable.planning.generation.state.infeasible";
            case "FAILED" -> "timetable.planning.generation.state.failed";
            case "CANCELLED" -> "timetable.planning.generation.state.cancelled";
            case "APPLY_FAILED" -> "timetable.planning.generation.state.applyFailed";
            default -> "timetable.planning.generation.state.unknown";
        };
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
                section("timetable.planning.generation.section", "simulation",
                        TimetableAccordionSection.Requirement.NONE, buildGenerationPanel()));
        return content;
    }

    private VerticalLayout buildGenerationPanel() {
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(true);
        HorizontalLayout actions = new HorizontalLayout(refreshPlanButton);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);
        panel.add(new Paragraph(I18n.t("timetable.planning.generation.description")), actions, planStatus);
        return panel;
    }

    private TimetableAccordionSection section(String titleKey, String helpKey,
                                               TimetableAccordionSection.Requirement requirement,
                                               Component content) {
        return new TimetableAccordionSection(I18n.t(titleKey),
                I18n.t("timetable.configuration.section.help." + helpKey), requirement, content);
    }

    public void startGeneration(Button generateButton) {
        if (!StringUtils.hasText(schoolYear)) {
            return;
        }
        planningAccordion.setOpened(true);
        if (!proposedRequirements.isEmpty()) {
            // Suggestions are shown in the list but only exist in this screen until they are saved.
            showError(I18n.t("timetable.planning.generation.proposal.pending", proposedRequirements.size()));
            return;
        }
        generateButton.setEnabled(false);
        if (!StringUtils.hasText(generationClientRef)) {
            generationClientRef = UUID.randomUUID().toString();
        }
        UI ui = UI.getCurrent();
        TimeTablePlanGenerationRequestDto request =
                new TimeTablePlanGenerationRequestDto(schoolYear, site, generationClientRef);
        ContextAwareAsync.supplyAsync(() -> timetableService.generatePlan(request))
                .whenComplete((run, failure) -> ui.access(() -> {
                    generateButton.setEnabled(true);
                    if (failure != null) {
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

    private void refreshPlan() {
        if (planRunId == null) {
            return;
        }
        refreshPlanButton.setEnabled(false);
        UI ui = UI.getCurrent();
        ContextAwareAsync.supplyAsync(() -> timetableService.refreshPlan(planRunId))
                .whenComplete((run, failure) -> ui.access(() -> {
                    refreshPlanButton.setEnabled(true);
                    if (failure != null) {
                        log.error("Failed to refresh timetable Plan run {}", planRunId, failure);
                        showPlanError(failure);
                        return;
                    }
                    updatePlanRun(run);
                }));
    }

    private void updatePlanRun(TimeTablePlanRunDto run) {
        if (run == null || run.getId() == null) {
            planStatus.setText(I18n.t("timetable.planning.generation.unavailable"));
            showError(I18n.t("timetable.planning.generation.unavailable"));
            return;
        }
        planRunId = run.getId();
        String details = StringUtils.hasText(run.getMessage()) ? " — " + run.getMessage() : "";
        planStatus.setText(I18n.t("timetable.planning.generation.status")
                + ": " + I18n.t(generationStateKey(run)) + details);
        planStatus.removeClassNames("is-error", "is-success", "is-pending");
        if (isGenerationFailure(run)) {
            planStatus.addClassName("is-error");
        } else if (run.getAppliedAt() != null) {
            planStatus.addClassName("is-success");
        } else {
            planStatus.addClassName("is-pending");
        }
        refreshPlanButton.setEnabled(run.getAppliedAt() == null
                && !"INFEASIBLE".equals(run.getStatus())
                && !"FAILED".equals(run.getStatus())
                && !"CANCELLED".equals(run.getStatus())
                && !"SUCCEEDED".equals(run.getStatus())
                && !"APPLY_FAILED".equals(run.getStatus()));
        if (run.getAppliedAt() != null) {
            AppNotifications.success(I18n.t("timetable.planning.generation.saved")
                    + " (" + run.getGeneratedTimetableCount() + ")");
        }
    }

    /** Canonical room features: the ones the Plan request factory derives from room attributes (accessibility has its own checkbox). */
    private static final List<String> ROOM_FEATURES = List.of("projector", "whiteboard", "wifi");
    private void showPlanError(Throwable failure) {
        // The service explains refusals with a code the bundle translates; anything else stays generic.
        showError(PlanErrorMessages.detail(failure)
                .map(detail -> I18n.t("timetable.planning.generation.error.detail", detail))
                .orElseGet(() -> I18n.t("timetable.planning.generation.error")), failure);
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

        configureGroupsGrid();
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

        VerticalLayout panel = new VerticalLayout(
                formRow, studentsRow, new HorizontalLayout(save, clear), groupsGrid);
        panel.setPadding(false);
        panel.setSpacing(true);
        return panel;
    }

    private void configureGroupsGrid() {
        groupsGrid.setWidthFull();
        groupsGrid.setMinHeight("220px");
        groupsGrid.addColumn(TeachingPlanningSection::groupLabel)
                .setHeader(I18n.t("grid.col.name")).setFlexGrow(1);
        groupsGrid.addColumn(group -> group.getType() == null ? "" :
                        I18n.t("timetable.planning.group.type." + group.getType().name()))
                .setHeader(I18n.t("timetable.planning.group.type")).setAutoWidth(true);
        groupsGrid.addColumn(group -> formatCodes(group.getSchoolClasses(), true))
                .setHeader(I18n.t("timetable.planning.group.classes")).setFlexGrow(1);
        groupsGrid.addColumn(group -> group.getStudents() == null ? 0 : group.getStudents().size())
                .setHeader(I18n.t("timetable.planning.group.members")).setAutoWidth(true);
        groupsGrid.addComponentColumn(group -> {
            Button edit = new Button(I18n.t("timetable.planning.action.edit"), VaadinIcon.EDIT.create(),
                    event -> editGroup(group));
            Button delete = new Button(VaadinIcon.TRASH.create(), event -> confirmDeleteGroup(group));
            delete.setAriaLabel(I18n.t("timetable.planning.action.delete"));
            return new HorizontalLayout(edit, delete);
        }).setAutoWidth(true);
    }

    private VerticalLayout buildRequirementsPanel() {
        setInputTooltip(requirementName, "requirement.name");
        setInputTooltip(requirementClass, "requirement.class");
        setInputTooltip(requirementGroup, "requirement.group");
        setInputTooltip(requirementSubject, "requirement.subject");
        setInputTooltip(sessionsPerWeek, "requirement.sessions");
        setInputTooltip(sessionDuration, "requirement.duration");
        setInputTooltip(consecutiveSlots, "requirement.consecutive");
        setInputTooltip(preferredPeriod, "requirement.period");
        setInputTooltip(maxSessionsPerDay, "requirement.maxPerDay");
        setInputTooltip(requiredRoomType, "requirement.roomType");
        setInputTooltip(requiredRoomFeatures, "requirement.roomFeatures");
        setInputTooltip(requiresAccessibleRoom, "requirement.accessibleRoom");
        setInputTooltip(candidateTeachers, "requirement.candidates");
        requirementName.setRequiredIndicatorVisible(true);
        requirementClass.setItemLabelGenerator(TeachingPlanningSection::classLabel);
        requirementGroup.setItemLabelGenerator(TeachingPlanningSection::groupLabel);
        requirementSubject.setItemLabelGenerator(subject ->
            referenceLabel(subject.getName(), subject.getCode()));
        requirementSubject.setRequiredIndicatorVisible(true);
        sessionsPerWeek.setMin(1);
        sessionsPerWeek.setMax(40);
        sessionsPerWeek.setStepButtonsVisible(true);
        sessionsPerWeek.setRequiredIndicatorVisible(true);
        sessionDuration.setMin(1);
        sessionDuration.setMax(1440);
        sessionDuration.setStepButtonsVisible(true);
        sessionDuration.setRequiredIndicatorVisible(true);
        consecutiveSlots.setMin(1);
        consecutiveSlots.setMax(12);
        consecutiveSlots.setStepButtonsVisible(true);
        maxSessionsPerDay.setMin(1);
        maxSessionsPerDay.setMax(12);
        maxSessionsPerDay.setStepButtonsVisible(true);
        preferredPeriod.setItems(TeachingRequirementDto.PreferredPeriod.values());
        preferredPeriod.setItemLabelGenerator(value ->
                I18n.t("timetable.planning.requirement.period." + value.name()));
        requiredRoomType.setItems(IEnumRoomType.Types.values());
        requiredRoomType.setItemLabelGenerator(type -> I18n.t("room.type." + type.name()));
        requiredRoomType.setClearButtonVisible(true);
        requiredRoomType.setPlaceholder(I18n.t("timetable.planning.requirement.roomType.any"));
        requiredRoomFeatures.setItems(roomFeatureOptions);
        requiredRoomFeatures.setItemLabelGenerator(TeachingPlanningSection::roomFeatureLabel);
        requiredRoomFeatures.setAllowCustomValue(true);
        requiredRoomFeatures.addCustomValueSetListener(event -> addRoomFeature(event.getDetail()));
        requiredRoomFeatures.setHelperText(I18n.t("timetable.planning.requirement.roomFeatures.hint"));
        requiredRoomFeatures.setWidthFull();
        requiresAccessibleRoom.setHelperText(I18n.t("timetable.planning.requirement.accessibleRoom.hint"));
        candidateTeachers.setItemLabelGenerator(TeachingPlanningSection::teacherLabel);
        candidateTeachers.setWidthFull();
        candidateTeachers.setHelperText(I18n.t("timetable.planning.requirement.candidates.hint"));
        requirementClass.addValueChangeListener(event -> updateTargetChoices(true));
        requirementGroup.addValueChangeListener(event -> updateTargetChoices(false));

        configureRequirementsGrid();
        HorizontalLayout targetRow = new HorizontalLayout(requirementClass, requirementGroup, requirementSubject);
        targetRow.addClassName("timetable-input-row");
        targetRow.setWidthFull();
        targetRow.setAlignItems(FlexComponent.Alignment.END);
        targetRow.setFlexGrow(1, requirementClass);
        targetRow.setFlexGrow(1, requirementGroup);
        targetRow.setFlexGrow(1, requirementSubject);

        HorizontalLayout scheduleRow = new HorizontalLayout(
                sessionsPerWeek, sessionDuration, consecutiveSlots, preferredPeriod, maxSessionsPerDay);
        scheduleRow.addClassName("timetable-input-row");
        scheduleRow.setWidthFull();
        scheduleRow.setAlignItems(FlexComponent.Alignment.END);
        HorizontalLayout roomRow = new HorizontalLayout(requiredRoomType, requiredRoomFeatures);
        roomRow.addClassName("timetable-input-row");
        roomRow.setWidthFull();
        roomRow.setAlignItems(FlexComponent.Alignment.END);
        roomRow.setFlexGrow(1, requiredRoomType);
        roomRow.setFlexGrow(2, requiredRoomFeatures);
        Button save = new Button(I18n.t("timetable.planning.requirement.save"), VaadinIcon.CHECK.create(),
                event -> saveRequirement());
        Button clear = new Button(I18n.t("timetable.planning.requirement.new"), VaadinIcon.PLUS.create(),
                event -> clearRequirementForm());

        VerticalLayout panel = new VerticalLayout(
                proposalSummary, applyProposalButton, requirementName, targetRow, scheduleRow, roomRow,
                requiresAccessibleRoom, candidateTeachers,
                new HorizontalLayout(save, clear), requirementsGrid);
        panel.setPadding(false);
        panel.setSpacing(true);
        return panel;
    }

    private void configureRequirementsGrid() {
        requirementsGrid.setWidthFull();
        requirementsGrid.setMinHeight("220px");
        requirementsGrid.addColumn(requirement ->
                        referenceLabel(requirement.getName(), requirement.getCode()))
                .setHeader(I18n.t("grid.col.name")).setFlexGrow(1);
        requirementsGrid.addColumn(requirement -> isProposal(requirement)
                        ? I18n.t("timetable.planning.requirement.proposal.tag") : "")
                .setHeader(I18n.t("timetable.planning.requirement.proposal.source")).setAutoWidth(true);
        requirementsGrid.addColumn(this::requirementTargetLabel)
                .setHeader(I18n.t("timetable.planning.requirement.target")).setAutoWidth(true);
        requirementsGrid.addColumn(requirement -> subjectLabel(requirement.getSubject()))
                .setHeader(I18n.t("timetable.planning.requirement.subject")).setAutoWidth(true);
        requirementsGrid.addColumn(requirement -> requirement.getSessionsPerWeek() == null ? 0 :
                        requirement.getSessionsPerWeek())
                .setHeader(I18n.t("timetable.planning.requirement.sessions")).setAutoWidth(true);
        requirementsGrid.addColumn(requirement -> requirement.getSessionDurationMinutes() == null ? 0 :
                        requirement.getSessionDurationMinutes())
                .setHeader(I18n.t("timetable.planning.requirement.duration")).setAutoWidth(true);
        requirementsGrid.addColumn(requirement -> teacherLabels(requirement.getCandidateTeacherCodes()))
                .setHeader(I18n.t("timetable.planning.requirement.candidates")).setFlexGrow(1);
        requirementsGrid.addColumn(requirement -> Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom())
                        ? I18n.t("common.yes") : I18n.t("common.no"))
                .setHeader(I18n.t("timetable.planning.requirement.accessibleRoom")).setAutoWidth(true);
        requirementsGrid.addComponentColumn(requirement -> {
            Button edit = new Button(I18n.t("timetable.planning.action.edit"), VaadinIcon.EDIT.create(),
                    event -> editRequirement(requirement));
            Button delete = new Button(VaadinIcon.TRASH.create(), event -> confirmDeleteRequirement(requirement));
            delete.setAriaLabel(I18n.t("timetable.planning.action.delete"));
            return new HorizontalLayout(edit, delete);
        }).setAutoWidth(true);
    }

    private VerticalLayout buildProfilesPanel() {
            setInputTooltip(profileTeacher, "profile.teacher");
            setInputTooltip(maxWeeklyMinutes, "profile.maxWeeklyMinutes");
            setInputTooltip(maxDailyMinutes, "profile.maxDailyMinutes");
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
            configureLimit(maxWeeklyMinutes);
            configureLimit(maxDailyMinutes);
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
            configureWeeklyRulesGrid();
            configureDatedUnavailabilitiesGrid();
            configureProfilesGrid();

            Button save = new Button(I18n.t("timetable.planning.profile.save"),
                    VaadinIcon.CHECK.create(), event -> saveProfile());
            Button clear = new Button(I18n.t("timetable.planning.profile.new"),
                    VaadinIcon.PLUS.create(), event -> clearProfileForm());
            Button addRule = new Button(I18n.t("timetable.planning.profile.rule.add"),
                    VaadinIcon.PLUS.create(), event -> addWeeklyRule());
            Button addUnavailability = new Button(I18n.t("timetable.planning.profile.unavailability.add"),
                    VaadinIcon.PLUS.create(), event -> addDatedUnavailability());
            HorizontalLayout limits = new HorizontalLayout(
                    maxWeeklyMinutes, maxDailyMinutes, maxDaysPerWeek, maxConsecutiveSessions);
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

            VerticalLayout panel = new VerticalLayout(
                    profileTeacher, limits, dayPattern,
                    new com.vaadin.flow.component.html.H3(I18n.t("timetable.planning.profile.rules.title")),
                    ruleInput, new Paragraph(I18n.t("timetable.planning.profile.preferences.hint")),
                    weeklyRulesGrid,
                    new com.vaadin.flow.component.html.H3(
                            I18n.t("timetable.planning.profile.unavailability.title")),
                    datedInput, datedUnavailabilitiesGrid, new HorizontalLayout(save, clear), profilesGrid);
            panel.setPadding(false);
            panel.setSpacing(true);
            return panel;
        }

        private VerticalLayout buildRoomsPanel() {
            setInputTooltip(roomPicker, "room.select");
            setInputTooltip(roomAccessible, "room.accessible");
            roomPicker.setItemLabelGenerator(TeachingPlanningSection::roomLabel);
            roomPicker.setWidthFull();
            roomPicker.addValueChangeListener(event -> {
                RoomMinDto selected = event.getValue();
                roomAccessible.setValue(selected != null && Boolean.TRUE.equals(selected.getAccessible()));
            });

            roomsGrid.setWidthFull();
            roomsGrid.setMinHeight("180px");
            roomsGrid.addColumn(TeachingPlanningSection::roomLabel)
                    .setHeader(I18n.t("grid.col.name")).setFlexGrow(1);
            roomsGrid.addColumn(room -> room.getType() == null ? "" : I18n.t("room.type." + room.getType().name()))
                    .setHeader(I18n.t("room.field.type")).setAutoWidth(true);
            roomsGrid.addColumn(room -> room.getCapacity() == null ? "" : room.getCapacity().toString())
                    .setHeader(I18n.t("room.field.capacity")).setAutoWidth(true);
            roomsGrid.addColumn(room -> Boolean.TRUE.equals(room.getAccessible())
                            ? I18n.t("common.yes") : I18n.t("common.no"))
                    .setHeader(I18n.t("room.field.accessible")).setAutoWidth(true);

            Button save = new Button(I18n.t("timetable.planning.room.save"), VaadinIcon.CHECK.create(),
                    event -> saveRoomAccessibility());
            VerticalLayout panel = new VerticalLayout(
                    new Paragraph(I18n.t("timetable.planning.rooms.description")),
                    roomPicker, roomAccessible, new HorizontalLayout(save), roomsGrid,
                    new Paragraph(I18n.t("timetable.planning.rooms.availability.hint")));
            panel.setPadding(false);
            panel.setSpacing(true);
            return panel;
        }

    private static void setInputTooltip(Component component, String descriptionKey) {
        Tooltip.forComponent(component)
                .setText(I18n.t("timetable.planning.tooltip." + descriptionKey));
    }

        private void saveRoomAccessibility() {
            RoomMinDto selected = roomPicker.getValue();
            if (selected == null || selected.getId() == null) {
                showError(I18n.t("timetable.planning.room.required"));
                return;
            }
            try {
                RoomDto room = requireBody(roomService.findById(selected.getId()), "load room");
                room.setAccessible(Boolean.TRUE.equals(roomAccessible.getValue()));
                requireBody(roomService.update(room.getId(), room), "update room accessibility");
                loadData();
                showSuccess(I18n.t("timetable.planning.save.success"));
            } catch (Exception exception) {
                log.error("Failed to update accessibility for room {}", selected.getCode(), exception);
                showError(I18n.t("timetable.planning.save.error"), exception);
            }
        }

        private static String roomLabel(RoomMinDto room) {
            return referenceLabel(room.getName(), room.getCode());
        }

    private void configureProfilesGrid() {
            profilesGrid.setWidthFull();
            profilesGrid.setMinHeight("220px");
            profilesGrid.addColumn(profile -> teacherLabel(findTeacher(profile.getTeacher())))
                    .setHeader(I18n.t("timetable.planning.profile.teacher")).setFlexGrow(1);
            profilesGrid.addColumn(profile -> profile.getMaxWeeklyMinutes() == null ? "" :
                            profile.getMaxWeeklyMinutes().toString())
                    .setHeader(I18n.t("timetable.planning.profile.maxWeeklyMinutes")).setAutoWidth(true);
            profilesGrid.addColumn(profile -> profile.getMaxDailyMinutes() == null ? "" :
                            profile.getMaxDailyMinutes().toString())
                    .setHeader(I18n.t("timetable.planning.profile.maxDailyMinutes")).setAutoWidth(true);
            profilesGrid.addComponentColumn(profile -> {
                Button edit = new Button(I18n.t("timetable.planning.action.edit"),
                        VaadinIcon.EDIT.create(), event -> editProfile(profile));
                Button delete = new Button(VaadinIcon.TRASH.create(), event -> confirmDeleteProfile(profile));
                delete.setAriaLabel(I18n.t("timetable.planning.action.delete"));
                return new HorizontalLayout(edit, delete);
            }).setAutoWidth(true);
        }

    private void configureWeeklyRulesGrid() {
            weeklyRulesGrid.setWidthFull();
            weeklyRulesGrid.addColumn(rule -> weekPatternLabel(rule.getWeekPattern()))
                    .setHeader(I18n.t("timetable.planning.profile.weekPattern")).setAutoWidth(true);
            weeklyRulesGrid.addColumn(rule -> I18n.t("timetable.day." + rule.getDayOfWeek().name()))
                    .setHeader(I18n.t("timetable.planning.profile.rule.day")).setAutoWidth(true);
            weeklyRulesGrid.addColumn(rule -> rule.getStartTime() + "–" + rule.getEndTime())
                    .setHeader(I18n.t("timetable.planning.profile.rule.time")).setAutoWidth(true);
            weeklyRulesGrid.addColumn(rule ->
                            I18n.t("timetable.planning.profile.rule.type." + rule.getType().name()))
                    .setHeader(I18n.t("timetable.planning.profile.rule.type")).setAutoWidth(true);
            weeklyRulesGrid.addColumn(rule -> rule.getWeight() == null ? "" : rule.getWeight().toString())
                    .setHeader(I18n.t("timetable.planning.profile.rule.weight")).setAutoWidth(true);
            weeklyRulesGrid.addComponentColumn(rule -> new Button(VaadinIcon.TRASH.create(), event -> {
                weeklyRules.remove(rule);
                weeklyRulesGrid.setItems(weeklyRules);
            })).setAutoWidth(true);
        }

    private void configureDatedUnavailabilitiesGrid() {
            datedUnavailabilitiesGrid.setWidthFull();
            datedUnavailabilitiesGrid.addColumn(item -> item.getDateFrom() + " – " + item.getDateUntil())
                    .setHeader(I18n.t("timetable.planning.profile.unavailability.period")).setAutoWidth(true);
            datedUnavailabilitiesGrid.addColumn(item -> item.getStartTime() == null
                            ? I18n.t("timetable.planning.profile.unavailability.allDay")
                            : item.getStartTime() + "–" + item.getEndTime())
                    .setHeader(I18n.t("timetable.planning.profile.rule.time")).setAutoWidth(true);
            datedUnavailabilitiesGrid.addComponentColumn(item -> new Button(VaadinIcon.TRASH.create(), event -> {
                datedUnavailabilities.remove(item);
                datedUnavailabilitiesGrid.setItems(datedUnavailabilities);
            })).setAutoWidth(true);
        }

    private static void configureLimit(IntegerField field) {
        field.setMin(1);
        field.setStepButtonsVisible(true);
    }

    private void loadData() {
        try {
            List<SchoolClassMinDto> allClasses = requiredBody(schoolClassService.findAllList(), "school classes");
            classes = allClasses.stream()
                    .filter(item -> item.getSchoolYear() != null
                            && item.getSchoolYear().equalsIgnoreCase(schoolYear))
                    .sorted(Comparator.comparing(SchoolClassMinDto::getCode,
                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .toList();
            subjects = requiredBody(subjectService.findAllList(), "subjects");
            teachers = requiredBody(teacherService.findAllList(), "teachers");
            rooms = requiredBody(roomService.findAllList(), "rooms").stream()
                    .sorted(Comparator.comparing(RoomMinDto::getName,
                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .toList();
            loadRoomEquipment();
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
                    .sorted(Comparator.comparing(item -> teacherLabel(findTeacher(item.getTeacher())),
                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .toList();
            if (newConfiguration && !proposalInitialized) {
                proposedRequirements.addAll(createDefaultProposal(allClasses, allRequirements));
                proposalInitialized = true;
            } else {
                removeCoveredProposalRequirements();
            }
            requirements.addAll(proposedRequirements);
            refreshChoices();
            groupsGrid.setItems(groups);
            refreshRequirementGrid();
            profilesGrid.setItems(profiles);
            roomsGrid.setItems(rooms);
            roomPicker.setItems(rooms);
            updateProposalControls();
        } catch (Exception exception) {
            log.error("Failed to load teaching planning data for school year {}", schoolYear, exception);
            showError(PlanErrorMessages.detail(exception)
                    .map(detail -> I18n.t("timetable.planning.load.error.detail", detail))
                    .orElseGet(() -> I18n.t("timetable.planning.load.error")), exception);
        }
    }

    private List<TeachingRequirementDto> createDefaultProposal(
            List<SchoolClassMinDto> allClasses, List<TeachingRequirementDto> allRequirements) {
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

        Map<String, List<TeachingRequirementDto>> previousRequirements = new HashMap<>();
        if (previousConfigurationExists && StringUtils.hasText(previousSchoolYear)) {
            List<SchoolLevelMinDto> levels = requiredBody(schoolLevelService.findAllList(), "school levels");
            Map<String, Integer> levelOrders = new HashMap<>();
            levels.stream()
                    .filter(level -> StringUtils.hasText(level.getCode()) && level.getOrderIndex() != null)
                    .forEach(level -> levelOrders.put(normalizeCode(level.getCode()), level.getOrderIndex()));
            Map<String, SchoolClassMinDto> classMapping =
                    mapPreviousClasses(allClasses, levelOrders);
            for (TeachingRequirementDto previous : allRequirements) {
                if (!previousSchoolYear.equalsIgnoreCase(previous.getSchoolYear())
                        || !StringUtils.hasText(previous.getSchoolClass())
                        || !StringUtils.hasText(previous.getSubject())) {
                    continue;
                }
                SchoolClassMinDto target = classMapping.get(normalizeCode(previous.getSchoolClass()));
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
            if (StringUtils.hasText(current.getSchoolClass())) {
                coveredPairs.add(requirementKey(current.getSchoolClass(), current.getSubject()));
            } else if (StringUtils.hasText(current.getTeachingGroup())) {
                groups.stream()
                        .filter(group -> current.getTeachingGroup().equalsIgnoreCase(group.getCode()))
                        .findFirst()
                        .ifPresent(group -> group.getSchoolClasses().forEach(classCode ->
                                coveredPairs.add(requirementKey(classCode, current.getSubject()))));
            }
        }

        List<TeachingRequirementDto> proposal = new ArrayList<>();
        List<SchoolClassMinDto> activeClasses = classes.stream()
                .filter(schoolClass -> schoolClass.getStatus() == null
                        || schoolClass.getStatus() == IEnumClassStatus.Types.ACTIVE)
                .filter(schoolClass -> StringUtils.hasText(schoolClass.getSchoolLevel()))
                .toList();
        List<SubjectMinDto> activeSubjects = subjects.stream()
                .filter(subject -> subject.getStatus() == null
                        || subject.getStatus() == IEnumSubjectStatus.Types.ACTIVE)
                .toList();

        for (SchoolClassMinDto schoolClass : activeClasses) {
            Set<String> classSubjects = subjectLevels.entrySet().stream()
                    .filter(entry -> entry.getValue().contains(normalizeCode(schoolClass.getSchoolLevel())))
                    .map(Map.Entry::getKey)
                    .collect(java.util.stream.Collectors.toSet());
            for (SubjectMinDto subject : activeSubjects) {
                String key = requirementKey(schoolClass.getCode(), subject.getCode());
                if (!classSubjects.contains(normalizeCode(subject.getCode())) || coveredPairs.contains(key)) {
                    continue;
                }
                List<TeachingRequirementDto> previous =
                        previousRequirements.getOrDefault(key, List.of());
                if (previous.isEmpty()) {
                    TeachingRequirementDto suggested = defaultRequirement(schoolClass, subject);
                    Integer weeklyHours = weeklyHoursBySubjectLevel
                            .getOrDefault(normalizeCode(subject.getCode()), Map.of())
                            .get(normalizeCode(schoolClass.getSchoolLevel()));
                    if (!hasUsableWeeklyHours(weeklyHours)) {
                        proposalWithoutWeeklyHours++;
                    }
                    suggested.setSessionsPerWeek(sessionsPerWeek(weeklyHours));
                    proposal.add(suggested);
                } else {
                    previous.forEach(source -> proposal.add(copyRequirement(source, schoolClass, subject)));
                }
            }
        }
        return proposal;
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

    private Map<String, SchoolClassMinDto> mapPreviousClasses(
            List<SchoolClassMinDto> allClasses, Map<String, Integer> levelOrders) {
        Map<String, SchoolClassMinDto> mapping = new HashMap<>();
        List<SchoolClassMinDto> previousClasses = allClasses.stream()
                .filter(schoolClass -> previousSchoolYear.equalsIgnoreCase(schoolClass.getSchoolYear()))
                .toList();
        for (SchoolClassMinDto previousClass : previousClasses) {
            if (!StringUtils.hasText(previousClass.getCode())
                    || !StringUtils.hasText(previousClass.getSection())
                    || !StringUtils.hasText(previousClass.getSchoolLevel())) {
                continue;
            }
            Integer previousOrder = levelOrders.get(normalizeCode(previousClass.getSchoolLevel()));
            if (previousOrder == null) {
                continue;
            }
            List<SchoolClassMinDto> nextLevelMatches = classes.stream()
                    .filter(schoolClass -> Objects.equals(
                            normalizeCode(schoolClass.getSection()), normalizeCode(previousClass.getSection())))
                    .filter(schoolClass -> Objects.equals(
                            levelOrders.get(normalizeCode(schoolClass.getSchoolLevel())), previousOrder + 1))
                    .toList();
            List<SchoolClassMinDto> sameLevelMatches = classes.stream()
                    .filter(schoolClass -> Objects.equals(
                            normalizeCode(schoolClass.getSection()), normalizeCode(previousClass.getSection())))
                    .filter(schoolClass -> Objects.equals(
                            levelOrders.get(normalizeCode(schoolClass.getSchoolLevel())), previousOrder))
                    .toList();
            List<SchoolClassMinDto> matches = nextLevelMatches.size() == 1
                    ? nextLevelMatches : nextLevelMatches.isEmpty() && sameLevelMatches.size() == 1
                    ? sameLevelMatches : List.of();
            if (!matches.isEmpty()) {
                mapping.put(normalizeCode(previousClass.getCode()), matches.get(0));
            }
        }
        return mapping;
    }

    private TeachingRequirementDto defaultRequirement(SchoolClassMinDto schoolClass, SubjectMinDto subject) {
        TeachingRequirementDto proposal = new TeachingRequirementDto();
        proposal.setName(I18n.t("timetable.planning.requirement.proposal.name",
                subject.getName(), classLabel(schoolClass)));
        proposal.setSchoolYear(schoolYear);
        proposal.setSchoolClass(schoolClass.getCode());
        proposal.setSubject(subject.getCode());
        proposal.setSessionsPerWeek(1);
        proposal.setSessionDurationMinutes(proposalSessionDuration);
        proposal.setConsecutiveSlots(1);
        proposal.setMaxSessionsPerDay(1);
        proposal.setRequiresAccessibleRoom(false);
        proposal.setRequiredRoomFeatures(List.of());
        proposal.setCandidateTeacherCodes(List.of());
        return proposal;
    }

    private TeachingRequirementDto copyRequirement(
            TeachingRequirementDto source, SchoolClassMinDto schoolClass, SubjectMinDto subject) {
        TeachingRequirementDto proposal = defaultRequirement(schoolClass, subject);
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
        proposal.setRequiredRoomFeatures(source.getRequiredRoomFeatures() == null
                ? List.of() : List.copyOf(source.getRequiredRoomFeatures()));
        return proposal;
    }

    private void removeCoveredProposalRequirements() {
        Set<String> currentPairs = new HashSet<>();
        requirements.stream()
                .filter(requirement -> requirement.getId() != null)
                .forEach(requirement -> currentPairs.add(
                        requirementKey(requirement.getSchoolClass(), requirement.getSubject())));
        proposedRequirements.removeIf(requirement ->
                currentPairs.contains(requirementKey(requirement.getSchoolClass(), requirement.getSubject())));
    }

    private void refreshRequirementGrid() {
        requirementsGrid.setItems(requirements);
        refreshRoomFeatureOptions();
    }

    /** Offers every feature already used by a requirement of the year next to the canonical ones. */
    private void refreshRoomFeatureOptions() {
        Set<String> selected = Set.copyOf(requiredRoomFeatures.getValue());
        if (requirements != null) {
            requirements.stream()
                    .filter(requirement -> requirement.getRequiredRoomFeatures() != null)
                    .flatMap(requirement -> requirement.getRequiredRoomFeatures().stream())
                    .map(TeachingPlanningSection::normalizeFeature)
                    .filter(StringUtils::hasText)
                    .forEach(roomFeatureOptions::add);
        }
        requiredRoomFeatures.setItems(roomFeatureOptions);
        requiredRoomFeatures.setValue(selected);
    }

    /** Students of the classes selected for the group, one entry per student (a student may be in several). */
    private final List<StudentLookupDto> studentOptions = new ArrayList<>();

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

    private static String studentLabel(StudentLookupDto student) {
        String name = (java.util.Objects.toString(student.getLastName(), "") + " "
                + java.util.Objects.toString(student.getFirstName(), "")).trim();
        return name.isEmpty() ? student.getCode() : name + " (" + student.getCode() + ")";
    }

    /** Adds the equipment already declared on the tenant's rooms to the selectable room features. */
    private void loadRoomEquipment() {
        try {
            List<String> equipment = roomService.equipment();
            if (equipment != null) {
                equipment.stream().map(TeachingPlanningSection::normalizeFeature).filter(StringUtils::hasText)
                        .forEach(roomFeatureOptions::add);
            }
        } catch (Exception exception) {
            log.warn("Could not load the room equipment list; only known features are offered", exception);
        }
        refreshRoomFeatureOptions();
    }

    private void addRoomFeature(String typed) {
        String feature = normalizeFeature(typed);
        if (!StringUtils.hasText(feature)) {
            return;
        }
        roomFeatureOptions.add(feature);
        Set<String> selected = new java.util.TreeSet<>(requiredRoomFeatures.getValue());
        selected.add(feature);
        requiredRoomFeatures.setItems(roomFeatureOptions);
        requiredRoomFeatures.setValue(selected);
    }

    /** Same normalisation as the Plan request factory (lower case, spaces and dashes become underscores). */
    private static String normalizeFeature(String feature) {
        return feature == null ? "" : feature.trim().toLowerCase(Locale.ROOT).replaceAll("[\\s-]+", "_");
    }

    private static String roomFeatureLabel(String feature) {
        return ROOM_FEATURES.contains(feature) ? I18n.t("timetable.planning.requirement.roomFeature." + feature)
                : feature.replace('_', ' ');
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

    private static String requirementKey(String classCode, String subjectCode) {
        return normalizeCode(classCode) + "|" + normalizeCode(subjectCode);
    }

    private static String normalizeCode(String code) {
        return StringUtils.hasText(code) ? code.trim().toLowerCase(Locale.ROOT) : null;
    }

    private void refreshChoices() {
        groupClasses.setItems(classes);
        requirementClass.setItems(classes);
        requirementGroup.setItems(groups);
        requirementSubject.setItems(subjects);
        candidateTeachers.setItems(teachers);
        profileTeacher.setItems(teachers);
        roomPicker.setItems(rooms);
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
            loadData();
            showSuccess(I18n.t("timetable.planning.save.success"));
        } catch (Exception exception) {
            log.error("Failed to save teaching group for school year {}", schoolYear, exception);
            showError(I18n.t("timetable.planning.save.error"), exception);
        }
    }

    private void editGroup(TeachingGroupDto group) {
        editingGroup = group;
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

    private void saveRequirement() {
        boolean hasClass = requirementClass.getValue() != null;
        boolean hasGroup = requirementGroup.getValue() != null;
        if (!StringUtils.hasText(requirementName.getValue()) || hasClass == hasGroup
                || requirementSubject.getValue() == null || sessionsPerWeek.getValue() == null
                || sessionDuration.getValue() == null) {
            showError(I18n.t("timetable.planning.requirement.required"));
            return;
        }
        // Same rules as the server (TeachingRequirementService.prepareRequirement): say which field is wrong.
        Integer weekly = sessionsPerWeek.getValue();
        if (consecutiveSlots.getValue() != null && consecutiveSlots.getValue() > weekly) {
            showError(I18n.t("timetable.planning.requirement.consecutive.tooMany", weekly));
            return;
        }
        if (maxSessionsPerDay.getValue() != null && maxSessionsPerDay.getValue() > weekly) {
            showError(I18n.t("timetable.planning.requirement.maxPerDay.tooMany", weekly));
            return;
        }
        boolean proposalEdit = isProposal(editingRequirement);
        try {
            TeachingRequirementDto request = editingRequirement == null
                    ? new TeachingRequirementDto() : editingRequirement;
            request.setName(requirementName.getValue().trim());
            request.setSchoolYear(schoolYear);
            request.setSchoolClass(hasClass ? requirementClass.getValue().getCode() : null);
            request.setTeachingGroup(hasGroup ? requirementGroup.getValue().getCode() : null);
            request.setSubject(requirementSubject.getValue().getCode());
            request.setSessionsPerWeek(sessionsPerWeek.getValue());
            request.setSessionDurationMinutes(sessionDuration.getValue());
            request.setConsecutiveSlots(consecutiveSlots.getValue());
            request.setPreferredPeriod(preferredPeriod.getValue());
            request.setMaxSessionsPerDay(maxSessionsPerDay.getValue());
            request.setRequiredRoomType(requiredRoomType.getValue() == null
                    ? null : requiredRoomType.getValue().name());
            request.setRequiredRoomFeatures(requiredRoomFeatures.getValue().stream()
                    .sorted().collect(java.util.stream.Collectors.toCollection(ArrayList::new)));
            request.setRequiresAccessibleRoom(Boolean.TRUE.equals(requiresAccessibleRoom.getValue()));
            request.setCandidateTeacherCodes(candidateTeachers.getValue().stream()
                    .map(TeacherMinDto::getCode).filter(StringUtils::hasText).sorted().toList());
            if (proposalEdit) {
                refreshRequirementGrid();
                clearRequirementForm();
                showSuccess(I18n.t("timetable.planning.requirement.proposal.updated"));
                return;
            }
            if (editingRequirement == null || editingRequirement.getId() == null) {
                requireBody(requirementService.create(request), "create teaching requirement");
            } else {
                requireBody(requirementService.update(request.getId(), request), "update teaching requirement");
            }
            clearRequirementForm();
            loadData();
            showSuccess(I18n.t("timetable.planning.save.success"));
        } catch (Exception exception) {
            log.error("Failed to save teaching requirement for school year {}", schoolYear, exception);
            showError(I18n.t("timetable.planning.save.error"), exception);
        }
    }

    private void editRequirement(TeachingRequirementDto requirement) {
        editingRequirement = requirement;
        requirementName.setValue(requirement.getName() == null ? "" : requirement.getName());
        loadingRequirementTarget = true;
        requirementClass.setValue(findClass(requirement.getSchoolClass()));
        requirementGroup.setValue(findGroup(requirement.getTeachingGroup()));
        loadingRequirementTarget = false;
        updateTargetChoices(false);
        requirementSubject.setValue(subjects.stream()
                .filter(subject -> Objects.equals(subject.getCode(), requirement.getSubject()))
                .findFirst().orElse(null));
        sessionsPerWeek.setValue(requirement.getSessionsPerWeek());
        sessionDuration.setValue(requirement.getSessionDurationMinutes());
        consecutiveSlots.setValue(requirement.getConsecutiveSlots());
        preferredPeriod.setValue(requirement.getPreferredPeriod());
        maxSessionsPerDay.setValue(requirement.getMaxSessionsPerDay());
        requiredRoomType.setValue(parseRoomType(requirement.getRequiredRoomType()));
        Set<String> features = new java.util.TreeSet<>();
        if (requirement.getRequiredRoomFeatures() != null) {
            requirement.getRequiredRoomFeatures().stream().map(TeachingPlanningSection::normalizeFeature)
                    .filter(StringUtils::hasText).forEach(features::add);
        }
        roomFeatureOptions.addAll(features);
        requiredRoomFeatures.setItems(roomFeatureOptions);
        requiredRoomFeatures.setValue(features);
        requiresAccessibleRoom.setValue(Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom()));
        Set<String> selectedTeacherCodes = requirement.getCandidateTeacherCodes() == null
                ? Set.of() : Set.copyOf(requirement.getCandidateTeacherCodes());
        candidateTeachers.setValue(teachers.stream()
                .filter(teacher -> selectedTeacherCodes.contains(teacher.getCode()))
                .collect(java.util.stream.Collectors.toSet()));
    }

    private void clearRequirementForm() {
        editingRequirement = null;
        requirementName.clear();
        loadingRequirementTarget = true;
        requirementClass.clear();
        requirementGroup.clear();
        loadingRequirementTarget = false;
        updateTargetChoices(false);
        requirementSubject.clear();
        sessionsPerWeek.clear();
        sessionDuration.clear();
        consecutiveSlots.clear();
        preferredPeriod.clear();
        maxSessionsPerDay.clear();
        requiredRoomType.clear();
        requiredRoomFeatures.clear();
        requiresAccessibleRoom.setValue(false);
        candidateTeachers.clear();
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
            request.setMaxWeeklyMinutes(maxWeeklyMinutes.getValue());
            request.setMaxDailyMinutes(maxDailyMinutes.getValue());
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
            loadData();
            showSuccess(I18n.t("timetable.planning.save.success"));
        } catch (Exception exception) {
            log.error("Failed to save teacher planning profile for school year {}", schoolYear, exception);
            showError(I18n.t("timetable.planning.save.error"), exception);
        }
    }

    private void editProfile(TeacherPlanningProfileDto profile) {
        editingProfile = profile;
        profileTeacher.setValue(findTeacher(profile.getTeacher()));
        maxWeeklyMinutes.setValue(profile.getMaxWeeklyMinutes());
        maxDailyMinutes.setValue(profile.getMaxDailyMinutes());
        maxDaysPerWeek.setValue(profile.getMaxDaysPerWeek());
        maxConsecutiveSessions.setValue(profile.getMaxConsecutiveSessions());
        weeklyRules = profile.getWeeklyRules() == null
                ? new ArrayList<>() : new ArrayList<>(profile.getWeeklyRules());
        datedUnavailabilities = profile.getDatedUnavailabilities() == null
                ? new ArrayList<>() : new ArrayList<>(profile.getDatedUnavailabilities());
        weeklyRulesGrid.setItems(weeklyRules);
        datedUnavailabilitiesGrid.setItems(datedUnavailabilities);
        profileWeekPattern.setValue("DEFAULT");
        refreshWorkingDays();
    }

    private void clearProfileForm() {
        editingProfile = null;
        profileTeacher.clear();
        maxWeeklyMinutes.clear();
        maxDailyMinutes.clear();
        maxDaysPerWeek.clear();
        maxConsecutiveSessions.clear();
        profileWeekPattern.setValue("DEFAULT");
        workingDays.setValue(EnumSet.allOf(DayOfWeek.class));
        weeklyRules = new ArrayList<>();
        datedUnavailabilities = new ArrayList<>();
        weeklyRulesGrid.setItems(weeklyRules);
        datedUnavailabilitiesGrid.setItems(datedUnavailabilities);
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
            showError(I18n.t("timetable.planning.profile.rule.invalid"));
            return;
        }
        weeklyRules.add(new TeacherPlanningProfileDto.WeeklyRule(
                ruleWeekPattern.getValue(), ruleDay.getValue(), ruleStart.getValue(), ruleEnd.getValue(),
                ruleType.getValue(), ruleType.getValue() == TeacherPlanningProfileDto.TimeRuleType.PREFERRED
                ? ruleWeight.getValue() : null));
        weeklyRulesGrid.setItems(weeklyRules);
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
            showError(I18n.t("timetable.planning.profile.unavailability.invalid"));
            return;
        }
        datedUnavailabilities.add(new TeacherPlanningProfileDto.DatedUnavailability(from, until, start, end));
        datedUnavailabilitiesGrid.setItems(datedUnavailabilities);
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

    private void updateTargetChoices(boolean classChanged) {
        if (loadingRequirementTarget) {
            return;
        }
        if (classChanged && requirementClass.getValue() != null) {
            requirementGroup.clear();
        } else if (!classChanged && requirementGroup.getValue() != null) {
            requirementClass.clear();
        }
    }

    private void confirmDeleteGroup(TeachingGroupDto group) {
        boolean inUse = requirements.stream()
                .anyMatch(requirement -> Objects.equals(requirement.getTeachingGroup(), group.getCode()));
        if (inUse) {
            showError(I18n.t("timetable.planning.group.inUse"));
            return;
        }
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
                if (editingRequirement == requirement) {
                    clearRequirementForm();
                }
                refreshRequirementGrid();
                updateProposalControls();
            });
            return;
        }
        confirmDelete(I18n.t("timetable.planning.requirement.delete.confirm"), () -> {
            requireSuccess(requirementService.delete(requirement.getId()), "delete teaching requirement");
            clearRequirementForm();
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
        if (StringUtils.hasText(requirement.getSchoolClass())) {
            SchoolClassMinDto schoolClass = findClass(requirement.getSchoolClass());
            return schoolClass == null ? requirement.getSchoolClass() : classLabel(schoolClass);
        }
        if (StringUtils.hasText(requirement.getTeachingGroup())) {
            TeachingGroupDto group = findGroup(requirement.getTeachingGroup());
            return group == null ? requirement.getTeachingGroup() : groupLabel(group);
        }
        return "";
    }

    private TeacherMinDto findTeacher(String code) {
        return teachers.stream().filter(teacher -> Objects.equals(teacher.getCode(), code))
                .findFirst().orElse(null);
    }

    private SchoolClassMinDto findClass(String code) {
        return classes.stream().filter(schoolClass -> Objects.equals(schoolClass.getCode(), code))
                .findFirst().orElse(null);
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

    private String weekPatternLabel(String pattern) {
        return I18n.t("timetable.planning.profile.weekPattern." + pattern);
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
