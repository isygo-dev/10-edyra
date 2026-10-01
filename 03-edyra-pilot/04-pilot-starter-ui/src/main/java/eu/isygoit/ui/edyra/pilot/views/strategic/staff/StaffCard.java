package eu.isygoit.ui.edyra.pilot.views.strategic.staff;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard.ChipColor;
import eu.isygoit.ui.common.card.ProfileCard;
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
 */
public class StaffCard extends ProfileCard<StaffView, Void, StaffMinDto> {

    private final Runnable onRefresh;

    public StaffCard(StaffView parentView, StaffMinDto staff, Runnable onRefresh) {
        super(parentView, null, staff);
        this.onRefresh = onRefresh;
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    /* ══════════════════════════════════════════════════════════════
     * Profile accessors
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected String profileImagePath() {
        return profile.getImagePath();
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

    @Override
    protected Span profileStatusTag() {
        IEnumStaffStatus.Types status = profile.getStatus();
        if (status == null) {
            return null;
        }
        String label = translate("staff.status." + status.name().toLowerCase(), status);
        Span chip = buildStatusChip(label, ChipColor.fromStaffStatus(status.name()));
        chip.getElement().setAttribute("title", label);
        return chip;
    }

    /* ══════════════════════════════════════════════════════════════
     * Body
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
     * Enum tags
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Component buildEnumTags() {
        Span gender = buildEnumChip(
                profile.getGender(),
                "staff.gender",
                ChipColor.INFO,
                "staff.field.gender");

        Span contractType = buildEnumChip(
                profile.getContractType(),
                "staff.contractType",
                ChipColor.WARNING,
                "staff.field.contractType");

        Span role = buildEnumChip(
                profile.getRole(),
                "staff.role",
                ChipColor.SUCCESS,
                "staff.field.role");

        return buildEnumTagsRow(gender, contractType, role);
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions — Details → Edit → Delete
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createDetailsButton(I18n.t("staff.details.tooltip"),
                () -> parentView.openDetailsDialog(profile));

        Button editBtn = createEditButton(I18n.t("staff.edit.tooltip"),
                () -> parentView.openUpdateDialog(profile));

        Button deleteBtn = createDeleteButton(I18n.t("staff.delete.tooltip"),
                () -> parentView.deleteStaff(profile));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}