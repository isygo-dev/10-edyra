package eu.isygoit.ui.edyra.hub.nav;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.INavRegistry;

import java.util.List;

public final class EdyraHubNavRegistry implements INavRegistry {

    public static final List<NavTarget> ALL = List.of(
            // ─── Aperçu ──────────────────────────────────────────────
            new NavTarget("edyra.hub.nav.dashboard", "edyra-hub/dashboard", VaadinIcon.HOME, "edyra-hub"),
            new NavTarget("edyra.hub.nav.logs", "edyra-hub/logs", VaadinIcon.FILE_TEXT, "edyra-hub"),

            // ─── Connecteurs ──────────────────────────────────────────
            new NavTarget("edyra.hub.nav.connectors", "edyra-hub/connectors", VaadinIcon.PUZZLE_PIECE, "edyra-hub"),
            new NavTarget("edyra.hub.nav.ent", "edyra-hub/ent", VaadinIcon.BUILDING, "edyra-hub"),
            new NavTarget("edyra.hub.nav.accounting", "edyra-hub/accounting", VaadinIcon.MONEY, "edyra-hub"),
            new NavTarget("edyra.hub.nav.messaging", "edyra-hub/messaging", VaadinIcon.ENVELOPE, "edyra-hub"),
            new NavTarget("edyra.hub.nav.external.dashboards", "edyra-hub/external-dashboards", VaadinIcon.DASHBOARD, "edyra-hub"),

            // ─── API & Développeurs ──────────────────────────────────
            new NavTarget("edyra.hub.nav.api", "edyra-hub/api", VaadinIcon.CODE, "edyra-hub"),
            new NavTarget("edyra.hub.nav.webhooks", "edyra-hub/webhooks", VaadinIcon.CONNECT, "edyra-hub"),
            new NavTarget("edyra.hub.nav.api.keys", "edyra-hub/api-keys", VaadinIcon.KEY, "edyra-hub"),
            new NavTarget("edyra.hub.nav.docs", "edyra-hub/docs", VaadinIcon.BOOK, "edyra-hub"),

            // ─── Sécurité & Synchronisation ──────────────────────────
            new NavTarget("edyra.hub.nav.sso", "edyra-hub/sso", VaadinIcon.SHIELD, "edyra-hub"),
            new NavTarget("edyra.hub.nav.sync", "edyra-hub/sync", VaadinIcon.REFRESH, "edyra-hub"),
            new NavTarget("edyra.hub.nav.encryption", "edyra-hub/encryption", VaadinIcon.LOCK, "edyra-hub"),

            // ─── Paramètres ───────────────────────────────────────────
            new NavTarget("edyra.hub.nav.settings", "edyra-hub/settings", VaadinIcon.COG, "edyra-hub"),
            new NavTarget("edyra.hub.nav.profile", "edyra-hub/profile", VaadinIcon.USER, "edyra-hub")
    );

    @Override
    public String moduleLabelKey(String moduleKey) {
        return "common.nav.module." + moduleKey;
    }

    @Override
    public List<NavTarget> getAll() {
        return ALL;
    }
}