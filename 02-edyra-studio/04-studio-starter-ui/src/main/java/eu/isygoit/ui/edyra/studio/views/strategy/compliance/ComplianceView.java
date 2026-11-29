package eu.isygoit.ui.edyra.studio.views.strategy.compliance;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.FloatingRefreshButton;
import eu.isygoit.ui.common.component.PageHeader;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.strategy.compliance.panels.*;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/compliance", layout = EdyraStudioMainLayout.class)
@PermitAll
public class ComplianceView extends ManagementVerticalView implements HasDynamicTitle, AfterNavigationObserver {

    // ─── Domain APIs ─────────────────────────────────────────────────
    private final ComplianceServiceApi complianceService;
    private final AuditLogServiceApi auditLogService;
    private final RetentionPolicyServiceApi retentionPolicyService;
    private final RiskAssessmentServiceApi riskAssessmentService;
    private final IncidentServiceApi incidentService;
    private final AnnexServiceApi annexService;
    private final Tabs tabs;
    private final VerticalLayout tabContent = new VerticalLayout();
    // Panels
    private final GeneralSettingsPanel generalPanel;
    private final ComplianceListPanel compliancePanel;
    private final AuditLogPanel auditLogPanel;
    private final RetentionPolicyPanel retentionPolicyPanel;
    private final RiskAssessmentPanel riskAssessmentPanel;
    private final IncidentPanel incidentPanel;
    // Stats
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();
    private Tab generalTab;
    private Tab complianceTab;
    private Tab auditLogTab;
    private Tab retentionTab;
    private Tab riskTab;
    private Tab incidentTab;

