package eu.isygoit.ui.edyra.pilot.views.academic.parent.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import lombok.extern.slf4j.Slf4j;

import java.time.format.DateTimeFormatter;

/**
 * Read-only details dialog for a {@link ParentDto}.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class ParentDetailsViewDialog extends PilotDetailsDialog {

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
        /* Identity */
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("parent.field.title"), nz(dto.getTitle()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("parent.field.first.name"), nz(dto.getFirstName()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("parent.field.last.name"), nz(dto.getLastName()));
        addFieldToGrid(idGrid, VaadinIcon.CODE, "Code", nz(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.CHECK_CIRCLE, "Status",
                IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus()) ? "Enabled" : "Disabled");
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(idGrid, VaadinIcon.USER_CARD, I18n.t("parent.field.gender"),
                dto.getGender(), "student.gender");
        if (dto.getBirthDate() != null) {
            addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("parent.field.birth.date"),
                    dto.getBirthDate().format(DATE_FMT));
        }
        addFieldToGrid(idGrid, VaadinIcon.CREDIT_CARD, I18n.t("parent.field.national.id"), nz(dto.getNationalId()));
        addFieldToGrid(idGrid, VaadinIcon.FLAG, I18n.t("parent.field.nationality"), nz(dto.getNationality()));
        VerticalLayout identity = new VerticalLayout(
                buildHeroSection(),
                createSection(I18n.t("parent.dialog.details.section.identity"), idGrid));
        identity.setPadding(false);
        identity.setSpacing(true);
        addTab(I18n.t("parent.dialog.details.section.identity"), identity);

        /* Contact */
        Div contactGrid = createDetailGrid();
        addFieldToGrid(contactGrid, VaadinIcon.ENVELOPE, I18n.t("parent.field.email"), nz(dto.getEmail()));
        addFieldToGrid(contactGrid, VaadinIcon.PHONE, I18n.t("parent.field.phone"), nz(dto.getPhone()));
        addFieldToGrid(contactGrid, VaadinIcon.PHONE, I18n.t("parent.field.phone.alt"), nz(dto.getPhoneAlt()));
        addFieldToGrid(contactGrid, VaadinIcon.HOME, I18n.t("parent.field.address"), nz(dto.getAddress()));
        addFieldToGrid(contactGrid, VaadinIcon.BUILDING, I18n.t("parent.field.city"), nz(dto.getCity()));
        addFieldToGrid(contactGrid, VaadinIcon.MAP_MARKER, I18n.t("parent.field.postal.code"), nz(dto.getPostalCode()));
        addFieldToGrid(contactGrid, VaadinIcon.FLAG, I18n.t("parent.field.country"), nz(dto.getCountry()));
        addTab(I18n.t("parent.dialog.details.section.contact"),
                createSection(I18n.t("parent.dialog.details.section.contact"), contactGrid));

        /* Professional & access */
        Div profGrid = createDetailGrid();
        addFieldToGrid(profGrid, VaadinIcon.BRIEFCASE, I18n.t("parent.field.occupation"), nz(dto.getOccupation()));
        addFieldToGrid(profGrid, VaadinIcon.BUILDING, I18n.t("parent.field.employer"), nz(dto.getEmployer()));
        addFieldToGrid(profGrid, VaadinIcon.CONNECT, I18n.t("parent.field.account.code"), nz(dto.getAccountCode()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(profGrid, VaadinIcon.GLOBE, I18n.t("parent.field.preferred.language"),
                dto.getPreferredLanguage(), "language");
        addTab(I18n.t("parent.dialog.details.section.professional"),
                createSection(I18n.t("parent.dialog.details.section.professional"), profGrid));

        /* Notification preferences */
        Div notifyGrid = createDetailGrid();
        addFieldToGrid(notifyGrid, VaadinIcon.ENVELOPE, I18n.t("parent.field.notify.email"),
                yesNo(dto.getReceiveEmailNotifications()));
        addFieldToGrid(notifyGrid, VaadinIcon.PHONE, I18n.t("parent.field.notify.sms"),
                yesNo(dto.getReceiveSmsNotifications()));
        addFieldToGrid(notifyGrid, VaadinIcon.BELL, I18n.t("parent.field.notify.push"),
                yesNo(dto.getReceivePushNotifications()));
        addTab(I18n.t("parent.dialog.details.section.notifications"),
                createSection(I18n.t("parent.dialog.details.section.notifications"), notifyGrid));

        /* Primary document */
        Component singleFile = buildSingleFileSection();
        if (singleFile != null) {
            addTab(I18n.t("parent.dialog.details.section.primary.document"), singleFile);
        }

        /* Additional files */
        addTab(I18n.t("parent.dialog.details.section.additional.files"), buildMultiFileSection());

        Div fileGrid = createDetailGrid();
        addFieldToGrid(fileGrid, VaadinIcon.FILE_TEXT, "File name", nz(dto.getFileName()));
        addFieldToGrid(fileGrid, VaadinIcon.FILE_TEXT_O, "Original file name", nz(dto.getOriginalFileName()));
        addFieldToGrid(fileGrid, VaadinIcon.FOLDER, "Path", nz(dto.getPath()));
        addFieldToGrid(fileGrid, VaadinIcon.FILE_TEXT, "Extension", nz(dto.getExtension()));
        addFieldToGrid(fileGrid, VaadinIcon.TAG, "File type", dto.getType() == null ? "-" : dto.getType());
        addFieldToGrid(fileGrid, VaadinIcon.TAG, "Category", dto.getCategory() == null ? "-" : dto.getCategory());
        addTab("File metadata", createSection("File metadata", fileGrid));

        Div auditGrid = createDetailGrid();
        addFieldToGrid(auditGrid, VaadinIcon.USER, "Created by", nz(dto.getCreatedBy()));
        addFieldToGrid(auditGrid, VaadinIcon.CALENDAR, "Created at",
                dto.getCreateDate() == null ? "-" : dto.getCreateDate().toString());
        addFieldToGrid(auditGrid, VaadinIcon.USER, "Updated by", nz(dto.getUpdatedBy()));
        addFieldToGrid(auditGrid, VaadinIcon.CALENDAR, "Updated at",
                dto.getUpdateDate() == null ? "-" : dto.getUpdateDate().toString());
        addTab("Audit", createSection("Audit", auditGrid));
    }

    /* ══════════════════════════════════════════════════════════════
     * Hero
     * ══════════════════════════════════════════════════════════════ */

    private Component buildHeroSection() {
        HorizontalLayout hero = new HorizontalLayout();
        hero.setWidthFull();
        hero.setAlignItems(FlexComponent.Alignment.CENTER);
        hero.setSpacing(true);
        hero.addClassName("edyra-academic-parent-dialog-parent-details-view-dialog-hero-aeb8375");

        Div avatarWrap = new Div();
        avatarWrap.addClassName("edyra-academic-parent-dialog-parent-details-view-dialog-avatar-wrap-45ba542");

        if (dto.getImagePath() != null && !dto.getImagePath().isBlank()) {
            Image img = new Image(dto.getImagePath(), "");
            img.setWidth("100%");
            img.setHeight("100%");
            img.addClassName("edyra-academic-parent-dialog-parent-details-view-dialog-img-1e5126a");
            avatarWrap.add(img);
        } else {
            Icon icon = VaadinIcon.USER.create();
            icon.setSize("48px");
            icon.addClassName("edyra-academic-parent-dialog-parent-details-view-dialog-icon-1a38f4e");
            avatarWrap.add(icon);
        }

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.addClassName("edyra-academic-parent-dialog-parent-details-view-dialog-info-abaad5e");
        info.setWidthFull();

        String fullName = (nz(dto.getFirstName()) + " " + nz(dto.getLastName())).trim();
        if (dto.getTitle() != null && !dto.getTitle().isBlank()) {
            fullName = dto.getTitle() + " " + fullName;
        }
        Span name = new Span(fullName);
        name.addClassName("edyra-academic-parent-dialog-parent-details-view-dialog-name-a4b1961");

        HorizontalLayout chips = new HorizontalLayout();
        chips.setSpacing(true);
        chips.addClassName("edyra-academic-parent-dialog-parent-details-view-dialog-chips-c48d1da");

        if (dto.getCode() != null && !dto.getCode().isBlank()) {
            Span codeChip = new Span(dto.getCode());
            codeChip.addClassName("status-chip");
            codeChip.addClassName("status-chip--neutral");
            chips.add(codeChip);
        }
        if (dto.getGender() != null) {
            chips.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(dto.getGender(), "student.gender"));
        }
        if (dto.getPreferredLanguage() != null) {
            chips.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                    dto.getPreferredLanguage(), "language"));
        }

        Span email = new Span(dto.getEmail() != null ? dto.getEmail() : "");
        email.addClassName("edyra-academic-parent-dialog-parent-details-view-dialog-email-c40a8b5");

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

        OneFilesManager fileManager = OneFilesManager.create()
                .readOnly(true)
                .downloader((fileId, version) -> service.downloadFile(dto.getId(), null))
                .build();
        fileManager.setFile(name, dto.getType(), dto.getId());
        wrap.add(fileManager);
        return wrap;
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
        wrap.addClassName("edyra-academic-parent-dialog-parent-details-view-dialog-wrap-3937e57");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.addClassName("edyra-academic-parent-dialog-parent-details-view-dialog-ic-c457bbe");

        Span title = new Span(ic, new Span(" " + titleText));
        title.addClassName("edyra-academic-parent-dialog-parent-details-view-dialog-title-59a595b");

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