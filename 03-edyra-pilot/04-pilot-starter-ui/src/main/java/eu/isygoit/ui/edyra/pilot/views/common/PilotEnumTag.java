package eu.isygoit.ui.edyra.pilot.views.common;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.i18n.I18n;

import java.util.Locale;
import java.util.Map;

/**
 * Shared renderer for translated enum values in Pilot cards and read-only
 * detail surfaces.
 */
public final class PilotEnumTag {

    private static final Map<String, String> TONES = Map.ofEntries(
            Map.entry("ACTIVE", "success"),
            Map.entry("APPROVED", "success"),
            Map.entry("AVAILABLE", "success"),
            Map.entry("COMPLETED", "success"),
            Map.entry("COMPLIANT", "success"),
            Map.entry("CONNECTED", "success"),
            Map.entry("ENABLED", "success"),
            Map.entry("GRADUATED", "success"),
            Map.entry("LOW", "success"),
            Map.entry("PAID", "success"),
            Map.entry("PUBLISHED", "success"),
            Map.entry("RESOLVED", "success"),
            Map.entry("SCHEDULED", "success"),
            Map.entry("SENT", "success"),
            Map.entry("SUCCESS", "success"),
            Map.entry("CANCELLED", "danger"),
            Map.entry("CRITICAL", "danger"),
            Map.entry("DELETED", "danger"),
            Map.entry("DISABLED", "danger"),
            Map.entry("DROPPED_OUT", "danger"),
            Map.entry("EXPELLED", "danger"),
            Map.entry("FAILURE", "danger"),
            Map.entry("FAILED", "danger"),
            Map.entry("HIGH", "danger"),
            Map.entry("NON_COMPLIANT", "danger"),
            Map.entry("OVERDUE", "danger"),
            Map.entry("REJECTED", "danger"),
            Map.entry("RESIGNED", "danger"),
            Map.entry("SUSPENDED", "danger"),
            Map.entry("TERMINATED", "danger"),
            Map.entry("WARNING", "warning"),
            Map.entry("IN_PROGRESS", "warning"),
            Map.entry("IN_REVIEW", "warning"),
            Map.entry("IN_USE", "warning"),
            Map.entry("MAINTENANCE", "warning"),
            Map.entry("MEDIUM", "warning"),
            Map.entry("OPEN", "warning"),
            Map.entry("ON_LEAVE", "warning"),
            Map.entry("PENDING", "warning"),
            Map.entry("PLANNED", "warning"),
            Map.entry("POSTPONED", "warning"),
            Map.entry("PROBATION", "warning"),
            Map.entry("PROBATIONARY", "warning"),
            Map.entry("UNDER_REVIEW", "warning"),
            Map.entry("DRAFT", "info"),
            Map.entry("PRE_ENROLLED", "info"),
            Map.entry("TRAINING", "info"),
            Map.entry("UNPAID_LEAVE", "info"),
            Map.entry("SICK_LEAVE", "info"),
            Map.entry("MATERNITY_LEAVE", "info"),
            Map.entry("PATERNITY_LEAVE", "info")
    );

    private PilotEnumTag() {
    }

    public static Span of(Enum<?> value) {
        return of(value, null);
    }

    public static Span of(Enum<?> value, String translationPrefix) {
        if (value == null) {
            return null;
        }

        return ofLabel(label(value, translationPrefix), value.name());
    }

    public static String label(Enum<?> value, String translationPrefix) {
        if (value == null) {
            return "—";
        }

        String label = null;
        if (translationPrefix != null && !translationPrefix.isBlank()) {
            String upperKey = translationPrefix + "." + value.name();
            String lowerKey = translationPrefix + "." + value.name().toLowerCase(Locale.ROOT);
            if (I18n.hasKey(upperKey)) {
                label = I18n.t(upperKey);
            } else if (I18n.hasKey(lowerKey)) {
                label = I18n.t(lowerKey);
            }
        }
        if (label == null || label.isBlank()) {
            String enumKey = "enum." + value.name();
            label = I18n.hasKey(enumKey)
                    ? I18n.t(enumKey)
                    : humanize(value.name());
        }
        return label;
    }

    private static String humanize(String enumName) {
        String label = enumName.replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(label.charAt(0)) + label.substring(1);
    }

    public static Span ofLabel(String translatedLabel, String enumValue) {
        String label = translatedLabel == null || translatedLabel.isBlank()
                ? "—"
                : translatedLabel;
        String key = enumValue == null ? "" : enumValue.toUpperCase(Locale.ROOT);
        String tone = TONES.getOrDefault(key, "neutral");

        Span tag = new Span(label);
        tag.addClassName("pilot-enum-tag");
        tag.addClassName("pilot-enum-tag--" + tone);
        tag.getElement().setAttribute("title", label);
        tag.getElement().setAttribute("aria-label", label);
        return tag;
    }

    /**
     * Creates a detail-grid field with the same structure as the shared
     * read-only detail fields, but renders its enum value as a reusable tag.
     */
    public static Component detailField(VaadinIcon icon, String label, Span tag) {
        return detailField(icon, label, (Component) tag);
    }

    public static Component detailField(VaadinIcon icon, String label, Component value) {
        if (value == null) {
            return new Span();
        }

        VerticalLayout field = new VerticalLayout();
        field.setPadding(false);
        field.setSpacing(false);
        field.addClassName("wams-card__detail-field");

        HorizontalLayout labelRow = new HorizontalLayout();
        labelRow.setAlignItems(FlexComponent.Alignment.CENTER);
        labelRow.setSpacing(false);
        labelRow.addClassName("wams-card__detail-field-label-row");

        var iconComponent = icon.create();
        iconComponent.setSize("12px");
        iconComponent.addClassName("detail-field-icon");

        Span labelSpan = new Span(label);
        labelSpan.addClassName("wams-card__detail-field-label");
        labelRow.add(iconComponent, labelSpan);

        value.addClassName("wams-card__detail-field-value");
        field.add(labelRow, value);
        return field;
    }

    public static Component detailField(
            VaadinIcon icon,
            String label,
            Enum<?> value,
            String translationPrefix) {
        return value == null ? null : detailField(icon, label, of(value, translationPrefix));
    }

    public static void addDetailField(
            Div container,
            VaadinIcon icon,
            String label,
            Enum<?> value,
            String translationPrefix) {
        Span tag = value == null
                ? ofLabel("—", "UNKNOWN")
                : of(value, translationPrefix);
        container.add(detailField(icon, label, tag));
    }

    public static void addTagDetailField(
            Div container,
            VaadinIcon icon,
            String label,
            Component tag) {
        if (tag != null) {
            container.add(detailField(icon, label, tag));
        }
    }
}
