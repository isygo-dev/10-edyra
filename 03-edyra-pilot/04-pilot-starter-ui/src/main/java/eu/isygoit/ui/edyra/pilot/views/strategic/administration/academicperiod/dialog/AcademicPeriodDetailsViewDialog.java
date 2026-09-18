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
import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodLinkedFileDto;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.time.format.DateTimeFormatter;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class AcademicPeriodDetailsViewDialog extends DetailsViewDialog {

    private final AcademicPeriodDto dto;
    private final AcademicPeriodFacadeServiceApi service;

    public AcademicPeriodDetailsViewDialog(AcademicPeriodDto dto,
                                           AcademicPeriodFacadeServiceApi service) {
        super(I18n.t("period.dialog.details.title",
                dto != null && dto.getName() != null ? dto.getName()
                        : (dto != null ? "#" + dto.getId() : "-")));
        this.service = service;
        this.dto = reloadFullIfNeeded(dto, service);
        setWidth("760px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    /**
     * The list endpoint returns min DTOs without {@code additionalFiles}. If the
     * DTO we received has no files, re-fetch the full DTO by id so the file
     * section can be rendered. Falls back to the original DTO on any error.
     */
    private static AcademicPeriodDto reloadFullIfNeeded(AcademicPeriodDto dto,
                                                        AcademicPeriodFacadeServiceApi service) {
        if (dto == null || dto.getId() == null || service == null) return dto;
        if (dto.getAdditionalFiles() != null && !dto.getAdditionalFiles().isEmpty()) {
            return dto;
        }
        try {
            var response = service.findById(dto.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception ex) {
            log.warn("Failed to reload full academic period {}", dto.getId(), ex);
        }
        return dto;
    }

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

        Icon fileIcon = LinkedFilesSupport.getFileIcon(fileDto.getMimetype());
        fileIcon.addClassName("file-row__icon");

        Span fileName = new Span(fileDto.getOriginalFileName());
        fileName.addClassName("file-row__name");
        fileName.setTitle(fileDto.getOriginalFileName());

        Span fileSize = new Span(LinkedFilesSupport.formatFileSize(fileDto.getSize()));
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