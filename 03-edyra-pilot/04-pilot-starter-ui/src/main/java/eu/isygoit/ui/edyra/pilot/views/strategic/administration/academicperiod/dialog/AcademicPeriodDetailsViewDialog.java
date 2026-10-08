package eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Read-only details dialog for an {@link AcademicPeriodDto}.
 *
 * <p>Sections:
 * <ul>
 *     <li>Identification — name, code, type, school year</li>
 *     <li>Schedule — start / end dates</li>
 *     <li>Status — active chip</li>
 *     <li>Additional files — rendered by {@link AdditionalFilesManager}
 *         (read-only: download only, no upload, no delete)</li>
 * </ul>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class AcademicPeriodDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AcademicPeriodDto dto;
    private final AcademicPeriodFacadeServiceApi service;

    public AcademicPeriodDetailsViewDialog(AcademicPeriodDto dto,
                                           AcademicPeriodFacadeServiceApi service) {
        super(I18n.t("period.dialog.details.title",
                dto != null && dto.getName() != null ? dto.getName()
                        : "-"));
        this.service = service;
        this.dto = reloadFullIfNeeded(dto, service);
        setWidth("760px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    /**
     * The list endpoint returns min DTOs without {@code additionalFiles}.
     * If the DTO we received has no files, re-fetch the full DTO by id.
     * Falls back to the original DTO on any error.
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
        addTab(I18n.t("period.dialog.details.section.identification"), buildIdentificationSection());
        addTab(I18n.t("period.dialog.details.section.schedule"), buildScheduleSection());
        addTab(I18n.t("period.dialog.details.section.status"), buildStatusSection());
        addTab("Audit", buildAuditSection());
        addTab(I18n.t("period.field.additional.files"), buildFileSection());
    }

    /* ─── Identification ─────────────────────────────────────────── */

    private Component buildIdentificationSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("period.field.name"),
                safeText(dto.getName()));
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("period.field.code"),
                safeText(dto.getCode()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(grid, VaadinIcon.TASKS, I18n.t("period.field.type"),
                dto.getType(), "academic.period.type");
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("period.field.schoolYear"),
                safeText(dto.getSchoolYear()));
        return createSection(I18n.t("period.dialog.details.section.identification"), grid);
    }

    /* ─── Schedule ───────────────────────────────────────────────── */

    private Component buildScheduleSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("period.field.start"),
                formatDate(dto.getStartDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("period.field.end"),
                formatDate(dto.getEndDate()));
        return createSection(I18n.t("period.dialog.details.section.schedule"), grid);
    }

    /* ─── Status ─────────────────────────────────────────────────── */

    private Component buildStatusSection() {
        Div grid = createDetailGrid();
        grid.add(createStatusField(VaadinIcon.CHECK_CIRCLE,
                I18n.t("period.field.active"), buildActiveChip()));
        return createSection(I18n.t("period.dialog.details.section.status"), grid);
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

    /* ─── Additional files ───────────────────────────────────────── */

    private Component buildFileSection() {
        return AdditionalFilesManager.from(dto.getAdditionalFiles())
                .title(I18n.t("period.field.additional.files"))
                .emptyMessage(I18n.t("period.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) ->
                        service.download(dto.getId(), fileId, version))
                .build();
    }

    /* ─── Helpers ────────────────────────────────────────────────── */

    private Span buildActiveChip() {
        boolean active = dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
        String label = active ? I18n.t("common.active") : I18n.t("common.inactive");
        return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                label, active ? "ACTIVE" : "INACTIVE");
    }

    private HorizontalLayout createStatusField(VaadinIcon icon, String label,
                                               Component valueComponent) {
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

    private String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    private String formatDate(LocalDate value) {
        return value != null ? value.format(DATE_FORMATTER) : "-";
    }

}