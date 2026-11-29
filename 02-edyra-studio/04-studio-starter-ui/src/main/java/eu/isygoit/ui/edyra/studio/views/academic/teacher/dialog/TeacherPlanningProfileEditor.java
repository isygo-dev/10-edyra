package eu.isygoit.ui.edyra.studio.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.api.TeacherPlanningProfileServiceApi;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.dto.data.TeacherPlanningProfileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.studio.views.academic.timetable.TeachingTimeLimitUnits;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Slf4j
final class TeacherPlanningProfileEditor extends VerticalLayout {

    private final TeacherPlanningProfileServiceApi profileService =
            SpringContextUtil.getBean(TeacherPlanningProfileServiceApi.class);
    private final boolean readOnly;
    private final ComboBox<SchoolYearMinDto> schoolYear =
            new ComboBox<>(I18n.t("teacher.planning.schoolYear"));
    private final NumberField maxWeeklyHours =
            new NumberField(I18n.t("timetable.planning.profile.maxWeeklyHours"));
    private final NumberField maxDailyHours =
            new NumberField(I18n.t("timetable.planning.profile.maxDailyHours"));
    private final IntegerField maxDaysPerWeek =
            new IntegerField(I18n.t("timetable.planning.profile.maxDaysPerWeek"));
    private final IntegerField maxConsecutiveSessions =
            new IntegerField(I18n.t("timetable.planning.profile.maxConsecutiveSessions"));
    private final ComboBox<String> weekPattern =
            new ComboBox<>(I18n.t("timetable.planning.profile.weekPattern"));
    private final MultiSelectComboBox<DayOfWeek> workingDays =
            new MultiSelectComboBox<>(I18n.t("timetable.planning.profile.workingDays"));
    private final ComboBox<String> ruleWeekPattern =
            new ComboBox<>(I18n.t("timetable.planning.profile.weekPattern"));
    private final ComboBox<DayOfWeek> ruleDay =
            new ComboBox<>(I18n.t("timetable.planning.profile.rule.day"));
    private final TimePicker ruleStart =
            new TimePicker(I18n.t("timetable.planning.profile.rule.start"));
    private final TimePicker ruleEnd =
            new TimePicker(I18n.t("timetable.planning.profile.rule.end"));
    private final ComboBox<TeacherPlanningProfileDto.TimeRuleType> ruleType =
            new ComboBox<>(I18n.t("timetable.planning.profile.rule.type"));
    private final IntegerField ruleWeight =
            new IntegerField(I18n.t("timetable.planning.profile.rule.weight"));
    private final Grid<TeacherPlanningProfileDto.WeeklyRule> rulesGrid = new Grid<>();
    private final DatePicker unavailabilityStart =
            new DatePicker(I18n.t("timetable.planning.profile.unavailability.from"));
    private final DatePicker unavailabilityEnd =
            new DatePicker(I18n.t("timetable.planning.profile.unavailability.until"));
    private final TimePicker unavailabilityStartTime =
            new TimePicker(I18n.t("timetable.planning.profile.rule.start"));
    private final TimePicker unavailabilityEndTime =
            new TimePicker(I18n.t("timetable.planning.profile.rule.end"));
    private final Grid<TeacherPlanningProfileDto.DatedUnavailability> unavailabilityGrid = new Grid<>();
    private final Grid<TeacherPlanningProfileDto> profilesGrid = new Grid<>();
    private final Paragraph error = new Paragraph();
    private final Paragraph emptyState = new Paragraph(I18n.t("teacher.planning.empty"));
    private final List<SchoolYearMinDto> schoolYears = new ArrayList<>();
    private final List<TeacherPlanningProfileDto> profiles = new ArrayList<>();
    private final List<TeacherPlanningProfileDto> pendingDeletes = new ArrayList<>();
    private List<TeacherPlanningProfileDto.WeeklyRule> rules = new ArrayList<>();
    private List<TeacherPlanningProfileDto.DatedUnavailability> unavailabilities = new ArrayList<>();
    private TeacherPlanningProfileDto editing;
    private String teacherCode;

