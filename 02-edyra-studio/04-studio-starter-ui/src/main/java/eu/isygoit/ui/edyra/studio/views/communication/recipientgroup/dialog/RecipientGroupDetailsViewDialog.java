package eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.RecipientGroupDto;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumAudienceScope;
import eu.isygoit.enums.IEnumRecipientKind;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Read-only view of a {@link RecipientGroupDto}: identity + the single
 * audience list that matches {@code (kind, scope, schoolYear)}.
 *
 * <p>For {@code LEVEL} and {@code CLASS} scopes the audience is rendered as
 * <b>{@code Name (CODE)}</b>, and the targeting school year is shown next to
 * it (resolved through {@link SchoolYearServiceApi}). The codes come from the
 * DTO; names are resolved lazily once per dialog. A code that no longer
 * matches any loaded level/class/year falls back to the bare code.
 */
@Slf4j
public class RecipientGroupDetailsViewDialog extends StudioDetailsDialog {

    private final RecipientGroupDto dto;
    private final SchoolLevelServiceApi levelService;
    private final SchoolClassServiceApi classService;
    private final SchoolYearServiceApi schoolYearService;

    /* Lazy-loaded code → name maps (empty on failure). */
    private Map<String, String> levelNameByCode = Map.of();
    private Map<String, String> classNameByCode = Map.of();
    private Map<String, String> schoolYearNameByCode = Map.of();

    public RecipientGroupDetailsViewDialog(RecipientGroupDto dto,
                                           SchoolLevelServiceApi levelService,
                                           SchoolClassServiceApi classService,
                                           SchoolYearServiceApi schoolYearService) {
        super(I18n.t("recipient.group.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        this.levelService = levelService;
        this.classService = classService;
        this.schoolYearService = schoolYearService;
        applyWidth(StudioDialogLayout.WIDTH_M);
        ensureLookups();
        buildContent();
    }

    /* ══════════════════════════════════════════════════════════════
     * Code → name resolution
     * ══════════════════════════════════════════════════════════════ */

    private static String formatList(List<String> codes, Function<String, String> formatter) {
        if (codes == null || codes.isEmpty()) return "-";
        return codes.stream().map(formatter).collect(Collectors.joining(", "));
    }

    private static String joinOrDash(List<String> list) {
        return list == null || list.isEmpty() ? "-" : String.join(", ", list);
    }

    private void ensureLookups() {
        if (levelService != null) {
            try {
                var resp = levelService.findAllList();
                if (resp != null && resp.getBody() != null) {
                    levelNameByCode = resp.getBody().stream()
                            .filter(l -> l.getCode() != null)
                            .collect(Collectors.toMap(
                                    SchoolLevelMinDto::getCode,
                                    l -> l.getName() != null ? l.getName() : "",
                                    (a, b) -> a));
                }
            } catch (Exception e) {
                log.warn("Cannot load school levels for the recipient-group details dialog", e);
            }
        }
        if (classService != null) {
            try {
                var resp = classService.findAllList();
                if (resp != null && resp.getBody() != null) {
                    classNameByCode = resp.getBody().stream()
                            .filter(c -> c.getCode() != null)
                            .collect(Collectors.toMap(
                                    SchoolClassMinDto::getCode,
                                    c -> c.getName() != null ? c.getName() : "",
                                    (a, b) -> a));
                }
            } catch (Exception e) {
                log.warn("Cannot load school classes for the recipient-group details dialog", e);
            }
        }
        if (schoolYearService != null) {
            try {
                var resp = schoolYearService.findAllList();
                if (resp != null && resp.getBody() != null) {
                    schoolYearNameByCode = resp.getBody().stream()
                            .filter(y -> y.getCode() != null)
                            .collect(Collectors.toMap(
                                    SchoolYearMinDto::getCode,
                                    y -> y.getName() != null ? y.getName() : "",
                                    (a, b) -> a));
                }
            } catch (Exception e) {
                log.warn("Cannot load school years for the recipient-group details dialog", e);
            }
        }
    }

    /**
     * Renders a single level code as {@code Name (CODE)} — or {@code CODE}
     * alone when the level is no longer present in the loaded catalogue.
     */
    private String formatLevel(String code) {
        if (code == null || code.isBlank()) return "-";
        String name = levelNameByCode.get(code);
        return (name != null && !name.isBlank()) ? name + " (" + code + ")" : code;
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Renders a single class code as {@code Name (CODE)} — same fallback as
     * {@link #formatLevel(String)}.
     */
    private String formatClass(String code) {
        if (code == null || code.isBlank()) return "-";
        String name = classNameByCode.get(code);
        return (name != null && !name.isBlank()) ? name + " (" + code + ")" : code;
    }

    /**
     * Renders a single school-year code as {@code Name (CODE)}.
     */
    private String formatSchoolYear(String code) {
        if (code == null || code.isBlank()) return "-";
        String name = schoolYearNameByCode.get(code);
        return (name != null && !name.isBlank()) ? name + " (" + code + ")" : code;
    }

    private void buildContent() {
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("recipient.group.field.code"), dash(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.USERS, I18n.t("recipient.group.field.name"), dash(dto.getName()));
        StudioEnumTag.addDetailField(idGrid, VaadinIcon.TAG, I18n.t("recipient.group.field.kind"),
                dto.getKind(), "recipient.group.kind");
        StudioEnumTag.addDetailField(idGrid, VaadinIcon.FILTER, I18n.t("recipient.group.field.scope"),
                dto.getScope(), "recipient.group.scope");

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            addFieldToGrid(idGrid, VaadinIcon.FILE_TEXT,
                    I18n.t("recipient.group.field.description"), dto.getDescription());
        }

        addTab(I18n.t("recipient.group.dialog.details.section.identification"),
                createSection(I18n.t("recipient.group.dialog.details.section.identification"), idGrid));

        VerticalLayout audience = StudioDialogLayout.stack();
        boolean isCustom = dto.getKind() == IEnumRecipientKind.Types.CUSTOM_EMAIL;
        if (isCustom) {
            Div grid = createDetailGrid();
            addFieldToGrid(grid, VaadinIcon.ENVELOPE,
                    I18n.t("recipient.group.field.emails"), joinOrDash(dto.getEmails()));
            audience.add(grid);
        } else if (dto.getScope() == IEnumAudienceScope.Types.LEVEL) {
            Div grid = createDetailGrid();
            addFieldToGrid(grid, VaadinIcon.LEVEL_UP,
                    I18n.t("recipient.group.field.school.levels"),
                    formatList(dto.getSchoolLevels(), this::formatLevel));
            addFieldToGrid(grid, VaadinIcon.CALENDAR,
                    I18n.t("recipient.group.field.school.year"),
                    formatSchoolYear(dto.getSchoolYear()));
            audience.add(grid);
        } else if (dto.getScope() == IEnumAudienceScope.Types.CLASS) {
            Div grid = createDetailGrid();
            addFieldToGrid(grid, VaadinIcon.GRID,
                    I18n.t("recipient.group.field.school.classes"),
                    formatList(dto.getSchoolClasses(), this::formatClass));
            addFieldToGrid(grid, VaadinIcon.CALENDAR,
                    I18n.t("recipient.group.field.school.year"),
                    formatSchoolYear(dto.getSchoolYear()));
            audience.add(grid);
        } else {
            audience.add(new Span(I18n.t("recipient.group.details.all.audience")));
        }
        addTab(I18n.t("recipient.group.dialog.details.section.audience"),
                createSection(I18n.t("recipient.group.dialog.details.section.audience"), audience));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}