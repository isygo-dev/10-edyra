package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog;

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
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.text.CharacterIterator;
import java.text.StringCharacterIterator;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class SchoolYearDetailsViewDialog extends DetailsViewDialog {

    private final SchoolYearDto dto;
    private final SchoolYearFacadeServiceApi service;

    public SchoolYearDetailsViewDialog(SchoolYearDto dto, SchoolYearFacadeServiceApi service) {
        super(I18n.t("school.year.dialog.details.title", dto.getName() != null ? dto.getName() : "#" + dto.getId()));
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

        // ------------------------------------------------------------------
        // Basic info section (ID removed)
        // ------------------------------------------------------------------
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("school.year.field.name"), safeText(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("school.year.field.start"), formatDate(dto.getStartDate()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("school.year.field.end"), formatDate(dto.getEndDate()));
        content.add(createSection(I18n.t("school.year.dialog.details.section.identification"), idGrid));

        // ------------------------------------------------------------------
        // Status section – chip/tag
        // ------------------------------------------------------------------
        Div statusGrid = createDetailGrid();
        statusGrid.add(createStatusField(
                VaadinIcon.CHECK_CIRCLE,
                I18n.t("school.year.field.active"),
                buildActiveChip()
        ));
        content.add(createSection(I18n.t("school.year.dialog.details.section.status"), statusGrid));

        // ------------------------------------------------------------------
        // Files section – aligned with Create / Update dialogs
        // ------------------------------------------------------------------
        if (dto.getAdditionalFiles() != null && !dto.getAdditionalFiles().isEmpty()) {
            content.add(buildFileSection());
        }

        add(content);
    }

    // ------------------------------------------------------------------
    // Files section
    // ------------------------------------------------------------------

    private VerticalLayout buildFileSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSpacing(true);
        section.setPadding(false);

        Span sectionTitle = new Span(I18n.t("school.year.field.additional.files"));
        sectionTitle.addClassName("font-bold");

        VerticalLayout fileListLayout = new VerticalLayout();
        fileListLayout.setSpacing(false);
        fileListLayout.setPadding(false);
        fileListLayout.setWidthFull();
        fileListLayout.addClassName("files-section__list");

        for (SchoolYearLinkedFileDto fileDto : dto.getAdditionalFiles()) {
            fileListLayout.add(createFileRow(fileDto));
        }

        section.add(sectionTitle, fileListLayout);
        return section;
    }

    // ------------------------------------------------------------------
    // Status chip
    // ------------------------------------------------------------------

    private Span buildActiveChip() {
        boolean active = Boolean.TRUE.equals(dto.getActive());
        String label = active
                ? I18n.t("school.year.active")
                : I18n.t("school.year.inactive");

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

    // ------------------------------------------------------------------
    // File row
    // ------------------------------------------------------------------

    private HorizontalLayout createFileRow(SchoolYearLinkedFileDto fileDto) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");

        // File icon
        Icon fileIcon = getFileIcon(fileDto.getMimetype());
        fileIcon.addClassName("file-row__icon");

        // File name
        Span fileName = new Span(fileDto.getOriginalFileName());
        fileName.addClassName("file-row__name");
        fileName.setTitle(fileDto.getOriginalFileName());

        // File size
        Span fileSize = new Span(formatFileSize(fileDto.getSize()));
        fileSize.addClassName("file-row__size");

        // Download link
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
                                    throw new RuntimeException(I18n.t("school.year.download.failed"));
                                }
                            } else {
                                throw new RuntimeException(I18n.t("school.year.download.failed"));
                            }
                        }),
                ""
        );
        Icon downloadIcon = VaadinIcon.DOWNLOAD.create();
        downloadIcon.addClassName("file-row__download-icon");
        downloadLink.add(downloadIcon);
        downloadLink.setTarget("_blank");
        downloadLink.addClassName("file-row__download");
        downloadLink.getElement().setAttribute("title", I18n.t("school.year.download.tooltip"));

        row.add(fileIcon, fileName, fileSize, downloadLink);
        row.expand(fileName);
        return row;
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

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

    private String formatDate(java.time.LocalDate value) {
        return value != null ? value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-";
    }

    private String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }
}