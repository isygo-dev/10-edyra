package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog;

import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Read-only view of a {@link SchoolYearDto}: every DTO field except {@code id}
 * (never displayed) is shown. {@code code} is read-only.
 */
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class SchoolYearDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SchoolYearDto dto;
    private final SchoolYearFacadeServiceApi service;

    public SchoolYearDetailsViewDialog(SchoolYearDto dto,
                                       SchoolYearFacadeServiceApi service) {
        super(I18n.t("school.year.dialog.details.title",
                dto.getName() != null ? dto.getName() : "-"));
        this.dto = dto;
        this.service = service;
        applyWidth(PilotDialogLayout.WIDTH_L);
        buildContent();
    }

    private static String formatDate(LocalDate value) {
        return value != null ? value.format(DATE_FORMATTER) : "-";
    }

    private void buildContent() {
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("school.year.field.name"), dash(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("school.year.field.code"), dash(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("school.year.field.start"),
                formatDate(dto.getStartDate()));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("school.year.field.end"),
                formatDate(dto.getEndDate()));
        addTab(I18n.t("school.year.dialog.details.section.identification"),
                createSection(I18n.t("school.year.dialog.details.section.identification"), idGrid));

        boolean active = IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus());
        Div statusGrid = createDetailGrid();
        PilotEnumTag.addTagDetailField(statusGrid, VaadinIcon.CHECK_CIRCLE,
                I18n.t("school.year.field.active"),
                PilotEnumTag.ofLabel(
                        active ? I18n.t("school.year.active") : I18n.t("school.year.inactive"),
                        active ? "ACTIVE" : "INACTIVE"));
        addTab(I18n.t("school.year.dialog.details.section.status"),
                createSection(I18n.t("school.year.dialog.details.section.status"), statusGrid));

        // Files: read-only, delegated to the shared manager
        VerticalLayout files = PilotDialogLayout.section(
                I18n.t("school.year.field.additional.files"), VaadinIcon.FILE);
        AdditionalFilesManager<?> manager = AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("school.year.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();
        files.add(manager);
        addTab(I18n.t("school.year.field.additional.files"), files);

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
