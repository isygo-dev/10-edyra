package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Read-only view of a {@link BudgetAllocationDto}: every DTO field except
 * {@code id} (never displayed) is shown. {@code code} is read-only.
 */
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class BudgetAllocationDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final BudgetAllocationDto dto;
    private final BudgetAllocationFacadeServiceApi service;

    public BudgetAllocationDetailsViewDialog(BudgetAllocationDto dto,
                                             BudgetAllocationFacadeServiceApi service) {
        super(I18n.t("budget.allocation.dialog.details.title", dash(dto.getTargetName())));
        this.dto = dto;
        this.service = service;
        applyWidth(PilotDialogLayout.WIDTH_M);
        buildContent();
    }

    private void buildContent() {
        addTab(I18n.t("budget.allocation.dialog.details.section.target"), buildTargetSection());
        addTab(I18n.t("budget.allocation.dialog.details.section.amounts"), buildAmountsSection());
        addTab(I18n.t("budget.allocation.field.additional.files"), buildFileSection());
        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    private Component buildTargetSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("budget.field.code"), dash(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("budget.field.budget"), dash(dto.getBudget()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.TASKS, I18n.t("budget.allocation.field.type"),
                dto.getAllocationType(), "budget.allocation.type");
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("budget.allocation.field.targetId"),
                dto.getTargetId() != null ? "#" + dto.getTargetId() : "-");
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("budget.allocation.field.targetName"),
                dash(dto.getTargetName()));
        return createSection(I18n.t("budget.allocation.dialog.details.section.target"), grid);
    }

    private Component buildAmountsSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.WALLET, I18n.t("budget.field.allocated"), formatAmount(dto.getAllocatedAmount()));
        addFieldToGrid(grid, VaadinIcon.RANDOM, I18n.t("budget.field.percentage"),
                dto.getPercentage() != null ? formatAmount(dto.getPercentage()) + " %" : "-");
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("budget.allocation.field.allocatedAt"),
                dto.getAllocatedAt() != null ? date(dto.getAllocatedAt()) : "-");
        return createSection(I18n.t("budget.allocation.dialog.details.section.amounts"), grid);
    }

    /* ══════════════════════════════════════════════════════════════
     * Additional files — delegated to AdditionalFilesManager (read-only)
     * ══════════════════════════════════════════════════════════════ */

    private Component buildFileSection() {
        return AdditionalFilesManager.from(dto.getAdditionalFiles())
                .title(I18n.t("budget.allocation.field.additional.files"))
                .emptyMessage(I18n.t("budget.allocation.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private static String date(LocalDate value) {
        return value.format(DATE_FMT);
    }

    private static String formatAmount(BigDecimal amount) {
        return amount == null ? "-" : amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
