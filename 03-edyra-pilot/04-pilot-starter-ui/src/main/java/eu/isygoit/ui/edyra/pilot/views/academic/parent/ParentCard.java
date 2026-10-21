package eu.isygoit.ui.edyra.pilot.views.academic.parent;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.ParentImageServiceApi;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.ProfileCard;
import eu.isygoit.ui.common.component.PhoneField;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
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
 *   image       -> downloaded through ParentImageService
 *   code / id   -> intentionally not shown
 * </pre>
 */
public class ParentCard extends ProfileCard<ParentView, Void, ParentMinDto> {

    private final ParentImageServiceApi imageService;
    private final Runnable onRefresh;

    public ParentCard(ParentView parentView,
                      ParentMinDto parent,
                      ParentImageServiceApi imageService,
                      Runnable onRefresh) {
        super(parentView, null, parent);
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
        return "wams-parent-card";
    }

    /**
     * No static path — the avatar is fetched via {@link #profileImageLoader()}.
     */
    @Override
    protected String profileImagePath() {
        return null;
    }

    /**
     * Downloads the parent avatar. Invoked by {@link ProfileCard#onCardAttach}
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
        return (nz(profile.getFirstName()) + " " + nz(profile.getLastName())).trim();
    }

    @Override
    protected String profileSubtitle() {
        return profile.getEmail();
    }

    /* ══════════════════════════════════════════════════════════════
     * Body — icon row: phone only (email lives in the header)
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Span profileStatusTag() {
        IEnumEnabledBinaryStatus.Types status = profile.getStatus();
        if (status == null) {
            return null;
        }
        return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(status, "parent.status");
    }

    /* ══════════════════════════════════════════════════════════════
     * Enum tags — none for parents (no enum fields besides status,
     * which already sits in the footer)
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected void buildBodyRows() {
        if (StringUtils.hasText(profile.getPhone())) {
            add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("parent.card.phone"), PhoneField.forDisplay(profile.getPhone())));
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions — Details → Edit → Delete
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Component buildEnumTags() {
        return null;
    }

    // onCardAttach is intentionally NOT overridden: ProfileCard's default
    // implementation already triggers profileImageLoader() on attach.

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons.eye(createDetailsButton(I18n.t("parent.card.view.tooltip"),
                () -> parentView.openDetailsDialog(profile)));

        Button editBtn = createEditButton(I18n.t("parent.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(profile));

        // Entity-specific action: sits between Edit and Delete (Delete stays last).
        Button childrenBtn = createIconButton(VaadinIcon.CHILD, I18n.t("parent.card.children.tooltip"));
        childrenBtn.addClickListener(e -> parentView.openChildrenDialog(profile));

        Button deleteBtn = createDeleteButton(I18n.t("parent.card.delete.tooltip"),
                () -> parentView.deleteParent(profile));

        return List.of(detailsBtn, editBtn, childrenBtn, deleteBtn);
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
