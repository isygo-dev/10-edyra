package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import lombok.extern.slf4j.Slf4j;

import java.time.format.DateTimeFormatter;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class SchoolYearDetailsViewDialog extends DetailsViewDialog {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SchoolYearDto dto;
    private final SchoolYearFacadeServiceApi service;

    public SchoolYearDetailsViewDialog(SchoolYearDto dto,
                                       SchoolYearFacadeServiceApi service) {
        super(I18n.t("school.year.dialog.details.title",
                dto.getName() != null ? dto.getName() : "#" + dto.getId()));
        this.dto = dto;
        this.service = service;
        setWidth("700px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        // Identification
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("school.year.field.name"),
                safeText(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("school.year.field.start"),
                formatDate(dto.getStartDate()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("school.year.field.end"),
                formatDate(dto.getEndDate()));
        content.add(createSection(I18n.t("school.year.dialog.details.section.identification"),
                idGrid));

        // Status
        Div statusGrid = createDetailGrid();
        statusGrid.add(createStatusField(
                VaadinIcon.CHECK_CIRCLE,
                I18n.t("school.year.field.active"),
                buildActiveChip()));
        content.add(createSection(I18n.t("school.year.dialog.details.section.status"),
                statusGrid));

        // Files — read-only, delegated to the shared manager
        content.add(AdditionalFilesManager.from(dto.getAdditionalFiles())
                .title(I18n.t("school.year.field.additional.files"))
                .emptyMessage(I18n.t("school.year.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) ->
                        service.download(dto.getId(), fileId, version))
                .build());

        add(content);
    }

    private Span buildActiveChip() {
        boolean active = IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus());
        String label = active ? I18n.t("school.year.active") : I18n.t("school.year.inactive");
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName(active ? "status-chip--active" : "status-chip--inactive");
        return chip;
    }

    private HorizontalLayout createStatusField(VaadinIcon icon, String label,
                                               Component valueComponent) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("detail-status-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("detail-status-row__icon");

        Span labelSpan = new Span(label);
        labelSpan.addClassName("detail-status-row__label");

        row.add(iconComponent, labelSpan, valueComponent);
        return row;
    }

    private String formatDate(java.time.LocalDate value) {
        return value != null ? value.format(DATE_FORMATTER) : "-";
    }

    private String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }
}