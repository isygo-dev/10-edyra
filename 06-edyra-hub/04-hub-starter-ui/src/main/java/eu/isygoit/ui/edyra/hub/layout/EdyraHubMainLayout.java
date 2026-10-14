package eu.isygoit.ui.edyra.hub.layout;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.CollapsibleNavSection;
import eu.isygoit.ui.common.layout.BaseMainLayout;

import java.util.List;

@CssImport("./styles/edyra-hub.css")
public class EdyraHubMainLayout extends BaseMainLayout {

    @Override
    protected String getModuleKey() {
        return "edyra-hub";
    }

    @Override
    protected String getTitle() {
        return I18n.t("edyra.hub.layout.title");
    }

    @Override
    protected Component createDrawerContent() {
        // ─── Aperçu ──────────────────────────────────────────────────
        SideNav overview = new SideNav();
        overview.addItem(navItem(I18n.t("edyra.hub.nav.dashboard"), "edyra-hub/dashboard", VaadinIcon.HOME));
        overview.addItem(navItem(I18n.t("edyra.hub.nav.logs"), "edyra-hub/logs", VaadinIcon.FILE_TEXT));

        // ─── Connecteurs ──────────────────────────────────────────────
        CollapsibleNavSection connectorsSection = new CollapsibleNavSection(
                I18n.t("edyra.hub.section.connectors"), VaadinIcon.CONNECT,
                navItem(I18n.t("edyra.hub.nav.connectors"), "edyra-hub/connectors", VaadinIcon.PUZZLE_PIECE),
                navItem(I18n.t("edyra.hub.nav.ent"), "edyra-hub/ent", VaadinIcon.BUILDING),
                navItem(I18n.t("edyra.hub.nav.accounting"), "edyra-hub/accounting", VaadinIcon.MONEY),
                navItem(I18n.t("edyra.hub.nav.messaging"), "edyra-hub/messaging", VaadinIcon.ENVELOPE),
                navItem(I18n.t("edyra.hub.nav.external.dashboards"), "edyra-hub/external-dashboards", VaadinIcon.DASHBOARD)
        );

        // ─── API & Développeurs ──────────────────────────────────────
        CollapsibleNavSection apiSection = new CollapsibleNavSection(
                I18n.t("edyra.hub.section.api"), VaadinIcon.CODE,
                navItem(I18n.t("edyra.hub.nav.api"), "edyra-hub/api", VaadinIcon.CODE),
                navItem(I18n.t("edyra.hub.nav.webhooks"), "edyra-hub/webhooks", VaadinIcon.CONNECT),
                navItem(I18n.t("edyra.hub.nav.api.keys"), "edyra-hub/api-keys", VaadinIcon.KEY),
                navItem(I18n.t("edyra.hub.nav.docs"), "edyra-hub/docs", VaadinIcon.BOOK)
        );

        // ─── Sécurité & Synchronisation ──────────────────────────────
        CollapsibleNavSection securitySection = new CollapsibleNavSection(
                I18n.t("edyra.hub.section.security"), VaadinIcon.SHIELD,
                navItem(I18n.t("edyra.hub.nav.sso"), "edyra-hub/sso", VaadinIcon.SHIELD),
                navItem(I18n.t("edyra.hub.nav.sync"), "edyra-hub/sync", VaadinIcon.REFRESH),
                navItem(I18n.t("edyra.hub.nav.encryption"), "edyra-hub/encryption", VaadinIcon.LOCK)
        );

        // ─── Paramètres ───────────────────────────────────────────────
        CollapsibleNavSection settingsSection = new CollapsibleNavSection(
                I18n.t("edyra.hub.section.settings"), VaadinIcon.COG,
                navItem(I18n.t("edyra.hub.nav.settings"), "edyra-hub/settings", VaadinIcon.COG),
                navItem(I18n.t("edyra.hub.nav.profile"), "edyra-hub/profile", VaadinIcon.USER)
        );

        // Accordéon : une section ouverte ferme les autres
        List<CollapsibleNavSection> sections = List.of(connectorsSection, apiSection, securitySection, settingsSection);
        sections.forEach(section -> section.setOtherSections(sections));
        connectorsSection.expand();

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setSizeUndefined();
        layout.setWidthFull();
        layout.add(overview, connectorsSection, apiSection, securitySection, settingsSection);

        Scroller scroller = new Scroller(layout);
        scroller.setSizeFull();
        return scroller;
    }
}