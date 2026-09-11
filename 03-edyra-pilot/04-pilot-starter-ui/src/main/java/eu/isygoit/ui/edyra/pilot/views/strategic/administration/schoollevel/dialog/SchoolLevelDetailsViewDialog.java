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
import eu.isygoit.api.SchoolLevelUnifiedService;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelLinkedFileDto;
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
    private final SchoolLevelUnifiedService service;

    public SchoolLevelDetailsViewDialog(SchoolLevelDto dto, SchoolLevelUnifiedService service) {
        super(I18n.t("school.level.dialog.details.title", dto.getName() != null ? dto.getName() : "#" + dto.getId()));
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
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("school.level.field.name"), safeText(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("school.level.field.code"), safeText(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.LIST, I18n.t("school.level.field.cycle"),
                dto.getCycle() != null ? dto.getCycle().name() : "-");
        addFieldToGrid(idGrid, VaadinIcon.SORT, I18n.t("school.level.field.order"),
                dto.getOrderIndex() != null ? String.valueOf(dto.getOrderIndex()) : "-");
        content.add(createSection(I18n.t("school.level.dialog.details.section.identification"), idGrid));

        // Age / grade
        Div gradeGrid = createDetailGrid();
        addFieldToGrid(gradeGrid, VaadinIcon.USER, I18n.t("school.level.field.minAge"),
                dto.getMinAge() != null ? String.valueOf(dto.getMinAge()) : "-");
        addFieldToGrid(gradeGrid, VaadinIcon.USER, I18n.t("school.level.field.maxAge"),
                dto.getMaxAge() != null ? String.valueOf(dto.getMaxAge()) : "-");
        addFieldToGrid(gradeGrid, VaadinIcon.BOOKMARK, I18n.t("school.level.field.startGrade"), safeText(dto.getStartGrade()));
        addFieldToGrid(gradeGrid, VaadinIcon.BOOKMARK, I18n.t("school.level.field.endGrade"), safeText(dto.getEndGrade()));
        content.add(createSection(I18n.t("school.level.dialog.details.section.ageRange"), gradeGrid));

        // Capacity / metadata
        Div metaGrid = createDetailGrid();
        addFieldToGrid(metaGrid, VaadinIcon.GROUP, I18n.t("school.level.field.capacity"),
                dto.getCapacity() != null ? String.valueOf(dto.getCapacity()) : "-");
        addFieldToGrid(metaGrid, VaadinIcon.PAINTBRUSH, I18n.t("school.level.field.colorCode"), safeText(dto.getColorCode()));
        addFieldToGrid(metaGrid, VaadinIcon.STAR, I18n.t("school.level.field.icon"), safeText(dto.getIcon()));
        content.add(createSection(I18n.t("school.level.dialog.details.section.metadata"), metaGrid));

        // Status
        Div statusGrid = createDetailGrid();
        statusGrid.add(createStatusField(VaadinIcon.CHECK_CIRCLE,
                I18n.t("school.level.field.active"), buildActiveChip()));
        content.add(createSection(I18n.t("school.level.dialog.details.section.status"), statusGrid));

        // Files
        if (dto.getAdditionalFiles() != null && !dto.getAdditionalFiles().isEmpty()) {
            content.add(buildFileSection());
        }

        add(content);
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
                                try { return response.getBody().getInputStream(); }
                                catch (Exception e) {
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

    private String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }
}