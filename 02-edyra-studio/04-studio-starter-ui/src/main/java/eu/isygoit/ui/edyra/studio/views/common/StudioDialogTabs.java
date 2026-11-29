package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.tabs.Tabs;
import eu.isygoit.i18n.I18n;

public final class StudioDialogTabs {

    private StudioDialogTabs() {
    }

    public static TabSheet create() {
        TabSheet tabs = new TabSheet();
        tabs.addClassName("wams-dialog-tabs");
        return tabs;
    }

    public static void addContent(TabSheet tabs, Component content) {
        addContent(tabs, content, I18n.t("studio.dialog.tab.details"));
    }

    public static void addContent(TabSheet tabs, Component content, String firstTabLabel) {
        long existingTabs = tabs.getChildren()
                .filter(Tabs.class::isInstance)
                .map(Tabs.class::cast)
                .mapToLong(childTabs -> childTabs.getChildren().count())
                .findFirst()
                .orElse(0);
        String label = existingTabs == 0
                ? firstTabLabel
                : I18n.t("studio.dialog.tab.section") + " " + (existingTabs + 1);

        VerticalLayout page = new VerticalLayout(content);
        page.setPadding(false);
        page.setSpacing(false);
        page.setWidthFull();
        page.addClassName("wams-dialog-tab-content");
        tabs.add(label, page);
    }

    public static boolean containsTabs(Component component) {
        return component instanceof TabSheet
                || component instanceof Tabs
                || component.getChildren().anyMatch(StudioDialogTabs::containsTabs);
    }
}
