package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetLineItemDto;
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
 * Read-only view of a {@link BudgetLineItemDto}: every DTO field except
 * {@code id} (never displayed) is shown. {@code code} is read-only.
 */
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class BudgetLineItemDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final BudgetLineItemDto dto;
    private final BudgetLineFacadeServiceApi service;

    public BudgetLineItemDetailsViewDialog(BudgetLineItemDto dto,
                                           BudgetLineFacadeServiceApi service) {
        super(I18n.t("budget.line.dialog.details.title", dash(dto.getName())));
        this.dto = dto;
        this.service = service;
        applyWidth(PilotDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String date(LocalDate value) {
        return value == null ? "-" : value.format(DATE_FMT);
    }

    private static String formatId(Long id) {
        return id == null ? "-" : "#" + id;
    }

    private void buildContent() {
        addTab(I18n.t("budget.line.dialog.details.section.identification"), buildIdentificationSection());
        addTab(I18n.t("budget.line.dialog.details.section.financial"), buildFinancialSection());
        addTab(I18n.t("budget.line.dialog.details.section.lifecycle"), buildLifecycleSection());
        addTab(I18n.t("budget.line.dialog.details.section.assignment"), buildAssignmentSection());
        addTab(I18n.t("budget.line.dialog.details.section.notes"), buildNotesSection());
        addTab(I18n.t("budget.line.field.additional.files"), buildFileSection());
        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    private Component buildIdentificationSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("budget.field.code"), dash(dto.getCode()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("budget.field.budget"), dash(dto.getBudget()));
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("budget.line.field.name"), dash(dto.getName()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.TASKS, I18n.t("budget.line.field.type"),
                dto.getType(), "budget.line.type");
        PilotEnumTag.addDetailField(grid, VaadinIcon.FOLDER, I18n.t("budget.line.field.category"),
                dto.getCategory(), "budget.lineCategory");
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("budget.line.field.position"), dash(dto.getPosition()));
        return createSection(I18n.t("budget.line.dialog.details.section.identification"), grid);
    }

    private Component buildFinancialSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.WALLET, I18n.t("budget.line.field.planned"),
                formatMoney(dto.getPlannedAmount()));
        addFieldToGrid(grid, VaadinIcon.MONEY, I18n.t("budget.line.field.actual"),
                formatMoney(dto.getActualAmount()));
        addFieldToGrid(grid, VaadinIcon.COINS, I18n.t("budget.line.field.currency"), dash(dto.getCurrency()));
        return createSection(I18n.t("budget.line.dialog.details.section.financial"), grid);
    }

    private Component buildLifecycleSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("budget.line.field.dueDate"), date(dto.getDueDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("budget.line.field.incurredDate"),
                date(dto.getIncurredDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("budget.line.field.paymentDate"),
                date(dto.getPaymentDate()));
        return createSection(I18n.t("budget.line.dialog.details.section.lifecycle"), grid);
    }

    /* ══════════════════════════════════════════════════════════════
     * Additional files — delegated to AdditionalFilesManager (read-only)
     * ══════════════════════════════════════════════════════════════ */

    private Component buildAssignmentSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("budget.line.field.assignedTo"), formatId(dto.getAssignedToId()));
        addFieldToGrid(grid, VaadinIcon.CUBE, I18n.t("budget.line.field.resource"), formatId(dto.getResourceId()));
        return createSection(I18n.t("budget.line.dialog.details.section.assignment"), grid);
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private Component buildNotesSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.COMMENT, I18n.t("budget.line.field.notes"), dash(dto.getNotes()));
        return createSection(I18n.t("budget.line.dialog.details.section.notes"), grid);
    }

    private Component buildFileSection() {
        return AdditionalFilesManager.from(dto.getAdditionalFiles())
                .title(I18n.t("budget.line.field.additional.files"))
                .emptyMessage(I18n.t("budget.line.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "-";
        String formatted = amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
        return dto.getCurrency() != null && !dto.getCurrency().isBlank()
                ? formatted + " " + dto.getCurrency()
                : formatted;
    }
}
