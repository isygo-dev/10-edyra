package eu.isygoit.ui.edyra.pilot.views.common;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.tabs.TabSheet;
import eu.isygoit.ui.common.dialog.BaseActionDialog;

public abstract class PilotActionDialog extends BaseActionDialog {

    protected PilotActionDialog(String title, Runnable onSuccess) {
        super(title, onSuccess);
    }

    protected PilotActionDialog(String title) {
        super(title);
    }

    @Override
    public void add(Component... components) {
        TabSheet tabs = getChildren()
                .filter(TabSheet.class::isInstance)
                .map(TabSheet.class::cast)
                .findFirst()
                .orElse(null);

        for (Component component : components) {
            if (PilotDialogTabs.containsTabs(component)) {
                super.add(component);
                continue;
            }
            if (tabs == null) {
                tabs = PilotDialogTabs.create();
                super.add(tabs);
            }
            PilotDialogTabs.addContent(tabs, component,
                    eu.isygoit.i18n.I18n.t("pilot.dialog.tab.general"));
        }
    }
}
