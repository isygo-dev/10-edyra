package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.AdmissionProspectActivityServiceApi;
import eu.isygoit.dto.data.AdmissionProspectActivityDto;
import eu.isygoit.dto.data.AdmissionProspectGroupDetailDto;
import eu.isygoit.dto.data.AdmissionProspectGroupDto;
import eu.isygoit.dto.data.AdmissionProspectMinDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumGroupStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionLookups;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;

import java.util.ArrayList;
import java.util.List;

/**
 * Read-only file of a group of prospects in four tabs: the group (identity, origin, coordinator and the member
 * figures), its members (stage, status, consent), its activities and the audit. The activity tab holds the button
 * that logs an activity on the group; once added the file is reopened so it shows it.
 */
public class AdmissionProspectGroupDetailsViewDialog extends StudioDetailsDialog {

    private final AdmissionProspectGroupDetailDto detail;
    private final AdmissionProspectGroupDto group;
    private final AdmissionLookups lookups;
    private final AdmissionProspectActivityServiceApi activityService;
    private final Runnable reopen;

    /**
     * @param reopen reloads and shows the file again once an activity was added
     */
    public AdmissionProspectGroupDetailsViewDialog(AdmissionProspectGroupDetailDto detail, AdmissionLookups lookups,
                                                   AdmissionProspectActivityServiceApi activityService,
                                                   Runnable reopen) {
        super(I18n.t("admission.group.dialog.details.title",
                detail.getGroup().getGroupName() == null ? "" : detail.getGroup().getGroupName()));
        this.detail = detail;
        this.group = detail.getGroup();
        this.lookups = lookups;
        this.activityService = activityService;
        this.reopen = reopen;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String nz(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private void buildContent() {
        addTab(I18n.t("admission.group.details.tab.group"), groupTab());
        addTab(I18n.t("admission.group.details.tab.members"), membersTab());
        addTab(I18n.t("admission.group.details.tab.activities"), activitiesTab());
        addAuditTab(group.getCreatedBy(), group.getCreateDate(), group.getUpdatedBy(), group.getUpdateDate());
    }

    // ── Group ─────────────────────────────────────────────────────────────────

    private Component groupTab() {
        Div identity = createDetailGrid();
        addFieldToGrid(identity, VaadinIcon.GROUP, I18n.t("admission.group.field.name"), nz(group.getGroupName()));
        addFieldToGrid(identity, VaadinIcon.INSTITUTION, I18n.t("admission.group.field.organization"),
                nz(group.getOrganizationName()));
        addFieldToGrid(identity, VaadinIcon.USERS, I18n.t("admission.group.field.cohort"), nz(group.getCohort()));
        addFieldToGrid(identity, VaadinIcon.LINK, I18n.t("admission.group.field.source"), nz(group.getSource()));
        addFieldToGrid(identity, VaadinIcon.BULLSEYE, I18n.t("admission.group.field.campaign"),
                nz(group.getCampaign()));
        addFieldToGrid(identity, VaadinIcon.CALENDAR, I18n.t("admission.group.field.inquiry.date"),
                StudioGridColumns.date(group.getInquiryDate()));
        addFieldToGrid(identity, VaadinIcon.CALENDAR, I18n.t("admission.group.field.visit.date"),
                StudioGridColumns.date(group.getVisitDate()));
        addFieldToGrid(identity, VaadinIcon.USER_STAR, I18n.t("admission.group.field.owner"),
                lookups.staffLabel(group.getOwner()));
        StudioEnumTag.addDetailField(identity, VaadinIcon.CHECK_CIRCLE, I18n.t("admission.group.field.status"),
                group.getStatus(), "admission.group.status");

        Div figures = createDetailGrid();
        addFieldToGrid(figures, VaadinIcon.USERS, I18n.t("admission.group.details.members"),
                (group.getMemberCount() == null ? 0 : group.getMemberCount()) + " / "
                        + (group.getExpectedSize() == null ? "?" : String.valueOf(group.getExpectedSize())));
        addFieldToGrid(figures, VaadinIcon.USER_CHECK, I18n.t("admission.group.details.open.members"),
                String.valueOf(group.getOpenMemberCount() == null ? 0 : group.getOpenMemberCount()));
        addFieldToGrid(figures, VaadinIcon.SHIELD, I18n.t("admission.group.details.without.consent"),
                String.valueOf(detail.getMembersWithoutConsent()));

        Div stages = createDetailGrid();
        for (IEnumAdmissionStage.Types stage : IEnumAdmissionStage.Types.values()) {
            addFieldToGrid(stages, VaadinIcon.FLAG, I18n.t("admission.stage." + stage.name()),
                    String.valueOf(detail.getOpenMembersByStage().getOrDefault(stage, 0L)));
        }

        Div coordinator = createDetailGrid();
        addFieldToGrid(coordinator, VaadinIcon.USER, I18n.t("admission.group.field.coordinator.name"),
                nz(group.getCoordinatorName()));
        addFieldToGrid(coordinator, VaadinIcon.ENVELOPE, I18n.t("admission.group.field.coordinator.email"),
                nz(group.getCoordinatorEmail()));
        addFieldToGrid(coordinator, VaadinIcon.PHONE, I18n.t("admission.group.field.coordinator.phone"),
                nz(group.getCoordinatorPhone()));
        addFieldToGrid(coordinator, VaadinIcon.COMMENT, I18n.t("admission.group.field.notes"), nz(group.getNotes()));

        VerticalLayout content = StudioDialogLayout.stack();
        content.add(createSection(I18n.t("admission.group.details.section.group"), identity),
                createSection(I18n.t("admission.group.details.section.members"), figures),
                createSection(I18n.t("admission.group.details.section.stages"), stages),
                createSection(I18n.t("admission.group.details.section.coordinator"), coordinator));
        return content;
    }

    // ── Members ───────────────────────────────────────────────────────────────

    private Component membersTab() {
        return AdmissionTrail.list(detail.getMembers(), this::memberRow);
    }

    private Component memberRow(AdmissionProspectMinDto member) {
        List<Component> items = new ArrayList<>();
        items.add(AdmissionTrail.title(nz(member.getFullName())));
        items.add(StudioEnumTag.ofOrUnknown(member.getCurrentStage(), "admission.stage"));
        items.add(StudioEnumTag.ofOrUnknown(member.getStatus(), "admission.prospect.status"));
        if (member.getContactEmail() != null) {
            items.add(AdmissionTrail.note(member.getContactEmail()));
        }
        if (member.getContactPhone() != null) {
            items.add(AdmissionTrail.note(member.getContactPhone()));
        }
        return AdmissionTrail.row(items.toArray(new Component[0]));
    }

    // ── Activities ────────────────────────────────────────────────────────────

    private Component activitiesTab() {
        Button add = new Button(I18n.t("admission.prospect.details.activity.add"), VaadinIcon.PLUS.create());
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        // a closed group is read-only: no new activity either
        add.setVisible(!IEnumGroupStatus.isClosed(group.getStatus()));
        add.addClickListener(e -> new AddProspectActivityDialog(activityService, null, group.getId(),
                group.getGroupName(), () -> {
            close();
            reopen.run();
        }).open());
        VerticalLayout content = StudioDialogLayout.stack();
        content.add(new HorizontalLayout(add), AdmissionTrail.list(detail.getActivities(), this::activityRow));
        return content;
    }

    private Component activityRow(AdmissionProspectActivityDto activity) {
        List<Component> items = new ArrayList<>();
        items.add(AdmissionTrail.note(StudioGridColumns.dateTime(activity.getOccurredAt())));
        items.add(StudioEnumTag.of(activity.getActivityType(), "admission.activity.type"));
        if (activity.getSubject() != null) {
            items.add(AdmissionTrail.title(activity.getSubject()));
        }
        if (activity.getContent() != null) {
            items.add(new Span(activity.getContent()));
        }
        return AdmissionTrail.row(items.toArray(new Component[0]));
    }

}
