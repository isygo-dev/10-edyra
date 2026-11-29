package eu.isygoit.ui.edyra.studio.views.common;

import eu.isygoit.ui.common.dialog.BaseActionDialog;

/**
 * Studio adapter for the shared action dialog base. Content is added as is:
 * dialogs with several logical groups build their own {@code TabSheet}, small
 * forms stay a single plain form (see {@link StudioDialogLayout}).
 */
public abstract class StudioActionDialog extends BaseActionDialog {

    protected StudioActionDialog(String title, Runnable onSuccess) {
        super(title, onSuccess);
    }

    protected StudioActionDialog(String title) {
        super(title);
    }
}
