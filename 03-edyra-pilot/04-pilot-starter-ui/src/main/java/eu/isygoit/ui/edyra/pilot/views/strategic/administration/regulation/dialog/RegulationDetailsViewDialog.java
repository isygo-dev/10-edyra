package eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

public class RegulationDetailsViewDialog extends DetailsViewDialog {

    private final RegulationDto dto;

    public RegulationDetailsViewDialog(RegulationDto dto) {
        super(I18n.t("regulation.dialog.details.title", safeText(dto.getKey())));
        this.dto = dto;
        setWidth("600px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private static String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("regulation.field.id"), String.valueOf(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.KEY, I18n.t("regulation.field.key"), safeText(dto.getKey()));
        addFieldToGrid(idGrid, VaadinIcon.LIST, I18n.t("regulation.field.category"), safeText(dto.getCategory()));
        addFieldToGrid(idGrid, VaadinIcon.TEXT_LABEL, I18n.t("regulation.field.value"), safeText(dto.getValue()));
        addFieldToGrid(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("regulation.field.active"), Boolean.TRUE.equals(dto.getActive()) ? I18n.t("common.yes") : I18n.t("common.no"));
        content.add(createSection(I18n.t("regulation.dialog.details.section.identification"), idGrid));

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("regulation.field.description"), dto.getDescription());
            content.add(createSection(I18n.t("regulation.dialog.details.section.description"), descGrid));
        }

        add(content);
    }
}
