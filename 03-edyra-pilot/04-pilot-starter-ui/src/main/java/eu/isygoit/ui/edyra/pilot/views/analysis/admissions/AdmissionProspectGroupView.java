package eu.isygoit.ui.edyra.pilot.views.analysis.admissions;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.AdmissionProspectActivityServiceApi;
import eu.isygoit.api.AdmissionProspectGroupServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.AdmissionProspectGroupDto;
import eu.isygoit.dto.data.AdmissionProspectGroupMinDto;
import eu.isygoit.enums.IEnumGroupStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.AddGroupMembersDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.AdmissionProspectGroupDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.AdvanceGroupMembersDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.CloseAdmissionProspectGroupDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.CreateAdmissionProspectGroupDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.DeleteAdmissionProspectGroupDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.UpdateAdmissionProspectGroupDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * EDYRA Pilot — groups of admission prospects (a school, an association, a company approached together, e.g. for
 * a visit day), with server-side pagination. The members of a group are the prospects pointing to it.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/admissions/groups", layout = EdyraPilotMainLayout.class)
public class AdmissionProspectGroupView extends AbstractPaginatedView<AdmissionProspectGroupMinDto> {

    private final AdmissionProspectGroupServiceApi service;
    private final AdmissionProspectActivityServiceApi activityService;
    private final AdmissionLookups lookups;

    @Autowired
    public AdmissionProspectGroupView(AdmissionProspectGroupServiceApi service,
                                      AdmissionProspectActivityServiceApi activityService,
                                      StaffServiceApi staffService) {
        this.service = service;
        this.activityService = activityService;
        this.lookups = AdmissionLookups.load(staffService, null, null);
        initPaginatedView();
    }

    @Override
    protected PaginatedResponseDto<AdmissionProspectGroupMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response != null ? response.getBody() : null;
    }

    @Override
    protected PaginatedResponseDto<? extends AdmissionProspectGroupMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var response = service.findAllFilteredByCriteria(criteria, page, size);
        return response != null ? response.getBody() : null;
    }

    @Override
    protected Map<String, String> fetchCriteriaMetadata() {
        try {
            var response = service.getAnnotatedCriteria();
            if (response != null && response.getBody() != null) {
                LinkedHashMap<String, String> ordered = new LinkedHashMap<>(response.getBody().size());
                for (CriteriaFieldDto field : response.getBody()) {
                    ordered.put(field.name(), field.type());
                }
                return ordered;
            }
        } catch (Exception e) {
            log.warn("Cannot load criteria metadata", e);
        }
        return new LinkedHashMap<>();
    }

    @Override
    protected Component renderItem(AdmissionProspectGroupMinDto item) {
        return new AdmissionProspectGroupCard(this, item);
    }

    @Override
    protected boolean configureGrid(Grid<AdmissionProspectGroupMinDto> grid) {
        grid.addColumn(AdmissionProspectGroupMinDto::getGroupName).setHeader(I18n.t("admission.group.col.name"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);
        grid.addColumn(AdmissionProspectGroupMinDto::getOrganizationName)
                .setHeader(I18n.t("admission.group.col.organization")).setAutoWidth(true);
        grid.addColumn(AdmissionProspectGroupMinDto::getCohort).setHeader(I18n.t("admission.group.col.cohort"))
                .setAutoWidth(true);
        grid.addColumn(AdmissionProspectGroupMinDto::getSource).setHeader(I18n.t("admission.group.col.source"))
                .setAutoWidth(true);
        grid.addColumn(AdmissionProspectGroupMinDto::getCampaign).setHeader(I18n.t("admission.group.col.campaign"))
                .setAutoWidth(true);
        grid.addColumn(group -> PilotGridColumns.date(group.getVisitDate()))
                .setHeader(I18n.t("admission.group.col.visit")).setAutoWidth(true);
        grid.addColumn(AdmissionProspectGroupMinDto::getExpectedSize)
                .setHeader(I18n.t("admission.group.col.expected.size")).setAutoWidth(true);
        PilotGridColumns.tagColumn(grid, I18n.t("admission.group.col.status"),
                AdmissionProspectGroupMinDto::getStatus, "admission.group.status");
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(AdmissionProspectGroupMinDto group, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }
        String lower = search.toLowerCase();
        return contains(group.getGroupName(), lower)
                || contains(group.getOrganizationName(), lower)
                || contains(group.getCohort(), lower)
                || contains(group.getSource(), lower)
                || contains(group.getCampaign(), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        AdmissionDialogs.open(() -> new CreateAdmissionProspectGroupDialog(this, service, lookups, this::refresh));
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar(fetchCriteriaMetadata(), List.of(),
                Map.of("status", IEnumGroupStatus.Types.class));
        bar.setEnumLabelPrefix("status", "admission.group.status");
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
        return bar;
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"admission-prospect-group-view"};
    }

    @Override
    protected String getTitleKey() {
        return "admission.group.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "admission.group.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "admission.group.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "admission.group.view.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "admission.group.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "admission.group.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.GROUP;
    }

    @Override
    protected String getLoadErrorKey() {
        return "admission.group.view.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("admission.group.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  View-level actions (invoked from AdmissionProspectGroupCard)
    // ══════════════════════════════════════════════════════════════

    public void openDetailsDialog(AdmissionProspectGroupMinDto group) {
        try {
            var detail = service.detail(group.getId());
            AdmissionDialogs.open(() -> new AdmissionProspectGroupDetailsViewDialog(detail, lookups, activityService, () -> {
                refresh();
                openDetailsDialog(group);
            }));
        } catch (Exception e) {
            log.warn("Cannot load the file of prospect group {}", group.getId(), e);
            AppNotifications.error(I18n.t(getLoadErrorKey(), extractErrorMessage(e)));
        }
    }

    public void addMembers(AdmissionProspectGroupMinDto group) {
        AdmissionDialogs.open(() -> new AddGroupMembersDialog(this, service, group, this::refresh));
    }

    public void advanceMembers(AdmissionProspectGroupMinDto group) {
        AdmissionDialogs.open(() -> new AdvanceGroupMembersDialog(this, service, group, this::refresh));
    }

    public void closeGroup(AdmissionProspectGroupMinDto group) {
        AdmissionDialogs.open(() -> new CloseAdmissionProspectGroupDialog(this, service, group, this::refresh));
    }

    public void openUpdateDialog(AdmissionProspectGroupMinDto group) {
        AdmissionDialogs.open(() -> new UpdateAdmissionProspectGroupDialog(this, service, lookups, fetchFull(group), this::refresh));
    }

    public void deleteGroup(AdmissionProspectGroupMinDto group) {
        AdmissionDialogs.open(() -> new DeleteAdmissionProspectGroupDialog(this, service, group, this::refresh));
    }

    private AdmissionProspectGroupDto fetchFull(AdmissionProspectGroupMinDto group) {
        try {
            var response = service.findById(group.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load prospect group {} details", group.getId(), e);
        }
        return AdmissionProspectGroupDto.builder()
                .id(group.getId())
                .groupName(group.getGroupName())
                .organizationName(group.getOrganizationName())
                .cohort(group.getCohort())
                .source(group.getSource())
                .campaign(group.getCampaign())
                .visitDate(group.getVisitDate())
                .expectedSize(group.getExpectedSize())
                .status(group.getStatus())
                .build();
    }
}
