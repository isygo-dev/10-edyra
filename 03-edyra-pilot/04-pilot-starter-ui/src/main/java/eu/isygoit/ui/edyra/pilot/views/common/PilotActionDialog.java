package eu.isygoit.ui.edyra.pilot.views.common;

import eu.isygoit.ui.common.dialog.BaseActionDialog;

/**
 * Pilot adapter for the shared action dialog base. Content is added as is:
 * dialogs with several logical groups build their own {@code TabSheet}, small
 * forms stay a single plain form (see {@link PilotDialogLayout}).
 */
public abstract class PilotActionDialog extends BaseActionDialog {

    protected PilotActionDialog(String title, Runnable onSuccess) {
        super(title, onSuccess);
    }

    protected PilotActionDialog(String title) {
        super(title);
    }
}
