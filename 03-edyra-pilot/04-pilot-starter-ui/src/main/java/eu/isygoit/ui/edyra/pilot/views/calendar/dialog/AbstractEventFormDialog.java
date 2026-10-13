package eu.isygoit.ui.edyra.pilot.views.calendar.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUiPalette;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Shared form of the calendar event create/update dialogs: every editable
 * {@link CalendarEventDto} field is declared here once. {@code id} and
 * the audit fields are never shown.
 * Subclasses only decide how the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractEventFormDialog extends PilotActionDialog {

    final CalendarEventServiceApi service;
    private final String messagePrefix;

    TextField titleField;
    TextArea descriptionField;
    DateTimePicker startPicker;
    DateTimePicker endPicker;
    Checkbox allDayCheckbox;
    TextField locationField;
    TextField ownerField;
    TextField colorField;
    ComboBox<IEnumEventCategory.Types> categoryCombo;
    ComboBox<IEnumTimeSlotStatus.Types> statusCombo;
    TextField participantsField;
    TextField remindersField;
    TextField documentsField;

    AbstractEventFormDialog(String title,
                            Runnable onSuccess,
                            String messagePrefix,
                            CalendarEventServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.service = service;
    }

    /**
     * Null-safe CSV to list.
     */
    private static List<String> parseList(String value) {
        if (value == null || value.isBlank()) return Collections.emptyList();
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract CalendarEventDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(CalendarEventDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildGeneralSection(), buildScheduleSection(), buildAttendanceSection());
        add(root);
    }

    private VerticalLayout buildGeneralSection() {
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
        categoryCombo.setItemLabelGenerator(cat -> I18n.t("calendar.category." + cat.name()));
        categoryCombo.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("calendar.field.status"));
        statusCombo.setItems(IEnumTimeSlotStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        statusCombo.setItemLabelGenerator(status -> I18n.t("calendar.status." + status.name()));
        statusCombo.setWidthFull();

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("calendar.field.description")));

        form.add(titleField, categoryCombo, statusCombo, descriptionField);
        form.setColspan(titleField, 2);
        form.setColspan(descriptionField, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildScheduleSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("calendar.dialog.section.schedule"), VaadinIcon.CLOCK);
        FormLayout form = PilotDialogLayout.responsiveForm();

        startPicker = new DateTimePicker(I18n.t("calendar.field.start"));
        startPicker.setRequiredIndicatorVisible(true);

        endPicker = new DateTimePicker(I18n.t("calendar.field.end"));
        endPicker.setRequiredIndicatorVisible(true);

        allDayCheckbox = new Checkbox(I18n.t("calendar.field.allDay"));

        locationField = new TextField(I18n.t("calendar.field.location"));
        locationField.setWidthFull();

        form.add(startPicker, endPicker, allDayCheckbox, locationField);
        section.add(form);
        return section;
    }

    private VerticalLayout buildAttendanceSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("calendar.dialog.section.details"), VaadinIcon.USERS);
        FormLayout form = PilotDialogLayout.responsiveForm();

        ownerField = new TextField(I18n.t("calendar.field.owner"));
        ownerField.setWidthFull();

        colorField = new TextField(I18n.t("calendar.field.color"));
        colorField.setPlaceholder(PilotUiPalette.PRIMARY);
        colorField.setWidthFull();

        participantsField = new TextField(I18n.t("calendar.field.participants"));
        participantsField.setPlaceholder(I18n.t("calendar.field.participants.placeholder"));
        participantsField.setWidthFull();

        remindersField = new TextField(I18n.t("calendar.field.reminders"));
        remindersField.setPlaceholder(I18n.t("calendar.field.reminders.placeholder"));
        remindersField.setWidthFull();

        documentsField = new TextField(I18n.t("calendar.field.documents"));
        documentsField.setPlaceholder(I18n.t("calendar.field.documents.placeholder"));
        documentsField.setWidthFull();

        form.add(ownerField, colorField, participantsField, remindersField, documentsField);
        form.setColspan(participantsField, 2);
        form.setColspan(remindersField, 2);
        form.setColspan(documentsField, 2);
        section.add(form);
        return section;
    }

    /**
     * Fills the form from an existing event.
     */
    final void fillFrom(CalendarEventDto dto) {
        titleField.setValue(dto.getTitle() != null ? dto.getTitle() : "");
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        startPicker.setValue(dto.getStartTime());
        endPicker.setValue(dto.getEndTime());
        allDayCheckbox.setValue(Boolean.TRUE.equals(dto.getAllDay()));
        locationField.setValue(dto.getLocation() != null ? dto.getLocation() : "");
        ownerField.setValue(dto.getOwner() != null ? dto.getOwner() : "");
        colorField.setValue(dto.getColor() != null ? dto.getColor() : "");
        categoryCombo.setValue(dto.getCategory());
        statusCombo.setValue(dto.getStatus());
        if (dto.getParticipants() != null) {
            participantsField.setValue(String.join(", ", dto.getParticipants()));
        }
        if (dto.getReminders() != null) {
            remindersField.setValue(String.join(", ", dto.getReminders()));
        }
        if (dto.getDocuments() != null) {
            documentsField.setValue(String.join(", ", dto.getDocuments()));
        }
    }

    /**
     * Copies the form values into the DTO ({@code id} is left untouched).
     */
    private void applyTo(CalendarEventDto dto) {
        dto.setTitle(titleField.getValue().trim());
        dto.setDescription(descriptionField.getValue());
        dto.setStartTime(startPicker.getValue());
        dto.setEndTime(endPicker.getValue());
        dto.setAllDay(allDayCheckbox.getValue() != null ? allDayCheckbox.getValue() : Boolean.FALSE);
        dto.setLocation(locationField.getValue());
        dto.setOwner(ownerField.getValue());
        dto.setColor(colorField.getValue());
        dto.setCategory(categoryCombo.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setParticipants(parseList(participantsField.getValue()));
        dto.setReminders(parseList(remindersField.getValue()));
        dto.setDocuments(parseList(documentsField.getValue()));
    }

    private boolean isValid() {
        if (titleField.getValue() == null || titleField.getValue().isBlank()) {
            append(I18n.t("calendar.error.title.required"));
            return false;
        }
        if (startPicker.getValue() == null || endPicker.getValue() == null) {
            append(I18n.t("calendar.error.date.time.required"));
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
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        try {
            CalendarEventDto dto = target();
            applyTo(dto);
            if (!persist(dto)) {
                return false;
            }
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        }
    }
}
