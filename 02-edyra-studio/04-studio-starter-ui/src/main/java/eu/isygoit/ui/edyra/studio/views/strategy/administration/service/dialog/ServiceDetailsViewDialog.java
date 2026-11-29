package eu.isygoit.ui.edyra.studio.views.strategy.administration.service.dialog;

import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class ServiceDetailsViewDialog extends StudioDetailsDialog {

    private final ServiceDto dto;
    private final ServiceFacadeServiceApi service;

    public ServiceDetailsViewDialog(ServiceDto dto, ServiceFacadeServiceApi service) {
        super(I18n.t("service.dialog.details.title",
                dto.getName() != null ? dto.getName() : "-"));
        this.dto = dto;
        this.service = service;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private void buildContent() {
        Div identification = createDetailGrid();
        addFieldToGrid(identification, VaadinIcon.CLUSTER, I18n.t("service.field.name"), dash(dto.getName()));
        addFieldToGrid(identification, VaadinIcon.CODE, I18n.t("service.field.code"), dash(dto.getCode()));
        addFieldToGrid(identification, VaadinIcon.CLUSTER, I18n.t("service.field.type"),
                I18n.t("service.type." + dto.getServiceType()));
        addFieldToGrid(identification, VaadinIcon.SITEMAP, I18n.t("service.field.department"),
                dash(dto.getDepartmentCode()));
        addFieldToGrid(identification, VaadinIcon.USER_STAR, I18n.t("service.field.responsible"),
                dash(dto.getResponsibleStaffCode()));
        addFieldToGrid(identification, VaadinIcon.BUILDING, I18n.t("service.field.site"), dash(dto.getSite()));
        addTab(I18n.t("service.dialog.details.section.identification"),
                createSection(I18n.t("service.dialog.details.section.identification"), identification));

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("service.field.description"),
                    dto.getDescription());
            addTab(I18n.t("service.dialog.details.section.description"),
                    createSection(I18n.t("service.dialog.details.section.description"), descGrid));
        }

        boolean active = IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus());
        Div statusGrid = createDetailGrid();
        StudioEnumTag.addTagDetailField(statusGrid, VaadinIcon.CHECK_CIRCLE,
                I18n.t("service.field.active"),
                StudioEnumTag.ofLabel(
                        active ? I18n.t("service.active") : I18n.t("service.inactive"),
                        active ? "ACTIVE" : "INACTIVE"));
        addTab(I18n.t("service.dialog.details.section.status"),
                createSection(I18n.t("service.dialog.details.section.status"), statusGrid));

        VerticalLayout files = StudioDialogLayout.section(
                I18n.t("service.field.additional.files"), VaadinIcon.FILE);
        AdditionalFilesManager<?> additionalFilesManager = AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("service.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();
        files.add(additionalFilesManager);
        addTab(I18n.t("common.details.section.files"), files);

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}