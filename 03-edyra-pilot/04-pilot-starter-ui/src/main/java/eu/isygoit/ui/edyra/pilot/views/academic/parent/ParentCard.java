package eu.isygoit.ui.edyra.pilot.views.academic.parent;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard.ChipColor;
import eu.isygoit.ui.common.card.ProfileCard;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Card view for a single {@link ParentMinDto}.
 *
 * <p>Layout (inherited from {@link ProfileCard}):
 * <ul>
 *   <li><b>Header</b> — avatar + (full name over email) on one line.</li>
 *   <li><b>Body</b>   — icon row: phone.</li>
 *   <li><b>Footer</b> — status tag (left) + Details / Edit / Delete (right).</li>
 * </ul>
 *
 * <p>Fields of {@link ParentMinDto} represented:
 * <pre>
 *   firstName   -> part of full name
 *   lastName    -> part of full name
 *   email       -> header subtitle
 *   phone       -> icon row (PHONE)
 *   status      -> footer tag (ENABLED / DISABLED)
 *   imagePath   -> avatar
 *   code / id   -> intentionally not shown
 * </pre>
 */
public class ParentCard extends ProfileCard<ParentView, Void, ParentMinDto> {

    private final Runnable onRefresh;

    public ParentCard(ParentView parentView, ParentMinDto parent, Runnable onRefresh) {
        super(parentView, null, parent);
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
        return (nz(profile.getFirstName()) + " " + nz(profile.getLastName())).trim();
    }

    @Override
    protected String profileSubtitle() {
        return profile.getEmail();
    }

    @Override
    protected Span profileStatusTag() {
        IEnumEnabledBinaryStatus.Types status = profile.getStatus();
        if (status == null) {
            return null;
        }
        String label = translate("parent.status." + status.name().toLowerCase(), status);
        Span chip = buildStatusChip(label, ChipColor.fromEnabledStatus(status.name()));
        chip.getElement().setAttribute("title", label);
        return chip;
    }

    /* ══════════════════════════════════════════════════════════════
     * Body — icon row: phone only (email lives in the header)
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected void buildBodyRows() {
        if (StringUtils.hasText(profile.getPhone())) {
            add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("parent.card.phone"), profile.getPhone()));
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Enum tags — none for parents (no enum fields besides status,
     * which already sits in the footer)
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Component buildEnumTags() {
        return null;
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions — Details → Edit → Delete
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createDetailsButton(I18n.t("parent.card.view.tooltip"),
                () -> parentView.openDetailsDialog(profile));

        Button editBtn = createEditButton(I18n.t("parent.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(profile));

        Button deleteBtn = createDeleteButton(I18n.t("parent.card.delete.tooltip"),
                () -> parentView.deleteParent(profile));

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