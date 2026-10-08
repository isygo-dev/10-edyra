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
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import lombok.extern.slf4j.Slf4j;

import java.time.format.DateTimeFormatter;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class SchoolYearDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SchoolYearDto dto;
    private final SchoolYearFacadeServiceApi service;

    public SchoolYearDetailsViewDialog(SchoolYearDto dto,
                                       SchoolYearFacadeServiceApi service) {
        super(I18n.t("school.year.dialog.details.title",
                dto.getName() != null ? dto.getName() : "-"));
        this.dto = dto;
        this.service = service;
        setWidth("700px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        // Identification
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("school.year.field.name"),
                safeText(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("school.level.field.code"),
                safeText(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("school.year.field.start"),
                formatDate(dto.getStartDate()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("school.year.field.end"),
                formatDate(dto.getEndDate()));
        addTab(I18n.t("school.year.dialog.details.section.identification"),
                createSection(I18n.t("school.year.dialog.details.section.identification"), idGrid));

        // Status
        Div statusGrid = createDetailGrid();
        statusGrid.add(createStatusField(
                VaadinIcon.CHECK_CIRCLE,
                I18n.t("school.year.field.active"),
                buildActiveChip()));
        addTab(I18n.t("school.year.dialog.details.section.status"),
                createSection(I18n.t("school.year.dialog.details.section.status"), statusGrid));

        Div auditGrid = createDetailGrid();
        addFieldToGrid(auditGrid, VaadinIcon.CALENDAR, "Created At",
                dto.getCreateDate() != null ? dto.getCreateDate().toString() : "-");
        addFieldToGrid(auditGrid, VaadinIcon.USER, "Created By", safeText(dto.getCreatedBy()));
        addFieldToGrid(auditGrid, VaadinIcon.CALENDAR_CLOCK, "Updated At",
                dto.getUpdateDate() != null ? dto.getUpdateDate().toString() : "-");
        addFieldToGrid(auditGrid, VaadinIcon.USER, "Updated By", safeText(dto.getUpdatedBy()));
        addTab("Audit", createSection("Audit", auditGrid));

        // Files — read-only, delegated to the shared manager
        addTab(I18n.t("school.year.field.additional.files"),
                AdditionalFilesManager.from(dto.getAdditionalFiles())
                .title(I18n.t("school.year.field.additional.files"))
                .emptyMessage(I18n.t("school.year.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) ->
                        service.download(dto.getId(), fileId, version))
                .build());
    }

    private Span buildActiveChip() {
        boolean active = IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus());
        String label = active ? I18n.t("school.year.active") : I18n.t("school.year.inactive");
        return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                label, active ? "ACTIVE" : "INACTIVE");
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