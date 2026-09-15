package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelLinkedFileDto;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.text.CharacterIterator;
import java.text.StringCharacterIterator;
import java.util.Locale;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class SchoolLevelDetailsViewDialog extends DetailsViewDialog {

    private final SchoolLevelDto dto;
    private final SchoolLevelFacadeServiceApi service;

    public SchoolLevelDetailsViewDialog(SchoolLevelDto dto, SchoolLevelFacadeServiceApi service) {
        super(I18n.t("school.level.dialog.details.title",
                dto.getName() != null ? dto.getName() : "#" + dto.getId()));
        this.dto = dto;
        this.service = service;
        setWidth("760px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    // ------------------------------------------------------------------
    // Content
    // ------------------------------------------------------------------

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        content.add(buildIdentificationSection());
        content.add(buildClassificationSection());
        content.add(buildAgeRangeSection());
        content.add(buildCapacitySection());
        content.add(buildMetadataSection());
        content.add(buildStatusSection());

        if (dto.getAdditionalFiles() != null && !dto.getAdditionalFiles().isEmpty()) {
            content.add(buildFileSection());
        }

        add(content);
    }

    // ------------------------------------------------------------------
    // Sections
    // ------------------------------------------------------------------

    private Component buildIdentificationSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("school.level.field.name"), safeText(dto.getName()));
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("school.level.field.code"), safeText(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.LIST, I18n.t("school.level.field.description"),
                safeText(dto.getDescription()));
        return createSection(I18n.t("school.level.dialog.details.section.identification"), grid);
    }

    private Component buildClassificationSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.SITEMAP, I18n.t("school.level.field.cycle"), translateCycle());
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

        // Colour with a small swatch
        addComponentField(grid, VaadinIcon.PAINTBRUSH,
                I18n.t("school.level.field.colorCode"),
                buildColorValue());

        // Icon preview + name
        addComponentField(grid, VaadinIcon.STAR,
                I18n.t("school.level.field.icon"),
                buildIconValue());

        return createSection(I18n.t("school.level.dialog.details.section.metadata"), grid);
    }

    private Component buildStatusSection() {
        Div grid = createDetailGrid();
        grid.add(createStatusField(VaadinIcon.CHECK_CIRCLE,
                I18n.t("school.level.field.active"), buildActiveChip()));
        return createSection(I18n.t("school.level.dialog.details.section.status"), grid);
    }

    private VerticalLayout buildFileSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSpacing(true);
        section.setPadding(false);
        section.addClassName("files-section");

        Span sectionTitle = new Span(I18n.t("school.level.field.additional.files"));
        sectionTitle.addClassName("files-section__title");

        VerticalLayout fileListLayout = new VerticalLayout();
        fileListLayout.setSpacing(false);
        fileListLayout.setPadding(false);
        fileListLayout.setWidthFull();
        fileListLayout.addClassName("files-section__list");

        for (SchoolLevelLinkedFileDto fileDto : dto.getAdditionalFiles()) {
            fileListLayout.add(createFileRow(fileDto));
        }

        section.add(sectionTitle, fileListLayout);
        return section;
    }

    // ------------------------------------------------------------------
    // Value builders (composite components for colour and icon)
    // ------------------------------------------------------------------

    private Component buildColorValue() {
        String colour = dto.getColorCode();
        if (colour == null || colour.isBlank()) {
            return new Span("-");
        }
        Span swatch = new Span();
        swatch.addClassName("detail-color-swatch");
        swatch.getStyle().set("background-color", colour);   // inline because the value is dynamic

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
        if (iconName == null || iconName.isBlank()) {
            return new Span("-");
        }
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

    // ------------------------------------------------------------------
    // Small helpers
    // ------------------------------------------------------------------

    private Span buildActiveChip() {
        boolean active = Boolean.TRUE.equals(dto.getActive());
        String label = active ? I18n.t("school.level.active") : I18n.t("school.level.inactive");
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName(active ? "status-chip--active" : "status-chip--inactive");
        return chip;
    }

    private HorizontalLayout createStatusField(VaadinIcon icon, String label, Component valueComponent) {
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

    /**
     * Adds a row to the grid whose value is a component (used for colour and icon).
     * Mirrors the structure of {@code addFieldToGrid}.
     */
    private void addComponentField(Div grid, VaadinIcon icon, String label, Component valueComponent) {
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

    // ------------------------------------------------------------------
    // File row
    // ------------------------------------------------------------------

    private HorizontalLayout createFileRow(SchoolLevelLinkedFileDto fileDto) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");

        Icon fileIcon = getFileIcon(fileDto.getMimetype());
        fileIcon.addClassName("file-row__icon");

        Span fileName = new Span(fileDto.getOriginalFileName());
        fileName.addClassName("file-row__name");
        fileName.setTitle(fileDto.getOriginalFileName());

        Span fileSize = new Span(formatFileSize(fileDto.getSize()));
        fileSize.addClassName("file-row__size");

        Anchor downloadLink = new Anchor(
                new StreamResource(fileDto.getOriginalFileName(),
                        () -> {
                            ResponseEntity<Resource> response =
                                    service.download(dto.getId(), fileDto.getId(), fileDto.getVersion());
                            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                                try {
                                    return response.getBody().getInputStream();
                                } catch (Exception e) {
                                    log.error("Error downloading file", e);
                                    throw new RuntimeException(I18n.t("school.level.download.failed"));
                                }
                            }
                            throw new RuntimeException(I18n.t("school.level.download.failed"));
                        }),
                ""
        );
        Icon downloadIcon = VaadinIcon.DOWNLOAD.create();
        downloadIcon.addClassName("file-row__download-icon");
        downloadLink.add(downloadIcon);
        downloadLink.setTarget("_blank");
        downloadLink.addClassName("file-row__download");
        downloadLink.getElement().setAttribute("title", I18n.t("school.level.download.tooltip"));

        row.add(fileIcon, fileName, fileSize, downloadLink);
        row.expand(fileName);
        return row;
    }

    private Icon getFileIcon(String mimetype) {
        if (mimetype == null) return VaadinIcon.FILE.create();
        if (mimetype.startsWith("image/")) return VaadinIcon.PICTURE.create();
        if (mimetype.equals("application/pdf")) return VaadinIcon.FILE_O.create();
        if (mimetype.contains("word") || mimetype.contains("document")) return VaadinIcon.FILE_TEXT.create();
        if (mimetype.contains("excel") || mimetype.contains("spreadsheet")) return VaadinIcon.TABLE.create();
        return VaadinIcon.FILE.create();
    }

    private String formatFileSize(Long size) {
        if (size == null || size <= 0) return "0 B";
        long bytes = size;
        double absBytes = Math.abs(bytes);
        if (absBytes < 1024) return bytes + " B";
        long value = (long) absBytes;
        CharacterIterator ci = new StringCharacterIterator("KMGTPE");
        for (int i = 0; i < 6; i++) {
            value /= 1024;
            if (value < 1024) {
                return String.format(Locale.US, "%.1f %cB",
                        (i == 0 ? (bytes / 1024.0) : (bytes / Math.pow(1024, i + 1))), ci.current());
            }
            ci.next();
        }
        return String.format(Locale.US, "%.1f EB", bytes / Math.pow(1024, 7));
    }

    // ------------------------------------------------------------------
    // Field helpers
    // ------------------------------------------------------------------

    private String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    /**
     * Cycle display: translated label + age range, e.g. "Collège (11–15)".
     */
    private String translateCycle() {
        IEnumSchoolCycle.Types cycle = dto.getCycle();
        if (cycle == null) return "-";
        String cycleKey = "school.cycle." + cycle.name().toLowerCase(Locale.ROOT);
        return I18n.t(cycleKey) + " (" + cycle.ageRange() + ")";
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