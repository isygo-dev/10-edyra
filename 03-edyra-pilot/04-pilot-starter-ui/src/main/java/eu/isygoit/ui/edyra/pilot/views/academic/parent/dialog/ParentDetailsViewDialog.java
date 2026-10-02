package eu.isygoit.ui.edyra.pilot.views.academic.parent.dialog;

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
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import eu.isygoit.ui.common.files.OneFilesManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.time.format.DateTimeFormatter;

/**
 * Read-only details dialog for a {@link ParentDto}.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class ParentDetailsViewDialog extends DetailsViewDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ParentDto dto;
    private final ParentFacadeServiceApi service;

    public ParentDetailsViewDialog(ParentDto dto, ParentFacadeServiceApi service) {
        super(I18n.t("parent.dialog.details.title",
                dto.getFirstName() + " " + dto.getLastName()));
        this.service = service;
        this.dto = reloadFullIfNeeded(dto, service);

        setWidth("820px");
        setMaxWidth("92%");
        setResizable(true);
        buildContent();
    }

    private static ParentDto reloadFullIfNeeded(ParentDto dto, ParentFacadeServiceApi service) {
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
            log.warn("Failed to reload full parent {}", dto.getId(), ex);
        }
        return dto;
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();
        content.getStyle().set("gap", "18px");

        content.add(buildHeroSection());

        /* Identity */
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("parent.field.title"), nz(dto.getTitle()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("parent.field.first.name"), nz(dto.getFirstName()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("parent.field.last.name"), nz(dto.getLastName()));
        addFieldToGrid(idGrid, VaadinIcon.USER_CARD, I18n.t("parent.field.gender"),
                dto.getGender() != null ? I18n.t("gender." + dto.getGender().name()) : "-");
        if (dto.getBirthDate() != null) {
            addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("parent.field.birth.date"),
                    dto.getBirthDate().format(DATE_FMT));
        }
        addFieldToGrid(idGrid, VaadinIcon.CREDIT_CARD, I18n.t("parent.field.national.id"), nz(dto.getNationalId()));
        addFieldToGrid(idGrid, VaadinIcon.FLAG, I18n.t("parent.field.nationality"), nz(dto.getNationality()));
        content.add(createSection(I18n.t("parent.dialog.details.section.identity"), idGrid));

        /* Contact */
        Div contactGrid = createDetailGrid();
        addFieldToGrid(contactGrid, VaadinIcon.ENVELOPE, I18n.t("parent.field.email"), nz(dto.getEmail()));
        addFieldToGrid(contactGrid, VaadinIcon.PHONE, I18n.t("parent.field.phone"), nz(dto.getPhone()));
        addFieldToGrid(contactGrid, VaadinIcon.PHONE, I18n.t("parent.field.phone.alt"), nz(dto.getPhoneAlt()));
        addFieldToGrid(contactGrid, VaadinIcon.HOME, I18n.t("parent.field.address"), nz(dto.getAddress()));
        addFieldToGrid(contactGrid, VaadinIcon.BUILDING, I18n.t("parent.field.city"), nz(dto.getCity()));
        addFieldToGrid(contactGrid, VaadinIcon.MAP_MARKER, I18n.t("parent.field.postal.code"), nz(dto.getPostalCode()));
        addFieldToGrid(contactGrid, VaadinIcon.FLAG, I18n.t("parent.field.country"), nz(dto.getCountry()));
        content.add(createSection(I18n.t("parent.dialog.details.section.contact"), contactGrid));

        /* Professional & access */
        Div profGrid = createDetailGrid();
        addFieldToGrid(profGrid, VaadinIcon.BRIEFCASE, I18n.t("parent.field.occupation"), nz(dto.getOccupation()));
        addFieldToGrid(profGrid, VaadinIcon.BUILDING, I18n.t("parent.field.employer"), nz(dto.getEmployer()));
        addFieldToGrid(profGrid, VaadinIcon.CONNECT, I18n.t("parent.field.account.code"), nz(dto.getAccountCode()));
        addFieldToGrid(profGrid, VaadinIcon.GLOBE, I18n.t("parent.field.preferred.language"),
                dto.getPreferredLanguage() != null
                        ? I18n.t("language." + dto.getPreferredLanguage().name()) : "-");
        content.add(createSection(I18n.t("parent.dialog.details.section.professional"), profGrid));

        /* Notification preferences */
        Div notifyGrid = createDetailGrid();
        addFieldToGrid(notifyGrid, VaadinIcon.ENVELOPE, I18n.t("parent.field.notify.email"),
                yesNo(dto.getReceiveEmailNotifications()));
        addFieldToGrid(notifyGrid, VaadinIcon.PHONE, I18n.t("parent.field.notify.sms"),
                yesNo(dto.getReceiveSmsNotifications()));
        addFieldToGrid(notifyGrid, VaadinIcon.BELL, I18n.t("parent.field.notify.push"),
                yesNo(dto.getReceivePushNotifications()));
        content.add(createSection(I18n.t("parent.dialog.details.section.notifications"), notifyGrid));

        /* Primary document */
        Component singleFile = buildSingleFileSection();
        if (singleFile != null) content.add(singleFile);

        /* Additional files */
        content.add(buildMultiFileSection());

        add(content);
    }

    /* ══════════════════════════════════════════════════════════════
     * Hero
     * ══════════════════════════════════════════════════════════════ */

    private Component buildHeroSection() {
        HorizontalLayout hero = new HorizontalLayout();
        hero.setWidthFull();
        hero.setAlignItems(FlexComponent.Alignment.CENTER);
        hero.setSpacing(true);
        hero.getStyle()
                .set("padding", "18px")
                .set("border-radius", "14px")
                .set("background", "linear-gradient(135deg, var(--lumo-primary-color-5pct), var(--lumo-contrast-5pct))")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("gap", "20px");

        Div avatarWrap = new Div();
        avatarWrap.getStyle()
                .set("width", "104px")
                .set("height", "104px")
                .set("border-radius", "50%")
                .set("overflow", "hidden")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("flex-shrink", "0")
                .set("background", "var(--lumo-base-color)")
                .set("border", "3px solid var(--lumo-primary-color-50pct)")
                .set("box-shadow", "0 4px 14px rgba(0,0,0,0.08)");

        if (dto.getImagePath() != null && !dto.getImagePath().isBlank()) {
            Image img = new Image(dto.getImagePath(), "");
            img.setWidth("100%");
            img.setHeight("100%");
            img.getStyle().set("object-fit", "cover");
            avatarWrap.add(img);
        } else {
            Icon icon = VaadinIcon.USER.create();
            icon.setSize("48px");
            icon.getStyle().set("color", "var(--lumo-contrast-40pct)");
            avatarWrap.add(icon);
        }

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.getStyle().set("gap", "6px");
        info.setWidthFull();

        String fullName = (nz(dto.getFirstName()) + " " + nz(dto.getLastName())).trim();
        if (dto.getTitle() != null && !dto.getTitle().isBlank()) {
            fullName = dto.getTitle() + " " + fullName;
        }
        Span name = new Span(fullName);
        name.getStyle().set("font-size", "22px").set("font-weight", "600");

        HorizontalLayout chips = new HorizontalLayout();
        chips.setSpacing(true);
        chips.getStyle().set("gap", "8px");

        if (dto.getCode() != null && !dto.getCode().isBlank()) {
            Span codeChip = new Span(dto.getCode());
            codeChip.addClassName("status-chip");
            codeChip.addClassName("status-chip--neutral");
            chips.add(codeChip);
        }
        if (dto.getGender() != null) {
            Span g = new Span(I18n.t("gender." + dto.getGender().name()));
            g.addClassName("status-chip");
            g.addClassName("status-chip--" + dto.getGender().name().toLowerCase());
            chips.add(g);
        }
        if (dto.getPreferredLanguage() != null) {
            Span lang = new Span(I18n.t("language." + dto.getPreferredLanguage().name()));
            lang.addClassName("status-chip");
            lang.addClassName("status-chip--info");
            chips.add(lang);
        }

        Span email = new Span(dto.getEmail() != null ? dto.getEmail() : "");
        email.getStyle()
                .set("font-size", "13px")
                .set("color", "var(--lumo-secondary-text-color)");

        info.add(name, chips, email);

        hero.add(avatarWrap, info);
        hero.expand(info);
        return hero;
    }

    /* ══════════════════════════════════════════════════════════════
     * Primary document
     * ══════════════════════════════════════════════════════════════ */

    private Component buildSingleFileSection() {
        String name = dto.getOriginalFileName();
        if (name == null || name.isBlank()) return null;

        VerticalLayout wrap = sectionWrapper(
                I18n.t("parent.dialog.details.section.primary.document"),
                VaadinIcon.FILE_TEXT_O);

        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");
        row.getStyle()
                .set("padding", "10px 14px")
                .set("border-radius", "10px")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border", "1px solid var(--lumo-contrast-20pct)");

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

        OneFilesManager fileManager = OneFilesManager.create()
                .readOnly(true)
                .downloader((fileId, version) -> service.downloadFile(dto.getId(), null))
                .build();
        fileManager.setFile(name, dto.getType(), dto.getId());
        wrap.add(fileManager);
        return wrap;
    }

    private StreamResource buildDownloadResource() {
        String name = dto.getOriginalFileName() != null ? dto.getOriginalFileName() : "file";
        return new StreamResource(name, () -> {
            ResponseEntity<Resource> resp = service.downloadFile(dto.getId(), null);
            if (resp != null && resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                try {
                    return resp.getBody().getInputStream();
                } catch (Exception ex) {
                    log.error("Failed to open stream for parent file {}", dto.getId(), ex);
                    throw new RuntimeException(I18n.t("files.download.failed"));
                }
            }
            throw new RuntimeException(I18n.t("files.download.failed"));
        });
    }

    /* ══════════════════════════════════════════════════════════════
     * Multi-file — read-only
     * ══════════════════════════════════════════════════════════════ */

    private Component buildMultiFileSection() {
        VerticalLayout wrap = sectionWrapper(
                I18n.t("parent.dialog.details.section.additional.files"),
                VaadinIcon.FILE);

        AdditionalFilesManager<?> manager = AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("parent.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();

        wrap.add(manager);
        return wrap;
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private VerticalLayout sectionWrapper(String titleText, VaadinIcon icon) {
        VerticalLayout wrap = new VerticalLayout();
        wrap.setPadding(false);
        wrap.setSpacing(true);
        wrap.setWidthFull();
        wrap.getStyle()
                .set("padding", "14px 16px")
                .set("border-radius", "12px")
                .set("background", "var(--lumo-base-color)")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("gap", "10px");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.getStyle().set("color", "var(--lumo-primary-color)");

        Span title = new Span(ic, new Span(" " + titleText));
        title.getStyle()
                .set("font-weight", "600")
                .set("font-size", "14px")
                .set("display", "inline-flex")
                .set("align-items", "center");

        wrap.add(title);
        return wrap;
    }

    private String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private String yesNo(Boolean b) {
        if (b == null) return "-";
        return Boolean.TRUE.equals(b) ? I18n.t("common.yes") : I18n.t("common.no");
    }
}