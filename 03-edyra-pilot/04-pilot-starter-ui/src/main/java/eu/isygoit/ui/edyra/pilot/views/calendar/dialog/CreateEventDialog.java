package eu.isygoit.ui.edyra.pilot.views.calendar.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUiPalette;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class CreateEventDialog extends PilotActionDialog {

    private final CalendarEventServiceApi service;
    private final LocalDate defaultDate;
    private final Runnable onSuccess;

    private TextField titleField;
    private TextArea descriptionField;
    private DateTimePicker startPicker;
    private DateTimePicker endPicker;
    private Checkbox allDayCheckbox;
    private TextField locationField;
    private TextField ownerField;
    private TextField colorField;
    private ComboBox<IEnumEventCategory.Types> categoryCombo;
    private ComboBox<IEnumTimeSlotStatus.Types> statusCombo;
    private TextField participantsField;
    private TextField remindersField;
    private TextField documentsField;

    public CreateEventDialog(CalendarEventServiceApi service,
                             LocalDate defaultDate,
                             Runnable onSuccess) {
        super(I18n.t("calendar.dialog.create.title"), onSuccess);
        this.service = service;
        this.defaultDate = defaultDate != null ? defaultDate : LocalDate.now();
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("calendar.dialog.create.button"));
        setWidth("700px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );

        titleField = new TextField(I18n.t("calendar.field.title"));
        titleField.setRequired(true);

        descriptionField = new TextArea(I18n.t("calendar.field.description"));
        descriptionField.setWidthFull();

        startPicker = new DateTimePicker(I18n.t("calendar.field.start"));
        startPicker.setRequiredIndicatorVisible(true);
        startPicker.setValue(LocalDateTime.of(defaultDate, LocalDateTime.now().toLocalTime()));

        endPicker = new DateTimePicker(I18n.t("calendar.field.end"));
        endPicker.setRequiredIndicatorVisible(true);
        endPicker.setValue(LocalDateTime.of(defaultDate,
                LocalDateTime.now().toLocalTime().plusHours(1)));

        allDayCheckbox = new Checkbox(I18n.t("calendar.field.allDay"));

        locationField = new TextField(I18n.t("calendar.field.location"));

        ownerField = new TextField("Owner");

        colorField = new TextField(I18n.t("calendar.field.color"));
        colorField.setPlaceholder(PilotUiPalette.PRIMARY);
        colorField.setValue(PilotUiPalette.PRIMARY);

        categoryCombo = new ComboBox<>(I18n.t("calendar.field.category"));
        categoryCombo.setItems(IEnumEventCategory.Types.values());
        categoryCombo.setRequired(true);
        categoryCombo.setItemLabelGenerator(cat -> I18n.t("calendar.category." + cat.name()));
        categoryCombo.setValue(IEnumEventCategory.Types.MEETING);

        statusCombo = new ComboBox<>(I18n.t("calendar.field.status"));
        statusCombo.setItems(IEnumTimeSlotStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setItemLabelGenerator(status -> I18n.t("calendar.status." + status.name()));
        statusCombo.setValue(IEnumTimeSlotStatus.Types.SCHEDULED);

        participantsField = new TextField(I18n.t("calendar.field.participants"));
        participantsField.setPlaceholder(I18n.t("calendar.field.participants.placeholder"));

        remindersField = new TextField(I18n.t("calendar.field.reminders"));
        remindersField.setPlaceholder(I18n.t("calendar.field.reminders.placeholder"));

        documentsField = new TextField(I18n.t("calendar.field.documents"));
        documentsField.setPlaceholder(I18n.t("calendar.field.documents.placeholder"));

        form.add(titleField, 2);
        form.add(descriptionField, 2);
        form.add(startPicker, endPicker);
        form.add(allDayCheckbox, locationField);
        form.add(ownerField, 2);
        form.add(categoryCombo, statusCombo);
        form.add(colorField, 2);
        form.add(participantsField, 2);
        form.add(remindersField, 2);
        form.add(documentsField, 2);

        add(form);
    }

    /* Null-safe CSV → List */
    private List<String> parseList(String value) {
        if (value == null || value.isBlank()) return Collections.emptyList();
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    @Override
    protected boolean onOk() {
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

        try {
            CalendarEventDto newEvent = CalendarEventDto.builder()
                    .title(titleField.getValue().trim())
                    .description(descriptionField.getValue())
                    .startTime(startPicker.getValue())
                    .endTime(endPicker.getValue())
                    .allDay(allDayCheckbox.getValue() != null ? allDayCheckbox.getValue() : Boolean.FALSE)
                    .location(locationField.getValue())
                    .owner(ownerField.getValue())
                    .color(colorField.getValue())
                    .category(categoryCombo.getValue())
                    .status(statusCombo.getValue())
                    .participants(parseList(participantsField.getValue()))
                    .reminders(parseList(remindersField.getValue()))
                    .documents(parseList(documentsField.getValue()))
                    .build();
            service.create(newEvent);
            append(I18n.t("calendar.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("calendar.dialog.create.error", e.getMessage()));
            return false;
        }
    }
}