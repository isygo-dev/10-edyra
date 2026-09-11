package eu.isygoit.ui.edyra.pilot.views.administration.settings.panels;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.binder.Binder;
import eu.isygoit.dto.data.SettingsDto;

/**
 * Base class for all settings panels.
 * Each panel manages its own fields and binder, sharing the same SettingsDto instance.
 */
public abstract class BaseSettingsPanel extends VerticalLayout {

    protected final SettingsDto settings;
    protected final Binder<SettingsDto> binder;

    public BaseSettingsPanel(SettingsDto settings) {
        this.settings = settings;
        this.binder = new Binder<>(SettingsDto.class);
        setPadding(true);
        setSpacing(true);
        addClassName("settings-panel");
        buildForm();
        bindFields();
        binder.readBean(settings);
    }

    /**
     * Build the form components and layout.
     */
    protected abstract void buildForm();

    /**
     * Configure the binder for this panel's fields.
     */
    protected abstract void bindFields();

    /**
     * Validate and write the current field values to the shared settings DTO.
     *
     * @return true if valid and written, false otherwise.
     */
    public boolean validateAndWrite() {
        return binder.writeBeanIfValid(settings);
    }

    /**
     * Optional: called when settings are saved successfully (e.g., for UI feedback).
     */
    public void onSaveSuccess() {
        // Override if needed
    }
}