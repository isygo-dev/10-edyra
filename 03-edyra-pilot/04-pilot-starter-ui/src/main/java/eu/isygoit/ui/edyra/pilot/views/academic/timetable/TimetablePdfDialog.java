package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.IFrame;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.i18n.I18n;

import java.util.Base64;

/**
 * Shows the timetable PDF in the browser's viewer (blob: URL — a server URL would be refused in an
 * iframe by the X-Frame-Options header) and offers a print button that prints the PDF itself.
 */
class TimetablePdfDialog extends Dialog {

    TimetablePdfDialog(String title, byte[] bytes) {
        setHeaderTitle(title);
        setWidth("min(1200px, 96vw)");
        setHeight("92vh");
        setResizable(true);
        setDraggable(true);
        setCloseOnOutsideClick(false);

        IFrame frame = new IFrame();
        frame.getElement().executeJs(
                "const bytes = Uint8Array.from(atob($0), c => c.charCodeAt(0));"
                        + "this.src = URL.createObjectURL(new Blob([bytes], {type: 'application/pdf'}));",
                Base64.getEncoder().encodeToString(bytes));
        frame.getElement().setAttribute("title", title);
        frame.setSizeFull();

        Button print = new Button(I18n.t("timetable.view.print"), VaadinIcon.PRINT.create());
        print.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        // Prints the PDF document inside the iframe; falls back to the page print if blocked.
        print.addClickListener(e -> frame.getElement().executeJs(
                "try { this.contentWindow.focus(); this.contentWindow.print(); }"
                        + "catch (err) { window.open(this.src, '_blank'); }"));

        Button close = new Button(VaadinIcon.CLOSE_SMALL.create(), e -> close());
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        close.setAriaLabel(I18n.t("common.cancel"));
        getHeader().add(print, close);

        add(frame);
    }
}
