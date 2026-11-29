package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolyear.dialog;

import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.InstitutionProfileServiceApi;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.api.TimeTableConfigurationServiceApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.studio.views.academic.timetable.SchoolYearTimetableConfigurationEditor;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.time.LocalDate;

/**
 * Read-only view of a {@link SchoolYearDto}: every DTO field except {@code id}
 * (never displayed) is shown. {@code code} is read-only.
 */
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class SchoolYearDetailsViewDialog extends StudioDetailsDialog {

    private final SchoolYearDto dto;
    private final SchoolYearFacadeServiceApi service;
    private final TimeTableConfigurationServiceApi configurationService;
    private final InstitutionProfileServiceApi institutionProfileService;

    public SchoolYearDetailsViewDialog(SchoolYearDto dto,
                                       SchoolYearFacadeServiceApi service,
                                       TimeTableConfigurationServiceApi configurationService,
                                       InstitutionProfileServiceApi institutionProfileService) {
        super(I18n.t("school.year.dialog.details.title",
                dto.getName() != null ? dto.getName() : "-"));
        this.dto = dto;
        this.service = service;
        this.configurationService = configurationService;
        this.institutionProfileService = institutionProfileService;
        applyWidth(StudioDialogLayout.WIDTH_L);
        buildContent();
    }

    private static String formatDate(LocalDate value) {
        return value != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(value)) : "-";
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
        addTab(I18n.t("timetable.configuration.title"),
                new SchoolYearTimetableConfigurationEditor(
                        configurationService,
                        institutionProfileService,
                        dto.getCode(),
                        dto.getName(),
                        dto.getStartDate(),
                        dto.getEndDate(),
                        true));

        Div statusGrid = createDetailGrid();
        StudioEnumTag.addDetailField(statusGrid, VaadinIcon.CHECK_CIRCLE,
                I18n.t("school.year.dialog.details.section.status"),
                dto.getStatus(), "school.year.status");
        addTab(I18n.t("school.year.dialog.details.section.status"),
                createSection(I18n.t("school.year.dialog.details.section.status"), statusGrid));

        // Files: read-only, delegated to the shared additionalFilesManager
        VerticalLayout files = StudioDialogLayout.section(
                I18n.t("school.year.field.additional.files"), VaadinIcon.FILE);
        AdditionalFilesManager<?> additionalFilesManager = AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("school.year.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();
        files.add(additionalFilesManager);
        addTab(I18n.t("common.details.section.files"), files);

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
