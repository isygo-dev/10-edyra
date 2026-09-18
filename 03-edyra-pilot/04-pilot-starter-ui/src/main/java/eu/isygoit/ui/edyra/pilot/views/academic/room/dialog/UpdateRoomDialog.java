package eu.isygoit.ui.edyra.pilot.views.academic.room.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.edyra.mock.mock.RoomMockService;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.room.RoomView;

public class UpdateRoomDialog extends BaseActionDialog {

    private final RoomView parentView;
    private final RoomMockService service;
    private final RoomDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private TextField codeField;
    private ComboBox<IEnumRoomType.Types> typeCombo;
    private IntegerField capacityField;
    private TextField floorField;
    private TextField buildingField;
    private TextArea descriptionField;
    private Checkbox hasProjector;
    private Checkbox hasWhiteboard;
    private Checkbox hasWiFi;
    private ComboBox<String> statusCombo;

    public UpdateRoomDialog(RoomView parentView, RoomMockService service, RoomDto original, Runnable onSuccess) {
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
        codeField.setRequired(true);

        typeCombo = new ComboBox<>(I18n.t("room.field.type"));
        typeCombo.setItems(IEnumRoomType.Types.CLASSROOM, IEnumRoomType.Types.AMPHITHEATER, IEnumRoomType.Types.LABORATORY, IEnumRoomType.Types.COMPUTER_LAB, IEnumRoomType.Types.GYM, IEnumRoomType.Types.OFFICE, IEnumRoomType.Types.MEETING_ROOM);
        typeCombo.setRequired(true);

        capacityField = new IntegerField(I18n.t("room.field.capacity"));
        capacityField.setMin(1);
        capacityField.setMax(300);
        capacityField.setStepButtonsVisible(true);
        capacityField.setRequired(true);

        floorField = new TextField(I18n.t("room.field.floor"));
        buildingField = new TextField(I18n.t("room.field.building"));
        descriptionField = new TextArea(I18n.t("room.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();

        hasProjector = new Checkbox(I18n.t("room.field.has.projector"));
        hasWhiteboard = new Checkbox(I18n.t("room.field.has.whiteboard"));
        hasWiFi = new Checkbox(I18n.t("room.field.has.wifi"));

        statusCombo = new ComboBox<>(I18n.t("room.field.status"));
        statusCombo.setItems("AVAILABLE", "OCCUPIED", "UNDER_MAINTENANCE", "CLOSED");
        statusCombo.setRequired(true);

        form.add(nameField, codeField, typeCombo, capacityField, floorField, buildingField,
                hasProjector, hasWhiteboard, hasWiFi, descriptionField, statusCombo);
        add(form);
    }

    private void prefillData() {
        nameField.setValue(original.getName());
        codeField.setValue(original.getCode());
        typeCombo.setValue(original.getType());
        capacityField.setValue(original.getCapacity());
        floorField.setValue(original.getFloor());
        buildingField.setValue(original.getBuilding());
        descriptionField.setValue(original.getDescription());
        hasProjector.setValue(original.getHasProjector());
        hasWhiteboard.setValue(original.getHasWhiteboard());
        hasWiFi.setValue(original.getHasWiFi());
        statusCombo.setValue(original.getStatus().name());
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("room.error.name.required"));
            return false;
        }
        if (codeField.getValue().isBlank()) {
            append(I18n.t("room.error.code.required"));
            return false;
        }
        if (capacityField.getValue() == null || capacityField.getValue() < 1) {
            append(I18n.t("room.error.capacity.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setCode(codeField.getValue().trim().toUpperCase());
            original.setType(typeCombo.getValue());
            original.setCapacity(capacityField.getValue());
            original.setFloor(floorField.getValue());
            original.setBuilding(buildingField.getValue());
            original.setDescription(descriptionField.getValue());
            original.setHasProjector(hasProjector.getValue());
            original.setHasWhiteboard(hasWhiteboard.getValue());
            original.setHasWiFi(hasWiFi.getValue());
            original.setStatus(IEnumRoomStatus.Types.valueOf(statusCombo.getValue()));

            service.save(original);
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