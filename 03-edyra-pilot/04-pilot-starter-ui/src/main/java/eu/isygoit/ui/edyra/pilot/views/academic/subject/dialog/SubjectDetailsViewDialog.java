package eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.SubjectCategoryLabels;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

public class SubjectDetailsViewDialog extends DetailsViewDialog {

    private final SubjectDto dto;

    public SubjectDetailsViewDialog(SubjectDto dto) {
        super(I18n.t("subject.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        setWidth("600px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("subject.field.id"),
                dto.getId() != null ? String.valueOf(dto.getId()) : "-");
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("subject.field.code"), nz(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.BOOK, I18n.t("subject.field.name"), nz(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.CHART, I18n.t("subject.field.coefficient"),
                dto.getCoefficient() != null ? String.valueOf(dto.getCoefficient()) : "-");
        addFieldToGrid(idGrid, VaadinIcon.FOLDER, I18n.t("subject.field.category"),
                SubjectCategoryLabels.label(dto.getCategory()));
        addFieldToGrid(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("subject.field.status"),
                dto.getStatus() != null
                        ? I18n.t("subject.status." + dto.getStatus().name()) : "-");
        content.add(createSection(I18n.t("subject.dialog.details.section.identification"), idGrid));

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("subject.field.description"), dto.getDescription());
            content.add(createSection(I18n.t("subject.dialog.details.section.description"), descGrid));
        }

        add(content);
    }
}