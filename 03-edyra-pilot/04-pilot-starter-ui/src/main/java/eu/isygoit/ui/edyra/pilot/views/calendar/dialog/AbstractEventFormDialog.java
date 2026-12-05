package eu.isygoit.ui.edyra.pilot.views.calendar.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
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
import com.vaadin.flow.data.provider.DataProvider;
import eu.isygoit.api.*;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumEventPriority;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.HexColorPicker;
import eu.isygoit.ui.common.component.RecurrenceRuleDescriber;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUploads;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form of the calendar event create/update dialogs: every editable
 * {@link CalendarEventDto} field is edited here once, in up to five tabs
 * (general, schedule, recurrence, details, files). Subclasses only decide how
 * the DTO is persisted.
 *
 * <p>Linked-file categories are backed by the annex table
 * {@value #EVENT_FILE_CATEGORY_TABLE} (see {@link #fileCategoryEditor()}):
 * the user picks an existing value or types a new one, which is inserted into
 * the annex with the current UI language. Rows fall back to a plain text field
 * when the annex service is unreachable.
 */
@Slf4j
abstract class AbstractEventFormDialog extends AbstractEditionDialog {

    static final int STEP_MINUTES = 5;
    /**
     * Annex table that stores the calendar event file categories.
     */
    private static final String EVENT_FILE_CATEGORY_TABLE = "EVTFILECAT";
    private static final int MAX_LOOKUP_ITEMS = 5000;

    final CalendarEventServiceApi service;
    final CalendarEventMultiFileServiceApi fileService;
    private final String messagePrefix;
    private final IEnumEventCategory.Types fixedCategory;

    /* staff / parent lookups — constructor-injected, cached per dialog */
    private final StaffServiceApi staffService;
    private final ParentServiceApi parentService;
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
    TextField classCodeField;
    TextField roomCodeField;
    TextField videoConferenceUrlField;
    /* recurrence */
    TextField recurrenceRuleField;
    Span recurrenceSummarySpan;
    /* details */
    ComboBox<PartyOption> ownerField;
    HexColorPicker colorField;
    MultiSelectComboBox<PartyOption> participantsField;
    TextArea cancellationReasonArea;
    /* files */
    AdditionalFilesManager<CalendarEventLinkedFileDto> additionalFilesManager;

    /**
     * Resolved lazily so a missing bean does not break dialog construction.
     */
    private AnnexServiceApi annexServiceApi;

    private List<StaffMinDto> staffCache;
    private List<ParentMinDto> parentCache;

    AbstractEventFormDialog(String title,
                            Runnable onSuccess,
                            String messagePrefix,
                            CalendarEventFacadeServiceApi facade,
                            StaffServiceApi staffService,
                            ParentServiceApi parentService) {
        this(title, onSuccess, messagePrefix, facade, staffService, parentService, null);
    }

    AbstractEventFormDialog(String title,
                            Runnable onSuccess,
                            String messagePrefix,
                            CalendarEventFacadeServiceApi facade,
                            StaffServiceApi staffService,
                            ParentServiceApi parentService,
                            IEnumEventCategory.Types fixedCategory) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.service = facade;
        this.fileService = facade;
        this.staffService = staffService;
        this.parentService = parentService;
        this.fixedCategory = fixedCategory;
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static boolean isOnStep(LocalTime time) {
        if (time == null) return true;
        return time.getMinute() % STEP_MINUTES == 0
                && time.getSecond() == 0 && time.getNano() == 0;
    }

    private static boolean isOnStep(LocalDateTime time) {
        return time == null || isOnStep(time.toLocalTime());
    }

    private static boolean contains(String value, String lowerFilter) {
        return value != null && value.toLowerCase().contains(lowerFilter);
    }

    private static StaffMinDto staffFromDto(StaffDto dto) {
        return StaffMinDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .build();
    }

    private static StaffDto toStaffDto(PartyOption opt) {
        return StaffDto.builder()
                .id(opt.id())
                .code(opt.code())
                .firstName(opt.firstName())
                .lastName(opt.lastName())
                .email(opt.email())
                .build();
    }

    abstract CalendarEventDto target();

    abstract boolean persist(CalendarEventDto dto);

    /* ── General / schedule / recurrence — unchanged ─────────────── */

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
        if (fixedCategory != null) {
            categoryCombo.setValue(fixedCategory);
            categoryCombo.setReadOnly(true);
        }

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

    /* ── Details — staff picker for owner, staff+parent for participants ── */

    private Component buildScheduleTab() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("calendar.dialog.section.schedule"), VaadinIcon.CLOCK);
        FormLayout form = PilotDialogLayout.responsiveForm();

        startPicker = new DateTimePicker(I18n.t("calendar.field.start"));
        startPicker.setRequiredIndicatorVisible(true);
        startPicker.setWidthFull();

        endPicker = new DateTimePicker(I18n.t("calendar.field.end"));
        endPicker.setRequiredIndicatorVisible(true);
        endPicker.setWidthFull();

        allDayCheckbox = new Checkbox(I18n.t("calendar.field.allDay"));

        locationField = new TextField(I18n.t("calendar.field.location"));
        locationField.setWidthFull();

        classCodeField = new TextField(I18n.t("calendar.field.classCode"));
        classCodeField.setWidthFull();

        roomCodeField = new TextField(I18n.t("calendar.field.roomCode"));
        roomCodeField.setWidthFull();

        videoConferenceUrlField = new TextField(I18n.t("calendar.field.videoConferenceUrl"));
        videoConferenceUrlField.setPlaceholder(I18n.t("calendar.field.videoConferenceUrl.placeholder"));
        videoConferenceUrlField.setWidthFull();

        form.add(startPicker, endPicker);
        form.add(allDayCheckbox, locationField);
        form.add(classCodeField, roomCodeField);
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
        recurrenceSummarySpan.addClassName("event-form-dialog__recurrence-summary");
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

        ownerField = buildOwnerField();
        colorField = new HexColorPicker(I18n.t("calendar.field.color"));
        colorField.setWidthFull();

        participantsField = buildParticipantsField();
        cancellationReasonArea = PilotDialogLayout.tall(
                new TextArea(I18n.t("calendar.field.cancellationReason")));
        cancellationReasonArea.setPlaceholder(I18n.t("calendar.field.cancellationReason.placeholder"));

        form.add(ownerField, colorField);
        form.add(participantsField, 2);
        form.add(cancellationReasonArea, 2);
        section.add(form);
        return section;
    }

    private ComboBox<PartyOption> buildOwnerField() {
        ComboBox<PartyOption> combo = new ComboBox<>(I18n.t("calendar.field.owner"));
        combo.setWidthFull();
        combo.setClearButtonVisible(true);
        combo.setAllowCustomValue(false);
        combo.setItemLabelGenerator(PartyOption::labelWithCode);
        combo.setItems(DataProvider.fromFilteringCallbacks(
                q -> fetchOwnerOptions(q.getFilter().orElse(""), q.getOffset(), q.getLimit()),
                q -> countOwnerOptions(q.getFilter().orElse(""))
        ));
        return combo;
    }

    private MultiSelectComboBox<PartyOption> buildParticipantsField() {
        MultiSelectComboBox<PartyOption> combo =
                new MultiSelectComboBox<>(I18n.t("calendar.field.participants"));
        combo.setWidthFull();
        combo.setItemLabelGenerator(PartyOption::label);
        combo.setItems(DataProvider.fromFilteringCallbacks(
                q -> fetchParticipantOptions(q.getFilter().orElse(""), q.getOffset(), q.getLimit()),
                q -> countParticipantOptions(q.getFilter().orElse(""))
        ));
        return combo;
    }

    private Stream<PartyOption> fetchOwnerOptions(String filter, int offset, int limit) {
        String f = filter == null ? "" : filter.trim().toLowerCase();
        return allStaff().stream()
                .filter(s -> matchesStaff(s, f))
                .map(PartyOption::staff)
                .skip(offset)
                .limit(limit);
    }

    /* ── matching helpers ──────────────────────────────────────── */

    private int countOwnerOptions(String filter) {
        String f = filter == null ? "" : filter.trim().toLowerCase();
        return (int) allStaff().stream().filter(s -> matchesStaff(s, f)).count();
    }

    private Stream<PartyOption> fetchParticipantOptions(String filter, int offset, int limit) {
        String f = filter == null ? "" : filter.trim().toLowerCase();
        Stream<PartyOption> staffStream = allStaff().stream()
                .filter(s -> matchesStaff(s, f))
                .map(PartyOption::staff);
        Stream<PartyOption> parentStream = allParents().stream()
                .filter(p -> matchesParent(p, f))
                .map(p -> PartyOption.parent(p.getId(), p.getCode(),
                        p.getFirstName(), p.getLastName(), p.getEmail()));
        return Stream.concat(staffStream, parentStream).skip(offset).limit(limit);
    }

    private int countParticipantOptions(String filter) {
        String f = filter == null ? "" : filter.trim().toLowerCase();
        return (int) (allStaff().stream().filter(s -> matchesStaff(s, f)).count()
                + allParents().stream().filter(p -> matchesParent(p, f)).count());
    }

    /* ── lazy cache — backed by constructor-injected services ───── */

    private boolean matchesStaff(StaffMinDto s, String f) {
        return f.isEmpty()
                || contains(s.getFirstName(), f) || contains(s.getLastName(), f)
                || contains(s.getCode(), f) || contains(s.getEmail(), f);
    }

    private boolean matchesParent(ParentMinDto p, String f) {
        return f.isEmpty()
                || contains(p.getFirstName(), f) || contains(p.getLastName(), f)
                || contains(p.getCode(), f) || contains(p.getEmail(), f);
    }

    /* ── DTO ↔ picker helpers ──────────────────────────────────── */

    private List<StaffMinDto> allStaff() {
        if (staffCache == null) {
            staffCache = List.of();
            if (staffService != null) {
                try {
                    var resp = staffService.findAllList();
                    if (resp != null && resp.getBody() != null) {
                        List<StaffMinDto> list = resp.getBody();
                        if (list.size() > MAX_LOOKUP_ITEMS) {
                            log.warn("Staff list has {} items, truncating to {}",
                                    list.size(), MAX_LOOKUP_ITEMS);
                            list = list.subList(0, MAX_LOOKUP_ITEMS);
                        }
                        staffCache = list;
                    }
                } catch (Exception e) {
                    log.warn("Cannot load staff list", e);
                }
            }
        }
        return staffCache;
    }

    private List<ParentMinDto> allParents() {
        if (parentCache == null) {
            parentCache = List.of();
            if (parentService != null) {
                try {
                    var resp = parentService.findAllList();
                    if (resp != null && resp.getBody() != null) {
                        List<ParentMinDto> list = resp.getBody();
                        if (list.size() > MAX_LOOKUP_ITEMS) {
                            log.warn("Parent list has {} items, truncating to {}",
                                    list.size(), MAX_LOOKUP_ITEMS);
                            list = list.subList(0, MAX_LOOKUP_ITEMS);
                        }
                        parentCache = list;
                    }
                } catch (Exception e) {
                    log.warn("Cannot load parent list", e);
                }
            }
        }
        return parentCache;
    }

    private PartyOption resolveOwner(String value) {
        if (value == null || value.isBlank()) return null;
        for (StaffMinDto s : allStaff()) {
            if (value.equalsIgnoreCase(s.getCode())
                    || value.equalsIgnoreCase(s.getEmail())
                    || value.equals(PartyOption.staff(s).labelWithCode())) {
                return PartyOption.staff(s);
            }
        }
        return null;
    }

    private PartyOption resolveParticipant(String value) {
        if (value == null || value.isBlank()) return null;
        for (StaffMinDto s : allStaff()) {
            PartyOption opt = PartyOption.staff(s);
            if (value.equals(opt.label()) || value.equalsIgnoreCase(s.getEmail())
                    || value.equalsIgnoreCase(s.getCode())) {
                return opt;
            }
        }
        for (ParentMinDto p : allParents()) {
            PartyOption opt = PartyOption.parent(p.getId(), p.getCode(),
                    p.getFirstName(), p.getLastName(), p.getEmail());
            if (value.equals(opt.label()) || value.equalsIgnoreCase(p.getEmail())
                    || value.equalsIgnoreCase(p.getCode())) {
                return opt;
            }
        }
        return null;
    }

    /* ── Files tab ─────────────────────────────────────────────── */

    private Component buildFilesTab() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("calendar.field.additional.files"), VaadinIcon.FILE);

        additionalFilesManager = customizeMultiFile(AdditionalFilesManager.<CalendarEventLinkedFileDto>empty()
                .dropLabel(I18n.t("calendar.upload.drop.multi"))
                .staging(true)
                .maxFileSize(PilotUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES)
                .categoryEditor(fileCategoryEditor()))
                .build();

        section.add(PilotDialogLayout.help(I18n.t("calendar.field.additional.files.help")), additionalFilesManager);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * File category editor (annex-backed)
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Resolves {@link AnnexServiceApi} on first use; a failure here degrades
     * the file-category cells to plain text fields rather than breaking the
     * whole dialog.
     */
    private AnnexServiceApi annexService() {
        if (annexServiceApi == null) {
            try {
                annexServiceApi = SpringContextUtil.getBean(AnnexServiceApi.class);
            } catch (Exception e) {
                log.warn("AnnexServiceApi unavailable; calendar file categories will stay free-text", e);
            }
        }
        return annexServiceApi;
    }

    /**
     * Factory that turns the category cell of every linked-file row into an
     * annex-backed picker fed from {@value #EVENT_FILE_CATEGORY_TABLE}.
     * Free text is allowed: a value not already in the annex is inserted with
     * the current UI language (see {@link AnnexPickers}).
     *
     * <p>Returns {@code null} when the annex service cannot be resolved, so
     * callers keep the default text-field behaviour.
     */
    private BiFunction<String, Consumer<String>, Component> fileCategoryEditor() {
        AnnexServiceApi svc = annexService();
        if (svc == null) {
            return null;
        }
        return (currentValue, onChange) -> {
            ComboBox<String> picker = AnnexPickers.pickerWithoutLabel(
                    "files.category.placeholder",
                    EVENT_FILE_CATEGORY_TABLE,
                    svc,
                    AnnexPickers.currentLanguage());
            picker.addThemeVariants(ComboBoxVariant.LUMO_SMALL);
            picker.setAriaLabel(I18n.t("files.category.placeholder"));
            picker.setWidthFull();
            // Seed the value before the listener so the initial set does not fire
            // onChange (which, for a committed file, would hit the backend).
            AnnexPickers.select(picker, currentValue);
            picker.addValueChangeListener(e -> onChange.accept(e.getValue()));
            return picker;
        };
    }

    /* ── DTO ↔ form — unchanged ────────────────────────────────── */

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
        classCodeField.setValue(nvl(dto.getClassCode()));
        roomCodeField.setValue(nvl(dto.getRoomCode()));
        videoConferenceUrlField.setValue(nvl(dto.getVideoConferenceUrl()));

        recurrenceRuleField.setValue(nvl(dto.getRecurrenceRule()));
        refreshRecurrenceSummary();

        if (dto.getOwnerRef() != null) {
            ownerField.setValue(PartyOption.staff(staffFromDto(dto.getOwnerRef())));
        } else if (dto.getOwner() != null && !dto.getOwner().isBlank()) {
            PartyOption resolved = resolveOwner(dto.getOwner());
            ownerField.setValue(resolved != null ? resolved : PartyOption.detached(dto.getOwner()));
        }

        Set<PartyOption> participantOptions = new LinkedHashSet<>();
        if (dto.getParticipants() != null) {
            for (String p : dto.getParticipants()) {
                if (p == null || p.isBlank()) continue;
                PartyOption resolved = resolveParticipant(p);
                participantOptions.add(resolved != null ? resolved : PartyOption.detached(p));
            }
        }
        participantsField.setValue(participantOptions);

        colorField.setValue(dto.getColor());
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
        dto.setClassCode(blankToNull(classCodeField.getValue()));
        dto.setRoomCode(blankToNull(roomCodeField.getValue()));
        dto.setVideoConferenceUrl(videoConferenceUrlField.getValue());

        String rule = recurrenceRuleField.getValue();
        dto.setRecurrenceRule(rule);
        dto.setRecurring(rule != null && !rule.isBlank());
        dto.setRecurrenceEnd(RecurrenceRuleDescriber.extractUntil(rule));

        PartyOption ownerOpt = ownerField.getValue();
        if (ownerOpt == null) {
            dto.setOwner(null);
            dto.setOwnerRef(null);
        } else if (ownerOpt.isDetached()) {
            dto.setOwner(ownerOpt.detachedValue());
            dto.setOwnerRef(null);
        } else {
            String key = ownerOpt.code() != null && !ownerOpt.code().isBlank()
                    ? ownerOpt.code() : ownerOpt.email();
            dto.setOwner(key);
            dto.setOwnerRef(toStaffDto(ownerOpt));
        }

        List<String> values = new ArrayList<>();
        if (participantsField.getValue() != null) {
            for (PartyOption p : participantsField.getValue()) {
                if (p != null) values.add(p.participantValue());
            }
        }
        dto.setParticipants(values);

        dto.setColor(colorField.getValue());
        dto.setCancellationReason(cancellationReasonArea.getValue());
    }

    /* ── Save — unchanged ──────────────────────────────────────── */

    private boolean isValid() {
        if (titleField.getValue() == null || titleField.getValue().isBlank()) {
            append(I18n.t("calendar.error.title.required"));
            return false;
        }
        if (startPicker.getValue() == null || endPicker.getValue() == null) {
            append(I18n.t("calendar.error.date.time.required"));
            return false;
        }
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
        if (additionalFilesManager == null || eventId == null || fileService == null) return 0;
        int failures = 0;
        for (PendingFile pending : additionalFilesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<CalendarEventLinkedFileDto>> response =
                        fileService.uploadAdditionalFile(eventId, pending.toMultipartFile());
                pending.storeCategory(response, (fid, cat) -> fileService.updateAdditionalFileCategory(eventId, fid, cat));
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
        additionalFilesManager.clearPendingFiles();
        return failures;
    }
}