package eu.isygoit.ui.edyra.pilot.views.academic.room.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.room.RoomView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

public class UpdateRoomDialog extends PilotActionDialog {

    private final RoomView parentView;
    private final RoomServiceApi service;
    private final RoomDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private TextField codeField;
    private ComboBox<IEnumRoomType.Types> typeCombo;
    private IntegerField capacityField;
    private TextArea equipmentField;
    private TextField floorField;
    private TextField buildingField;
    private TextArea descriptionField;
    private Checkbox hasProjector;
    private Checkbox hasWhiteboard;
    private Checkbox hasWiFi;
    private ComboBox<IEnumRoomStatus.Types> statusCombo;

    public UpdateRoomDialog(RoomView parentView,
                            RoomServiceApi service,
                            RoomDto original,
                            Runnable onSuccess) {
        super(I18n.t("room.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("room.dialog.update.button"));
        setWidth("650px");

        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("room.field.name"));
        nameField.setRequired(true);

        codeField = new TextField(I18n.t("room.field.code"));
        codeField.setReadOnly(true);

        // Enum-typed combos
        typeCombo = new ComboBox<>(I18n.t("room.field.type"));
        typeCombo.setItems(IEnumRoomType.Types.values());
        typeCombo.setItemLabelGenerator(t -> I18n.t("room.type." + t.name()));
        typeCombo.setRequired(true);

        capacityField = new IntegerField(I18n.t("room.field.capacity"));
        capacityField.setMin(1);
        capacityField.setMax(300);
        capacityField.setStepButtonsVisible(true);
        capacityField.setRequired(true);

        equipmentField = new TextArea("Equipment (one item per line)");
        equipmentField.setWidthFull();
        floorField = new TextField(I18n.t("room.field.floor"));
        buildingField = new TextField(I18n.t("room.field.building"));
        descriptionField = new TextArea(I18n.t("room.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();

        hasProjector = new Checkbox(I18n.t("room.field.has.projector"));
        hasWhiteboard = new Checkbox(I18n.t("room.field.has.whiteboard"));
        hasWiFi = new Checkbox(I18n.t("room.field.has.wifi"));

        statusCombo = new ComboBox<>(I18n.t("room.field.status"));
        statusCombo.setItems(IEnumRoomStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("room.status." + s.name()));
        statusCombo.setRequired(true);

        form.add(nameField, codeField, typeCombo, capacityField, statusCombo, equipmentField,
                floorField, buildingField, hasProjector, hasWhiteboard, hasWiFi, descriptionField);
        add(form);
    }

    private void prefillData() {
        nameField.setValue(original.getName() != null ? original.getName() : "");
        codeField.setValue(original.getCode() != null ? original.getCode() : "");
        typeCombo.setValue(original.getType());
        if (original.getCapacity() != null) capacityField.setValue(original.getCapacity());
        equipmentField.setValue(original.getEquipment() == null ? ""
                : String.join("\n", original.getEquipment()));
        floorField.setValue(original.getFloor() != null ? original.getFloor() : "");
        buildingField.setValue(original.getBuilding() != null ? original.getBuilding() : "");
        descriptionField.setValue(original.getDescription() != null ? original.getDescription() : "");
        hasProjector.setValue(Boolean.TRUE.equals(original.getHasProjector()));
        hasWhiteboard.setValue(Boolean.TRUE.equals(original.getHasWhiteboard()));
        hasWiFi.setValue(Boolean.TRUE.equals(original.getHasWiFi()));
        statusCombo.setValue(original.getStatus());
    }

    @Override
    protected boolean onOk() {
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

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setType(typeCombo.getValue());
            original.setCapacity(capacityField.getValue());
            original.setEquipment(equipmentField.getValue() == null ? java.util.List.of()
                    : equipmentField.getValue().lines().map(String::trim)
                    .filter(value -> !value.isEmpty()).toList());
            original.setFloor(floorField.getValue());
            original.setBuilding(buildingField.getValue());
            original.setDescription(descriptionField.getValue());
            original.setHasProjector(hasProjector.getValue() != null && hasProjector.getValue());
            original.setHasWhiteboard(hasWhiteboard.getValue() != null && hasWhiteboard.getValue());
            original.setHasWiFi(hasWiFi.getValue() != null && hasWiFi.getValue());
            original.setStatus(statusCombo.getValue());

            // IMappedCrudApi.update(Long, RoomDto) → ResponseEntity<RoomDto>
            var response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("room.dialog.update.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("room.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("room.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}