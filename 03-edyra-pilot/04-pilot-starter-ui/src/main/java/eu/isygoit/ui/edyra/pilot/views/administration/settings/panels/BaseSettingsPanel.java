package eu.isygoit.ui.edyra.pilot.views.administration.settings.panels;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.binder.Binder;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;

/**
 * Base class for all settings panels.
 * Each panel manages its own fields and binder, sharing the same SettingsDto instance.
 */
public abstract class BaseSettingsPanel extends VerticalLayout {

    protected final SettingsDto settings;
    protected final Binder<SettingsDto> binder;

    protected BaseSettingsPanel(SettingsDto settings) {
        this.settings = settings != null ? settings : new SettingsDto();
        this.binder = new Binder<>(SettingsDto.class);

        setPadding(true);
        setSpacing(true);
        setWidthFull();
        addClassName("settings-panel");

        // Per-panel heading
        String titleKey = getTitleKey();
        if (titleKey != null && !titleKey.isBlank()) {
            H3 title = new H3(I18n.t(titleKey));
            title.addClassName("settings-panel-title");
            add(title);
        }

        buildForm();
        bindFields();
        binder.readBean(this.settings);
    }

    /** i18n key for the panel heading, or {@code null} to skip. */
    protected String getTitleKey() {
        return null;
    }

    /** Build the form components and layout. */
    protected abstract void buildForm();

    /** Configure the binder for this panel's fields. */
    protected abstract void bindFields();

    /**
     * Validate and write the current field values to the shared settings DTO.
     *
     * @return true if valid and written, false otherwise.
     */
    public boolean validateAndWrite() {
        return binder.writeBeanIfValid(settings);
    }

    /** Re-read the shared bean into this panel's fields (e.g. after save or discard). */
    public void refresh() {
        binder.readBean(settings);
    }

    /** @return true if any bound field differs from the underlying bean. */
    public boolean isDirty() {
        return binder.hasChanges();
    }

    /** Called when settings are saved successfully (override for UI feedback). */
    public void onSaveSuccess() {
        // default: clear the dirty marker
        binder.setBean(settings);
    }

    /** Called when settings save is discarded (override for UI feedback). */
    public void onDiscard() {
        refresh();
    }
}