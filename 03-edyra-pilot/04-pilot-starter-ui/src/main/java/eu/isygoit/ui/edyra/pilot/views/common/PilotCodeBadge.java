package eu.isygoit.ui.edyra.pilot.views.common;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.i18n.I18n;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * The business code of a code-assignable entity as the primary line of its card: a monospace chip with a
 * copy-to-clipboard button.
 *
 * <p>Cards call {@link #prepend(HorizontalLayout, String)} from {@code buildHeader()} once the standard header is
 * built; it puts the code above the existing title and does nothing when there is no code.
 */
public final class PilotCodeBadge {

    private static final String COPY_JS =
            "const t = $0;"
                    + "if (navigator.clipboard && window.isSecureContext) { navigator.clipboard.writeText(t); }"
                    + "else { const a = document.createElement('textarea'); a.value = t;"
                    + "a.style.position = 'fixed'; a.style.opacity = '0'; document.body.appendChild(a);"
                    + "a.select(); document.execCommand('copy'); a.remove(); }";

    private PilotCodeBadge() {
    }

    /**
     * The code chip with its copy button, or {@code null} when the code is blank.
     */
    public static Component of(String code) {
        if (!StringUtils.hasText(code)) {
            return null;
        }
        Span text = new Span(code);
        text.addClassName("pilot-code__text");
        text.getElement().setAttribute("title", code);

        Button copy = new Button(VaadinIcon.COPY_O.create());
        copy.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
        copy.addClassName("pilot-code__copy");
        copy.setTooltipText(I18n.t("pilot.code.copy"));
        copy.setAriaLabel(I18n.t("pilot.code.copy"));
        copy.addClickListener(e -> {
            UI.getCurrent().getPage().executeJs(COPY_JS, code);
            Notification.show(I18n.t("pilot.code.copied", code), 1500, Notification.Position.BOTTOM_END);
        });

        Div badge = new Div(text, copy);
        badge.addClassName("pilot-code");
        return badge;
    }

    /**
     * Puts the code badge above what the header already holds (the card title).
     */
    public static void prepend(HorizontalLayout headerLeft, String code) {
        Component badge = of(code);
        if (badge == null || headerLeft == null) {
            return;
        }
        List<Component> title = headerLeft.getChildren().toList();
        headerLeft.removeAll();

        VerticalLayout stack = new VerticalLayout(badge);
        stack.setPadding(false);
        stack.setSpacing(false);
        stack.setWidthFull();
        stack.addClassName("pilot-code__stack");
        title.forEach(stack::add);

        headerLeft.add(stack);
        headerLeft.setFlexGrow(1, stack);
    }
}
