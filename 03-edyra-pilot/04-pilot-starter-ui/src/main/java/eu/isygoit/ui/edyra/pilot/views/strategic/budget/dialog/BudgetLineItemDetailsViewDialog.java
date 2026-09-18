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
import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.dto.data.BudgetLineLinkedFileDto;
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
public class BudgetLineItemDetailsViewDialog extends DetailsViewDialog {

    private final BudgetLineItemDto dto;
    private final BudgetLineFacadeServiceApi service;

    public BudgetLineItemDetailsViewDialog(BudgetLineItemDto dto, BudgetLineFacadeServiceApi service) {
        super(I18n.t("budget.line.dialog.details.title",
                dto.getName() != null ? dto.getName() : "#" + dto.getId()));
        this.dto = dto;
        this.service = service;
        setWidth("760px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        content.add(buildIdentificationSection());
        content.add(buildFinancialSection());
        content.add(buildLifecycleSection());
        content.add(buildAssignmentSection());

        if (dto.getNotes() != null && !dto.getNotes().isBlank()) {
            Div notesGrid = createDetailGrid();
            addFieldToGrid(notesGrid, VaadinIcon.COMMENT, I18n.t("budget.line.field.notes"), dto.getNotes());
            content.add(createSection(I18n.t("budget.line.dialog.details.section.notes"), notesGrid));
        }

        if (dto.getAdditionalFiles() != null && !dto.getAdditionalFiles().isEmpty()) {
            content.add(buildFileSection());
        }

        add(content);
    }

    private Component buildIdentificationSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("budget.line.field.name"), safeText(dto.getName()));
        addFieldToGrid(grid, VaadinIcon.TASKS, I18n.t("budget.line.field.type"),
                dto.getType() != null ? I18n.t("budget.line.type." + dto.getType().name()) : "-");
        addFieldToGrid(grid, VaadinIcon.FOLDER, I18n.t("budget.line.field.category"),
                dto.getCategory() != null ? I18n.t("budget.lineCategory." + dto.getCategory().name()) : "-");
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("budget.line.field.position"),
                dto.getPosition() != null ? String.valueOf(dto.getPosition()) : "-");
        return createSection(I18n.t("budget.line.dialog.details.section.identification"), grid);
    }

    private Component buildFinancialSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.WALLET, I18n.t("budget.field.planned"), formatMoney(dto.getPlannedAmount()));
        addFieldToGrid(grid, VaadinIcon.MONEY, I18n.t("budget.field.actual"), formatMoney(dto.getActualAmount()));
        BigDecimal p = dto.getPlannedAmount() != null ? dto.getPlannedAmount() : BigDecimal.ZERO;
        BigDecimal a = dto.getActualAmount() != null ? dto.getActualAmount() : BigDecimal.ZERO;
        addFieldToGrid(grid, VaadinIcon.CHART_LINE, I18n.t("budget.field.variance"), formatMoney(p.subtract(a)));
        addFieldToGrid(grid, VaadinIcon.COINS, I18n.t("budget.field.currency"), safeText(dto.getCurrency()));
        return createSection(I18n.t("budget.line.dialog.details.section.financial"), grid);
    }

    private Component buildLifecycleSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("budget.line.field.dueDate"), formatDate(dto.getDueDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("budget.line.field.incurredDate"),
                formatDate(dto.getIncurredDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("budget.line.field.paymentDate"),
                formatDate(dto.getPaymentDate()));
        return createSection(I18n.t("budget.line.dialog.details.section.lifecycle"), grid);
    }

    private Component buildAssignmentSection() {
        Div grid = createDetailGrid();
        if (dto.getAssignedToId() != null) {
            addFieldToGrid(grid, VaadinIcon.USER, I18n.t("budget.line.field.assignedTo"),
                    "#" + dto.getAssignedToId());
        }
        if (dto.getResourceId() != null) {
            addFieldToGrid(grid, VaadinIcon.CUBE, I18n.t("budget.line.field.resource"),
                    "#" + dto.getResourceId());
        }
        return createSection(I18n.t("budget.line.dialog.details.section.assignment"), grid);
    }

    private VerticalLayout buildFileSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSpacing(true);
        section.setPadding(false);
        section.addClassName("files-section");

        Span title = new Span(I18n.t("budget.line.field.additional.files"));
        title.addClassName("files-section__title");

        VerticalLayout list = new VerticalLayout();
        list.setSpacing(false);
        list.setPadding(false);
        list.setWidthFull();
        list.addClassName("files-section__list");

        for (BudgetLineLinkedFileDto f : dto.getAdditionalFiles()) {
            list.add(createFileRow(f));
        }
        section.add(title, list);
        return section;
    }

    private HorizontalLayout createFileRow(BudgetLineLinkedFileDto fileDto) {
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

    // ==================================================================
    // Helpers
    // ==================================================================

    private String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    private String formatDate(java.time.LocalDate value) {
        return value != null ? value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-";
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "-";
        String currency = dto.getCurrency() != null && !dto.getCurrency().isBlank() ? dto.getCurrency() : "EUR";
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString() + " " + currency;
    }
}