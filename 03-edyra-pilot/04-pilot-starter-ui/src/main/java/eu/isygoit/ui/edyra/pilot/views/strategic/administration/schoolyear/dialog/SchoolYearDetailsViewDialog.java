package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.SchoolYearUnifiedService;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
public class SchoolYearDetailsViewDialog extends DetailsViewDialog {

    private final SchoolYearDto dto;
    private final SchoolYearUnifiedService service;

    public SchoolYearDetailsViewDialog(SchoolYearDto dto, SchoolYearUnifiedService service) {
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

        // Basic info section
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("school.year.field.id"), String.valueOf(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("school.year.field.name"), safeText(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("school.year.field.start"), formatDate(dto.getStartDate()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("school.year.field.end"), formatDate(dto.getEndDate()));
        addFieldToGrid(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("school.year.field.active"),
                Boolean.TRUE.equals(dto.getActive()) ? I18n.t("common.yes") : I18n.t("common.no"));
        content.add(createSection(I18n.t("school.year.dialog.details.section.identification"), idGrid));

        // Files section
        if (dto.getAdditionalFiles() != null && !dto.getAdditionalFiles().isEmpty()) {
            Div filesGrid = createDetailGrid();
            filesGrid.addClassName("files-grid");

            Span sectionTitle = new Span(I18n.t("school.year.field.additional.files"));
            sectionTitle.addClassName("font-bold");

            for (SchoolYearLinkedFileDto fileDto : dto.getAdditionalFiles()) {
                HorizontalLayout row = new HorizontalLayout();
                row.setAlignItems(FlexComponent.Alignment.CENTER);
                row.setSpacing(true);

                Span fileName = new Span(fileDto.getOriginalFileName());
                fileName.getStyle().set("flex", "1");

                // Download link
                Anchor downloadLink = new Anchor(
                        new StreamResource(fileDto.getOriginalFileName(),
                                () -> {
                                    ResponseEntity<Resource> response = service.download(dto.getId(), fileDto.getId(), fileDto.getVersion());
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
                downloadLink.add(VaadinIcon.DOWNLOAD.create());
                downloadLink.setTarget("_blank");

                row.add(fileName, downloadLink);
                filesGrid.add(row);
            }
            content.add(createSection(I18n.t("school.year.field.additional.files"), filesGrid));
        }

        add(content);
    }

    private String formatDate(java.time.LocalDate value) {
        return value != null ? value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-";
    }

    private String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }
}