package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.ui.common.dialog.DialogLayout;

/**
 * Studio entry point to the shared dialog layout vocabulary. Everything lives in
 * {@link DialogLayout} (core) so that every module renders dialogs the same way.
 */
public final class StudioDialogLayout {

    public static final String WIDTH_S = DialogLayout.WIDTH_S;
    public static final String WIDTH_M = DialogLayout.WIDTH_M;
    public static final String WIDTH_L = DialogLayout.WIDTH_L;
    public static final String MAX_WIDTH = DialogLayout.MAX_WIDTH;
    public static final String TWO_COLUMNS_FROM = DialogLayout.TWO_COLUMNS_FROM;

    private StudioDialogLayout() {
    }

    public static void size(Dialog dialog, String width) {
        DialogLayout.size(dialog, width);
    }

    public static FormLayout responsiveForm() {
        return DialogLayout.responsiveForm();
    }

    public static VerticalLayout stack() {
        return DialogLayout.stack();
    }

    public static VerticalLayout section(String title, VaadinIcon icon) {
        return DialogLayout.section(title, icon);
    }

    public static Span help(String text) {
        return DialogLayout.help(text);
    }

    public static <T extends Component & HasSize> T tall(T field) {
        return DialogLayout.tall(field);
    }
}
