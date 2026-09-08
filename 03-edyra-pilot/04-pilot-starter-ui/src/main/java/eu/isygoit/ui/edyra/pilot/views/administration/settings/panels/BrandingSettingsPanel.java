package eu.isygoit.ui.edyra.pilot.views.administration.settings.panels;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.ValidationResult;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;

public class BrandingSettingsPanel extends BaseSettingsPanel {

    private TextField logoUrlField;
    private TextField faviconUrlField;
    private TextField primaryColorField;
    private TextField secondaryColorField;
    private TextField loginBackgroundField;
    private Checkbox showPoweredByCheck;

    public BrandingSettingsPanel(SettingsDto settings) {
        super(settings);
    }

    @Override
    protected void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );
        form.addClassName("settings-form");

        logoUrlField = new TextField(I18n.t("settings.branding.logoUrl"));
        logoUrlField.setPlaceholder(I18n.t("settings.branding.logoUrl.placeholder"));
        faviconUrlField = new TextField(I18n.t("settings.branding.faviconUrl"));
        faviconUrlField.setPlaceholder(I18n.t("settings.branding.faviconUrl.placeholder"));
        primaryColorField = new TextField(I18n.t("settings.branding.primaryColor"));
        primaryColorField.setPlaceholder("#2563eb");
        secondaryColorField = new TextField(I18n.t("settings.branding.secondaryColor"));
        secondaryColorField.setPlaceholder("#0891b2");
        loginBackgroundField = new TextField(I18n.t("settings.branding.loginBackground"));
        loginBackgroundField.setPlaceholder(I18n.t("settings.branding.loginBackground.placeholder"));
        showPoweredByCheck = new Checkbox(I18n.t("settings.branding.showPoweredBy"));

        form.add(logoUrlField, faviconUrlField);
        form.add(primaryColorField, secondaryColorField);
        form.add(loginBackgroundField);
        form.setColspan(loginBackgroundField, 2);
        form.add(showPoweredByCheck);
        form.setColspan(showPoweredByCheck, 2);

        add(form);
    }

    @Override
    protected void bindFields() {
        binder.forField(logoUrlField).bind(SettingsDto::getLogoUrl, SettingsDto::setLogoUrl);
        binder.forField(faviconUrlField).bind(SettingsDto::getFaviconUrl, SettingsDto::setFaviconUrl);
        binder.forField(primaryColorField)
                .withValidator((value, ctx) -> {
                    if (value != null && !value.matches("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$")) {
                        return ValidationResult.error(I18n.t("settings.error.invalidColor"));
                    }
                    return ValidationResult.ok();
                })
                .bind(SettingsDto::getPrimaryColor, SettingsDto::setPrimaryColor);
        binder.forField(secondaryColorField)
                .withValidator((value, ctx) -> {
                    if (value != null && !value.matches("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$")) {
                        return ValidationResult.error(I18n.t("settings.error.invalidColor"));
                    }
                    return ValidationResult.ok();
                })
                .bind(SettingsDto::getSecondaryColor, SettingsDto::setSecondaryColor);
        binder.forField(loginBackgroundField).bind(SettingsDto::getLoginBackgroundImage, SettingsDto::setLoginBackgroundImage);
        binder.forField(showPoweredByCheck).bind(SettingsDto::isShowPoweredBy, SettingsDto::setShowPoweredBy);
    }
}