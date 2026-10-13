package eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Read-only view of an {@link AcademicPeriodDto}: every DTO field except
 * {@code id} (never displayed) is shown. {@code code} is read-only.
 *
 * <p>Tabs: identification, schedule, status, additional files (download only)
 * and audit.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class AcademicPeriodDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AcademicPeriodDto dto;
    private final AcademicPeriodFacadeServiceApi service;

    public AcademicPeriodDetailsViewDialog(AcademicPeriodDto dto,
                                           AcademicPeriodFacadeServiceApi service) {
        super(I18n.t("period.dialog.details.title",
                dto != null && dto.getName() != null ? dto.getName() : "-"));
        this.service = service;
        this.dto = reloadFullIfNeeded(dto, service);
        applyWidth(PilotDialogLayout.WIDTH_L);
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

    private static String formatDate(LocalDate value) {
        return value != null ? value.format(DATE_FORMATTER) : "-";
    }

    private void buildContent() {
        addTab(I18n.t("period.dialog.details.section.identification"), buildIdentificationSection());
        addTab(I18n.t("period.dialog.details.section.schedule"), buildScheduleSection());
        addTab(I18n.t("period.dialog.details.section.status"), buildStatusSection());
        addTab(I18n.t("period.field.additional.files"), buildFileSection());
        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    private Component buildIdentificationSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("period.field.name"), dash(dto.getName()));
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("period.field.code"), dash(dto.getCode()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.TASKS, I18n.t("period.field.type"),
                dto.getType(), "academic.period.type");
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("period.field.schoolYear"), dash(dto.getSchoolYear()));
        return createSection(I18n.t("period.dialog.details.section.identification"), grid);
    }

    private Component buildScheduleSection() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("period.field.start"),
                formatDate(dto.getStartDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("period.field.end"),
                formatDate(dto.getEndDate()));
        return createSection(I18n.t("period.dialog.details.section.schedule"), grid);
    }

    private Component buildStatusSection() {
        boolean active = dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
        Div grid = createDetailGrid();
        PilotEnumTag.addTagDetailField(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("period.field.active"),
                PilotEnumTag.ofLabel(
                        active ? I18n.t("common.active") : I18n.t("common.inactive"),
                        active ? "ACTIVE" : "INACTIVE"));
        return createSection(I18n.t("period.dialog.details.section.status"), grid);
    }

    /**
     * Additional files: download only, no upload, no delete.
     */
    private Component buildFileSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("period.field.additional.files"), VaadinIcon.FILE);

        AdditionalFilesManager<?> manager = AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("period.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();

        section.add(manager);
        return section;
    }
}