    @Autowired
    public ComplianceView(ComplianceServiceApi complianceService,
                          AuditLogServiceApi auditLogService,
                          RetentionPolicyServiceApi retentionPolicyService,
                          RiskAssessmentServiceApi riskAssessmentService,
                          IncidentServiceApi incidentService,
                          AnnexServiceApi annexService) {
        this.complianceService = complianceService;
        this.auditLogService = auditLogService;
        this.retentionPolicyService = retentionPolicyService;
        this.riskAssessmentService = riskAssessmentService;
        this.incidentService = incidentService;
        this.annexService = annexService;

        setSizeFull();
        // Chrome, padding and responsive behaviour come from the shared
        // .administration-view rules — do NOT set Vaadin's own padding or
        // spacing, they would fight the container-query-driven CSS.
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("compliance-view");

        // ─── Header — same markup as AdministrationView / SettingsView ─
        PageHeader headerBlock = new PageHeader("compliance.view.title", "compliance.view.subtitle");
        add(headerBlock);

        // ─── Stats row ──────────────────────────────────────────────
        buildStatsRow();
        add(statsContainer);

        // ─── Panels — each receives its own domain API ──────────────
        generalPanel = new GeneralSettingsPanel();
        compliancePanel = new ComplianceListPanel(complianceService, this::updateStats);
        auditLogPanel = new AuditLogPanel(auditLogService);
        retentionPolicyPanel = new RetentionPolicyPanel(retentionPolicyService, this::updateStats);
        riskAssessmentPanel = new RiskAssessmentPanel(riskAssessmentService, this::updateStats);
        incidentPanel = new IncidentPanel(incidentService, annexService, this::updateStats);

        // ─── Tabs ───────────────────────────────────────────────────
        tabs = new Tabs();
        tabs.addClassName("administration-tabs");
        generalTab = buildTab(VaadinIcon.COG, I18n.t("compliance.tab.general"));
        complianceTab = buildTab(VaadinIcon.SHIELD, I18n.t("compliance.tab.compliance"));
        auditLogTab = buildTab(VaadinIcon.CLIPBOARD, I18n.t("compliance.tab.audit"));
        retentionTab = buildTab(VaadinIcon.CALENDAR_CLOCK, I18n.t("compliance.tab.retention"));
        riskTab = buildTab(VaadinIcon.EXCLAMATION_CIRCLE, I18n.t("compliance.tab.risk"));
        incidentTab = buildTab(VaadinIcon.WARNING, I18n.t("compliance.tab.incident"));
        tabs.add(generalTab, complianceTab, auditLogTab, retentionTab, riskTab, incidentTab);
        tabs.setSelectedTab(generalTab);

        tabContent.add(generalPanel);
        tabContent.setPadding(false);
        tabContent.setSpacing(false);
        tabContent.setWidthFull();
        tabContent.addClassName("administration-tab-content");

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            Tab selected = event.getSelectedTab();
            if (selected.equals(generalTab)) {
                tabContent.add(generalPanel);
            } else if (selected.equals(complianceTab)) {
                tabContent.add(compliancePanel);
                compliancePanel.refresh();
            } else if (selected.equals(auditLogTab)) {
                tabContent.add(auditLogPanel);
                auditLogPanel.refresh();
            } else if (selected.equals(retentionTab)) {
                tabContent.add(retentionPolicyPanel);
                retentionPolicyPanel.refresh();
            } else if (selected.equals(riskTab)) {
                tabContent.add(riskAssessmentPanel);
                riskAssessmentPanel.refresh();
            } else if (selected.equals(incidentTab)) {
                tabContent.add(incidentPanel);
                incidentPanel.refresh();
            }
        });

        add(tabs, tabContent, new FloatingRefreshButton(this::refreshActiveTab));

        // Initial stats
        updateStats();
    }

    /**
     * Reloads the panel of the currently selected tab (stats only for the general tab).
     */
    private void refreshActiveTab() {
        Tab selected = tabs.getSelectedTab();
        if (selected == null || selected.equals(generalTab)) {
            updateStats();
        } else if (selected.equals(complianceTab)) {
            compliancePanel.refresh();
        } else if (selected.equals(auditLogTab)) {
            auditLogPanel.refresh();
        } else if (selected.equals(retentionTab)) {
            retentionPolicyPanel.refresh();
        } else if (selected.equals(riskTab)) {
            riskAssessmentPanel.refresh();
        } else if (selected.equals(incidentTab)) {
            incidentPanel.refresh();
        }
    }

    @Override
    public String getPageTitle() {
        return I18n.t("compliance.view.title");
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        event.getLocation().getQueryParameters().getSingleParameter("briefId")
                .ifPresent(value -> {
                    tabs.setSelectedTab(incidentTab);
                    incidentPanel.openBriefIncident(value);
                });
    }

    private Tab buildTab(VaadinIcon icon, String label) {
        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("tab-icon");
        HorizontalLayout layout = new HorizontalLayout(iconComponent, new Span(label));
        layout.setAlignItems(Alignment.CENTER);
        layout.setSpacing(true);
        Tab tab = new Tab(layout);
        // Same tooltip contract as AdministrationView: the label must stay
        // discoverable once the strip scrolls on a narrow screen.
        tab.getElement().setAttribute("title", label);
        return tab;
    }

    private void buildStatsRow() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("stats-grid--compact");
        statsRow.setWidthFull();
        // Gap and column count come from .stats-row (CSS grid); Vaadin's own
        // spacing/justification apply to flex rows and would fight it.
        statsRow.setSpacing(false);
        statsRow.setPadding(false);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
    }

    private void updateStats() {
        statsRow.removeAll();

        // ✅ Each count comes from the API that owns that domain
        int complianceCount = safe(() -> complianceService.findAllList().getBody().size());
        int auditCount = safe(() -> complianceService.findAllList().getBody().size());
        int retentionCount = safe(() -> retentionPolicyService.findAllList().getBody().size());
        int riskCount = safe(() -> riskAssessmentService.findAllList().getBody().size());
        int incidentCount = safe(() -> incidentService.findAllList().getBody().size());

        statsRow.add(createStatCard(I18n.t("compliance.stats.compliance"),
                String.valueOf(complianceCount), VaadinIcon.SHIELD));
        statsRow.add(createStatCard(I18n.t("compliance.stats.audit"),
                String.valueOf(auditCount), VaadinIcon.CLIPBOARD));
        statsRow.add(createStatCard(I18n.t("compliance.stats.retention"),
                String.valueOf(retentionCount), VaadinIcon.CALENDAR_CLOCK));
        statsRow.add(createStatCard(I18n.t("compliance.stats.risk"),
                String.valueOf(riskCount), VaadinIcon.EXCLAMATION_CIRCLE));
        statsRow.add(createStatCard(I18n.t("compliance.stats.incident"),
                String.valueOf(incidentCount), VaadinIcon.WARNING));
    }

    /**
     * Guarded count — a failing remote call shows 0 instead of breaking the view.
     */
    private int safe(java.util.function.IntSupplier supplier) {
        try {
            return supplier.getAsInt();
        } catch (Exception e) {
            log.warn("Failed to load compliance stat", e);
            return 0;
        }
    }

    private Component createStatCard(String label, String value, VaadinIcon icon) {
        // .stat-card already carries the full surface treatment (background,
        // border, radius, shadow, hover); stacking .card on top of it only
        // duplicated those declarations and the hover lift.
        Div card = new Div();
        card.addClassName("stat-card");

        Div iconWrap = new Div(icon.create());
        iconWrap.addClassName("stat-card__icon");

        Div valueDiv = new Div();
        valueDiv.setText(value);
        valueDiv.addClassName("stat-card__value");

        Div labelDiv = new Div();
        labelDiv.setText(label);
        labelDiv.addClassName("stat-card__label");

        VerticalLayout layout = new VerticalLayout(iconWrap, valueDiv, labelDiv);
        layout.addClassName("stat-card__content");
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setAlignItems(Alignment.START);
        card.add(layout);
        return card;
    }
}