package eu.isygoit.ui.edyra.pilot.views.academic.room.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.api.SchoolSiteServiceApi;
import eu.isygoit.dto.data.RoomAvailabilityPeriodDto;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.SchoolSiteMinDto;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.academic.room.RoomView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared form of the room create/update dialogs: every editable {@link RoomDto}
 * field is declared here once. {@code id} is never shown and {@code code} is
 * always read-only (assigned by the server). Subclasses only decide how the DTO
 * is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractRoomFormDialog extends PilotActionDialog {

    final RoomView parentView;
    final RoomServiceApi service;
    private final String messagePrefix;

    TextField codeField;
    TextField nameField;
    ComboBox<IEnumRoomType.Types> typeCombo;
    IntegerField capacityField;
    ComboBox<IEnumRoomStatus.Types> statusCombo;
    TextField floorField;
    TextField buildingField;
    ComboBox<SchoolSiteMinDto> siteCombo;
    private VerticalLayout availabilityRowsLayout;
    private final List<AvailabilityPeriodRow> availabilityPeriodRows = new ArrayList<>();
    TextArea closedDatesField;
    TextArea equipmentField;
    Checkbox hasProjector;
    Checkbox hasWhiteboard;
    Checkbox hasWiFi;
    TextArea descriptionField;

    AbstractRoomFormDialog(String title,
                           Runnable onSuccess,
                           String messagePrefix,
                           RoomView parentView,
                           RoomServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract RoomDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(RoomDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildIdentitySection(), buildLocationSection(), buildAvailabilitySection(),
                buildEquipmentSection());
        add(root);
    }

    private VerticalLayout buildIdentitySection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("room.dialog.details.section.identification"), VaadinIcon.BUILDING);
        FormLayout form = PilotDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("room.field.name"));
        nameField.setRequired(true);
        nameField.setRequiredIndicatorVisible(true);
        nameField.setPlaceholder(I18n.t("room.field.name.placeholder"));
        nameField.setWidthFull();

        codeField = new TextField(I18n.t("room.field.code"));
        codeField.setReadOnly(true);
        codeField.setWidthFull();

        typeCombo = new ComboBox<>(I18n.t("room.field.type"));
        typeCombo.setItems(IEnumRoomType.Types.values());
        typeCombo.setItemLabelGenerator(t -> I18n.t("room.type." + t.name()));
        typeCombo.setRequired(true);
        typeCombo.setRequiredIndicatorVisible(true);
        typeCombo.setWidthFull();

        capacityField = new IntegerField(I18n.t("room.field.capacity"));
        capacityField.setMin(1);
        capacityField.setMax(300);
        capacityField.setStepButtonsVisible(true);
        capacityField.setRequired(true);
        capacityField.setRequiredIndicatorVisible(true);
        capacityField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("room.field.status"));
        statusCombo.setItems(IEnumRoomStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("room.status." + s.name()));
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        statusCombo.setWidthFull();

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("room.field.description")));
        descriptionField.setMaxLength(500);

        form.add(nameField, codeField, typeCombo, capacityField, statusCombo, descriptionField);
        form.setColspan(descriptionField, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildLocationSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("room.dialog.section.location"), VaadinIcon.MAP_MARKER);
        FormLayout form = PilotDialogLayout.responsiveForm();

        floorField = new TextField(I18n.t("room.field.floor"));
        floorField.setPlaceholder(I18n.t("room.field.floor.placeholder"));
        floorField.setWidthFull();

        buildingField = new TextField(I18n.t("room.field.building"));
        buildingField.setPlaceholder(I18n.t("room.field.building.placeholder"));
        buildingField.setWidthFull();

        siteCombo = new ComboBox<>(I18n.t("room.field.site"));
        List<SchoolSiteMinDto> sites = SpringContextUtil.getBean(SchoolSiteServiceApi.class)
                .findAllList().getBody();
        siteCombo.setItems(sites == null ? List.of() : sites);
        siteCombo.setItemLabelGenerator(site -> site.getName() == null ? site.getCode() : site.getName());
        siteCombo.setClearButtonVisible(true);

        form.add(floorField, buildingField, siteCombo);
        section.add(form);
        return section;
    }

    private VerticalLayout buildAvailabilitySection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("room.dialog.section.availability"), VaadinIcon.CLOCK);
        FormLayout form = PilotDialogLayout.responsiveForm();

        VerticalLayout availabilityEditor = new VerticalLayout();
        availabilityEditor.setPadding(false);
        availabilityEditor.setSpacing(true);
        availabilityEditor.setWidthFull();
        availabilityEditor.add(new Span(I18n.t("room.field.availability.periods")));

        availabilityRowsLayout = new VerticalLayout();
        availabilityRowsLayout.setPadding(false);
        availabilityRowsLayout.setSpacing(true);
        availabilityRowsLayout.setWidthFull();
        availabilityEditor.add(availabilityRowsLayout);

        Button addAvailabilityButton = new Button(
                I18n.t("room.availability.period.add"), VaadinIcon.PLUS.create());
        addAvailabilityButton.addClickListener(event -> addAvailabilityPeriod(null));
        availabilityEditor.add(addAvailabilityButton);

        closedDatesField = PilotDialogLayout.tall(
                new TextArea(I18n.t("room.field.closed.dates")));
        closedDatesField.setPlaceholder(I18n.t("room.field.closed.dates.placeholder"));
        form.add(availabilityEditor, closedDatesField);
        form.setColspan(availabilityEditor, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildEquipmentSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("room.dialog.details.section.equipment"), VaadinIcon.TOOLS);
        FormLayout form = PilotDialogLayout.responsiveForm();

        equipmentField = PilotDialogLayout.tall(new TextArea(I18n.t("room.field.equipment")));
        equipmentField.setPlaceholder(I18n.t("room.field.equipment.placeholder"));

        hasProjector = new Checkbox(I18n.t("room.field.has.projector"));
        hasWhiteboard = new Checkbox(I18n.t("room.field.has.whiteboard"));
        hasWiFi = new Checkbox(I18n.t("room.field.has.wifi"));

        form.add(equipmentField, hasProjector, hasWhiteboard, hasWiFi);
        form.setColspan(equipmentField, 2);
        section.add(form);
        return section;
    }

    /**
     * Fills the form from an existing room.
     */
    final void fillFrom(RoomDto dto) {
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        codeField.setValue(dto.getCode() != null ? dto.getCode() : "");
        typeCombo.setValue(dto.getType());
        capacityField.setValue(dto.getCapacity());
        statusCombo.setValue(dto.getStatus());
        floorField.setValue(dto.getFloor() != null ? dto.getFloor() : "");
        buildingField.setValue(dto.getBuilding() != null ? dto.getBuilding() : "");
        List<SchoolSiteMinDto> sites = siteCombo.getListDataView().getItems().toList();
        sites.stream().filter(site -> site.getCode() != null && site.getCode().equals(dto.getSite()))
                .findFirst().ifPresent(siteCombo::setValue);
        availabilityPeriodRows.clear();
        availabilityRowsLayout.removeAll();
        if (dto.getAvailabilityPeriods() != null) {
            dto.getAvailabilityPeriods().forEach(this::addAvailabilityPeriod);
        }
        closedDatesField.setValue(dto.getClosedDates() == null ? ""
                : String.join("\n", dto.getClosedDates().stream().map(LocalDate::toString).toList()));
        equipmentField.setValue(dto.getEquipment() == null ? "" : String.join("\n", dto.getEquipment()));
        hasProjector.setValue(Boolean.TRUE.equals(dto.getHasProjector()));
        hasWhiteboard.setValue(Boolean.TRUE.equals(dto.getHasWhiteboard()));
        hasWiFi.setValue(Boolean.TRUE.equals(dto.getHasWiFi()));
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    private void applyTo(RoomDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setType(typeCombo.getValue());
        dto.setCapacity(capacityField.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setFloor(floorField.getValue());
        dto.setBuilding(buildingField.getValue());
        dto.setSite(siteCombo.getValue() == null ? null : siteCombo.getValue().getCode());
        dto.setAvailabilityPeriods(collectAvailabilityPeriods());
        dto.setClosedDates(parseClosedDates());
        List<String> equipment = equipmentField.getValue() == null ? List.of()
                : equipmentField.getValue().lines().map(String::trim)
                .filter(value -> !value.isEmpty()).toList();
        dto.setEquipment(equipment);
        dto.setHasProjector(hasProjector.getValue() != null && hasProjector.getValue());
        dto.setHasWhiteboard(hasWhiteboard.getValue() != null && hasWhiteboard.getValue());
        dto.setHasWiFi(hasWiFi.getValue() != null && hasWiFi.getValue());
        dto.setDescription(descriptionField.getValue());
    }

    private boolean isValid() {
        if (nameField.getValue() == null || nameField.getValue().isBlank()) {
            append(I18n.t("room.error.name.required"));
            return false;
        }
        if (capacityField.getValue() == null || capacityField.getValue() < 1) {
            append(I18n.t("room.error.capacity.required"));
            return false;
        }
        if (typeCombo.getValue() == null) {
            append(I18n.t("room.error.type.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("room.error.status.required"));
            return false;
        }
        try {
            collectAvailabilityPeriods();
            parseClosedDates();
        } catch (IllegalArgumentException exception) {
            append(exception.getMessage());
            return false;
        }
        return true;
    }

    private void addAvailabilityPeriod(RoomAvailabilityPeriodDto period) {
        AvailabilityPeriodRow row = new AvailabilityPeriodRow(period);
        availabilityPeriodRows.add(row);
        availabilityRowsLayout.add(row.layout);
    }

    private List<RoomAvailabilityPeriodDto> collectAvailabilityPeriods() {
        List<RoomAvailabilityPeriodDto> periods = new ArrayList<>();
        for (AvailabilityPeriodRow row : availabilityPeriodRows) {
            DayOfWeek day = row.day.getValue();
            LocalTime start = row.start.getValue();
            LocalTime end = row.end.getValue();
            LocalDate validFrom = row.validFrom.getValue();
            LocalDate validUntil = row.validUntil.getValue();
            if (day == null || start == null || end == null || !start.isBefore(end)
                    || (validFrom != null && validUntil != null && validFrom.isAfter(validUntil))) {
                throw new IllegalArgumentException(I18n.t("room.error.availability.invalid"));
            }
            RoomAvailabilityPeriodDto period = new RoomAvailabilityPeriodDto(
                    day, start, end, validFrom, validUntil);
            if (periods.stream().anyMatch(existing -> overlaps(existing, period))) {
                throw new IllegalArgumentException(I18n.t("room.error.availability.overlap"));
            }
            periods.add(period);
        }
        return periods;
    }

    private boolean overlaps(RoomAvailabilityPeriodDto first, RoomAvailabilityPeriodDto second) {
        boolean datesOverlap = (first.getValidUntil() == null || second.getValidFrom() == null
                || !first.getValidUntil().isBefore(second.getValidFrom()))
                && (second.getValidUntil() == null || first.getValidFrom() == null
                || !second.getValidUntil().isBefore(first.getValidFrom()));
        return first.getDayOfWeek() == second.getDayOfWeek() && datesOverlap
                && first.getStartTime().isBefore(second.getEndTime())
                && second.getStartTime().isBefore(first.getEndTime());
    }

    private final class AvailabilityPeriodRow {

        private final ComboBox<DayOfWeek> day = new ComboBox<>(I18n.t("room.field.availability.day"));
        private final TimePicker start = new TimePicker(I18n.t("room.field.availability.start"));
        private final TimePicker end = new TimePicker(I18n.t("room.field.availability.end"));
        private final DatePicker validFrom = new DatePicker(I18n.t("room.field.availability.valid.from"));
        private final DatePicker validUntil = new DatePicker(I18n.t("room.field.availability.valid.until"));
        private final HorizontalLayout layout = new HorizontalLayout();

        private AvailabilityPeriodRow(RoomAvailabilityPeriodDto period) {
            day.setItems(DayOfWeek.values());
            day.setItemLabelGenerator(value -> I18n.t("timetable.day." + value.name()));
            day.setRequired(true);
            day.setWidth("10rem");

            start.setRequired(true);
            start.setWidth("9rem");
            end.setRequired(true);
            end.setWidth("9rem");
            validFrom.setWidth("10rem");
            validUntil.setWidth("10rem");

            if (period != null) {
                day.setValue(period.getDayOfWeek());
                start.setValue(period.getStartTime());
                end.setValue(period.getEndTime());
                validFrom.setValue(period.getValidFrom());
                validUntil.setValue(period.getValidUntil());
            }

            Button remove = new Button(VaadinIcon.TRASH.create(), event -> {
                availabilityPeriodRows.remove(this);
                availabilityRowsLayout.remove(layout);
            });
            remove.setAriaLabel(I18n.t("room.availability.period.remove"));

            layout.setWidthFull();
            layout.setAlignItems(FlexComponent.Alignment.BASELINE);
            layout.getStyle().set("flex-wrap", "wrap");
            layout.add(day, start, end, validFrom, validUntil, remove);
        }
    }

    private List<LocalDate> parseClosedDates() {
        String input = closedDatesField.getValue();
        if (input == null || input.isBlank()) {
            return List.of();
        }
        try {
            return input.lines().map(String::trim).filter(value -> !value.isEmpty())
                    .map(LocalDate::parse).distinct().sorted().toList();
        } catch (java.time.DateTimeException exception) {
            throw new IllegalArgumentException(I18n.t("room.error.closed.date.format"), exception);
        }
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            RoomDto dto = target();
            applyTo(dto);
            if (!persist(dto)) {
                return false;
            }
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
