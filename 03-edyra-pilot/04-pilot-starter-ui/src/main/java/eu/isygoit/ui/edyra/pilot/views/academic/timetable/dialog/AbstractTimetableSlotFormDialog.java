package eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.api.TeachingGroupServiceApi;
import eu.isygoit.api.TeachingRequirementServiceApi;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.TimetableView;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Shared form of the timetable slot create/update dialogs (single plain form).
 *
 * <p>Edited {@link TimetableSlotDto} fields: {@code dayOfWeek}, {@code startTime},
 * {@code endTime}, {@code status}, {@code subject}, {@code teacher}, {@code room}
 * (business codes picked from combos) and {@code description}.
 *
 * <p>Not edited on purpose:
 * <ul>
 *   <li>{@code id}: never displayed;</li>
 *   <li>{@code title}, {@code owner}, {@code location}: derived on save from the
 *       selected subject name, teacher full name and room name (display-only copies
 *       of the picked references, kept as before);</li>
 *   <li>{@code timetable}: set by {@link TimetableView#addSlot} / {@link TimetableView#updateSlot};</li>
 *   <li>audit fields: not shown in a form.</li>
 * </ul>
 * The slot has no {@code code} field.
 *
 * <p><b>Time step.</b> {@code startTime} and {@code endTime} must be aligned on
 * a {@value #STEP_MINUTES}-minute boundary. The {@link TimePicker} deliberately
 * does <b>not</b> set a step (see {@code setStep} issues on some Vaadin versions
 * — a step on the picker can lock the dropdown). {@link #isValid()} is the
 * actual barrier: any minute that is not a multiple of {@value #STEP_MINUTES}
 * is rejected with a clear message on save.
 *
 * <p><b>Teacher label resolution.</b> {@link TeacherMinDto} carries only
 * {@code code}, {@code status} and the linked {@link StaffDto}
 * ({@link TeacherMinDto#getStaffRef()}). The teacher label and the derived
 * {@code slot.owner} read the full name from
 * {@link TeacherMinDto#getStaffRef()} and fall back to the teacher code when the
 * staff reference is not populated. The email (also taken from the staff
 * reference) is appended to the combo label to disambiguate same-named teachers.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractTimetableSlotFormDialog extends AbstractEditionDialog {

    /**
     * Granularity enforced by {@link #isValid()} on start / end times.
     */
    private static final int STEP_MINUTES = 5;

    final TimetableView parentView;
    final TimetableDto timetable;
    private final String messagePrefix;

    ComboBox<DayOfWeek> dayCombo;
    TimePicker startTime;
    TimePicker endTime;
    ComboBox<IEnumTimeSlotStatus.Types> statusCombo;
    ComboBox<SubjectMinDto> subjectCombo;
    ComboBox<TeacherMinDto> teacherCombo;
    ComboBox<RoomMinDto> roomCombo;
    ComboBox<TeachingRequirementDto> teachingRequirementCombo;
    ComboBox<String> weekPatternCombo;
    IntegerField expectedHeadcountField;
    TextArea descriptionField;
    private List<TeachingRequirementDto> availableRequirements = new ArrayList<>();

    AbstractTimetableSlotFormDialog(String title,
                                    Runnable onSuccess,
                                    String messagePrefix,
                                    TimetableView parentView,
                                    TimetableDto timetable) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.timetable = timetable;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    private static String teacherFullName(TeacherMinDto teacher) {
        if (teacher == null) return "";
        StaffDto ref = teacher.getStaffRef();
        if (ref != null) {
            String firstName = ref.getFirstName() != null ? ref.getFirstName() : "";
            String lastName = ref.getLastName() != null ? ref.getLastName() : "";
            String name = (firstName + " " + lastName).trim();
            if (!name.isEmpty()) return name;
        }
        return teacher.getCode() != null ? teacher.getCode() : "";
    }

    private static String teacherLabel(TeacherMinDto teacher) {
        String name = teacherFullName(teacher);
        if (name.isEmpty()) return "";
        StaffDto ref = teacher.getStaffRef();
        if (ref != null && ref.getEmail() != null && !ref.getEmail().isBlank()) {
            return name + " (" + ref.getEmail() + ")";
        }
        return name;
    }

    private static <T> List<T> safeList(List<T> list) {
        return list != null ? list : Collections.emptyList();
    }

    /**
     * True when {@code time}'s minute is on the {@value #STEP_MINUTES}-minute
     * grid and carries no seconds / nanos. The picker normally produces
     * minute-precision values, but a hand-typed or programmatic value may
     * carry seconds — the check is defensive.
     */
    private static boolean isOnStep(LocalTime time) {
        if (time == null) return true;   // null is handled by the required checks first
        return time.getMinute() % STEP_MINUTES == 0
                && time.getSecond() == 0
                && time.getNano() == 0;
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    private static <T> void selectByCode(ComboBox<T> combo, String code, Function<T, String> codeExtractor) {
        if (code == null) return;
        combo.getListDataView().getItems()
                .filter(item -> code.equals(codeExtractor.apply(item)))
                .findFirst()
                .ifPresent(combo::setValue);
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    abstract TimetableSlotDto target();

    abstract void persist(TimetableSlotDto slot);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        FormLayout form = PilotDialogLayout.responsiveForm();

        dayCombo = new ComboBox<>(I18n.t("timetable.slot.field.day"));
        dayCombo.setItems(DayOfWeek.values());
        dayCombo.setItemLabelGenerator(day -> I18n.t("timetable.day." + day.name()));
        dayCombo.setRequired(true);

        statusCombo = new ComboBox<>(I18n.t("timetable.slot.field.status"));
        statusCombo.setItems(IEnumTimeSlotStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("timetable.slot.status." + status.name()));
        statusCombo.setRequired(true);

        // ── Start / end time ───────────────────────────────────────
        // No setStep(...) here — on some Vaadin versions a step on the
        // picker locks the dropdown. The 5-minute rule is enforced by
        // isValid() below with a clear error message.
        startTime = new TimePicker(I18n.t("timetable.slot.field.start.time"));
        startTime.setRequired(true);

        endTime = new TimePicker(I18n.t("timetable.slot.field.end.time"));
        endTime.setRequired(true);

        SubjectServiceApi subjectService = SpringContextUtil.getBean(SubjectServiceApi.class);
        TeacherServiceApi teacherService = SpringContextUtil.getBean(TeacherServiceApi.class);
        RoomServiceApi roomService = SpringContextUtil.getBean(RoomServiceApi.class);
        TeachingRequirementServiceApi requirementService =
                SpringContextUtil.getBean(TeachingRequirementServiceApi.class);
        TeachingGroupServiceApi groupService = SpringContextUtil.getBean(TeachingGroupServiceApi.class);
        SchoolClassServiceApi schoolClassService = SpringContextUtil.getBean(SchoolClassServiceApi.class);

        subjectCombo = new ComboBox<>(I18n.t("timetable.slot.field.subject"));
        subjectCombo.setItems(safeList(subjectService.findAllList().getBody()));
        subjectCombo.setItemLabelGenerator(s -> s.getName() != null ? s.getName() : s.getCode());
        subjectCombo.setRequired(true);
        subjectCombo.addValueChangeListener(event -> refreshRequirementChoices());

        weekPatternCombo = new ComboBox<>(I18n.t("timetable.slot.field.weekPattern"));
        weekPatternCombo.setItems("DEFAULT", "A", "B");
        weekPatternCombo.setItemLabelGenerator(pattern ->
                I18n.t("timetable.planning.profile.weekPattern." + pattern));
        weekPatternCombo.setValue("DEFAULT");

        teachingRequirementCombo =
                new ComboBox<>(I18n.t("timetable.slot.field.teachingRequirement"));
        teachingRequirementCombo.setClearButtonVisible(true);
        teachingRequirementCombo.setItemLabelGenerator(requirement ->
                requirement.getName() + " (" + requirement.getCode() + ")");
        availableRequirements = loadRequirements(requirementService, groupService, schoolClassService);
        refreshRequirementChoices();

        teacherCombo = new ComboBox<>(I18n.t("timetable.slot.field.teacher"));
        teacherCombo.setItems(safeList(teacherService.findAllList().getBody()));
        teacherCombo.setItemLabelGenerator(AbstractTimetableSlotFormDialog::teacherLabel);
        teacherCombo.setRequired(true);

        roomCombo = new ComboBox<>(I18n.t("timetable.slot.field.room"));
        roomCombo.setItems(safeList(roomService.findAllList().getBody()));
        roomCombo.setItemLabelGenerator(r -> r.getName() != null ? r.getName() : r.getCode());
        roomCombo.setRequired(true);

        expectedHeadcountField = new IntegerField(I18n.t("timetable.slot.field.expected.headcount"));
        expectedHeadcountField.setMin(0);
        expectedHeadcountField.setStepButtonsVisible(true);
        expectedHeadcountField.setHelperText(I18n.t("timetable.slot.field.expected.headcount.help"));

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("timetable.slot.field.description")));
        descriptionField.setMaxLength(255);

        form.add(dayCombo, statusCombo);
        form.add(startTime, endTime);
        form.add(subjectCombo, teacherCombo);
        form.add(roomCombo, expectedHeadcountField);
        form.add(weekPatternCombo, teachingRequirementCombo);
        form.add(descriptionField, 2);
        add(form);
    }

    private List<TeachingRequirementDto> loadRequirements(TeachingRequirementServiceApi requirementService,
                                                          TeachingGroupServiceApi groupService,
                                                          SchoolClassServiceApi schoolClassService) {
        List<SchoolClassMinDto> schoolClasses = safeList(schoolClassService.findAllList().getBody());
        SchoolClassMinDto timetableClass = schoolClasses.stream()
                .filter(item -> Objects.equals(item.getCode(), timetable.getSchoolClass()))
                .findFirst().orElse(null);
        if (timetableClass == null || timetableClass.getSchoolYear() == null) {
            return List.of();
        }
        List<String> groupCodes = safeList(groupService.findAllList().getBody()).stream()
                .filter(group -> Objects.equals(group.getSchoolYear(), timetableClass.getSchoolYear()))
                .filter(group -> group.getSchoolClasses() != null
                        && group.getSchoolClasses().contains(timetableClass.getCode()))
                .map(TeachingGroupDto::getCode)
                .toList();
        return safeList(requirementService.findAllList().getBody()).stream()
                .filter(requirement -> Objects.equals(requirement.getSchoolYear(), timetableClass.getSchoolYear()))
                .filter(requirement -> Objects.equals(requirement.getSchoolClass(), timetableClass.getCode())
                        || groupCodes.contains(requirement.getTeachingGroup()))
                .toList();
    }

    private void refreshRequirementChoices() {
        if (teachingRequirementCombo == null) {
            return;
        }
        SubjectMinDto subject = subjectCombo == null ? null : subjectCombo.getValue();
        List<TeachingRequirementDto> choices = availableRequirements.stream()
                .filter(requirement -> subject == null || Objects.equals(requirement.getSubject(), subject.getCode()))
                .toList();
        String selectedCode = teachingRequirementCombo.getValue() == null
                ? null : teachingRequirementCombo.getValue().getCode();
        teachingRequirementCombo.setItems(choices);
        choices.stream()
                .filter(requirement -> Objects.equals(requirement.getCode(), selectedCode))
                .findFirst().ifPresentOrElse(teachingRequirementCombo::setValue, teachingRequirementCombo::clear);
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    final void fillFrom(TimetableSlotDto slot) {
        dayCombo.setValue(slot.getDayOfWeek());
        startTime.setValue(slot.getStartTime());
        endTime.setValue(slot.getEndTime());
        statusCombo.setValue(slot.getStatus());
        expectedHeadcountField.setValue(slot.getExpectedHeadcount());
        weekPatternCombo.setValue(slot.getWeekPattern() == null ? "DEFAULT" : slot.getWeekPattern());

        selectByCode(subjectCombo, slot.getSubject(), SubjectMinDto::getCode);
        selectByCode(teachingRequirementCombo, slot.getTeachingRequirement(), TeachingRequirementDto::getCode);
        selectByCode(teacherCombo, slot.getTeacher(), TeacherMinDto::getCode);
        selectByCode(roomCombo, slot.getRoom(), RoomMinDto::getCode);

        descriptionField.setValue(slot.getDescription() != null ? slot.getDescription() : "");
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private void applyTo(TimetableSlotDto slot) {
        SubjectMinDto subject = subjectCombo.getValue();
        TeacherMinDto teacher = teacherCombo.getValue();
        RoomMinDto room = roomCombo.getValue();

        slot.setDayOfWeek(dayCombo.getValue());
        slot.setStartTime(startTime.getValue());
        slot.setEndTime(endTime.getValue());
        slot.setStatus(statusCombo.getValue());
        slot.setExpectedHeadcount(expectedHeadcountField.getValue());
        slot.setWeekPattern(weekPatternCombo.getValue());
        slot.setSubject(subject.getCode());
        TeachingRequirementDto requirement = teachingRequirementCombo.getValue();
        slot.setTeachingRequirement(requirement == null ? null : requirement.getCode());
        slot.setTeacher(teacher.getCode());
        slot.setRoom(room.getCode());
        slot.setTitle(subject.getName());
        slot.setOwner(teacherFullName(teacher));
        slot.setLocation(room.getName());
        slot.setDescription(descriptionField.getValue());
    }

    private boolean isValid() {
        if (dayCombo.getValue() == null) {
            append(I18n.t("timetable.slot.error.day.required"));
            return false;
        }
        if (startTime.getValue() == null || endTime.getValue() == null) {
            append(I18n.t("timetable.slot.error.time.required"));
            return false;
        }

        // ── 5-minute step validation ────────────────────────────────
        if (!isOnStep(startTime.getValue())) {
            append(I18n.t("timetable.slot.error.start.time.step", STEP_MINUTES));
            return false;
        }
        if (!isOnStep(endTime.getValue())) {
            append(I18n.t("timetable.slot.error.end.time.step", STEP_MINUTES));
            return false;
        }

        if (!startTime.getValue().isBefore(endTime.getValue())) {
            append(I18n.t("timetable.slot.error.time.invalid"));
            return false;
        }
        if (subjectCombo.getValue() == null) {
            append(I18n.t("timetable.slot.error.subject.required"));
            return false;
        }
        if (teacherCombo.getValue() == null) {
            append(I18n.t("timetable.slot.error.teacher.required"));
            return false;
        }
        if (roomCombo.getValue() == null) {
            append(I18n.t("timetable.slot.error.room.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("timetable.slot.error.status.required"));
            return false;
        }
        if (weekPatternCombo.getValue() == null) {
            append(I18n.t("timetable.slot.error.weekPattern.required"));
            return false;
        }
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            TimetableSlotDto slot = target();
            applyTo(slot);
            persist(slot);
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}