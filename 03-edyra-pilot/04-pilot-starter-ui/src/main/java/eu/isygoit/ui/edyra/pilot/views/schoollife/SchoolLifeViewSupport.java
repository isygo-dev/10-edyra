package eu.isygoit.ui.edyra.pilot.views.schoollife;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import eu.isygoit.i18n.I18n;

public final class SchoolLifeViewSupport {

    private SchoolLifeViewSupport() {
    }

    public static Div header(String titleKey, String subtitleKey) {
        Div header = new Div();
        header.addClassName("administration-header");

        H2 title = new H2(I18n.t(titleKey));
        Paragraph subtitle = new Paragraph(I18n.t(subtitleKey));
        subtitle.addClassName("administration-subtitle");
        header.add(title, subtitle);
        return header;
    }

    public static HorizontalLayout toolbar(Component filter, Component... actions) {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");

        HorizontalLayout left = new HorizontalLayout();
        left.setSpacing(true);
        left.setPadding(false);
        left.setAlignItems(FlexComponent.Alignment.END);
        left.addClassName("toolbar-left");
        if (filter != null) {
            left.add(filter);
        }

        HorizontalLayout right = new HorizontalLayout();
        right.setSpacing(true);
        right.setPadding(false);
        right.setAlignItems(FlexComponent.Alignment.END);
        right.addClassName("toolbar-right");
        right.add(actions);

        toolbar.add(left, right);
        toolbar.expand(left);
        return toolbar;
    }

    public static TextField searchField(String placeholderKey) {
        TextField search = new TextField(I18n.t("common.filter.search"));
        search.setPlaceholder(I18n.t(placeholderKey));
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addClassName("toolbar-search");
        return search;
    }

    public static Button toolbarAction(String labelKey, VaadinIcon icon, Runnable action) {
        Button button = new Button(I18n.t(labelKey), icon.create());
        button.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        button.addClickListener(event -> action.run());
        return button;
    }

    public static Button toolbarPrimaryAction(String labelKey, VaadinIcon icon, Runnable action) {
        Button button = new Button(I18n.t(labelKey), icon.create());
        button.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        button.addClassName("toolbar-add-btn");
        button.addClickListener(event -> action.run());
        return button;
    }

    public static Component row(VaadinIcon icon, String labelKey, Object value) {
        HorizontalLayout row = new HorizontalLayout(icon.create(),
                new Span(I18n.t(labelKey) + ": " + (value == null ? "—" : value)));
        row.setPadding(false);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("school-life-record-card__row");
        return row;
    }

    public static Button action(VaadinIcon icon, String label, Runnable action) {
        Button button = new Button(icon.create());
        button.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON);
        button.setTooltipText(label);
        button.getElement().setAttribute("aria-label", label);
        button.addClickListener(event -> action.run());
        return button;
    }

    public static boolean contains(String search, String... values) {
        if (search == null || search.isBlank()) return true;
        String query = search.toLowerCase();
        for (String value : values) {
            if (value != null && value.toLowerCase().contains(query)) return true;
        }
        return false;
    }
}
