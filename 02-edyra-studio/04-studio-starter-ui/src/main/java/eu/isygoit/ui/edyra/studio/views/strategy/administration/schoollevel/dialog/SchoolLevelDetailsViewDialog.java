package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoollevel.dialog;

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
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.util.Locale;

/**
 * Read-only view of a {@link SchoolLevelDto}: every DTO field except {@code id}
 * (never displayed) is shown, grouped in tabs. {@code code} is read-only.
 */
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class SchoolLevelDetailsViewDialog extends StudioDetailsDialog {

    private final SchoolLevelDto dto;
    private final SchoolLevelFacadeServiceApi service;

    public SchoolLevelDetailsViewDialog(SchoolLevelDto dto,
                                        SchoolLevelFacadeServiceApi service) {
        super(I18n.t("school.level.dialog.details.title",
                dto.getName() != null ? dto.getName() : "-"));
        this.dto = dto;
        this.service = service;
        applyWidth(StudioDialogLayout.WIDTH_L);
        buildContent();
    }

    /* ══════════════════════════════════════════════════════════════
     * Content
     * ══════════════════════════════════════════════════════════════ */

    private static VaadinIcon iconFromName(String name) {
        if (name == null || name.isBlank()) return null;
        try {
            return VaadinIcon.valueOf(name);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private void buildContent() {
        addTab(I18n.t("school.level.dialog.details.section.identification"), buildIdentificationSection());
        addTab(I18n.t("school.level.dialog.details.section.classification"), buildClassificationSection());
        addTab(I18n.t("school.level.dialog.details.section.ageRange"), buildAgeRangeSection());
        addTab(I18n.t("school.level.dialog.details.section.capacity"), buildCapacitySection());
        addTab(I18n.t("school.level.dialog.details.section.metadata"), buildMetadataSection());
        addTab(I18n.t("school.level.dialog.details.section.status"), buildStatusSection());
        addTab(I18n.t("common.details.section.files"), buildFileSection());
        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    private Component buildIdentificationSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("school.level.field.name"), dash(dto.getName()));
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("school.level.field.code"), dash(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.LIST, I18n.t("school.level.field.description"),
                dash(dto.getDescription()));
        return createSection(I18n.t("school.level.dialog.details.section.identification"), grid);
    }

    private Component buildClassificationSection() {
        Div grid = createDetailGrid();
        IEnumSchoolCycle.Types cycle = dto.getCycle();
        HorizontalLayout cycleValue = new HorizontalLayout(
                cycle == null
                        ? StudioEnumTag.ofLabel("-", "UNKNOWN")
                        : StudioEnumTag.of(cycle, "school.cycle"),
                new Span(cycle == null ? "" : "(" + cycle.ageRange() + ")"));
        cycleValue.setAlignItems(FlexComponent.Alignment.CENTER);
        cycleValue.setSpacing(true);
        StudioEnumTag.addTagDetailField(grid, VaadinIcon.SITEMAP, I18n.t("school.level.field.cycle"), cycleValue);
        addFieldToGrid(grid, VaadinIcon.SORT, I18n.t("school.level.field.order"), dash(dto.getOrderIndex()));
        return createSection(I18n.t("school.level.dialog.details.section.classification"), grid);
    }

    private Component buildAgeRangeSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("school.level.field.minAge"), dash(dto.getMinAge()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("school.level.field.maxAge"), dash(dto.getMaxAge()));
        addFieldToGrid(grid, VaadinIcon.BOOKMARK, I18n.t("school.level.field.startGrade"),
                dash(dto.getStartGrade()));
        addFieldToGrid(grid, VaadinIcon.BOOKMARK, I18n.t("school.level.field.endGrade"),
                dash(dto.getEndGrade()));
        return createSection(I18n.t("school.level.dialog.details.section.ageRange"), grid);
    }

    private Component buildCapacitySection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.GROUP, I18n.t("school.level.field.capacity"), dash(dto.getCapacity()));
        return createSection(I18n.t("school.level.dialog.details.section.capacity"), grid);
    }

    private Component buildMetadataSection() {
        Div grid = createDetailGrid();
        StudioEnumTag.addTagDetailField(grid, VaadinIcon.PAINTBRUSH,
                I18n.t("school.level.field.colorCode"), buildColorValue());
        StudioEnumTag.addTagDetailField(grid, VaadinIcon.STAR,
                I18n.t("school.level.field.icon"), buildIconValue());
        return createSection(I18n.t("school.level.dialog.details.section.metadata"), grid);
    }

    private Component buildStatusSection() {
        boolean active = IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus());
        Div grid = createDetailGrid();
        StudioEnumTag.addTagDetailField(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("school.level.field.active"),
                StudioEnumTag.ofLabel(
                        active ? I18n.t("school.level.active") : I18n.t("school.level.inactive"),
                        active ? "ACTIVE" : "INACTIVE"));
        return createSection(I18n.t("school.level.dialog.details.section.status"), grid);
    }

    /* ══════════════════════════════════════════════════════════════
     * Composite value builders
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Additional files: download only, no upload, no delete.
     */
    private Component buildFileSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("school.level.field.additional.files"), VaadinIcon.FILE);

        AdditionalFilesManager<?> manager = AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("school.level.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();

        section.add(manager);
        return section;
    }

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
}
