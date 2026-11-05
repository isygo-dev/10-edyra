package eu.isygoit.ui.edyra.pilot.views.strategy.staff;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.StaffImageServiceApi;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.ProfileCard;
import eu.isygoit.ui.common.component.PhoneField;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Card view for a single {@link StaffMinDto}.
 *
 * <p>Layout (inherited from {@link ProfileCard}):
 * <ul>
 *   <li><b>Header</b> — code badge + title + full name over email on one line.</li>
 *   <li><b>Body</b>   — icon rows: phone, department, service, site.
 *       <ul>
 *         <li>Department and service display their <b>resolved name</b>;
 *             the stored code is exposed via the native {@code title}
 *             attribute (browser tooltip).</li>
 *         <li>Rows whose value is blank are omitted.</li>
 *       </ul>
 *   </li>
 *   <li><b>Enum tags</b> — gender, contract type, role — bottom of the body.</li>
 *   <li><b>Footer</b> — status tag (left) + Details / Edit / Delete (right).</li>
 * </ul>
 *
 * <p>All of {@link StaffMinDto}'s business fields are surfaced; only
 * {@code id} and {@code imagePath} are intentionally hidden — they are
 * technical identifiers, and the avatar itself is downloaded (never rendered
 * from the raw path).
 */
public class StaffCard extends ProfileCard<StaffView, Void, StaffMinDto> {

    private final StaffImageServiceApi imageService;
    private final Runnable onRefresh;

    public StaffCard(StaffView parentView,
                     StaffMinDto staff,
                     StaffImageServiceApi imageService,
                     Runnable onRefresh) {
        super(parentView, null, staff);
        this.imageService = imageService;
        this.onRefresh = onRefresh;
        initCard();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    /**
     * Attaches a native HTML tooltip ({@code title} attribute) to a component,
     * so the underlying code stays discoverable without cluttering the row.
     */
    private static <C extends Component> C withTooltip(C component, String tooltip) {
        if (component != null && tooltip != null && !tooltip.isBlank()) {
            component.getElement().setAttribute("title", tooltip);
        }
        return component;
    }

    /* ══════════════════════════════════════════════════════════════
     * Profile accessors
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected String profileImagePath() {
        return null;
    }

    @Override
    protected ProfileImageLoader profileImageLoader() {
        if (imageService == null || profile == null || profile.getId() == null) {
            return null;
        }
        return () -> {
            ResponseEntity<Resource> response = imageService.downloadImage(profile.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody().getContentAsByteArray();
            }
            return null;
        };
    }

    @Override
    protected String profileFullName() {
        String base = (nz(profile.getFirstName()) + " " + nz(profile.getLastName())).trim();
        return StringUtils.hasText(profile.getTitle())
                ? profile.getTitle().trim() + " " + base
                : base;
    }

    @Override
    protected String profileSubtitle() {
        return profile.getEmail();
    }

    /* ══════════════════════════════════════════════════════════════
     * Body — every business string field, blank rows skipped
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected void buildBodyRows() {
        if (StringUtils.hasText(profile.getPhone())) {
            add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("staff.field.phone"), PhoneField.forDisplay(profile.getPhone())));
        }

        if (StringUtils.hasText(profile.getDepartment())) {
            // Display the resolved name, expose the stored code as a tooltip.
            add(withTooltip(
                    createIconRow(VaadinIcon.BUILDING,
                            I18n.t("staff.field.department"),
                            parentView.departmentName(profile.getDepartment())),
                    profile.getDepartment()));
        }

        if (StringUtils.hasText(profile.getService())) {
            add(withTooltip(
                    createIconRow(VaadinIcon.CUBES,
                            I18n.t("staff.field.service"),
                            parentView.serviceName(profile.getService())),
                    profile.getService()));
        }

        if (StringUtils.hasText(profile.getSite())) {
            add(createIconRow(VaadinIcon.MAP_MARKER,
                    I18n.t("staff.field.site"), profile.getSite()));
        }
        // (email already shown under the name in the header — no duplicate row)
    }

    /* ══════════════════════════════════════════════════════════════
     * Status — footer badge
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Span profileStatusTag() {
        IEnumStaffStatus.Types status = profile.getStatus();
        if (status == null) {
            return null;
        }
        return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(status, "staff.status");
    }

    /* ══════════════════════════════════════════════════════════════
     * Enum tags — gender, contract, role
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Component buildEnumTags() {
        Span gender = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                profile.getGender(), "staff.gender");

        Span contractType = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                profile.getContractType(), "staff.contract");

        Span role = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                profile.getRole(), "staff.role");

        return buildEnumTagsRow(gender, contractType, role);
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions — Details → Edit → Delete
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons.eye(
                createDetailsButton(I18n.t("staff.details.tooltip"),
                        () -> parentView.openDetailsDialog(profile)));

        Button editBtn = createEditButton(I18n.t("staff.edit.tooltip"),
                () -> parentView.openUpdateDialog(profile));

        Button incidentBtn = createIconButton(
                VaadinIcon.WARNING, I18n.t("staff.incident.tooltip"));
        incidentBtn.addClickListener(e -> parentView.openCreateIncident(profile));

        Button deleteBtn = createDeleteButton(I18n.t("staff.delete.tooltip"),
                () -> parentView.deleteStaff(profile));

        return List.of(detailsBtn, editBtn, incidentBtn, deleteBtn);
    }

    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, profile.getCode());
    }
}