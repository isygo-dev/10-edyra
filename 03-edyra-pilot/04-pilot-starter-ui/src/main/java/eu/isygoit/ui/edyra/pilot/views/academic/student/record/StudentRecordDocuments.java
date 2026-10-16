package eu.isygoit.ui.edyra.pilot.views.academic.student.record;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentLinkedFileDto;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.util.Base64;
import java.util.List;
import java.util.function.Supplier;

/**
 * Read-only list of the student documents (primary document and attachments), each with a download button.
 *
 * <p>The file is fetched through the student service when the button is clicked (on the UI thread, so the caller's
 * security context applies) and handed to the browser as a client-side download.
 */
@Slf4j
final class StudentRecordDocuments {

    private static final String DOWNLOAD_JS =
            "const bytes = Uint8Array.from(atob($0), c => c.charCodeAt(0));"
                    + "const a = document.createElement('a');"
                    + "a.href = URL.createObjectURL(new Blob([bytes], {type: $2}));"
                    + "a.download = $1; document.body.appendChild(a); a.click();"
                    + "setTimeout(() => { URL.revokeObjectURL(a.href); a.remove(); }, 1000);";

    private StudentRecordDocuments() {
    }

    static Component view(StudentDto student, StudentFacadeServiceApi service) {
        Div list = new Div();
        list.addClassName("record-docs");

        boolean any = false;
        if (StringUtils.hasText(student.getOriginalFileName())) {
            any = true;
            list.add(row(I18n.t("student.field.primary.document"), student.getOriginalFileName(), null,
                    () -> service.downloadFile(student.getId(), null), student.getOriginalFileName()));
        }
        List<StudentLinkedFileDto> files = student.getAdditionalFiles() == null
                ? List.of() : student.getAdditionalFiles();
        for (StudentLinkedFileDto file : files) {
            if (!StringUtils.hasText(file.getOriginalFileName())) {
                continue;
            }
            any = true;
            list.add(row(I18n.t("student.field.additional.files"), file.getOriginalFileName(), file.getSize(),
                    () -> service.download(student.getId(), file.getId(), null), file.getOriginalFileName()));
        }
        if (!any) {
            Span empty = new Span("—");
            empty.addClassName("record-field__value--empty");
            list.add(empty);
        }
        return list;
    }

    private static Component row(String kind, String name, Long size,
                                 Supplier<ResponseEntity<Resource>> loader, String fileName) {
        Span kindSpan = new Span(kind);
        kindSpan.addClassName("record-field__label");
        Span nameSpan = new Span(name);
        nameSpan.addClassName("record-docs__name");
        nameSpan.getElement().setAttribute("title", name);
        Div text = new Div(kindSpan, nameSpan);
        text.addClassName("record-docs__text");

        Div icon = new Div(VaadinIcon.FILE_TEXT_O.create());
        icon.addClassName("record-docs__icon");

        Div row = new Div(icon, text);
        row.addClassName("record-docs__row");
        if (size != null && size > 0) {
            Span sizeSpan = new Span(humanSize(size));
            sizeSpan.addClassName("record-docs__size");
            row.add(sizeSpan);
        }

        Button download = new Button(I18n.t("record.pdf.download"), VaadinIcon.DOWNLOAD.create());
        download.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        download.addClickListener(e -> download(loader, fileName));
        row.add(download);
        return row;
    }

    private static void download(Supplier<ResponseEntity<Resource>> loader, String fileName) {
        try {
            ResponseEntity<Resource> response = loader.get();
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                byte[] bytes = response.getBody().getContentAsByteArray();
                MediaType type = response.getHeaders().getContentType();
                UI.getCurrent().getPage().executeJs(DOWNLOAD_JS, Base64.getEncoder().encodeToString(bytes),
                        fileName, type != null ? type.toString() : "application/octet-stream");
                return;
            }
        } catch (Exception ex) {
            log.warn("Failed to download the document {}", fileName, ex);
        }
        Notification error = Notification.show(I18n.t("record.docs.download.error"), 4000,
                Notification.Position.BOTTOM_END);
        error.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    private static String humanSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        return kb < 1024 ? String.format("%.0f KB", kb) : String.format("%.1f MB", kb / 1024.0);
    }
}
