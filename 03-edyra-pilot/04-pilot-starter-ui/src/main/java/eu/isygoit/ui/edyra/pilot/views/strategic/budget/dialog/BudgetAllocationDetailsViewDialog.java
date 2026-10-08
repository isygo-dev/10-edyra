package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class BudgetAllocationDetailsViewDialog extends PilotDetailsDialog {

    private final BudgetAllocationDto dto;
    private final BudgetAllocationFacadeServiceApi service;

    public BudgetAllocationDetailsViewDialog(BudgetAllocationDto dto,
                                             BudgetAllocationFacadeServiceApi service) {
        super(I18n.t("budget.allocation.dialog.details.title",
                dto.getTargetName() != null ? dto.getTargetName() : "-"));
        this.dto = dto;
        this.service = service;
        setWidth("720px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        addTab(I18n.t("budget.allocation.dialog.details.section.target"), buildTargetSection());
        addTab(I18n.t("budget.allocation.dialog.details.section.amounts"), buildAmountsSection());
        addTab("Audit", buildAuditSection());
        addTab(I18n.t("budget.allocation.field.additional.files"), buildFileSection());
    }

    private Component buildTargetSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("budget.field.code"),
                safeText(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.BOOK, "Budget",
                safeText(dto.getBudget()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(grid, VaadinIcon.TASKS, I18n.t("budget.allocation.field.type"),
                dto.getAllocationType(), "budget.allocation.type");
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("budget.allocation.field.targetId"),
                dto.getTargetId() != null ? "#" + dto.getTargetId() : "-");
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("budget.allocation.field.targetName"),
                safeText(dto.getTargetName()));
        return createSection(I18n.t("budget.allocation.dialog.details.section.target"), grid);
    }

    private Component buildAmountsSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.WALLET, I18n.t("budget.field.allocated"),
                formatMoney(dto.getAllocatedAmount()));
        addFieldToGrid(grid, VaadinIcon.RANDOM, I18n.t("budget.field.percentage"),
                dto.getPercentage() != null
                        ? dto.getPercentage().setScale(2, RoundingMode.HALF_UP).toPlainString() + " %"
                        : "-");
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("budget.allocation.field.allocatedAt"),
                formatDate(dto.getAllocatedAt()));
        return createSection(I18n.t("budget.allocation.dialog.details.section.amounts"), grid);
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
                .title(I18n.t("budget.allocation.field.additional.files"))
                .emptyMessage(I18n.t("budget.allocation.dialog.details.files.empty"))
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
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString() + " EUR";
    }
}