package eu.isygoit.ui.edyra.pilot.views.administration.settings.panels;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Paragraph;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;

public class LocalizationSettingsPanel extends BaseSettingsPanel {

    private ComboBox<String> timeFormatCombo;

    public LocalizationSettingsPanel(SettingsDto settings) {
        super(settings);
    }

    @Override
    protected String getTitleKey() {
        return "settings.localization.title";
    }

    @Override
    protected void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );
        form.addClassName("settings-form");

        timeFormatCombo = new ComboBox<>(I18n.t("settings.localization.timeFormat"));
        timeFormatCombo.setItems("HH:mm", "hh:mm a", "HH:mm:ss", "hh:mm:ss a");
        timeFormatCombo.setAllowCustomValue(true);
        timeFormatCombo.setHelperText(I18n.t("settings.localization.timeFormat.helper"));
        timeFormatCombo.setWidthFull();

        form.add(timeFormatCombo);
        form.setColspan(timeFormatCombo, 2);

        Paragraph note = new Paragraph(I18n.t("settings.localization.note"));
        note.addClassName("settings-note");
        form.add(note);
        form.setColspan(note, 2);

        add(form);
    }

    @Override
    protected void bindFields() {
        binder.forField(timeFormatCombo)
                .bind(SettingsDto::getTimeFormat, SettingsDto::setTimeFormat);
    }
}