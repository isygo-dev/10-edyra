package eu.isygoit.ui.edyra.pilot.views.administration.settings;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SettingsService;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.administration.settings.panels.*;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/settings", layout = EdyraPilotMainLayout.class)
@PageTitle("Paramètres")
@PermitAll
public class SettingsView extends ManagementVerticalView {

    private final SettingsService service;
    private final SettingsDto settings;
    private final Map<Tab, BaseSettingsPanel> panelMap = new LinkedHashMap<>();

    private final Tabs tabs = new Tabs();
    private final VerticalLayout tabContent = new VerticalLayout();

    @Autowired
    public SettingsView(SettingsService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("settings-view");
        addClassName("management-view");

        settings = service.getSettings();

        // Header
        Div headerBlock = new Div();
        headerBlock.addClassName("settings-header");
        H2 header = new H2(I18n.t("settings.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        Paragraph subtitle = new Paragraph(I18n.t("settings.view.subtitle"));
        subtitle.addClassName("settings-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // Create tabs and panels
        Tab generalTab = buildTab(VaadinIcon.COG, I18n.t("settings.tab.general"));
        Tab brandingTab = buildTab(VaadinIcon.PALETTE, I18n.t("settings.tab.branding"));
        Tab notificationsTab = buildTab(VaadinIcon.BELL, I18n.t("settings.tab.notifications"));
        Tab securityTab = buildTab(VaadinIcon.LOCK, I18n.t("settings.tab.security"));
        Tab integrationsTab = buildTab(VaadinIcon.PUZZLE_PIECE, I18n.t("settings.tab.integrations"));
        Tab reportsTab = buildTab(VaadinIcon.CHART, I18n.t("settings.tab.reports"));
        Tab uiTab = buildTab(VaadinIcon.DESKTOP, I18n.t("settings.tab.ui"));
        Tab advancedTab = buildTab(VaadinIcon.TOOLS, I18n.t("settings.tab.advanced"));

        // Instantiate panels
        GeneralSettingsPanel generalPanel = new GeneralSettingsPanel(settings);
        BrandingSettingsPanel brandingPanel = new BrandingSettingsPanel(settings);
        NotificationsSettingsPanel notificationsPanel = new NotificationsSettingsPanel(settings);
        SecuritySettingsPanel securityPanel = new SecuritySettingsPanel(settings);
        IntegrationsSettingsPanel integrationsPanel = new IntegrationsSettingsPanel(settings);
        ReportsSettingsPanel reportsPanel = new ReportsSettingsPanel(settings);
        UISettingsPanel uiPanel = new UISettingsPanel(settings);
        AdvancedSettingsPanel advancedPanel = new AdvancedSettingsPanel(settings);

        // Map tabs to panels
        panelMap.put(generalTab, generalPanel);
        panelMap.put(brandingTab, brandingPanel);
        panelMap.put(notificationsTab, notificationsPanel);
        panelMap.put(securityTab, securityPanel);
        panelMap.put(integrationsTab, integrationsPanel);
        panelMap.put(reportsTab, reportsPanel);
        panelMap.put(uiTab, uiPanel);
        panelMap.put(advancedTab, advancedPanel);

        tabs.add(generalTab, brandingTab, notificationsTab, securityTab,
                integrationsTab, reportsTab, uiTab, advancedTab);
        tabs.setSelectedTab(generalTab);
        tabs.setWidthFull();
        tabs.addClassName("settings-tabs");
        add(tabs);

        tabContent.setPadding(false);
        tabContent.setSpacing(false);
        tabContent.setWidthFull();
        add(tabContent);

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            BaseSettingsPanel panel = panelMap.get(event.getSelectedTab());
            if (panel != null) {
                tabContent.add(panel);
            }
        });

        // Show initial tab
        tabContent.add(panelMap.get(generalTab));

        // Save button
        Button saveButton = new Button(I18n.t("settings.save.button"), VaadinIcon.CHECK.create());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> saveSettings());

        HorizontalLayout footer = new HorizontalLayout(saveButton);
        footer.setWidthFull();
        footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        footer.addClassName(LumoUtility.Padding.Top.LARGE);
        footer.addClassName("settings-footer");
        add(footer);
    }

    private Tab buildTab(VaadinIcon icon, String label) {
        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("tab-icon");
        Span labelSpan = new Span(label);
        HorizontalLayout layout = new HorizontalLayout(iconComponent, labelSpan);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setSpacing(true);
        return new Tab(layout);
    }

    private void saveSettings() {
        boolean allValid = true;
        for (BaseSettingsPanel panel : panelMap.values()) {
            if (!panel.validateAndWrite()) {
                allValid = false;
                break;
            }
        }

        if (allValid) {
            try {
                service.saveSettings(settings);
                // Notify all panels of successful save (e.g., to clear dirty state)
                for (BaseSettingsPanel panel : panelMap.values()) {
                    panel.onSaveSuccess();
                }
                Notification.show(I18n.t("settings.save.success"), 3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception e) {
                Notification.show(I18n.t("settings.save.error", e.getMessage()), 5000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        } else {
            Notification.show(I18n.t("settings.save.invalid"), 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
        }
    }
}