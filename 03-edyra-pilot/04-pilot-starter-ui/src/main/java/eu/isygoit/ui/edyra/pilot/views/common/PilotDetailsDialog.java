package eu.isygoit.ui.edyra.pilot.views.common;

import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.TabbedDetailsViewDialog;

/**
 * Pilot localization adapter for the shared read-only tabbed dialog base
 * (width, audit and file-metadata tabs come from the base).
 */
public abstract class PilotDetailsDialog extends TabbedDetailsViewDialog {

    protected PilotDetailsDialog(String title) {
        super(
                title,
                I18n.t("pilot.dialog.tab.details"),
                I18n.t("pilot.dialog.tab.section"));
    }
}
