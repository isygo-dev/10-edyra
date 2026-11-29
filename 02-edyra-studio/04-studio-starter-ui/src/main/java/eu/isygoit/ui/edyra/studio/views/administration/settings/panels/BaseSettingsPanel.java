package eu.isygoit.ui.edyra.studio.views.administration.settings.panels;

import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.binder.Binder;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;

/**
 * Base class for all settings panels.
 * <p>
 * Every settings tab renders exactly one card, so this class owns the whole
 * {@code .admin-section} shell — icon, title and {@link FormLayout} — and
 * subclasses only declare their fields. This mirrors the structure of
 * {@code GeneralSettingsPanel} in the administration view, so both views
 * share the same card vocabulary and CSS.
 */
public abstract class BaseSettingsPanel extends VerticalLayout {

    protected final SettingsDto settings;
    protected final Binder<SettingsDto> binder;

    /**
     * Pre-built, responsively configured form. Subclasses add their fields
     * to it in {@link #buildForm()}; they must NOT call {@code add(form)}
     * on the panel itself.
     */
    protected final FormLayout form;

    protected BaseSettingsPanel(SettingsDto settings) {
        this.settings = settings != null ? settings : new SettingsDto();
        this.binder = new Binder<>(SettingsDto.class);

        // Outer panel: same class as the administration view's panels so
        // the gap/container-query rules in .admin-panel apply unchanged.
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("admin-panel");

        // One .admin-section card per tab.
        Div section = new Div();
        section.addClassName("admin-section");
        section.setWidthFull();

        Div header = new Div();
        header.addClassName("admin-section__header");

        VaadinIcon icon = getSectionIcon();
        if (icon != null) {
            Icon ico = icon.create();
            ico.addClassName("admin-section__icon");
            header.add(ico);
        }

        String titleKey = getSectionTitleKey();
        if (titleKey != null && !titleKey.isBlank()) {
            H4 title = new H4(I18n.t(titleKey));
            title.addClassName("admin-section__title");
            header.add(title);
        }

        form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("700px", 2)
        );
        form.setWidthFull();
        form.addClassName("admin-section__form");

        section.add(header, form);
        add(section);

        buildForm();
        bindFields();
        binder.readBean(this.settings);
    }

    /**
     * Section header icon (VaadinIcon.TOOLS, VaadinIcon.LOCK, …).
     */
    protected abstract VaadinIcon getSectionIcon();

    /**
     * i18n key for the section header title.
     */
    protected abstract String getSectionTitleKey();

    /**
     * Populate {@link #form} with this panel's fields.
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
     * Re-read the shared bean into this panel's fields (e.g. after save or discard).
     */
    public void refresh() {
        binder.readBean(settings);
    }

    /**
     * @return true if any bound field differs from the underlying bean.
     */
    public boolean isDirty() {
        return binder.hasChanges();
    }

    /**
     * Called when settings are saved successfully (override for UI feedback).
     */
    public void onSaveSuccess() {
        binder.setBean(settings);
    }

    /**
     * Called when settings save is discarded (override for UI feedback).
     */
    public void onDiscard() {
        refresh();
    }
}