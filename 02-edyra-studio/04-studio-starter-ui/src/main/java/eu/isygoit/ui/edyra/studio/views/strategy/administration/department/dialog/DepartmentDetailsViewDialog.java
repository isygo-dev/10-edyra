package eu.isygoit.ui.edyra.studio.views.strategy.administration.department.dialog;

import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class DepartmentDetailsViewDialog extends StudioDetailsDialog {

    private final DepartmentDto dto;
    private final DepartmentFacadeServiceApi service;

    public DepartmentDetailsViewDialog(DepartmentDto dto, DepartmentFacadeServiceApi service) {
        super(I18n.t("department.dialog.details.title",
                dto.getName() != null ? dto.getName() : "-"));
        this.dto = dto;
        this.service = service;
        applyWidth(StudioDialogLayout.WIDTH_L);
        buildContent();
    }

    private void buildContent() {
        Div identification = createDetailGrid();
        addFieldToGrid(identification, VaadinIcon.SITEMAP, I18n.t("department.field.name"), dash(dto.getName()));
        addFieldToGrid(identification, VaadinIcon.CODE, I18n.t("department.field.code"), dash(dto.getCode()));
        addFieldToGrid(identification, VaadinIcon.CLUSTER, I18n.t("department.field.type"),
                I18n.t("department.type." + dto.getDepartmentType()));
        addFieldToGrid(identification, VaadinIcon.USER_STAR, I18n.t("department.field.responsible"),
                dash(dto.getResponsibleStaffCode()));
        addFieldToGrid(identification, VaadinIcon.BUILDING, I18n.t("department.field.site"), dash(dto.getSite()));
        addTab(I18n.t("department.dialog.details.section.identification"),
                createSection(I18n.t("department.dialog.details.section.identification"), identification));

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("department.field.description"),
                    dto.getDescription());
            addTab(I18n.t("department.dialog.details.section.description"),
                    createSection(I18n.t("department.dialog.details.section.description"), descGrid));
        }

        boolean active = IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus());
        Div statusGrid = createDetailGrid();
        StudioEnumTag.addTagDetailField(statusGrid, VaadinIcon.CHECK_CIRCLE,
                I18n.t("department.field.active"),
                StudioEnumTag.ofLabel(
                        active ? I18n.t("department.active") : I18n.t("department.inactive"),
                        active ? "ACTIVE" : "INACTIVE"));
        addTab(I18n.t("department.dialog.details.section.status"),
                createSection(I18n.t("department.dialog.details.section.status"), statusGrid));

        VerticalLayout servicesSection = StudioDialogLayout.section(
                I18n.t("department.dialog.details.section.services"), VaadinIcon.CLUSTER);
        if (dto.getServices() == null || dto.getServices().isEmpty()) {
            Div empty = new Div(I18n.t("department.details.services.empty"));
            empty.addClassName("wams-dlg-empty");
            servicesSection.add(empty);
        } else {
            Div servicesGrid = createDetailGrid();
            for (var svc : dto.getServices()) {
                addFieldToGrid(servicesGrid, VaadinIcon.CLUSTER,
                        svc.getName(),
                        I18n.t("service.type." + svc.getServiceType()) + " · " + dash(svc.getCode()));
            }
            servicesSection.add(servicesGrid);
        }
        addTab(I18n.t("department.dialog.details.section.services"), servicesSection);

        VerticalLayout files = StudioDialogLayout.section(
                I18n.t("department.field.additional.files"), VaadinIcon.FILE);
        AdditionalFilesManager<?> additionalFilesManager = AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("department.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();
        files.add(additionalFilesManager);
        addTab(I18n.t("common.details.section.files"), files);

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}