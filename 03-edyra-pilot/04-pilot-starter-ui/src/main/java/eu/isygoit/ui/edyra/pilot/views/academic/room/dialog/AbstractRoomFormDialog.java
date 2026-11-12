package eu.isygoit.ui.edyra.pilot.views.academic.room.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.api.SchoolSiteServiceApi;
import eu.isygoit.dto.data.RoomClosedDateDto;
import eu.isygoit.dto.data.RoomAvailabilityPeriodDto;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.SchoolSiteMinDto;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.pilot.views.academic.room.RoomView;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Shared form of the room create/update dialogs: every editable {@link RoomDto}
 * field is declared here once. {@code id} is never shown and {@code code} is
 * always read-only (assigned by the server). Subclasses only decide how the DTO
 * is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractRoomFormDialog extends AbstractEditionDialog {

    private final Consumer<Boolean> loadingHandler;
    final RoomServiceApi service;
    private final String messagePrefix;
    private final List<RoomAvailabilityPeriodDto> availabilityPeriods = new ArrayList<>();
    private final List<RoomClosedDateDto> schoolYearClosedDates = new ArrayList<>();
    private final List<LocalDate> legacyClosedDates = new ArrayList<>();
    TextField codeField;
    TextField nameField;
    ComboBox<IEnumRoomType.Types> typeCombo;
    IntegerField capacityField;
    ComboBox<IEnumRoomStatus.Types> statusCombo;
    TextField floorField;
    TextField buildingField;
    ComboBox<SchoolSiteMinDto> siteCombo;
    TextArea equipmentField;
    Checkbox hasProjector;
    Checkbox hasWhiteboard;
    Checkbox hasWiFi;
    Checkbox accessible;
    TextArea descriptionField;
    private Span availabilitySummary;
    private Span closedDatesSummary;

    AbstractRoomFormDialog(String title,
                           Runnable onSuccess,
                           String messagePrefix,
                           RoomView parentView,
                           RoomServiceApi service) {
        this(title, onSuccess, messagePrefix, parentView::showLoading, service);
    }

    AbstractRoomFormDialog(String title,
                           Runnable onSuccess,
                           String messagePrefix,
                           Consumer<Boolean> loadingHandler,
                           RoomServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.loadingHandler = Objects.requireNonNull(loadingHandler);
        this.service = service;
    }

    static List<RoomAvailabilityPeriodDto> copyAvailabilityPeriods(
            List<RoomAvailabilityPeriodDto> periods) {
        if (periods == null) {
            return List.of();
        }
        return periods.stream()
                .map(period -> new RoomAvailabilityPeriodDto(period.getDayOfWeek(), period.getStartTime(),
                        period.getEndTime(), period.getValidFrom(), period.getValidUntil(), period.getSchoolYear()))
                .toList();
    }

    static void validateAvailabilityPeriods(List<RoomAvailabilityPeriodDto> periods) {
        validateAvailabilityPeriods(periods, false);
    }

    static void validateAvailabilityPeriods(List<RoomAvailabilityPeriodDto> periods, boolean requireSchoolYear) {
        for (int i = 0; i < periods.size(); i++) {
            RoomAvailabilityPeriodDto period = periods.get(i);
            if (period.getDayOfWeek() == null || period.getStartTime() == null || period.getEndTime() == null
                    || requireSchoolYear && (period.getSchoolYear() == null || period.getSchoolYear().isBlank())
                    || !period.getStartTime().isBefore(period.getEndTime())
                    || (period.getValidFrom() != null && period.getValidUntil() != null
                    && period.getValidFrom().isAfter(period.getValidUntil()))) {
                throw new IllegalArgumentException(I18n.t("room.error.availability.invalid"));
            }
            for (int j = 0; j < i; j++) {
                if (overlaps(periods.get(j), period)) {
                    throw new IllegalArgumentException(I18n.t("room.error.availability.overlap"));
                }
            }
        }
    }

    static boolean overlaps(RoomAvailabilityPeriodDto first, RoomAvailabilityPeriodDto second) {
        boolean datesOverlap = (first.getValidUntil() == null || second.getValidFrom() == null
                || !first.getValidUntil().isBefore(second.getValidFrom()))
                && (second.getValidUntil() == null || first.getValidFrom() == null
                || !second.getValidUntil().isBefore(first.getValidFrom()));
        return first.getSchoolYear() != null && second.getSchoolYear() != null
                && first.getSchoolYear().equalsIgnoreCase(second.getSchoolYear())
                && first.getDayOfWeek() == second.getDayOfWeek() && datesOverlap
                && first.getStartTime().isBefore(second.getEndTime())
                && second.getStartTime().isBefore(first.getEndTime());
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

        availabilitySummary = new Span();
        closedDatesSummary = new Span();
        Button manageButton = new Button(I18n.t("room.availability.manage"), VaadinIcon.EDIT.create());
        manageButton.addClickListener(event -> {
            List<RoomClosedDateDto> allClosures = new ArrayList<>(schoolYearClosedDates);
            legacyClosedDates.stream().filter(date -> date != null)
                    .map(date -> new RoomClosedDateDto(null, date)).forEach(allClosures::add);
            new AvailabilityClosuresDialog(
                    availabilityPeriods, allClosures, this::updateAvailabilityAndClosures).open();
        });

        form.add(availabilitySummary, closedDatesSummary, manageButton);
        form.setColspan(manageButton, 2);
        section.add(form);
        refreshAvailabilitySummary();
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
        accessible = new Checkbox(I18n.t("room.field.accessible"));

        form.add(equipmentField, hasProjector, hasWhiteboard, hasWiFi, accessible);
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
        availabilityPeriods.clear();
        availabilityPeriods.addAll(copyAvailabilityPeriods(dto.getAvailabilityPeriods()));
        schoolYearClosedDates.clear();
        if (dto.getSchoolYearClosedDates() != null) {
            dto.getSchoolYearClosedDates().stream().filter(date -> date != null)
                    .map(date -> new RoomClosedDateDto(date.getSchoolYear(), date.getDate()))
                    .forEach(schoolYearClosedDates::add);
        }
        legacyClosedDates.clear();
        if (dto.getClosedDates() != null) {
            legacyClosedDates.addAll(dto.getClosedDates().stream().distinct().sorted().toList());
        }
        refreshAvailabilitySummary();
        equipmentField.setValue(dto.getEquipment() == null ? "" : String.join("\n", dto.getEquipment()));
        hasProjector.setValue(Boolean.TRUE.equals(dto.getHasProjector()));
        hasWhiteboard.setValue(Boolean.TRUE.equals(dto.getHasWhiteboard()));
        hasWiFi.setValue(Boolean.TRUE.equals(dto.getHasWiFi()));
        accessible.setValue(Boolean.TRUE.equals(dto.getAccessible()));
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
        dto.setAvailabilityPeriods(copyAvailabilityPeriods(availabilityPeriods));
        dto.setClosedDates(new ArrayList<>(legacyClosedDates));
        dto.setSchoolYearClosedDates(schoolYearClosedDates.stream()
                .map(date -> new RoomClosedDateDto(date.getSchoolYear(), date.getDate())).toList());
        List<String> equipment = equipmentField.getValue() == null ? List.of()
                : equipmentField.getValue().lines().map(String::trim)
                .filter(value -> !value.isEmpty()).toList();
        dto.setEquipment(equipment);
        dto.setHasProjector(hasProjector.getValue() != null && hasProjector.getValue());
        dto.setHasWhiteboard(hasWhiteboard.getValue() != null && hasWhiteboard.getValue());
        dto.setHasWiFi(hasWiFi.getValue() != null && hasWiFi.getValue());
        dto.setAccessible(Boolean.TRUE.equals(accessible.getValue()));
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
            validateAvailabilityPeriods(availabilityPeriods);
        } catch (IllegalArgumentException exception) {
            append(exception.getMessage());
            return false;
        }
        return true;
    }

    private void refreshAvailabilitySummary() {
        availabilitySummary.setText(availabilityPeriods.isEmpty()
                ? I18n.t("room.availability.summary.all.day")
                : I18n.t("room.availability.summary.count", availabilityPeriods.size()));
        int closureCount = schoolYearClosedDates.size() + legacyClosedDates.size();
        closedDatesSummary.setText(closureCount == 0
                ? I18n.t("room.closed.dates.summary.none")
                : I18n.t("room.closed.dates.summary.count", closureCount));
    }

    private void updateAvailabilityAndClosures(List<RoomAvailabilityPeriodDto> periods,
                                               List<RoomClosedDateDto> dates) {
        availabilityPeriods.clear();
        availabilityPeriods.addAll(copyAvailabilityPeriods(periods));
        schoolYearClosedDates.clear();
        schoolYearClosedDates.addAll(dates.stream()
                .map(date -> new RoomClosedDateDto(date.getSchoolYear(), date.getDate())).toList());
        legacyClosedDates.clear();
        refreshAvailabilitySummary();
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        loadingHandler.accept(true);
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
            loadingHandler.accept(false);
        }
    }
}
