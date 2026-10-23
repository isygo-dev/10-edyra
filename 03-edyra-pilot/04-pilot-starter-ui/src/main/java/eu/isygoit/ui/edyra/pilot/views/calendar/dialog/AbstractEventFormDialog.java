package eu.isygoit.ui.edyra.pilot.views.calendar.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.api.CalendarEventMultiFileServiceApi;
import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.dto.data.CalendarEventLinkedFileDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumEventPriority;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.HexColorPicker;
import eu.isygoit.ui.common.component.ParticipantsChipField;
import eu.isygoit.ui.common.component.RecurrenceRuleDescriber;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUploads;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form of the calendar-event create/update dialogs. Mirrors
 * {@code AbstractStudentFormDialog}: the entire {@link CalendarEventDto} is
 * edited here once, in five tabs (general, schedule, recurrence, details,
 * files). {@code id} is never shown.
 *
 * <p><b>Time step.</b> {@code startTime} and {@code endTime} must be aligned on
 * a {@value #STEP_MINUTES}-minute boundary. The {@link DateTimePicker} step
 * produces aligned values through its UI; {@link #isValid()} is the actual
 * barrier that rejects any value whose minute is not a multiple of
 * {@value #STEP_MINUTES} — the picker alone does not prevent typed values.
 *
 * <p>The constructor takes a single {@link CalendarEventFacadeServiceApi}
 * because the facade extends both {@link CalendarEventServiceApi} and
 * {@link CalendarEventMultiFileServiceApi}. Internally the two narrower views
 * are still stored separately so the abstract stays decoupled from the
 * concrete facade type.
 *
 * <p>The recurrence tab exposes the raw iCalendar RRULE and a live
 * <b>human-readable summary</b> produced by {@link RecurrenceRuleDescriber}.
 * There is no dedicated "recurrence end" picker: the end of the recurrence
 * belongs to the RRULE itself ({@code UNTIL=…} or {@code COUNT=…}) and is
 * edited through {@link RecurrenceRuleBuilderDialog}.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor,
 * once their own fields are assigned.
 */
@Slf4j
abstract class AbstractEventFormDialog extends PilotActionDialog {

    /**
     * Granularity of the start and end times, in minutes. Package-visible so
     * subclasses ({@link CreateEventDialog}) can snap their default values on
     * the same grid without duplicating the constant.
     */
    static final int STEP_MINUTES = 5;

    /** Duration wrapper matching {@link #STEP_MINUTES}; used by the pickers. */
    private static final Duration STEP = Duration.ofMinutes(STEP_MINUTES);

    final CalendarEventServiceApi service;
    /**
     * Same facade instance as {@link #service}, viewed as the multi-file API.
     */
    final CalendarEventMultiFileServiceApi fileService;

    private final String messagePrefix;

    /* general */
    TextField titleField;
    ComboBox<IEnumEventCategory.Types> categoryCombo;
    ComboBox<IEnumTimeSlotStatus.Types> statusCombo;
    ComboBox<IEnumEventPriority.Types> priorityCombo;
    TextArea descriptionField;

    /* schedule */
    DateTimePicker startPicker;
    DateTimePicker endPicker;
    Checkbox allDayCheckbox;
    TextField locationField;
    TextField videoConferenceUrlField;

    /* recurrence */
    TextField recurrenceRuleField;
    Span recurrenceSummarySpan;

    /* details */
    TextField ownerField;
    HexColorPicker colorField;
    ParticipantsChipField participantsField;
    TextArea cancellationReasonArea;

    /* files */
    AdditionalFilesManager<CalendarEventLinkedFileDto> filesManager;

    AbstractEventFormDialog(String title,
                            Runnable onSuccess,
                            String messagePrefix,
                            CalendarEventFacadeServiceApi facade) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.service = facade;
        this.fileService = facade;
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    /**
     * True when {@code time}'s minute is on the {@value #STEP_MINUTES}-minute
     * grid and carries no seconds / nanos. The picker normally produces
     * minute-precision values, but a hand-typed or programmatic value may
     * carry seconds — the check is defensive.
     */
    private static boolean isOnStep(LocalTime time) {
        if (time == null) return true;   // null handled by the required checks first
        return time.getMinute() % STEP_MINUTES == 0
                && time.getSecond() == 0
                && time.getNano() == 0;
    }

    /** Overload for {@link DateTimePicker} values. */
    private static boolean isOnStep(LocalDateTime time) {
        return time == null || isOnStep(time.toLocalTime());
    }

    abstract CalendarEventDto target();

    abstract boolean persist(CalendarEventDto dto);

    /**
     * Hook for subclasses that want downloads/deletes on the attachments manager.
     */
    AdditionalFilesManager<CalendarEventLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<CalendarEventLinkedFileDto> manager) {
        return manager;
    }

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_L);
        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildTabs());
        add(root);
    }

    private Component buildTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("calendar.tab.general")), buildGeneralTab());
        tabs.add(new Tab(I18n.t("calendar.tab.schedule")), buildScheduleTab());
        tabs.add(new Tab(I18n.t("calendar.tab.recurrence")), buildRecurrenceTab());
        tabs.add(new Tab(I18n.t("calendar.tab.details")), buildDetailsTab());
        if (fileService != null) {
            tabs.add(new Tab(I18n.t("calendar.tab.files")), buildFilesTab());
        }
        return tabs;
    }

    /* ══════════════════════════════════════════════════════════════
     * Tabs
     * ══════════════════════════════════════════════════════════════ */

    private Component buildGeneralTab() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("calendar.dialog.section.general"), VaadinIcon.CALENDAR_O);
        FormLayout form = PilotDialogLayout.responsiveForm();

        titleField = new TextField(I18n.t("calendar.field.title"));
        titleField.setRequired(true);
        titleField.setRequiredIndicatorVisible(true);
        titleField.setWidthFull();

        categoryCombo = new ComboBox<>(I18n.t("calendar.field.category"));
        categoryCombo.setItems(IEnumEventCategory.Types.values());
        categoryCombo.setRequired(true);
        categoryCombo.setRequiredIndicatorVisible(true);
        categoryCombo.setItemLabelGenerator(c -> I18n.t("calendar.category." + c.name()));
        categoryCombo.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("calendar.field.status"));
        statusCombo.setItems(IEnumTimeSlotStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        statusCombo.setItemLabelGenerator(s -> I18n.t("calendar.status." + s.name()));
        statusCombo.setWidthFull();

        priorityCombo = new ComboBox<>(I18n.t("calendar.field.priority"));
        priorityCombo.setItems(IEnumEventPriority.Types.values());
        priorityCombo.setItemLabelGenerator(p -> I18n.t("calendar.priority." + p.name()));
        priorityCombo.setClearButtonVisible(true);
        priorityCombo.setWidthFull();

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("calendar.field.description")));

        form.add(titleField, 2);
        form.add(categoryCombo, statusCombo);
        form.add(priorityCombo, 2);
        form.add(descriptionField, 2);
        section.add(form);
        return section;
    }

    private Component buildScheduleTab() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("calendar.dialog.section.schedule"), VaadinIcon.CLOCK);
        FormLayout form = PilotDialogLayout.responsiveForm();

        // ── Start / end: 5-minute step. The picker step produces aligned
        //    values through the spinner; isValid() is the actual barrier.
        startPicker = new DateTimePicker(I18n.t("calendar.field.start"));
        startPicker.setRequiredIndicatorVisible(true);
        startPicker.setStep(STEP);
        startPicker.setWidthFull();

        endPicker = new DateTimePicker(I18n.t("calendar.field.end"));
        endPicker.setRequiredIndicatorVisible(true);
        endPicker.setStep(STEP);
        endPicker.setWidthFull();

        allDayCheckbox = new Checkbox(I18n.t("calendar.field.allDay"));

        locationField = new TextField(I18n.t("calendar.field.location"));
        locationField.setWidthFull();

        videoConferenceUrlField = new TextField(I18n.t("calendar.field.videoConferenceUrl"));
        videoConferenceUrlField.setPlaceholder(I18n.t("calendar.field.videoConferenceUrl.placeholder"));
        videoConferenceUrlField.setWidthFull();

        form.add(startPicker, endPicker);
        form.add(allDayCheckbox, locationField);
        form.add(videoConferenceUrlField, 2);
        section.add(form);
        return section;
    }

    private Component buildRecurrenceTab() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("calendar.dialog.section.recurrence"), VaadinIcon.REFRESH);
        FormLayout form = PilotDialogLayout.responsiveForm();

        recurrenceRuleField = new TextField(I18n.t("calendar.field.recurrenceRule"));
        recurrenceRuleField.setPlaceholder(I18n.t("calendar.field.recurrenceRule.placeholder"));
        recurrenceRuleField.setWidthFull();

        recurrenceRuleField.addValueChangeListener(e -> refreshRecurrenceSummary());

        Button buildRuleBtn = new Button(VaadinIcon.MAGIC.create());
        buildRuleBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON);
        buildRuleBtn.setTooltipText(I18n.t("calendar.field.recurrenceRule.builder.tooltip"));
        buildRuleBtn.addClickListener(e -> new RecurrenceRuleBuilderDialog(
                recurrenceRuleField.getValue(),
                rule -> recurrenceRuleField.setValue(rule)
        ).open());

        HorizontalLayout recurrenceRow = new HorizontalLayout(recurrenceRuleField, buildRuleBtn);
        recurrenceRow.setWidthFull();
        recurrenceRow.setPadding(false);
        recurrenceRow.setSpacing(true);
        recurrenceRow.setAlignItems(FlexComponent.Alignment.END);
        recurrenceRow.expand(recurrenceRuleField);

        form.add(recurrenceRow, 2);

        recurrenceSummarySpan = new Span();
        recurrenceSummarySpan.getStyle()
                .set("display", "block")
                .set("padding", "0.75rem 1rem")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("font-size", "var(--lumo-font-size-s)")
                .set("line-height", "1.4")
                .set("color", "var(--lumo-body-text-color)");
        form.add(recurrenceSummarySpan, 2);

        section.add(PilotDialogLayout.help(I18n.t("calendar.field.recurrenceRule.help")), form);
        refreshRecurrenceSummary();
        return section;
    }

    private void refreshRecurrenceSummary() {
        if (recurrenceSummarySpan == null) return;
        String rule = recurrenceRuleField != null ? recurrenceRuleField.getValue() : null;
        recurrenceSummarySpan.setText(RecurrenceRuleDescriber.describe(rule));
    }

    private Component buildDetailsTab() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("calendar.dialog.section.details"), VaadinIcon.USERS);
        FormLayout form = PilotDialogLayout.responsiveForm();

        ownerField = new TextField(I18n.t("calendar.field.owner"));
        ownerField.setWidthFull();

        colorField = new HexColorPicker(I18n.t("calendar.field.color"));
        colorField.setWidthFull();

        participantsField = new ParticipantsChipField(I18n.t("calendar.field.participants"));
        participantsField.setWidthFull();

        cancellationReasonArea = PilotDialogLayout.tall(
                new TextArea(I18n.t("calendar.field.cancellationReason")));
        cancellationReasonArea.setPlaceholder(I18n.t("calendar.field.cancellationReason.placeholder"));

        form.add(ownerField, colorField);
        form.add(participantsField, 2);
        form.add(cancellationReasonArea, 2);
        section.add(form);
        return section;
    }

    private Component buildFilesTab() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("calendar.field.additional.files"), VaadinIcon.FILE);

        filesManager = customizeMultiFile(AdditionalFilesManager.<CalendarEventLinkedFileDto>empty()
                .dropLabel(I18n.t("calendar.upload.drop.multi"))
                .staging(true)
                .maxFileSize(PilotUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES))
                .build();

        section.add(PilotDialogLayout.help(I18n.t("calendar.field.additional.files.help")), filesManager);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    final void fillFrom(CalendarEventDto dto) {
        titleField.setValue(nvl(dto.getTitle()));
        descriptionField.setValue(nvl(dto.getDescription()));
        categoryCombo.setValue(dto.getCategory());
        statusCombo.setValue(dto.getStatus());
        priorityCombo.setValue(dto.getPriority());

        startPicker.setValue(dto.getStartTime());
        endPicker.setValue(dto.getEndTime());
        allDayCheckbox.setValue(Boolean.TRUE.equals(dto.getAllDay()));
        locationField.setValue(nvl(dto.getLocation()));
        videoConferenceUrlField.setValue(nvl(dto.getVideoConferenceUrl()));

        recurrenceRuleField.setValue(nvl(dto.getRecurrenceRule()));
        refreshRecurrenceSummary();

        ownerField.setValue(nvl(dto.getOwner()));
        colorField.setValue(dto.getColor());
        participantsField.setValue(dto.getParticipants() == null
                ? Collections.emptyList()
                : new ArrayList<>(dto.getParticipants()));
        cancellationReasonArea.setValue(nvl(dto.getCancellationReason()));
    }

    private void applyTo(CalendarEventDto dto) {
        dto.setTitle(titleField.getValue() == null ? null : titleField.getValue().trim());
        dto.setDescription(descriptionField.getValue());
        dto.setCategory(categoryCombo.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setPriority(priorityCombo.getValue());

        dto.setStartTime(startPicker.getValue());
        dto.setEndTime(endPicker.getValue());
        dto.setAllDay(Boolean.TRUE.equals(allDayCheckbox.getValue()));
        dto.setLocation(locationField.getValue());
        dto.setVideoConferenceUrl(videoConferenceUrlField.getValue());

        String rule = recurrenceRuleField.getValue();
        dto.setRecurrenceRule(rule);
        dto.setRecurring(rule != null && !rule.isBlank());
        dto.setRecurrenceEnd(RecurrenceRuleDescriber.extractUntil(rule));

        dto.setOwner(ownerField.getValue());
        dto.setColor(colorField.getValue());
        dto.setParticipants(participantsField.getValue() == null
                ? Collections.emptyList()
                : new ArrayList<>(participantsField.getValue()));
        dto.setCancellationReason(cancellationReasonArea.getValue());
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    private boolean isValid() {
        if (titleField.getValue() == null || titleField.getValue().isBlank()) {
            append(I18n.t("calendar.error.title.required"));
            return false;
        }
        if (startPicker.getValue() == null || endPicker.getValue() == null) {
            append(I18n.t("calendar.error.date.time.required"));
            return false;
        }

        // ── 5-minute step validation ────────────────────────────────
        // The DateTimePicker step only affects the spinner. Users can still
        // type arbitrary values, so this check is the actual barrier.
        if (!isOnStep(startPicker.getValue())) {
            append(I18n.t("calendar.error.start.time.step", STEP_MINUTES));
            return false;
        }
        if (!isOnStep(endPicker.getValue())) {
            append(I18n.t("calendar.error.end.time.step", STEP_MINUTES));
            return false;
        }

        if (endPicker.getValue().isBefore(startPicker.getValue())) {
            append(I18n.t("calendar.error.end.before.start"));
            return false;
        }
        if (categoryCombo.getValue() == null || statusCombo.getValue() == null) {
            append(I18n.t("calendar.error.category.status.required"));
            return false;
        }
        String hex = colorField.getValue();
        if (hex != null && !hex.isBlank() && !hex.matches("^#([A-Fa-f0-9]{6})$")) {
            append(I18n.t("calendar.error.color.invalid"));
            return false;
        }
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) return false;
        try {
            CalendarEventDto dto = target();
            applyTo(dto);
            if (!persist(dto)) return false;

            int failures = uploadAttachments(dto.getId());
            if (failures == 0) {
                append(I18n.t(messagePrefix + ".success"));
            } else {
                append(I18n.t(messagePrefix + ".success.with.warnings",
                        String.valueOf(failures)));
            }
            return true;
        } catch (Exception e) {
            log.error("Failed to save calendar event", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        }
    }

    private int uploadAttachments(Long eventId) {
        if (filesManager == null || eventId == null || fileService == null) return 0;
        int failures = 0;
        for (PendingFile pending : filesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<CalendarEventLinkedFileDto>> response =
                        fileService.uploadAdditionalFile(eventId, pending.toMultipartFile());
                if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                    failures++;
                    append(I18n.t("calendar.file.upload.error",
                            response == null ? "no response" : "HTTP " + response.getStatusCode()));
                }
            } catch (Exception ex) {
                failures++;
                log.error("Attachment upload failed for event {}", eventId, ex);
                append(I18n.t("calendar.file.upload.error", ex.getMessage()));
            }
        }
        filesManager.clearPendingFiles();
        return failures;
    }
}