    TeacherPlanningProfileEditor(boolean readOnly) {
        this.readOnly = readOnly;
        setPadding(false);
        setSpacing(true);
        setWidthFull();
        addClassName("teacher-planning-profile-editor");
        loadSchoolYears();
        configureFields();
        configureGrids();
        error.addClassName("wams-dlg-note--error");
        error.setVisible(false);
        emptyState.addClassName("wams-dlg-empty");
        if (readOnly) {
            add(error, emptyState, profilesGrid);
        } else {
            add(buildEditor(), error, emptyState, profilesGrid);
        }
    }

    private static void tooltip(Component component, String key) {
        Tooltip.forComponent(component).setText(I18n.t("timetable.planning.tooltip.profile." + key));
    }

    private static void configureLimit(IntegerField field, int max) {
        field.setMin(1);
        field.setMax(max);
        field.setStepButtonsVisible(true);
    }

    private static void configureHours(NumberField field, double max) {
        field.setMin(1.0 / 60.0);
        field.setMax(max);
        field.setStep(0.01);
        field.setStepButtonsVisible(true);
    }

    private static String yearLabel(SchoolYearMinDto year) {
        if (year == null) {
            return "-";
        }
        return year.getName() == null || year.getName().isBlank()
                ? year.getCode() : year.getName() + " (" + year.getCode() + ")";
    }

    private static String rulesLabel(List<TeacherPlanningProfileDto.WeeklyRule> values) {
        if (values == null || values.isEmpty()) {
            return "-";
        }
        return values.stream().filter(Objects::nonNull)
                .map(rule -> rule.getWeekPattern() + " " + rule.getDayOfWeek() + " "
                        + rule.getStartTime() + "-" + rule.getEndTime() + " " + rule.getType())
                .collect(java.util.stream.Collectors.joining("; "));
    }

    private static String unavailabilityLabel(
            List<TeacherPlanningProfileDto.DatedUnavailability> values) {
        if (values == null || values.isEmpty()) {
            return "-";
        }
        return values.stream().filter(Objects::nonNull).map(TeacherPlanningProfileEditor::dateRange)
                .collect(java.util.stream.Collectors.joining("; "));
    }

    private static String dateRange(TeacherPlanningProfileDto.DatedUnavailability item) {
        return item.getDateFrom() + " - " + item.getDateUntil();
    }

    private static String value(Integer value) {
        return value == null ? "-" : value.toString();
    }

    private static boolean same(String first, String second) {
        return first != null && second != null && first.equalsIgnoreCase(second);
    }

