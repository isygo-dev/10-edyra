package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

public class SchoolLevelDetailsViewDialog extends DetailsViewDialog {

    private final SchoolLevelDto dto;

    public SchoolLevelDetailsViewDialog(SchoolLevelDto dto) {
        super(I18n.t("school.level.dialog.details.title", safeText(dto.getName())));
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
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("level.field.id"), String.valueOf(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("level.field.code"), safeText(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.LIST, I18n.t("level.field.name"), safeText(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.ARCHIVE, I18n.t("level.field.cycle"), safeText(dto.getCycle().name()));
        addFieldToGrid(idGrid, VaadinIcon.SORT, I18n.t("level.field.order"), dto.getOrderIndex() != null ? String.valueOf(dto.getOrderIndex()) : "-");
        addFieldToGrid(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("level.field.active"), Boolean.TRUE.equals(dto.getActive()) ? I18n.t("common.yes") : I18n.t("common.no"));
        content.add(createSection(I18n.t("school.level.dialog.details.section.identification"), idGrid));

        add(content);
    }
}
