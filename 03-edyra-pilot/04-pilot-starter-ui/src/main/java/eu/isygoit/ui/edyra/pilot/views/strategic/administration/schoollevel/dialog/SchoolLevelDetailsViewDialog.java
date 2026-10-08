package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import lombok.extern.slf4j.Slf4j;

import java.util.Locale;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class SchoolLevelDetailsViewDialog extends PilotDetailsDialog {

    private final SchoolLevelDto dto;
    private final SchoolLevelFacadeServiceApi service;

    public SchoolLevelDetailsViewDialog(SchoolLevelDto dto,
                                        SchoolLevelFacadeServiceApi service) {
        super(I18n.t("school.level.dialog.details.title",
                dto.getName() != null ? dto.getName() : "-"));
        this.dto = dto;
        this.service = service;
        setWidth("760px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    /* ==================================================================
     * Content
     * ================================================================== */

    private void buildContent() {
        addTab(I18n.t("school.level.dialog.details.section.identification"), buildIdentificationSection());
        addTab(I18n.t("school.level.dialog.details.section.classification"), buildClassificationSection());
        addTab(I18n.t("school.level.dialog.details.section.ageRange"), buildAgeRangeSection());
        addTab(I18n.t("school.level.dialog.details.section.capacity"), buildCapacitySection());
        addTab(I18n.t("school.level.dialog.details.section.metadata"), buildMetadataSection());
        addTab(I18n.t("school.level.dialog.details.section.status"), buildStatusSection());
        addTab("Audit", buildAuditSection());
        addTab(I18n.t("school.level.field.additional.files"), buildFileSection());
    }

    private Component buildIdentificationSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("school.level.field.name"),
                safeText(dto.getName()));
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("school.level.field.code"),
                safeText(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.LIST, I18n.t("school.level.field.description"),
                safeText(dto.getDescription()));
        return createSection(I18n.t("school.level.dialog.details.section.identification"), grid);
    }

    private Component buildClassificationSection() {
        Div grid = createDetailGrid();
        IEnumSchoolCycle.Types cycle = dto.getCycle();
        HorizontalLayout cycleValue = new HorizontalLayout(
                cycle == null
                        ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN")
                        : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(cycle, "school.cycle"),
                new Span(cycle == null ? "" : "(" + cycle.ageRange() + ")"));
        cycleValue.setAlignItems(FlexComponent.Alignment.CENTER);
        cycleValue.setSpacing(true);
        addComponentField(grid, VaadinIcon.SITEMAP, I18n.t("school.level.field.cycle"), cycleValue);
        addFieldToGrid(grid, VaadinIcon.SORT, I18n.t("school.level.field.order"),
                dto.getOrderIndex() != null ? String.valueOf(dto.getOrderIndex()) : "-");
        return createSection(I18n.t("school.level.dialog.details.section.classification"), grid);
    }

    private Component buildAgeRangeSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("school.level.field.minAge"),
                dto.getMinAge() != null ? String.valueOf(dto.getMinAge()) : "-");
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("school.level.field.maxAge"),
                dto.getMaxAge() != null ? String.valueOf(dto.getMaxAge()) : "-");
        addFieldToGrid(grid, VaadinIcon.BOOKMARK, I18n.t("school.level.field.startGrade"),
                safeText(dto.getStartGrade()));
        addFieldToGrid(grid, VaadinIcon.BOOKMARK, I18n.t("school.level.field.endGrade"),
                safeText(dto.getEndGrade()));
        return createSection(I18n.t("school.level.dialog.details.section.ageRange"), grid);
    }

    private Component buildCapacitySection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.GROUP, I18n.t("school.level.field.capacity"),
                dto.getCapacity() != null ? String.valueOf(dto.getCapacity()) : "-");
        return createSection(I18n.t("school.level.dialog.details.section.capacity"), grid);
    }

    private Component buildMetadataSection() {
        Div grid = createDetailGrid();
        addComponentField(grid, VaadinIcon.PAINTBRUSH,
                I18n.t("school.level.field.colorCode"), buildColorValue());
        addComponentField(grid, VaadinIcon.STAR,
                I18n.t("school.level.field.icon"), buildIconValue());
        return createSection(I18n.t("school.level.dialog.details.section.metadata"), grid);
    }

    private Component buildStatusSection() {
        Div grid = createDetailGrid();
        grid.add(createStatusField(VaadinIcon.CHECK_CIRCLE,
                I18n.t("school.level.field.active"), buildActiveChip()));
        return createSection(I18n.t("school.level.dialog.details.section.status"), grid);
    }

    private Component buildAuditSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CALENDAR, "Created At",
                dto.getCreateDate() != null ? dto.getCreateDate().toString() : "-");
        addFieldToGrid(grid, VaadinIcon.USER, "Created By", safeText(dto.getCreatedBy()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, "Updated At",
                dto.getUpdateDate() != null ? dto.getUpdateDate().toString() : "-");
        addFieldToGrid(grid, VaadinIcon.USER, "Updated By", safeText(dto.getUpdatedBy()));
        return createSection("Audit", grid);
    }

    /* ==================================================================
     * Additional files — delegated to AdditionalFilesManager (read-only)
     * ================================================================== */

    private Component buildFileSection() {
        return AdditionalFilesManager.from(dto.getAdditionalFiles())
                .title(I18n.t("school.level.field.additional.files"))
                .emptyMessage(I18n.t("school.level.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) ->
                        service.download(dto.getId(), fileId, version))
                .build();
    }

    /* ==================================================================
     * Composite value builders
     * ================================================================== */

    private Component buildColorValue() {
        String colour = dto.getColorCode();
        if (colour == null || colour.isBlank()) return new Span("-");

        Span swatch = new Span();
        swatch.addClassName("detail-color-swatch");
        swatch.getElement().setAttribute("data-color", colour);

        Span text = new Span(colour);
        text.addClassName("detail-color-value");

        HorizontalLayout row = new HorizontalLayout(swatch, text);
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("detail-color-row");
        return row;
    }

    private Component buildIconValue() {
        String iconName = dto.getIcon();
        if (iconName == null || iconName.isBlank()) return new Span("-");

        VaadinIcon icon = iconFromName(iconName);
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("detail-icon-row");

        if (icon != null) {
            Icon preview = icon.create();
            preview.addClassName("detail-icon-preview");
            row.add(preview);
        }
        Span label = new Span(iconName.toLowerCase(Locale.ROOT).replace('_', ' '));
        label.addClassName("detail-icon-label");
        row.add(label);
        return row;
    }

    /* ==================================================================
     * Chips and helpers
     * ================================================================== */

    private Span buildActiveChip() {
        boolean active = IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus());
        String label = active ? I18n.t("school.level.active") : I18n.t("school.level.inactive");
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

    private void addComponentField(Div grid, VaadinIcon icon, String label,
                                   Component valueComponent) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("detail-field-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("detail-field-row__icon");

        Span labelSpan = new Span(label);
        labelSpan.addClassName("detail-field-row__label");

        VerticalLayout valueWrapper = new VerticalLayout(valueComponent);
        valueWrapper.setPadding(false);
        valueWrapper.setSpacing(false);
        valueWrapper.setWidthFull();
        valueWrapper.addClassName("detail-field-row__value");

        row.add(iconComponent, labelSpan, valueWrapper);
        row.expand(valueWrapper);
        grid.add(row);
    }

    private String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    private VaadinIcon iconFromName(String name) {
        if (name == null || name.isBlank()) return null;
        try {
            return VaadinIcon.valueOf(name);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}