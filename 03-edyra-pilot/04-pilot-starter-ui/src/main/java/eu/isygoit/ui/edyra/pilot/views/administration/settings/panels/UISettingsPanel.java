package eu.isygoit.ui.edyra.pilot.views.administration.settings.panels;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;

public class UISettingsPanel extends BaseSettingsPanel {

    private ComboBox<String> defaultThemeCombo;
    private Checkbox compactLayoutCheck;
    private Checkbox showTipsCheck;
    private ComboBox<String> menuCollapseCombo;

    public UISettingsPanel(SettingsDto settings) {
        super(settings);
    }

    @Override
    protected String getTitleKey() {
        return "settings.ui.title";
    }

    @Override
    protected void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );
        form.addClassName("settings-form");

        defaultThemeCombo = new ComboBox<>(I18n.t("settings.ui.defaultTheme"));
        defaultThemeCombo.setItems("LIGHT", "DARK", "SYSTEM");
        compactLayoutCheck = new Checkbox(I18n.t("settings.ui.compactLayout"));
        showTipsCheck = new Checkbox(I18n.t("settings.ui.showTips"));
        menuCollapseCombo = new ComboBox<>(I18n.t("settings.ui.menuCollapseMode"));
        menuCollapseCombo.setItems("EXPANDED", "COLLAPSED", "AUTO");

        form.add(defaultThemeCombo, compactLayoutCheck);
        form.add(showTipsCheck, menuCollapseCombo);

        add(form);
    }

    @Override
    protected void bindFields() {
        binder.forField(defaultThemeCombo).bind(SettingsDto::getDefaultTheme, SettingsDto::setDefaultTheme);
        binder.forField(compactLayoutCheck).bind(SettingsDto::isCompactLayout, SettingsDto::setCompactLayout);
        binder.forField(showTipsCheck).bind(SettingsDto::isShowTips, SettingsDto::setShowTips);
        binder.forField(menuCollapseCombo).bind(SettingsDto::getMenuCollapseMode, SettingsDto::setMenuCollapseMode);
    }
}