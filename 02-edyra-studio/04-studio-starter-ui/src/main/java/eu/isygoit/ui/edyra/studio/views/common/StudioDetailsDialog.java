package eu.isygoit.ui.edyra.studio.views.common;

import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.TabbedDetailsViewDialog;

/**
 * Studio localization adapter for the shared read-only tabbed dialog base
 * (width, audit and file-metadata tabs come from the base).
 */
public abstract class StudioDetailsDialog extends TabbedDetailsViewDialog {

    protected StudioDetailsDialog(String title) {
        super(
                title,
                I18n.t("studio.dialog.tab.details"),
                I18n.t("studio.dialog.tab.section"));
    }
}
