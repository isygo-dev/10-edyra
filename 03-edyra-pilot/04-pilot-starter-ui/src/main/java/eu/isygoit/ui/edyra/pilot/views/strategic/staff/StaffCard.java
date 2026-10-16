package eu.isygoit.ui.edyra.pilot.views.strategic.staff;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.StaffImageServiceApi;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.ProfileCard;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Card view for a single {@link StaffMinDto}.
 *
 * <p>Layout (inherited from {@link ProfileCard}):
 * <ul>
 *   <li><b>Header</b> — avatar + (full name over email) on one line.</li>
 *   <li><b>Body</b>   — icon rows: phone.</li>
 *   <li><b>Enum tags</b> — gender, contract type, role — bottom of the body.</li>
 *   <li><b>Footer</b> — status tag (left) + Details / Edit / Delete (right).</li>
 * </ul>
 *
 * <p>The avatar is <b>downloaded</b> through {@link StaffImageServiceApi} via
 * {@link #profileImageLoader()} rather than being resolved from a static URL.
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

    /* ══════════════════════════════════════════════════════════════
     * Profile accessors
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    /**
     * No static path — the avatar is fetched via {@link #profileImageLoader()}.
     */
    @Override
    protected String profileImagePath() {
        return null;
    }

    /**
     * Downloads the staff avatar. Invoked by {@link ProfileCard#onCardAttach}
     * inside {@code ui.access}, so the blocking Feign call is safe here.
     */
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
     * Body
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
     * Enum tags
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected void buildBodyRows() {
        if (StringUtils.hasText(profile.getPhone())) {
            add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("staff.field.phone"), profile.getPhone()));
        }
        // (email already shown under the name in the header — no duplicate row)
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions — Details → Edit → Delete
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

    // onCardAttach is intentionally NOT overridden: ProfileCard's default
    // implementation already triggers profileImageLoader() on attach.

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons.eye(createDetailsButton(I18n.t("staff.details.tooltip"),
                () -> parentView.openDetailsDialog(profile)));

        Button editBtn = createEditButton(I18n.t("staff.edit.tooltip"),
                () -> parentView.openUpdateDialog(profile));

        Button deleteBtn = createDeleteButton(I18n.t("staff.delete.tooltip"),
                () -> parentView.deleteStaff(profile));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    /**
     * Business code as the primary line of the card, with a copy button.
     */
    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, profile.getCode());
    }
}
