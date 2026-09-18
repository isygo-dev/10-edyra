package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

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
import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetAllocationLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class BudgetAllocationDetailsViewDialog extends DetailsViewDialog {

    private final BudgetAllocationDto dto;
    private final BudgetAllocationFacadeServiceApi service;

    public BudgetAllocationDetailsViewDialog(BudgetAllocationDto dto, BudgetAllocationFacadeServiceApi service) {
        super(I18n.t("budget.allocation.dialog.details.title",
                dto.getTargetName() != null ? dto.getTargetName() : "#" + dto.getId()));
        this.dto = dto;
        this.service = service;
        setWidth("720px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        content.add(buildTargetSection());
        content.add(buildAmountsSection());

        if (dto.getAdditionalFiles() != null && !dto.getAdditionalFiles().isEmpty()) {
            content.add(buildFileSection());
        }

        add(content);
    }

    private Component buildTargetSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.TASKS, I18n.t("budget.allocation.field.type"),
                dto.getAllocationType() != null
                        ? I18n.t("budget.allocation.type." + dto.getAllocationType().name())
                        : "-");
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("budget.allocation.field.targetId"),
                dto.getTargetId() != null ? "#" + dto.getTargetId() : "-");
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("budget.allocation.field.targetName"),
                safeText(dto.getTargetName()));
        return createSection(I18n.t("budget.allocation.dialog.details.section.target"), grid);
    }

    private Component buildAmountsSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.WALLET, I18n.t("budget.field.allocated"), formatMoney(dto.getAllocatedAmount()));
        addFieldToGrid(grid, VaadinIcon.RANDOM, I18n.t("budget.field.percentage"),
                dto.getPercentage() != null
                        ? dto.getPercentage().setScale(2, RoundingMode.HALF_UP).toPlainString() + " %"
                        : "-");
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("budget.allocation.field.allocatedAt"),
                formatDate(dto.getAllocatedAt()));
        return createSection(I18n.t("budget.allocation.dialog.details.section.amounts"), grid);
    }

    private VerticalLayout buildFileSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSpacing(true);
        section.setPadding(false);
        section.addClassName("files-section");

        Span title = new Span(I18n.t("budget.allocation.field.additional.files"));
        title.addClassName("files-section__title");

        VerticalLayout list = new VerticalLayout();
        list.setSpacing(false);
        list.setPadding(false);
        list.setWidthFull();
        list.addClassName("files-section__list");

        for (BudgetAllocationLinkedFileDto f : dto.getAdditionalFiles()) {
            list.add(createFileRow(f));
        }
        section.add(title, list);
        return section;
    }

    private HorizontalLayout createFileRow(BudgetAllocationLinkedFileDto fileDto) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");

        Icon icon = LinkedFilesSupport.getFileIcon(fileDto.getMimetype());
        icon.addClassName("file-row__icon");

        Span name = new Span(fileDto.getOriginalFileName());
        name.addClassName("file-row__name");
        name.setTitle(fileDto.getOriginalFileName());

        Span size = new Span(LinkedFilesSupport.formatFileSize(fileDto.getSize()));
        size.addClassName("file-row__size");

        Anchor downloadLink = new Anchor(
                new StreamResource(fileDto.getOriginalFileName(),
                        () -> {
                            ResponseEntity<Resource> response =
                                    service.download(dto.getId(), fileDto.getId(), fileDto.getVersion());
                            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                                try {
                                    return response.getBody().getInputStream();
                                } catch (Exception e) {
                                    throw new RuntimeException(I18n.t("budget.download.failed"));
                                }
                            }
                            throw new RuntimeException(I18n.t("budget.download.failed"));
                        }),
                ""
        );
        Icon downloadIcon = VaadinIcon.DOWNLOAD.create();
        downloadIcon.addClassName("file-row__download-icon");
        downloadLink.add(downloadIcon);
        downloadLink.setTarget("_blank");
        downloadLink.addClassName("file-row__download");
        downloadLink.getElement().setAttribute("title", I18n.t("budget.download.tooltip"));

        row.add(icon, name, size, downloadLink);
        row.expand(name);
        return row;
    }

    private String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    private String formatDate(java.time.LocalDate value) {
        return value != null ? value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-";
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "-";
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString() + " EUR";
    }
}