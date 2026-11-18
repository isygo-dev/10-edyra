package eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.AdmissionProspectActivityServiceApi;
import eu.isygoit.api.AdmissionProspectServiceApi;
import eu.isygoit.dto.data.AdmissionProspectActivityDto;
import eu.isygoit.dto.data.AdmissionProspectConsentEventDto;
import eu.isygoit.dto.data.AdmissionProspectDetailDto;
import eu.isygoit.dto.data.AdmissionProspectDto;
import eu.isygoit.dto.data.AdmissionProspectStageHistoryDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.AdmissionLookups;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;

import java.util.ArrayList;
import java.util.List;

/**
 * Read-only file of a prospect in four tabs: identity and origin, pipeline (outcome and stage history),
 * activities and consents. The activity and consent tabs hold the buttons that add to their trail; after one is
 * added the file is reopened so it shows the new entry.
 */
public class AdmissionProspectDetailsViewDialog extends PilotDetailsDialog {

    private final AdmissionProspectDetailDto detail;
    private final AdmissionProspectDto prospect;
    private final AdmissionLookups lookups;
    private final AdmissionProspectServiceApi service;
    private final AdmissionProspectActivityServiceApi activityService;
    private final Runnable reopen;

    /**
     * @param reopen    reloads and shows the file again once an activity or a consent was added
     * @param onChanged run when something changed that the list behind the dialog must show
     */
    public AdmissionProspectDetailsViewDialog(AdmissionProspectDetailDto detail, AdmissionLookups lookups,
                                              AdmissionProspectServiceApi service,
                                              AdmissionProspectActivityServiceApi activityService,
                                              Runnable reopen, Runnable onChanged) {
        super(I18n.t("admission.prospect.dialog.details.title", detail.getProspect().getFullName()));
        this.detail = detail;
        this.prospect = detail.getProspect();
        this.lookups = lookups;
        this.service = service;
        this.activityService = activityService;
        this.reopen = () -> {
            onChanged.run();
            reopen.run();
        };
        applyWidth(PilotDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String nz(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private void buildContent() {
        addTab(I18n.t("admission.prospect.details.tab.overview"), overviewTab());
        addTab(I18n.t("admission.prospect.details.tab.pipeline"), pipelineTab());
        addTab(I18n.t("admission.prospect.details.tab.activities"), activitiesTab());
        addTab(I18n.t("admission.prospect.details.tab.consents"), consentsTab());
        addAuditTab(prospect.getCreatedBy(), prospect.getCreateDate(), prospect.getUpdatedBy(),
                prospect.getUpdateDate());
    }

    // ── Overview ──────────────────────────────────────────────────────────────

    private Component overviewTab() {
        Div person = createDetailGrid();
        addFieldToGrid(person, VaadinIcon.USER, I18n.t("admission.prospect.field.first.name"),
                nz(prospect.getFirstName()));
        addFieldToGrid(person, VaadinIcon.USER, I18n.t("admission.prospect.field.last.name"),
                nz(prospect.getLastName()));
        addFieldToGrid(person, VaadinIcon.CALENDAR, I18n.t("admission.prospect.field.date.of.birth"),
                PilotGridColumns.date(prospect.getDateOfBirth()));
        PilotEnumTag.addDetailField(person, VaadinIcon.USER_CARD, I18n.t("admission.prospect.field.gender"),
                prospect.getGender(), "student.gender");
        addFieldToGrid(person, VaadinIcon.ENVELOPE, I18n.t("admission.prospect.field.email"),
                nz(prospect.getContactEmail()));
        addFieldToGrid(person, VaadinIcon.PHONE, I18n.t("admission.prospect.field.phone"),
                nz(prospect.getContactPhone()));
        PilotEnumTag.addDetailField(person, VaadinIcon.CHAT, I18n.t("admission.prospect.field.contact.preference"),
                prospect.getContactPreference(), "admission.contact.preference");

        Div origin = createDetailGrid();
        addFieldToGrid(origin, VaadinIcon.USERS, I18n.t("admission.prospect.field.cohort"),
                nz(prospect.getCohort()));
        addFieldToGrid(origin, VaadinIcon.LINK, I18n.t("admission.prospect.field.source"),
                nz(prospect.getSource()));
        addFieldToGrid(origin, VaadinIcon.BULLSEYE, I18n.t("admission.prospect.field.campaign"),
                nz(prospect.getCampaign()));
        addFieldToGrid(origin, VaadinIcon.CALENDAR_CLOCK, I18n.t("admission.prospect.field.intake"),
                nz(prospect.getIntake()));
        addFieldToGrid(origin, VaadinIcon.CALENDAR, I18n.t("admission.prospect.field.inquiry.date"),
                PilotGridColumns.date(prospect.getInquiryDate()));
        addFieldToGrid(origin, VaadinIcon.ACADEMY_CAP, I18n.t("admission.prospect.field.intended.level"),
                lookups.levelLabel(prospect.getIntendedLevel()));
        addFieldToGrid(origin, VaadinIcon.USER_STAR, I18n.t("admission.prospect.field.owner"),
                lookups.staffLabel(prospect.getOwner()));
        addFieldToGrid(origin, VaadinIcon.GROUP, I18n.t("admission.prospect.field.group"),
                detail.getGroup() != null ? nz(detail.getGroup().getGroupName())
                        : lookups.groupLabel(prospect.getGroupId()));

        VerticalLayout content = PilotDialogLayout.stack();
        content.add(createSection(I18n.t("admission.prospect.details.section.person"), person),
                createSection(I18n.t("admission.prospect.details.section.origin"), origin));
        if (prospect.getNotes() != null && !prospect.getNotes().isBlank()) {
            content.add(createSection(I18n.t("admission.prospect.field.notes"), new Span(prospect.getNotes())));
        }
        return content;
    }

    // ── Pipeline ──────────────────────────────────────────────────────────────

    private Component pipelineTab() {
        Div state = createDetailGrid();
        PilotEnumTag.addDetailField(state, VaadinIcon.FLAG, I18n.t("admission.prospect.field.stage"),
                prospect.getCurrentStage(), "admission.stage");
        PilotEnumTag.addDetailField(state, VaadinIcon.CHECK_CIRCLE, I18n.t("admission.prospect.field.status"),
                prospect.getStatus(), "admission.prospect.status");
        addFieldToGrid(state, VaadinIcon.CLOCK, I18n.t("admission.prospect.field.next.follow.up"),
                PilotGridColumns.date(prospect.getNextFollowUpDate()));
        if (prospect.getLostReason() != null) {
            PilotEnumTag.addDetailField(state, VaadinIcon.BAN, I18n.t("admission.prospect.field.lost.reason"),
                    prospect.getLostReason(), "admission.lost.reason");
            addFieldToGrid(state, VaadinIcon.CALENDAR, I18n.t("admission.prospect.field.lost.date"),
                    PilotGridColumns.dateTime(prospect.getLostDate()));
        }
        if (prospect.getConvertedStudentId() != null) {
            addFieldToGrid(state, VaadinIcon.ACADEMY_CAP, I18n.t("admission.prospect.field.student"),
                    String.valueOf(prospect.getConvertedStudentId()));
            addFieldToGrid(state, VaadinIcon.CLIPBOARD_CHECK, I18n.t("admission.prospect.field.enrollment"),
                    nz(prospect.getConvertedEnrollment()));
            addFieldToGrid(state, VaadinIcon.CALENDAR, I18n.t("admission.prospect.field.conversion.date"),
                    PilotGridColumns.dateTime(prospect.getConversionDate()));
        }

        VerticalLayout content = PilotDialogLayout.stack();
        content.add(createSection(I18n.t("admission.prospect.details.section.state"), state),
                createSection(I18n.t("admission.prospect.details.section.history"),
                        AdmissionTrail.list(detail.getStageHistory(), this::historyRow)));
        return content;
    }

    private Component historyRow(AdmissionProspectStageHistoryDto entry) {
        List<Component> items = new ArrayList<>();
        items.add(AdmissionTrail.note(PilotGridColumns.dateTime(entry.getChangedAt())));
        if (entry.getFromStage() != null && entry.getFromStage() != entry.getToStage()) {
            items.add(PilotEnumTag.of(entry.getFromStage(), "admission.stage"));
            items.add(new Span("→"));
        }
        items.add(PilotEnumTag.of(entry.getToStage(), "admission.stage"));
        items.add(AdmissionTrail.note(nz(entry.getChangedBy())));
        if (entry.getReason() != null) {
            items.add(new Span(entry.getReason()));
        }
        return AdmissionTrail.row(items.toArray(new Component[0]));
    }

    // ── Activities ────────────────────────────────────────────────────────────

    private Component activitiesTab() {
        Button add = new Button(I18n.t("admission.prospect.details.activity.add"), VaadinIcon.PLUS.create());
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        add.addClickListener(e -> new AddProspectActivityDialog(activityService, prospect.getId(), null,
                prospect.getFullName(), () -> {
            close();
            reopen.run();
        }).open());
        VerticalLayout content = PilotDialogLayout.stack();
        content.add(new HorizontalLayout(add), AdmissionTrail.list(detail.getActivities(), this::activityRow));
        return content;
    }

    private Component activityRow(AdmissionProspectActivityDto activity) {
        List<Component> items = new ArrayList<>();
        items.add(AdmissionTrail.note(PilotGridColumns.dateTime(activity.getOccurredAt())));
        items.add(PilotEnumTag.of(activity.getActivityType(), "admission.activity.type"));
        if (activity.getSubject() != null) {
            items.add(AdmissionTrail.title(activity.getSubject()));
        }
        if (activity.getContent() != null) {
            items.add(new Span(activity.getContent()));
        }
        return AdmissionTrail.row(items.toArray(new Component[0]));
    }

    // ── Consents ──────────────────────────────────────────────────────────────

    private Component consentsTab() {
        Button record = new Button(I18n.t("admission.prospect.details.consent.record"),
                VaadinIcon.SHIELD.create());
        record.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        record.addClickListener(e -> new RecordProspectConsentDialog(service, prospect.getId(),
                prospect.getFullName(), () -> {
            close();
            reopen.run();
        }).open());

        Div snapshot = createDetailGrid();
        addFieldToGrid(snapshot, VaadinIcon.SHIELD, I18n.t("admission.prospect.field.consent"),
                Boolean.TRUE.equals(prospect.getContactConsent())
                        ? I18n.t("admission.prospect.consent.given") : I18n.t("admission.prospect.consent.none"));
        addFieldToGrid(snapshot, VaadinIcon.CALENDAR, I18n.t("admission.prospect.field.consent.date"),
                PilotGridColumns.dateTime(prospect.getConsentDate()));

        VerticalLayout content = PilotDialogLayout.stack();
        content.add(createSection(I18n.t("admission.prospect.details.section.consent"), snapshot),
                new HorizontalLayout(record), AdmissionTrail.list(detail.getConsentEvents(), this::consentRow));
        return content;
    }

    private Component consentRow(AdmissionProspectConsentEventDto event) {
        List<Component> items = new ArrayList<>();
        items.add(AdmissionTrail.note(PilotGridColumns.dateTime(event.getOccurredAt())));
        items.add(PilotEnumTag.of(event.getConsentType(), "admission.consent.type"));
        items.add(new Span(I18n.t(Boolean.TRUE.equals(event.getGranted())
                ? "admission.prospect.dialog.consent.granted" : "admission.prospect.dialog.consent.withdrawn")));
        if (event.getChannel() != null) {
            items.add(new Span(event.getChannel()));
        }
        return AdmissionTrail.row(items.toArray(new Component[0]));
    }

}
