package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.time.format.DateTimeFormatter;

/**
 * Read-only details dialog for a {@link StudentDto}.
 *
 * <p>Shows identity / contact / academic sections plus:
 * <ul>
 *   <li>Profile image (when present).</li>
 *   <li>Single primary document (download only).</li>
 *   <li>Additional files (download only, via
 *       {@link AdditionalFilesManager#readOnly(boolean)}).</li>
 * </ul>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class StudentDetailsViewDialog extends DetailsViewDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final StudentDto dto;
    private final StudentFacadeServiceApi service;

    public StudentDetailsViewDialog(StudentDto dto, StudentFacadeServiceApi service) {
        super(I18n.t("student.dialog.details.title",
                dto.getFirstName() + " " + dto.getLastName()));
        this.service = service;
        this.dto = reloadFullIfNeeded(dto, service);

        setWidth("760px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    /**
     * The list endpoint may return DTOs without additionalFiles / imagePath.
     * Re-fetch the full DTO by id when needed.
     */
    private static StudentDto reloadFullIfNeeded(StudentDto dto, StudentServiceApi service) {
        if (dto == null || dto.getId() == null || service == null) return dto;
        boolean needsReload = (dto.getAdditionalFiles() == null || dto.getAdditionalFiles().isEmpty())
                && (dto.getImagePath() == null || dto.getImagePath().isBlank());
        if (!needsReload) return dto;
        try {
            var response = service.findById(dto.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception ex) {
            log.warn("Failed to reload full student {}", dto.getId(), ex);
        }
        return dto;
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        /* ── Identity ────────────────────────────────────────────── */
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.USER_CARD, I18n.t("student.field.id"), String.valueOf(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("student.field.first.name"), dto.getFirstName());
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("student.field.last.name"), dto.getLastName());
        if (dto.getBirthDate() != null) {
            addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("student.field.birth.date"),
                    dto.getBirthDate().format(DATE_FMT));
        }
        content.add(createSection(I18n.t("student.dialog.details.section.identity"), idGrid));

        /* ── Image ───────────────────────────────────────────────── */
        Component imageSection = buildImageSection();
        if (imageSection != null) {
            content.add(imageSection);
        }

        /* ── Contact ─────────────────────────────────────────────── */
        Div contactGrid = createDetailGrid();
        addFieldToGrid(contactGrid, VaadinIcon.ENVELOPE, I18n.t("student.field.email"), dto.getEmail());
        addFieldToGrid(contactGrid, VaadinIcon.PHONE, I18n.t("student.field.phone"), dto.getPhone());
        content.add(createSection(I18n.t("student.dialog.details.section.contact"), contactGrid));

        /* ── School ──────────────────────────────────────────────── */
        Div schoolGrid = createDetailGrid();
        if (dto.getStatus() != null) {
            addFieldToGrid(schoolGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("student.field.status"),
                    I18n.t("student.status." + dto.getStatus().name()));
        }
        if (dto.getEnrollmentDate() != null) {
            addFieldToGrid(schoolGrid, VaadinIcon.DATE_INPUT, I18n.t("student.field.enrollment.date"),
                    dto.getEnrollmentDate().format(DATE_FMT));
        }
        content.add(createSection(I18n.t("student.dialog.details.section.school"), schoolGrid));

        /* ── Single file ─────────────────────────────────────────── */
        Component singleFileSection = buildSingleFileSection();
        if (singleFileSection != null) {
            content.add(singleFileSection);
        }

        /* ── Multi-file ──────────────────────────────────────────── */
        content.add(buildMultiFileSection());

        add(content);
    }

    /* ══════════════════════════════════════════════════════════════
     * Image
     * ══════════════════════════════════════════════════════════════ */

    private Component buildImageSection() {
        if (dto.getImagePath() == null || dto.getImagePath().isBlank()) {
            return null;
        }
        Div grid = createDetailGrid();
        Image img = new Image(dto.getImagePath(), I18n.t("student.field.profile.image"));
        img.setWidth("120px");
        img.setHeight("120px");
        img.addClassName("wams-image-thumbnail");

        HorizontalLayout row = new HorizontalLayout(img);
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        grid.add(row);
        return createSection(I18n.t("student.dialog.details.section.image"), grid);
    }

    /* ══════════════════════════════════════════════════════════════
     * Single file
     * ══════════════════════════════════════════════════════════════ */

    private Component buildSingleFileSection() {
        String name = dto.getOriginalFileName();
        if (name == null || name.isBlank()) {
            return null;
        }

        Div grid = createDetailGrid();

        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");

        Icon icon = LinkedFilesSupport.getFileIcon(dto.getType());
        icon.addClassName("file-row__icon");

        Span fileName = new Span(name);
        fileName.addClassName("file-row__name");
        fileName.setTitle(name);

        Anchor download = new Anchor(buildDownloadResource(), "");
        download.add(VaadinIcon.DOWNLOAD.create());
        download.setTarget("_blank");
        download.addClassName("file-row__download");
        download.getElement().setAttribute("title", I18n.t("files.download.tooltip"));

        row.add(icon, fileName, download);
        row.expand(fileName);
        grid.add(row);

        return createSection(I18n.t("student.dialog.details.section.primary.document"), grid);
    }

    private StreamResource buildDownloadResource() {
        String name = dto.getOriginalFileName() != null ? dto.getOriginalFileName() : "file";
        return new StreamResource(name, () -> {
            ResponseEntity<Resource> resp = service.downloadFile(dto.getId(), null);
            if (resp != null && resp.getStatusCode().is2xxSuccessful()
                    && resp.getBody() != null) {
                try {
                    return resp.getBody().getInputStream();
                } catch (Exception ex) {
                    log.error("Failed to open stream for student file {}", dto.getId(), ex);
                    throw new RuntimeException(I18n.t("files.download.failed"));
                }
            }
            throw new RuntimeException(I18n.t("files.download.failed"));
        });
    }

    /* ══════════════════════════════════════════════════════════════
     * Multi-file
     * ══════════════════════════════════════════════════════════════ */

    private Component buildMultiFileSection() {
        return AdditionalFilesManager.from(dto.getAdditionalFiles())
                .title(I18n.t("student.field.additional.files"))
                .emptyMessage(I18n.t("student.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) ->
                        service.download(dto.getId(), fileId, version))
                .build();
    }
}