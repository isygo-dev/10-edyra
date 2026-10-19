package eu.isygoit.ui.edyra.pilot.views.strategy.administration.department.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumServiceType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Chooses how to attach a service to the current department:
 * <ul>
 *   <li>{@link Mode#EXISTING EXISTING}: pick from unassigned services.</li>
 *   <li>{@link Mode#NEW NEW}: create a new {@link ServiceDto} inline
 *       ({@code id = null} → server assigns code and id when the department is saved).</li>
 * </ul>
 */
public class AddServiceToDepartmentDialog extends Dialog {

    public enum Mode { EXISTING, NEW }

    private final Mode mode;
    private final List<ServiceDto> pool;
    private final ServiceFacadeServiceApi serviceService;
    private final Consumer<ServiceDto> onResult;

    // EXISTING state
    private ServiceDto selectedService;

    // NEW state
    private TextField newNameField;
    private ComboBox<IEnumServiceType.Types> newTypeField;
    private TextArea newDescriptionField;
    private TextField newResponsibleField;
    private TextField newSiteField;

    public AddServiceToDepartmentDialog(Mode mode,
                                        List<ServiceDto> pool,
                                        ServiceFacadeServiceApi serviceService,
                                        Consumer<ServiceDto> onResult) {
        this.mode = mode;
        this.pool = pool == null ? List.of() : pool;
        this.serviceService = serviceService;
        this.onResult = onResult;

        setHeaderTitle(I18n.t("department.services.dialog.title"));
        setWidth(PilotDialogLayout.WIDTH_M);
        setModal(true);
        setCloseOnEsc(true);

        add(buildContent());

        Button cancel = new Button(I18n.t("common.cancel"), e -> close());
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        Button confirm = new Button(I18n.t("common.validate"), e -> onConfirm());
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(cancel, confirm);
    }

    private VerticalLayout buildContent() {
        VerticalLayout root = new VerticalLayout();
        root.setPadding(false);
        root.setSpacing(true);
        root.setWidthFull();

        RadioButtonGroup<Mode> modeGroup = new RadioButtonGroup<>();
        modeGroup.setLabel(I18n.t("department.services.dialog.mode.label"));
        modeGroup.setItems(Mode.EXISTING, Mode.NEW);
        modeGroup.setItemLabelGenerator(m -> m == Mode.EXISTING
                ? I18n.t("department.services.dialog.mode.existing")
                : I18n.t("department.services.dialog.mode.new"));
        modeGroup.setValue(mode);

        VerticalLayout existingPanel = buildExistingPanel();
        VerticalLayout newPanel = buildNewPanel();
        existingPanel.setVisible(mode == Mode.EXISTING);
        newPanel.setVisible(mode == Mode.NEW);

        modeGroup.addValueChangeListener(e -> {
            existingPanel.setVisible(e.getValue() == Mode.EXISTING);
            newPanel.setVisible(e.getValue() == Mode.NEW);
        });

        root.add(modeGroup, existingPanel, newPanel);
        return root;
    }

    private VerticalLayout buildExistingPanel() {
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(true);
        panel.setWidthFull();

        if (pool.isEmpty()) {
            Paragraph empty = new Paragraph(I18n.t("department.services.dialog.existing.empty"));
            empty.getStyle().set("color", "var(--lumo-secondary-text-color)");
            panel.add(empty);
            return panel;
        }

        Grid<ServiceDto> grid = new Grid<>();
        grid.setItems(pool);
        grid.setHeight("300px");
        grid.addColumn(ServiceDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true);
        grid.addColumn(ServiceDto::getName).setHeader(I18n.t("grid.col.name")).setFlexGrow(1);
        grid.addColumn(s -> I18n.t("service.type." + s.getServiceType()))
                .setHeader(I18n.t("grid.col.type")).setAutoWidth(true);
        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.asSingleSelect().addValueChangeListener(e -> selectedService = e.getValue());

        panel.add(grid);
        return panel;
    }

    private VerticalLayout buildNewPanel() {
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(true);
        panel.setWidthFull();

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));

        newNameField = new TextField(I18n.t("service.field.name"));
        newNameField.setRequired(true);

        newTypeField = new ComboBox<>(I18n.t("service.field.type"));
        newTypeField.setItems(IEnumServiceType.Types.values());
        newTypeField.setItemLabelGenerator(t -> I18n.t("service.type." + t));
        newTypeField.setRequired(true);

        newResponsibleField = new TextField(I18n.t("service.field.responsible"));
        newSiteField = new TextField(I18n.t("service.field.site"));

        newDescriptionField = new TextArea(I18n.t("service.field.description"));
        newDescriptionField.setMinHeight("70px");

        form.add(newNameField, newTypeField, newResponsibleField, newSiteField);
        form.add(newDescriptionField, 2);
        panel.add(form);
        return panel;
    }

    private void onConfirm() {
        if (mode == Mode.EXISTING) {
            if (selectedService == null) return;
            onResult.accept(selectedService);
            close();
        } else {
            if (newNameField.getValue() == null || newNameField.getValue().isBlank()) return;
            if (newTypeField.getValue() == null) return;

            ServiceDto dto = ServiceDto.builder()
                    .name(newNameField.getValue().trim())
                    .serviceType(newTypeField.getValue())
                    .description(newDescriptionField.getValue() == null
                            ? null : newDescriptionField.getValue().trim())
                    .responsibleStaffCode(newResponsibleField.getValue() == null
                            ? null : newResponsibleField.getValue().trim())
                    .site(newSiteField.getValue() == null
                            ? null : newSiteField.getValue().trim())
                    .status(IEnumEnabledBinaryStatus.Types.ENABLED)
                    .additionalFiles(new ArrayList<>())
                    // id + code null → server assigns them when department saves (cascade)
                    .build();
            onResult.accept(dto);
            close();
        }
    }
}