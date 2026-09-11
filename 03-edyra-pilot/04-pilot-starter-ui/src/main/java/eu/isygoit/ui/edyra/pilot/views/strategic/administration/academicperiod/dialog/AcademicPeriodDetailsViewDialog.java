package eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog;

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
import eu.isygoit.api.AcademicPeriodUnifiedService;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodLinkedFileDto;
import eu.isygoit.enums.IEnumAcademicPeriodType;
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
public class AcademicPeriodDetailsViewDialog extends DetailsViewDialog {

    private final AcademicPeriodDto dto;
    private final AcademicPeriodUnifiedService service;

    public AcademicPeriodDetailsViewDialog(AcademicPeriodDto dto,
                                           AcademicPeriodUnifiedService service) {
        super(I18n.t("period.dialog.details.title",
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
        content.add(buildScheduleSection());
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
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("period.field.name"), safeText(dto.getName()));
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("period.field.code"), safeText(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.TASKS, I18n.t("period.field.type"), translateType());
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("period.field.schoolYear"), safeText(dto.getSchoolYear()));
        return createSection(I18n.t("period.dialog.details.section.identification"), grid);
    }

    private Component buildScheduleSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("period.field.start"), formatDate(dto.getStartDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("period.field.end"), formatDate(dto.getEndDate()));
        return createSection(I18n.t("period.dialog.details.section.schedule"), grid);
    }

    private Component buildStatusSection() {
        Div grid = createDetailGrid();
        grid.add(createStatusField(VaadinIcon.CHECK_CIRCLE,
                I18n.t("period.field.active"), buildActiveChip()));
        return createSection(I18n.t("period.dialog.details.section.status"), grid);
    }

    private VerticalLayout buildFileSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSpacing(true);
        section.setPadding(false);
        section.addClassName("files-section");

        Span sectionTitle = new Span(I18n.t("period.field.additional.files"));
        sectionTitle.addClassName("files-section__title");

        VerticalLayout fileListLayout = new VerticalLayout();
        fileListLayout.setSpacing(false);
        fileListLayout.setPadding(false);
        fileListLayout.setWidthFull();
        fileListLayout.addClassName("files-section__list");

        for (AcademicPeriodLinkedFileDto fileDto : dto.getAdditionalFiles()) {
            fileListLayout.add(createFileRow(fileDto));
        }

        section.add(sectionTitle, fileListLayout);
        return section;
    }

    // ------------------------------------------------------------------
    // Reusable bits
    // ------------------------------------------------------------------

    private Span buildActiveChip() {
        boolean active = Boolean.TRUE.equals(dto.getActive());
        String label = active ? I18n.t("common.active") : I18n.t("common.inactive");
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

    private HorizontalLayout createFileRow(AcademicPeriodLinkedFileDto fileDto) {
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
                                    throw new RuntimeException(I18n.t("period.download.failed"));
                                }
                            }
                            throw new RuntimeException(I18n.t("period.download.failed"));
                        }),
                ""
        );
        Icon downloadIcon = VaadinIcon.DOWNLOAD.create();
        downloadIcon.addClassName("file-row__download-icon");
        downloadLink.add(downloadIcon);
        downloadLink.setTarget("_blank");
        downloadLink.addClassName("file-row__download");
        downloadLink.getElement().setAttribute("title", I18n.t("period.download.tooltip"));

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

    private String formatDate(java.time.LocalDate value) {
        return value != null ? value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-";
    }

    private String translateType() {
        IEnumAcademicPeriodType.Types type = dto.getType();
        if (type == null) return "-";
        return I18n.t("academic.period.type." + type.name().toLowerCase());
    }
}