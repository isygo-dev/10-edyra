package eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.TimetableView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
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
 * <p><b>Time step.</b> {@link #STEP_MINUTES start} and {@link #STEP_MINUTES end}
 * times must be aligned on a {@value #STEP_MINUTES}-minute boundary. The
 * {@link TimePicker} step produces aligned values through its UI, and
 * {@link #isValid()} is the actual barrier that rejects any value whose minute
 * is not a multiple of {@value #STEP_MINUTES} — the picker alone does not
 * prevent typed values.
 *
 * <p><b>Teacher label resolution.</b> Following the DTO refactoring,
 * {@link TeacherMinDto} carries only {@code code}, {@code status} and the linked
 * {@link StaffDto} ({@link TeacherMinDto#getStaffRef()}). The teacher label and
 * the derived {@code slot.owner} read the full name from
 * {@link TeacherMinDto#getStaffRef()} and fall back to the teacher code when the
 * staff reference is not populated. The email (also taken from the staff
 * reference) is appended to the combo label to disambiguate same-named teachers.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractTimetableSlotFormDialog extends PilotActionDialog {

    /** Granularity of the start and end times, in minutes. */
    private static final int STEP_MINUTES = 5;

    /** Duration wrapper matching {@link #STEP_MINUTES}; used by the pickers. */
    private static final Duration STEP = Duration.ofMinutes(STEP_MINUTES);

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
    TextArea descriptionField;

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

    /**
     * Full name of the teacher, resolved from the linked {@link StaffDto}
     * (teacher identity moved to the staff after the DTO refactoring).
     * Falls back to the teacher code when the staff reference is missing or
     * carries no first/last name.
     */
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

    /**
     * Combo label for a teacher: the resolved full name, followed by the
     * staff email in parentheses when available. The email — read from
     * {@link StaffDto#getEmail()} — lets the user pick between two teachers
     * who share the same first/last name (the combo's default filter matches
     * on the whole label, so email is also searchable).
     */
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
     * True when {@code time} is on the {@value #STEP_MINUTES}-minute grid:
     * {@code minute % STEP_MINUTES == 0}, and {@code second == 0} / {@code nano == 0}
     * (defensive — a {@link TimePicker} normally produces minute-precision values,
     * but a hand-typed or programmatic value may carry seconds).
     */
    private static boolean isOnStep(LocalTime time) {
        if (time == null) return true;   // null handled by the required-checks before this one
        return time.getMinute() % STEP_MINUTES == 0
                && time.getSecond() == 0
                && time.getNano() == 0;
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Selects the item of the combo's already-loaded list that has the given business code.
     */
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

    /**
     * The slot that receives the form values on save.
     */
    abstract TimetableSlotDto target();

    /**
     * Persists the slot through the parent view (which updates the parent timetable).
     */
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

        // ── Start time: 5-minute grid ─────────────────────────────
        startTime = new TimePicker(I18n.t("timetable.slot.field.start.time"));
        startTime.setRequired(true);
        startTime.setStep(STEP);
        // Re-align any typed value to the step and reject on save (see isValid).

        // ── End time: 5-minute grid ───────────────────────────────
        endTime = new TimePicker(I18n.t("timetable.slot.field.end.time"));
        endTime.setRequired(true);
        endTime.setStep(STEP);

        // Options come from the inherited IMappedCrudApi.findAllList() of each referenced entity
        SubjectServiceApi subjectService = SpringContextUtil.getBean(SubjectServiceApi.class);
        TeacherServiceApi teacherService = SpringContextUtil.getBean(TeacherServiceApi.class);
        RoomServiceApi roomService = SpringContextUtil.getBean(RoomServiceApi.class);

        subjectCombo = new ComboBox<>(I18n.t("timetable.slot.field.subject"));
        subjectCombo.setItems(safeList(subjectService.findAllList().getBody()));
        subjectCombo.setItemLabelGenerator(s -> s.getName() != null ? s.getName() : s.getCode());
        subjectCombo.setRequired(true);

        // Teacher label goes through the staff reference — see teacherLabel(...)
        teacherCombo = new ComboBox<>(I18n.t("timetable.slot.field.teacher"));
        teacherCombo.setItems(safeList(teacherService.findAllList().getBody()));
        teacherCombo.setItemLabelGenerator(AbstractTimetableSlotFormDialog::teacherLabel);
        teacherCombo.setRequired(true);

        roomCombo = new ComboBox<>(I18n.t("timetable.slot.field.room"));
        roomCombo.setItems(safeList(roomService.findAllList().getBody()));
        roomCombo.setItemLabelGenerator(r -> r.getName() != null ? r.getName() : r.getCode());
        roomCombo.setRequired(true);

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("timetable.slot.field.description")));
        descriptionField.setMaxLength(255);

        form.add(dayCombo, statusCombo);
        form.add(startTime, endTime);
        form.add(subjectCombo, teacherCombo);
        form.add(roomCombo, 2);
        form.add(descriptionField, 2);
        add(form);
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Fills every field from the slot (update flow).
     */
    final void fillFrom(TimetableSlotDto slot) {
        dayCombo.setValue(slot.getDayOfWeek());
        startTime.setValue(slot.getStartTime());
        endTime.setValue(slot.getEndTime());
        statusCombo.setValue(slot.getStatus());

        // The slot holds business codes for subject/teacher/room
        selectByCode(subjectCombo, slot.getSubject(), SubjectMinDto::getCode);
        selectByCode(teacherCombo, slot.getTeacher(), TeacherMinDto::getCode);
        selectByCode(roomCombo, slot.getRoom(), RoomMinDto::getCode);

        descriptionField.setValue(slot.getDescription() != null ? slot.getDescription() : "");
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Copies the form into the slot; {@code id}, {@code timetable} and audit fields are left untouched.
     */
    private void applyTo(TimetableSlotDto slot) {
        SubjectMinDto subject = subjectCombo.getValue();
        TeacherMinDto teacher = teacherCombo.getValue();
        RoomMinDto room = roomCombo.getValue();

        slot.setDayOfWeek(dayCombo.getValue());
        slot.setStartTime(startTime.getValue());
        slot.setEndTime(endTime.getValue());
        slot.setStatus(statusCombo.getValue());
        // write-side business codes
        slot.setSubject(subject.getCode());
        slot.setTeacher(teacher.getCode());
        slot.setRoom(room.getCode());
        // display-only values derived from the picked references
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
        // The TimePicker step only affects the spinner. Users can still type
        // arbitrary values, so this check is the actual barrier.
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