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

public class CreateRoomDialog extends PilotActionDialog {

    private final RoomView parentView;
    private final RoomServiceApi service;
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

    public CreateRoomDialog(RoomView parentView,
                            RoomServiceApi service,
                            Runnable onSuccess) {
        super(I18n.t("room.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("room.dialog.create.button"));
        setWidth("var(--dialog-width-standard, 700px)");
        setMaxWidth("95%");

        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));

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
        typeCombo.setValue(IEnumRoomType.Types.CLASSROOM);
        typeCombo.setWidthFull();

        capacityField = new IntegerField(I18n.t("room.field.capacity"));
        capacityField.setMin(1);
        capacityField.setMax(300);
        capacityField.setValue(30);
        capacityField.setStepButtonsVisible(true);
        capacityField.setRequired(true);
        capacityField.setRequiredIndicatorVisible(true);
        capacityField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("room.field.status"));
        statusCombo.setItems(IEnumRoomStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("room.status." + s.name()));
        statusCombo.setValue(IEnumRoomStatus.Types.AVAILABLE);
        statusCombo.setWidthFull();

        equipmentField = new TextArea(I18n.t("room.field.equipment"));
        equipmentField.setPlaceholder(I18n.t("room.field.equipment.placeholder"));
        equipmentField.setWidthFull();
        equipmentField.setMinHeight("80px");

        floorField = new TextField(I18n.t("room.field.floor"));
        floorField.setPlaceholder(I18n.t("room.field.floor.placeholder"));
        floorField.setWidthFull();

        buildingField = new TextField(I18n.t("room.field.building"));
        buildingField.setPlaceholder(I18n.t("room.field.building.placeholder"));
        buildingField.setWidthFull();

        descriptionField = new TextArea(I18n.t("room.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();
        descriptionField.setMinHeight("80px");

        hasProjector = new Checkbox(I18n.t("room.field.has.projector"));
        hasProjector.setWidthFull();

        hasWhiteboard = new Checkbox(I18n.t("room.field.has.whiteboard"));
        hasWhiteboard.setWidthFull();

        hasWiFi = new Checkbox(I18n.t("room.field.has.wifi"));
        hasWiFi.setWidthFull();

        form.add(nameField, codeField, typeCombo, capacityField, statusCombo, equipmentField,
                floorField, buildingField, hasProjector, hasWhiteboard, hasWiFi, descriptionField);

        form.setColspan(equipmentField, 2);
        form.setColspan(descriptionField, 2);

        add(form);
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

        parentView.showLoading(true);
        try {
            RoomDto newRoom = RoomDto.builder()
                    .name(nameField.getValue().trim())
                    .type(typeCombo.getValue())
                    .capacity(capacityField.getValue())
                    .equipment(equipmentField.getValue() == null ? java.util.List.of()
                            : equipmentField.getValue().lines().map(String::trim)
                            .filter(value -> !value.isEmpty()).toList())
                    .floor(floorField.getValue())
                    .building(buildingField.getValue())
                    .description(descriptionField.getValue())
                    .hasProjector(hasProjector.getValue() != null && hasProjector.getValue())
                    .hasWhiteboard(hasWhiteboard.getValue() != null && hasWhiteboard.getValue())
                    .hasWiFi(hasWiFi.getValue() != null && hasWiFi.getValue())
                    .status(statusCombo.getValue())
                    .build();
            if (codeField.getValue() != null && !codeField.getValue().isBlank()) {
                newRoom.setCode(codeField.getValue().trim());
            }

            // IMappedCrudApi.create(RoomDto) → ResponseEntity<RoomDto>
            var response = service.create(newRoom);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("room.dialog.create.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("room.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("room.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}