    private static List<TeacherPlanningProfileDto.WeeklyRule> copyRules(
            List<TeacherPlanningProfileDto.WeeklyRule> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    private static List<TeacherPlanningProfileDto.DatedUnavailability> copyUnavailabilities(
            List<TeacherPlanningProfileDto.DatedUnavailability> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    void loadForTeacher(String code) {
        teacherCode = code;
        profiles.clear();
        pendingDeletes.clear();
        if (code == null || code.isBlank()) {
            refreshGrid();
            return;
        }
        try {
            ResponseEntity<List<TeacherPlanningProfileDto>> response = profileService.findAllList();
            if (response == null || !response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null) {
                throw new IllegalStateException("Could not load teacher planning profiles.");
            }
            response.getBody().stream().filter(Objects::nonNull)
                    .filter(profile -> code.equalsIgnoreCase(profile.getTeacher()))
                    .sorted(Comparator.comparing(TeacherPlanningProfileDto::getSchoolYear,
                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .forEach(profiles::add);
            showError(null);
        } catch (Exception exception) {
            log.error("Failed to load planning profiles for teacher {}", code, exception);
            showError(I18n.t("teacher.planning.load.error", exception.getMessage()));
        }
        refreshGrid();
    }

    void persistForTeacher(String code) {
        if (readOnly || profiles.isEmpty() && pendingDeletes.isEmpty()) {
            return;
        }
        if (code == null || code.isBlank()) {
            throw new IllegalStateException(I18n.t("teacher.planning.teacher.required"));
        }
        for (int i = 0; i < pendingDeletes.size(); ) {
            TeacherPlanningProfileDto profile = pendingDeletes.get(i);
            var response = profileService.delete(profile.getId());
            if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                throw new IllegalStateException(I18n.t("teacher.planning.save.error",
                        response == null ? "no response" : "HTTP " + response.getStatusCode()));
            }
            pendingDeletes.remove(i);
        }
        for (int i = 0; i < profiles.size(); i++) {
            TeacherPlanningProfileDto profile = profiles.get(i);
            profile.setTeacher(code);
            ResponseEntity<TeacherPlanningProfileDto> response = profile.getId() == null
                    ? profileService.create(profile)
                    : profileService.update(profile.getId(), profile);
            if (response == null || !response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null || response.getBody().getId() == null) {
                throw new IllegalStateException(I18n.t("teacher.planning.save.error",
                        response == null ? "no response" : "HTTP " + response.getStatusCode()));
            }
            profiles.set(i, response.getBody());
        }
        teacherCode = code;
        refreshGrid();
    }

    private void loadSchoolYears() {
        try {
            ResponseEntity<List<SchoolYearMinDto>> response =
                    SpringContextUtil.getBean(SchoolYearServiceApi.class).findAllList();
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("Could not load school years.");
            }
            schoolYears.addAll(response.getBody());
            schoolYears.sort(Comparator.comparing(SchoolYearMinDto::getStartDate,
                    Comparator.nullsLast(Comparator.reverseOrder())));
        } catch (Exception exception) {
            log.error("Failed to load school years for teacher planning profiles", exception);
            showError(I18n.t("teacher.planning.load.error", exception.getMessage()));
        }
    }

    private void configureFields() {
        schoolYear.setItems(schoolYears);
        schoolYear.setItemLabelGenerator(TeacherPlanningProfileEditor::yearLabel);
        schoolYear.setRequiredIndicatorVisible(true);
        weekPattern.setItems("DEFAULT", "A", "B");
        weekPattern.setItemLabelGenerator(value -> I18n.t("timetable.planning.profile.weekPattern." + value));
        weekPattern.setValue("DEFAULT");
        ruleWeekPattern.setItems("DEFAULT", "A", "B");
        ruleWeekPattern.setItemLabelGenerator(value -> I18n.t("timetable.planning.profile.weekPattern." + value));
        ruleWeekPattern.setValue("DEFAULT");
        ruleDay.setItems(DayOfWeek.values());
        ruleDay.setItemLabelGenerator(value -> I18n.t("timetable.day." + value.name()));
        workingDays.setItems(DayOfWeek.values());
        workingDays.setItemLabelGenerator(value -> I18n.t("timetable.day." + value.name()));
        workingDays.setHelperText(I18n.t("timetable.planning.profile.workingDays.hint"));
        ruleType.setItems(TeacherPlanningProfileDto.TimeRuleType.values());
        ruleType.setItemLabelGenerator(value ->
                I18n.t("timetable.planning.profile.rule.type." + value.name()));
        configureHours(maxWeeklyHours, 100000.0 / 60.0);
        configureHours(maxDailyHours, 24.0);
        configureLimit(maxDaysPerWeek, 7);
        configureLimit(maxConsecutiveSessions, 20);
        tooltip(schoolYear, "schoolYear");
        tooltip(maxWeeklyHours, "maxWeeklyHours");
        tooltip(maxDailyHours, "maxDailyHours");
        tooltip(maxDaysPerWeek, "maxDaysPerWeek");
        tooltip(maxConsecutiveSessions, "maxConsecutiveSessions");
        tooltip(weekPattern, "weekPattern");
        tooltip(workingDays, "workingDays");
        tooltip(ruleWeekPattern, "rule.weekPattern");
        tooltip(ruleDay, "rule.day");
        tooltip(ruleStart, "rule.start");
        tooltip(ruleEnd, "rule.end");
        tooltip(ruleType, "rule.type");
        tooltip(ruleWeight, "rule.weight");
        tooltip(unavailabilityStart, "unavailability.from");
        tooltip(unavailabilityEnd, "unavailability.until");
        tooltip(unavailabilityStartTime, "unavailability.start");
        tooltip(unavailabilityEndTime, "unavailability.end");
    }

    private void configureGrids() {
        profilesGrid.setWidthFull();
        profilesGrid.addColumn(profile -> yearLabel(findSchoolYear(profile.getSchoolYear())))
                .setHeader(I18n.t("teacher.planning.schoolYear")).setAutoWidth(true);
        profilesGrid.addColumn(profile -> TeachingTimeLimitUnits.formatHours(profile.getMaxWeeklyMinutes()))
                .setHeader(I18n.t("timetable.planning.profile.maxWeeklyHours")).setAutoWidth(true);
        profilesGrid.addColumn(profile -> TeachingTimeLimitUnits.formatHours(profile.getMaxDailyMinutes()))
                .setHeader(I18n.t("timetable.planning.profile.maxDailyHours")).setAutoWidth(true);
        profilesGrid.addColumn(profile -> value(profile.getMaxDaysPerWeek()))
                .setHeader(I18n.t("timetable.planning.profile.maxDaysPerWeek")).setAutoWidth(true);
        profilesGrid.addColumn(profile -> value(profile.getMaxConsecutiveSessions()))
                .setHeader(I18n.t("timetable.planning.profile.maxConsecutiveSessions")).setAutoWidth(true);
        profilesGrid.addColumn(this::workingDaysLabel)
                .setHeader(I18n.t("timetable.planning.profile.workingDays")).setFlexGrow(1);
        profilesGrid.addColumn(profile -> rulesLabel(profile.getWeeklyRules()))
                .setHeader(I18n.t("timetable.planning.profile.rules.title")).setFlexGrow(1);
        profilesGrid.addColumn(profile -> unavailabilityLabel(profile.getDatedUnavailabilities()))
                .setHeader(I18n.t("timetable.planning.profile.unavailability.title")).setFlexGrow(1);
        profilesGrid.setAllRowsVisible(true);
        if (!readOnly) {
            profilesGrid.addComponentColumn(profile -> {
                Button edit = new Button(VaadinIcon.EDIT.create(), event -> edit(profile));
                Button remove = new Button(VaadinIcon.TRASH.create(), event -> remove(profile));
                remove.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
                return new HorizontalLayout(edit, remove);
            }).setAutoWidth(true);
        }

        rulesGrid.addColumn(rule -> I18n.t("timetable.planning.profile.weekPattern." + rule.getWeekPattern()))
                .setHeader(I18n.t("timetable.planning.profile.weekPattern")).setAutoWidth(true);
        rulesGrid.addColumn(rule -> I18n.t("timetable.day." + rule.getDayOfWeek().name()))
                .setHeader(I18n.t("timetable.planning.profile.rule.day")).setAutoWidth(true);
        rulesGrid.addColumn(rule -> rule.getStartTime() + "-" + rule.getEndTime())
                .setHeader(I18n.t("timetable.planning.profile.rule.time")).setAutoWidth(true);
        rulesGrid.addColumn(rule -> I18n.t("timetable.planning.profile.rule.type." + rule.getType().name()))
                .setHeader(I18n.t("timetable.planning.profile.rule.type")).setAutoWidth(true);
        rulesGrid.addComponentColumn(rule -> actionButton(VaadinIcon.TRASH,
                "timetable.planning.action.delete", () -> {
                    rules.remove(rule);
                    rulesGrid.setItems(rules);
                })).setAutoWidth(true);

        unavailabilityGrid.addColumn(item -> dateRange(item))
                .setHeader(I18n.t("timetable.planning.profile.unavailability.period")).setAutoWidth(true);
        unavailabilityGrid.addColumn(item -> item.getStartTime() == null
                        ? I18n.t("timetable.planning.profile.unavailability.allDay")
                        : item.getStartTime() + "-" + item.getEndTime())
                .setHeader(I18n.t("timetable.planning.profile.rule.time")).setAutoWidth(true);
        unavailabilityGrid.addComponentColumn(item -> actionButton(VaadinIcon.TRASH,
                "timetable.planning.action.delete", () -> {
                    unavailabilities.remove(item);
                    unavailabilityGrid.setItems(unavailabilities);
                })).setAutoWidth(true);
        rulesGrid.setAllRowsVisible(true);
        unavailabilityGrid.setAllRowsVisible(true);
    }

    private Component buildEditor() {
        FormLayout limits = StudioDialogLayout.responsiveForm();
        limits.add(schoolYear, maxWeeklyHours, maxDailyHours, maxDaysPerWeek,
                maxConsecutiveSessions, weekPattern, workingDays);
        Button addRule = new Button(I18n.t("timetable.planning.profile.rule.add"),
                VaadinIcon.PLUS.create(), event -> addRule());
        FormLayout ruleForm = StudioDialogLayout.responsiveForm();
        ruleForm.add(ruleWeekPattern, ruleDay, ruleStart, ruleEnd, ruleType, ruleWeight, addRule);
        Button addUnavailability = new Button(I18n.t("timetable.planning.profile.unavailability.add"),
                VaadinIcon.PLUS.create(), event -> addUnavailability());
        FormLayout unavailabilityForm = StudioDialogLayout.responsiveForm();
        unavailabilityForm.add(unavailabilityStart, unavailabilityEnd,
                unavailabilityStartTime, unavailabilityEndTime, addUnavailability);

        Button save = new Button(I18n.t("timetable.planning.profile.save"),
                VaadinIcon.CHECK.create(), event -> stageProfile());
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button clear = new Button(I18n.t("timetable.planning.profile.new"),
                VaadinIcon.PLUS.create(), event -> clearForm());
        VerticalLayout editor = StudioDialogLayout.stack();
        VerticalLayout rulesSection = StudioDialogLayout.section(
                I18n.t("timetable.planning.profile.rules.title"), VaadinIcon.CLOCK);
        rulesSection.add(ruleForm, rulesGrid);
        VerticalLayout unavailabilitySection = StudioDialogLayout.section(
                I18n.t("timetable.planning.profile.unavailability.title"), VaadinIcon.CALENDAR);
        unavailabilitySection.add(unavailabilityForm, unavailabilityGrid);
        editor.add(limits,
                StudioDialogLayout.help(I18n.t("timetable.planning.profile.preferences.hint")),
                rulesSection, unavailabilitySection,
                new HorizontalLayout(save, clear));
        schoolYear.addValueChangeListener(event -> {
            if (editing == null) {
                loadExistingYear(event.getValue());
            }
        });
        weekPattern.addValueChangeListener(event -> refreshWorkingDays());
        clearForm();
        return editor;
    }

    private void loadExistingYear(SchoolYearMinDto selectedYear) {
        TeacherPlanningProfileDto existing = selectedYear == null ? null : profiles.stream()
                .filter(profile -> same(profile.getSchoolYear(), selectedYear.getCode()))
                .findFirst().orElse(null);
        if (existing == null) {
            maxWeeklyHours.clear();
            maxDailyHours.clear();
            maxDaysPerWeek.clear();
            maxConsecutiveSessions.clear();
            rules = new ArrayList<>();
            unavailabilities = new ArrayList<>();
        } else {
            maxWeeklyHours.setValue(TeachingTimeLimitUnits.toHours(existing.getMaxWeeklyMinutes()));
            maxDailyHours.setValue(TeachingTimeLimitUnits.toHours(existing.getMaxDailyMinutes()));
            maxDaysPerWeek.setValue(existing.getMaxDaysPerWeek());
            maxConsecutiveSessions.setValue(existing.getMaxConsecutiveSessions());
            rules = copyRules(existing.getWeeklyRules());
            unavailabilities = copyUnavailabilities(existing.getDatedUnavailabilities());
        }
        rulesGrid.setItems(rules);
        unavailabilityGrid.setItems(unavailabilities);
        refreshWorkingDays(existing);
    }

    private void stageProfile() {
        if (schoolYear.getValue() == null || schoolYear.getValue().getCode() == null
                || schoolYear.getValue().getCode().isBlank()) {
            showError(I18n.t("teacher.planning.schoolYear.required"));
            return;
        }
        if (workingDays.getValue() == null || workingDays.getValue().isEmpty()) {
            showError(I18n.t("timetable.planning.profile.workingDays.required"));
            return;
        }
        String pattern = weekPattern.getValue();
        if (pattern == null || pattern.isBlank()) {
            showError(I18n.t("timetable.planning.profile.required"));
            return;
        }
        TeacherPlanningProfileDto profile = editing == null
                ? profiles.stream().filter(item -> same(item.getSchoolYear(), schoolYear.getValue().getCode()))
                .findFirst().orElseGet(TeacherPlanningProfileDto::new)
                : editing;
        profile.setSchoolYear(schoolYear.getValue().getCode());
        profile.setMaxWeeklyMinutes(TeachingTimeLimitUnits.toMinutes(maxWeeklyHours.getValue()));
        profile.setMaxDailyMinutes(TeachingTimeLimitUnits.toMinutes(maxDailyHours.getValue()));
        profile.setMaxDaysPerWeek(maxDaysPerWeek.getValue());
        profile.setMaxConsecutiveSessions(maxConsecutiveSessions.getValue());
        List<TeacherPlanningProfileDto.WorkingDay> days = profile.getWorkingDays() == null
                ? new ArrayList<>() : new ArrayList<>(profile.getWorkingDays());
        days.removeIf(day -> same(day.getWeekPattern(), pattern));
        Set<DayOfWeek> selected = workingDays.getValue();
        for (DayOfWeek day : DayOfWeek.values()) {
            days.add(new TeacherPlanningProfileDto.WorkingDay(pattern, day, selected.contains(day)));
        }
        profile.setWorkingDays(days);
        profile.setWeeklyRules(copyRules(rules));
        profile.setDatedUnavailabilities(copyUnavailabilities(unavailabilities));
        if (!profiles.contains(profile)) {
            profiles.add(profile);
        }
        clearForm();
        refreshGrid();
        showError(null);
    }

    private void addRule() {
        if (ruleWeekPattern.getValue() == null || ruleDay.getValue() == null
                || ruleStart.getValue() == null || ruleEnd.getValue() == null
                || !ruleStart.getValue().isBefore(ruleEnd.getValue()) || ruleType.getValue() == null
                || ruleType.getValue() == TeacherPlanningProfileDto.TimeRuleType.PREFERRED
                && ruleWeight.getValue() == null) {
            showError(I18n.t("timetable.planning.profile.rule.invalid",
                    Objects.toString(ruleWeekPattern.getValue(), "-"),
                    Objects.toString(ruleDay.getValue(), "-"),
                    Objects.toString(ruleStart.getValue(), "-"),
                    Objects.toString(ruleEnd.getValue(), "-"),
                    Objects.toString(ruleType.getValue(), "-"),
                    Objects.toString(ruleWeight.getValue(), "-")));
            return;
        }
        rules.add(new TeacherPlanningProfileDto.WeeklyRule(ruleWeekPattern.getValue(), ruleDay.getValue(),
                ruleStart.getValue(), ruleEnd.getValue(), ruleType.getValue(),
                ruleType.getValue() == TeacherPlanningProfileDto.TimeRuleType.PREFERRED
                        ? ruleWeight.getValue() : null));
        rulesGrid.setItems(rules);
        ruleDay.clear();
        ruleStart.clear();
        ruleEnd.clear();
        ruleType.clear();
        ruleWeight.clear();
        showError(null);
    }

    private void addUnavailability() {
        LocalDate from = unavailabilityStart.getValue();
        LocalDate until = unavailabilityEnd.getValue();
        LocalTime start = unavailabilityStartTime.getValue();
        LocalTime end = unavailabilityEndTime.getValue();
        if (from == null || until == null || from.isAfter(until) || ((start == null) != (end == null))
                || start != null && !start.isBefore(end)) {
            showError(I18n.t("timetable.planning.profile.unavailability.invalid",
                    Objects.toString(from, "-"), Objects.toString(until, "-"),
                    Objects.toString(start, "-"), Objects.toString(end, "-")));
            return;
        }
        unavailabilities.add(new TeacherPlanningProfileDto.DatedUnavailability(from, until, start, end));
        unavailabilityGrid.setItems(unavailabilities);
        unavailabilityStart.clear();
        unavailabilityEnd.clear();
        unavailabilityStartTime.clear();
        unavailabilityEndTime.clear();
        showError(null);
    }

    private void edit(TeacherPlanningProfileDto profile) {
        editing = profile;
        schoolYear.setValue(findSchoolYear(profile.getSchoolYear()));
        maxWeeklyHours.setValue(TeachingTimeLimitUnits.toHours(profile.getMaxWeeklyMinutes()));
        maxDailyHours.setValue(TeachingTimeLimitUnits.toHours(profile.getMaxDailyMinutes()));
        maxDaysPerWeek.setValue(profile.getMaxDaysPerWeek());
        maxConsecutiveSessions.setValue(profile.getMaxConsecutiveSessions());
        rules = copyRules(profile.getWeeklyRules());
        unavailabilities = copyUnavailabilities(profile.getDatedUnavailabilities());
        rulesGrid.setItems(rules);
        unavailabilityGrid.setItems(unavailabilities);
        weekPattern.setValue("DEFAULT");
        refreshWorkingDays(profile);
    }

    private void remove(TeacherPlanningProfileDto profile) {
        profiles.remove(profile);
        if (profile.getId() != null) {
            pendingDeletes.add(profile);
        }
        if (editing == profile) {
            clearForm();
        }
        refreshGrid();
    }

    private void clearForm() {
        editing = null;
        schoolYear.clear();
        maxWeeklyHours.clear();
        maxDailyHours.clear();
        maxDaysPerWeek.clear();
        maxConsecutiveSessions.clear();
        weekPattern.setValue("DEFAULT");
        workingDays.setValue(EnumSet.allOf(DayOfWeek.class));
        rules = new ArrayList<>();
        unavailabilities = new ArrayList<>();
        rulesGrid.setItems(rules);
        unavailabilityGrid.setItems(unavailabilities);
        ruleWeekPattern.setValue("DEFAULT");
        ruleDay.clear();
        ruleStart.clear();
        ruleEnd.clear();
        ruleType.clear();
        ruleWeight.clear();
        unavailabilityStart.clear();
        unavailabilityEnd.clear();
        unavailabilityStartTime.clear();
        unavailabilityEndTime.clear();
        showError(null);
    }

    private void refreshWorkingDays() {
        refreshWorkingDays(findProfileForYear());
    }

    private void refreshWorkingDays(TeacherPlanningProfileDto profile) {
        String pattern = weekPattern.getValue();
        if (pattern == null) {
            workingDays.clear();
            return;
        }
        List<TeacherPlanningProfileDto.WorkingDay> profileDays =
                profile == null || profile.getWorkingDays() == null ? List.of() : profile.getWorkingDays();
        Set<DayOfWeek> selected = profileDays.stream()
                .filter(day -> same(pattern, day.getWeekPattern()))
                .filter(day -> Boolean.TRUE.equals(day.getWorking()))
                .map(TeacherPlanningProfileDto.WorkingDay::getDayOfWeek)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toCollection(() -> EnumSet.noneOf(DayOfWeek.class)));
        boolean hasPattern = profileDays.stream().anyMatch(day -> same(pattern, day.getWeekPattern()));
        workingDays.setValue(hasPattern ? selected : EnumSet.allOf(DayOfWeek.class));
    }

    private TeacherPlanningProfileDto findProfileForYear() {
        if (editing != null) {
            return editing;
        }
        return schoolYear.getValue() == null ? null : profiles.stream()
                .filter(profile -> same(profile.getSchoolYear(), schoolYear.getValue().getCode()))
                .findFirst().orElse(null);
    }

    private void refreshGrid() {
        profilesGrid.setItems(List.copyOf(profiles));
        profilesGrid.setVisible(!profiles.isEmpty());
        emptyState.setVisible(profiles.isEmpty());
    }

    private Component actionButton(VaadinIcon icon, String labelKey, Runnable action) {
        Button button = new Button(icon.create(), event -> action.run());
        button.setAriaLabel(I18n.t(labelKey));
        button.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        return button;
    }

    private SchoolYearMinDto findSchoolYear(String code) {
        return schoolYears.stream().filter(year -> same(year.getCode(), code)).findFirst().orElse(null);
    }

    private String workingDaysLabel(TeacherPlanningProfileDto profile) {
        if (profile.getWorkingDays() == null || profile.getWorkingDays().isEmpty()) {
            return "-";
        }
        return profile.getWorkingDays().stream()
                .filter(day -> Boolean.TRUE.equals(day.getWorking()) && day.getDayOfWeek() != null)
                .map(day -> I18n.t("timetable.day." + day.getDayOfWeek().name()))
                .distinct().collect(java.util.stream.Collectors.joining(", "));
    }

    private void showError(String message) {
        error.setText(message == null ? "" : message);
        error.setVisible(message != null && !message.isBlank());
    }
}
