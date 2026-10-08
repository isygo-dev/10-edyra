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
    private TextField floorField;
    private TextField buildingField;
    private TextArea descriptionField;
    private Checkbox hasProjector;
    private Checkbox hasWhiteboard;
    private Checkbox hasWiFi;

    public CreateRoomDialog(RoomView parentView,
                            RoomServiceApi service,
                            Runnable onSuccess) {
        super(I18n.t("room.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("room.dialog.create.button"));
        setWidth("650px");

        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("room.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("room.field.name.placeholder"));

        codeField = new TextField(I18n.t("room.field.code"));
        codeField.setRequired(true);
        codeField.setPlaceholder(I18n.t("room.field.code.placeholder"));

        // Enum-typed combo — items from IEnumRoomType.Types.values()
        typeCombo = new ComboBox<>(I18n.t("room.field.type"));
        typeCombo.setItems(IEnumRoomType.Types.values());
        typeCombo.setItemLabelGenerator(t -> I18n.t("room.type." + t.name()));
        typeCombo.setRequired(true);
        typeCombo.setValue(IEnumRoomType.Types.CLASSROOM);

        capacityField = new IntegerField(I18n.t("room.field.capacity"));
        capacityField.setMin(1);
        capacityField.setMax(300);
        capacityField.setValue(30);
        capacityField.setStepButtonsVisible(true);
        capacityField.setRequired(true);

        floorField = new TextField(I18n.t("room.field.floor"));
        floorField.setPlaceholder(I18n.t("room.field.floor.placeholder"));

        buildingField = new TextField(I18n.t("room.field.building"));
        buildingField.setPlaceholder(I18n.t("room.field.building.placeholder"));

        descriptionField = new TextArea(I18n.t("room.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();

        hasProjector = new Checkbox(I18n.t("room.field.has.projector"));
        hasWhiteboard = new Checkbox(I18n.t("room.field.has.whiteboard"));
        hasWiFi = new Checkbox(I18n.t("room.field.has.wifi"));

        form.add(nameField, codeField, typeCombo, capacityField, floorField, buildingField,
                hasProjector, hasWhiteboard, hasWiFi, descriptionField);

        add(form);
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue() == null || nameField.getValue().isBlank()) {
            append(I18n.t("room.error.name.required"));
            return false;
        }
        if (codeField.getValue() == null || codeField.getValue().isBlank()) {
            append(I18n.t("room.error.code.required"));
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
                    .code(codeField.getValue().trim().toUpperCase())
                    .type(typeCombo.getValue())                    // enum
                    .capacity(capacityField.getValue())
                    .floor(floorField.getValue())
                    .building(buildingField.getValue())
                    .description(descriptionField.getValue())
                    .hasProjector(hasProjector.getValue() != null && hasProjector.getValue())
                    .hasWhiteboard(hasWhiteboard.getValue() != null && hasWhiteboard.getValue())
                    .hasWiFi(hasWiFi.getValue() != null && hasWiFi.getValue())
                    .status(IEnumRoomStatus.Types.AVAILABLE)      // enum
                    .build();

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