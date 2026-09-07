package eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;

public class AcademicPeriodDetailsViewDialog extends DetailsViewDialog {

    private final AcademicPeriodDto dto;

    public AcademicPeriodDetailsViewDialog(AcademicPeriodDto dto) {
        super(I18n.t("academic.period.dialog.details.title", safeText(dto.getName())));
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
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("period.field.id"), String.valueOf(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("period.field.name"), safeText(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.TASKS, I18n.t("period.field.type"), safeText(dto.getType()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("period.field.start"), formatDate(dto.getStartDate()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("period.field.end"), formatDate(dto.getEndDate()));
        addFieldToGrid(idGrid, VaadinIcon.BOOK, I18n.t("period.field.schoolYear"), dto.getSchoolYearId() != null ? String.valueOf(dto.getSchoolYearId()) : "-");
        addFieldToGrid(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("period.field.active"), Boolean.TRUE.equals(dto.getActive()) ? I18n.t("common.yes") : I18n.t("common.no"));
        content.add(createSection(I18n.t("academic.period.dialog.details.section.identification"), idGrid));

        add(content);
    }

    private String formatDate(java.time.LocalDate value) {
        if (value == null) {
            return "-";
        }
        return value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
