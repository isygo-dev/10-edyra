package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class BudgetLineItemDetailsViewDialog extends PilotDetailsDialog {

    private final BudgetLineItemDto dto;
    private final BudgetLineFacadeServiceApi service;

    public BudgetLineItemDetailsViewDialog(BudgetLineItemDto dto,
                                           BudgetLineFacadeServiceApi service) {
        super(I18n.t("budget.line.dialog.details.title",
                dto.getName() != null ? dto.getName() : "-"));
        this.dto = dto;
        this.service = service;
        setWidth("760px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        addTab(I18n.t("budget.line.dialog.details.section.identification"), buildIdentificationSection());
        addTab(I18n.t("budget.line.dialog.details.section.financial"), buildFinancialSection());
        addTab(I18n.t("budget.line.dialog.details.section.lifecycle"), buildLifecycleSection());
        addTab(I18n.t("budget.line.dialog.details.section.assignment"), buildAssignmentSection());

        addTab(I18n.t("budget.line.dialog.details.section.notes"), buildNotesSection());
        addTab("Audit", buildAuditSection());
        addTab(I18n.t("budget.line.field.additional.files"), buildFileSection());
    }

    private Component buildIdentificationSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("budget.field.code"),
                safeText(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.BOOK, "Budget", safeText(dto.getBudget()));
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("budget.line.field.name"),
                safeText(dto.getName()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(grid, VaadinIcon.TASKS, I18n.t("budget.line.field.type"),
                dto.getType(), "budget.line.type");
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(grid, VaadinIcon.FOLDER, I18n.t("budget.line.field.category"),
                dto.getCategory(), "budget.lineCategory");
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("budget.line.field.position"),
                dto.getPosition() != null ? String.valueOf(dto.getPosition()) : "-");
        return createSection(I18n.t("budget.line.dialog.details.section.identification"), grid);
    }

    private Component buildFinancialSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.WALLET, I18n.t("budget.field.planned"),
                formatMoney(dto.getPlannedAmount()));
        addFieldToGrid(grid, VaadinIcon.MONEY, I18n.t("budget.field.actual"),
                formatMoney(dto.getActualAmount()));
        addFieldToGrid(grid, VaadinIcon.COINS, I18n.t("budget.field.currency"),
                safeText(dto.getCurrency()));
        return createSection(I18n.t("budget.line.dialog.details.section.financial"), grid);
    }

    private Component buildLifecycleSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("budget.line.field.dueDate"),
                formatDate(dto.getDueDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("budget.line.field.incurredDate"),
                formatDate(dto.getIncurredDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("budget.line.field.paymentDate"),
                formatDate(dto.getPaymentDate()));
        return createSection(I18n.t("budget.line.dialog.details.section.lifecycle"), grid);
    }

    private Component buildAssignmentSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("budget.line.field.assignedTo"),
                dto.getAssignedToId() != null ? "#" + dto.getAssignedToId() : "-");
        addFieldToGrid(grid, VaadinIcon.CUBE, I18n.t("budget.line.field.resource"),
                dto.getResourceId() != null ? "#" + dto.getResourceId() : "-");
        return createSection(I18n.t("budget.line.dialog.details.section.assignment"), grid);
    }

    private Component buildNotesSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.COMMENT, I18n.t("budget.line.field.notes"),
                safeText(dto.getNotes()));
        return createSection(I18n.t("budget.line.dialog.details.section.notes"), grid);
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
                .title(I18n.t("budget.line.field.additional.files"))
                .emptyMessage(I18n.t("budget.line.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) ->
                        service.download(dto.getId(), fileId, version))
                .build();
    }

    /* ==================================================================
     * Helpers
     * ================================================================== */

    private String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    private String formatDate(java.time.LocalDate value) {
        return value != null ? value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-";
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "-";
        String currency = dto.getCurrency() != null && !dto.getCurrency().isBlank()
                ? dto.getCurrency() : "EUR";
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString() + " " + currency;
    }
}