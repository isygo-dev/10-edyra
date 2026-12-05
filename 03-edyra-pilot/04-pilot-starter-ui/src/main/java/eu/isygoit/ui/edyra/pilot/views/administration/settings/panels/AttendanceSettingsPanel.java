package eu.isygoit.ui.edyra.pilot.views.administration.settings.panels;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.data.validator.IntegerRangeValidator;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;

import java.util.HashMap;
import java.util.Map;

public class AttendanceSettingsPanel extends BaseSettingsPanel {

    private static final String CORRECTION_WINDOW_SETTING = "attendance.correction-window-days";
    private static final int DEFAULT_CORRECTION_WINDOW_DAYS = 7;

    private IntegerField correctionWindowDays;

    public AttendanceSettingsPanel(SettingsDto settings) {
        super(settings);
    }

    @Override
    protected VaadinIcon getSectionIcon() {
        return VaadinIcon.CLIPBOARD_CHECK;
    }

    @Override
    protected String getSectionTitleKey() {
        return "settings.attendance.title";
    }

    @Override
    protected void buildForm() {
        correctionWindowDays = new IntegerField(I18n.t("settings.attendance.correction-window-days"));
        correctionWindowDays.setRequiredIndicatorVisible(true);
        correctionWindowDays.setMin(0);
        correctionWindowDays.setMax(3650);
        correctionWindowDays.setStepButtonsVisible(true);
        correctionWindowDays.setHelperText(I18n.t("settings.attendance.correction-window-help"));
        form.add(correctionWindowDays);
    }

    @Override
    protected void bindFields() {
        binder.forField(correctionWindowDays)
                .asRequired(I18n.t("settings.attendance.correction-window-range"))
                .withValidator(new IntegerRangeValidator(
                        I18n.t("settings.attendance.correction-window-range"), 0, 3650))
                .bind(AttendanceSettingsPanel::readCorrectionWindowDays,
                        AttendanceSettingsPanel::writeCorrectionWindowDays);
    }

    private static Integer readCorrectionWindowDays(SettingsDto settings) {
        Map<String, String> extraSettings = settings.getExtraSettings();
        String value = extraSettings == null ? null : extraSettings.get(CORRECTION_WINDOW_SETTING);
        if (value == null || value.isBlank()) {
            return DEFAULT_CORRECTION_WINDOW_DAYS;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("Invalid attendance correction window setting.", exception);
        }
    }

    private static void writeCorrectionWindowDays(SettingsDto settings, Integer days) {
        Map<String, String> extraSettings = settings.getExtraSettings() == null
                ? new HashMap<>() : new HashMap<>(settings.getExtraSettings());
        extraSettings.put(CORRECTION_WINDOW_SETTING, String.valueOf(days));
        settings.setExtraSettings(extraSettings);
    }
}
