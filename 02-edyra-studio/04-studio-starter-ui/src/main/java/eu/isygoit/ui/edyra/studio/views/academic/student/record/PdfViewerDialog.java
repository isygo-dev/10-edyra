package eu.isygoit.ui.edyra.studio.views.academic.student.record;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.IFrame;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.i18n.I18n;

/**
 * Shows a PDF in the browser's own viewer (which brings its print and zoom controls), with a download link.
 */
class PdfViewerDialog extends Dialog {

    PdfViewerDialog(String title, StreamResource pdf, byte[] bytes) {
        setHeaderTitle(title);
        setWidth("min(1100px, 96vw)");
        setHeight("92vh");
        setResizable(true);
        setDraggable(true);
        setCloseOnOutsideClick(false);
        addClassName("record-pdf-dialog");

        pdf.setContentType("application/pdf");

        Anchor download = new Anchor(pdf, "");
        download.getElement().setAttribute("download", true);
        Button downloadButton = new Button(I18n.t("record.pdf.download"), VaadinIcon.DOWNLOAD.create());
        downloadButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        download.add(downloadButton);

        Button close = new Button(VaadinIcon.CLOSE_SMALL.create(), e -> close());
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        close.setAriaLabel(I18n.t("record.pdf.close"));
        getHeader().add(download, close);

        IFrame frame = new IFrame();
        // Not frame.setSrc(pdf): the server response carries X-Frame-Options: DENY (Spring Security default), so
        // the browser refuses to show it in an iframe. A blob: URL built client-side is not subject to that header.
        frame.getElement().executeJs(
                "const bytes = Uint8Array.from(atob($0), c => c.charCodeAt(0));"
                        + "this.src = URL.createObjectURL(new Blob([bytes], {type: 'application/pdf'}));",
                java.util.Base64.getEncoder().encodeToString(bytes));
        frame.getElement().setAttribute("title", title);
        frame.addClassName("record-pdf-dialog__frame");
        frame.setSizeFull();
        add(frame);
    }
}
