package eu.isygoit.ui.edyra.pilot.views.academic.parent.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.dialog.DetailHero;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Read-only view of a {@link ParentDto}: every DTO field except {@code id}
 * (never displayed) is shown, grouped in tabs. {@code code} is read-only.
 *
 * <p>The hero avatar is <b>downloaded</b> through {@link ParentFacadeServiceApi};
 * the DTO's static {@code imagePath} is only used as a fallback when the
 * download fails.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class ParentDetailsViewDialog extends PilotDetailsDialog {

    private final ParentDto dto;
    private final ParentFacadeServiceApi service;

    public ParentDetailsViewDialog(ParentDto dto,
                                   ParentFacadeServiceApi service) {
        super(I18n.t("parent.dialog.details.title",
                dto.getFirstName() + " " + dto.getLastName()));
        this.service = service;
        this.dto = reloadFullIfNeeded(dto, service);

        applyWidth(PilotDialogLayout.WIDTH_L);
        buildContent();
    }

    private static ParentDto reloadFullIfNeeded(ParentDto dto, ParentFacadeServiceApi service) {
        if (dto == null || dto.getId() == null || service == null) return dto;
        boolean needsReload = (dto.getAdditionalFiles() == null || dto.getAdditionalFiles().isEmpty())
                && (dto.getImagePath() == null || dto.getImagePath().isBlank());
        if (!needsReload) return dto;
        try {
            ResponseEntity<ParentDto> response = service.findById(dto.getId());
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception ex) {
            log.warn("Failed to reload full parent {}", dto.getId(), ex);
        }
        return dto;
    }

    /* ------------------------------------------------------------------
     * Content
     * ------------------------------------------------------------------ */

    private static Span codeChip(Span span) {
        span.addClassName("status-chip");
        span.addClassName("status-chip--neutral");
        return span;
    }

    private static String date(LocalDate value) {
        return value == null ? "-" : BidiLtr.wrap(LocaleAwareDateFormat.format(value));
    }

    private static String yesNo(Boolean value) {
        if (value == null) return "-";
        return Boolean.TRUE.equals(value) ? I18n.t("common.yes") : I18n.t("common.no");
    }

    private void buildContent() {
        addIdentityTab();
        addContactTab();
        addProfessionalTab();
        addNotificationsTab();

        Component singleFile = buildSingleFileSection();
        if (singleFile != null) {
            addTab(I18n.t("parent.dialog.details.section.primary.document"), singleFile);
        }
        addTab(I18n.t("parent.dialog.details.section.additional.files"), buildMultiFileSection());

        addFileMetadataTab(dto.getFileName(), dto.getOriginalFileName(), dto.getPath(),
                dto.getExtension(), dto.getType(), dto.getCategory());
        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    private void addIdentityTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("parent.field.code"), dash(dto.getCode()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("parent.field.status"),
                dto.getStatus(), "parent.status");
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("parent.field.title"), dash(dto.getTitle()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("parent.field.first.name"), dash(dto.getFirstName()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("parent.field.last.name"), dash(dto.getLastName()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.USER_CARD, I18n.t("parent.field.gender"),
                dto.getGender(), "student.gender");
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("parent.field.birth.date"), date(dto.getBirthDate()));
        addFieldToGrid(grid, VaadinIcon.CREDIT_CARD, I18n.t("parent.field.national.id"), dash(dto.getNationalId()));
        addFieldToGrid(grid, VaadinIcon.FLAG, I18n.t("parent.field.nationality"), dash(dto.getNationality()));

        VerticalLayout identity = PilotDialogLayout.stack();
        identity.add(buildHero(), createSection(I18n.t("parent.dialog.details.section.identity"), grid));
        addTab(I18n.t("parent.dialog.details.section.identity"), identity);
    }

    /* ------------------------------------------------------------------
     * Hero
     * ------------------------------------------------------------------ */

    private void addContactTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.ENVELOPE, I18n.t("parent.field.email"), dash(dto.getEmail()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("parent.field.phone"), dash(PhoneField.forDisplay(dto.getPhone())));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("parent.field.phone.alt"), dash(PhoneField.forDisplay(dto.getPhoneAlt())));
        addFieldToGrid(grid, VaadinIcon.HOME, I18n.t("parent.field.address"), dash(dto.getAddress()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("parent.field.city"), dash(dto.getCity()));
        addFieldToGrid(grid, VaadinIcon.MAP_MARKER, I18n.t("parent.field.postal.code"), dash(dto.getPostalCode()));
        addFieldToGrid(grid, VaadinIcon.FLAG, I18n.t("parent.field.country"), dash(dto.getCountry()));
        addTab(I18n.t("parent.dialog.details.section.contact"),
                createSection(I18n.t("parent.dialog.details.section.contact"), grid));
    }

    private void addProfessionalTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.BRIEFCASE, I18n.t("parent.field.occupation"), dash(dto.getOccupation()));
        addFieldToGrid(grid, VaadinIcon.BUILDING, I18n.t("parent.field.employer"), dash(dto.getEmployer()));
        addFieldToGrid(grid, VaadinIcon.CONNECT, I18n.t("parent.field.account.code"), dash(dto.getAccountCode()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.GLOBE, I18n.t("parent.field.preferred.language"),
                dto.getPreferredLanguage(), "language");
        addTab(I18n.t("parent.dialog.details.section.professional"),
                createSection(I18n.t("parent.dialog.details.section.professional"), grid));
    }

    private void addNotificationsTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.ENVELOPE, I18n.t("parent.field.notify.email"),
                yesNo(dto.getReceiveEmailNotifications()));
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("parent.field.notify.sms"),
                yesNo(dto.getReceiveSmsNotifications()));
        addFieldToGrid(grid, VaadinIcon.BELL, I18n.t("parent.field.notify.push"),
                yesNo(dto.getReceivePushNotifications()));
        addTab(I18n.t("parent.dialog.details.section.notifications"),
                createSection(I18n.t("parent.dialog.details.section.notifications"), grid));
    }

    /* ------------------------------------------------------------------
     * Files
     * ------------------------------------------------------------------ */

    private Component buildHero() {
        String fullName = (dash(dto.getFirstName()) + " " + dash(dto.getLastName())).trim();
        if (dto.getTitle() != null && !dto.getTitle().isBlank()) {
            fullName = dto.getTitle() + " " + fullName;
        }

        List<Component> chips = new ArrayList<>();
        if (dto.getCode() != null && !dto.getCode().isBlank()) {
            chips.add(codeChip(new Span(dto.getCode())));
        }
        if (dto.getStatus() != null) {
            chips.add(PilotEnumTag.of(dto.getStatus(), "parent.status"));
        }
        if (dto.getGender() != null) {
            chips.add(PilotEnumTag.of(dto.getGender(), "student.gender"));
        }
        if (dto.getPreferredLanguage() != null) {
            chips.add(PilotEnumTag.of(dto.getPreferredLanguage(), "language"));
        }

        return new DetailHero(downloadAvatar(), dto.getImagePath(), fullName, dto.getEmail(),
                chips.toArray(Component[]::new));
    }

    private StreamResource downloadAvatar() {
        if (service == null || dto == null || dto.getId() == null) return null;
        try {
            ResponseEntity<Resource> response = service.downloadImage(dto.getId());
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                byte[] bytes = response.getBody().getContentAsByteArray();
                if (bytes != null && bytes.length > 0) {
                    return new StreamResource("parent_" + dto.getId() + ".jpg",
                            () -> new ByteArrayInputStream(bytes));
                }
            }
        } catch (Exception e) {
            log.warn("Failed to download avatar for parent {}", dto.getId(), e);
        }
        return null;
    }

    /* ------------------------------------------------------------------
     * Helpers
     * ------------------------------------------------------------------ */

    private Component buildSingleFileSection() {
        String name = dto.getOriginalFileName();
        if (name == null || name.isBlank()) return null;

        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("parent.dialog.details.section.primary.document"), VaadinIcon.FILE_TEXT_O);

        OneFilesManager fileManager = OneFilesManager.create()
                .readOnly(true)
                .downloader((fileId, version) -> service.downloadFile(dto.getId(), null))
                .build();
        fileManager.setFile(name, dto.getType(), dto.getId());
        section.add(fileManager);
        return section;
    }

    private Component buildMultiFileSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("parent.dialog.details.section.additional.files"), VaadinIcon.FILE);

        AdditionalFilesManager<?> manager = AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("parent.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();

        section.add(manager);
        return section;
    }
}