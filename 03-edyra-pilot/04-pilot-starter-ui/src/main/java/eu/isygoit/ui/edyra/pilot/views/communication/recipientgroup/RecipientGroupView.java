package eu.isygoit.ui.edyra.pilot.views.communication.recipientgroup;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RecipientGroupDto;
import eu.isygoit.dto.data.RecipientGroupMinDto;
import eu.isygoit.enums.IEnumAudienceScope;
import eu.isygoit.enums.IEnumRecipientKind;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.communication.recipientgroup.dialog.CreateRecipientGroupDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.recipientgroup.dialog.DeleteRecipientGroupDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.recipientgroup.dialog.RecipientGroupDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.recipientgroup.dialog.UpdateRecipientGroupDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * EDYRA Pilot — Groupes destinataires (pagination côté serveur).
 *
 * <p>A group is a named audience whose shape is
 * {@code (kind, scope) → one of schoolLevels / schoolClasses / emails}.
 * This view manages the catalogue; the sending pipeline resolves a group
 * into concrete recipient emails when it delivers a message.
 */
@Slf4j
@RouteScope
@Route(value = "edyra-pilot/recipient-groups", layout = EdyraPilotMainLayout.class)
@PermitAll
public class RecipientGroupView extends AbstractPaginatedView<RecipientGroupMinDto> {

    private final RecipientGroupServiceApi service;
    private final SchoolLevelServiceApi levelService;
    private final SchoolClassServiceApi classService;

    /* ─── Filters ─────────────────────────────────────────────────── */
    private IEnumRecipientKind.Types currentKind;
    private IEnumAudienceScope.Types currentScope;

    /* ─── Stats ───────────────────────────────────────────────────── */
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    @Autowired
    public RecipientGroupView(RecipientGroupServiceApi service,
                              SchoolLevelServiceApi levelService,
                              SchoolClassServiceApi classService) {
        this.service = service;
        this.levelService = levelService;
        this.classService = classService;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<RecipientGroupMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Component renderItem(RecipientGroupMinDto item) {
        return new RecipientGroupCard(this, item, this::refresh);
    }

    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<RecipientGroupMinDto> grid) {
        grid.addColumn(RecipientGroupMinDto::getCode)
                .setHeader(I18n.t("grid.col.code"))
                .setAutoWidth(true).setSortable(true);

        grid.addColumn(RecipientGroupMinDto::getName)
                .setHeader(I18n.t("grid.col.name"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);

        grid.addColumn(g -> g.getKind() != null
                        ? I18n.t("recipient.group.kind." + g.getKind().name()) : "-")
                .setHeader(I18n.t("grid.col.kind")).setAutoWidth(true);

        grid.addColumn(g -> g.getScope() != null
                        ? I18n.t("recipient.group.scope." + g.getScope().name()) : "-")
                .setHeader(I18n.t("grid.col.scope")).setAutoWidth(true);

        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(RecipientGroupMinDto g, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(g.getName(), lower) || contains(g.getCode(), lower);
    }

    @Override
    protected boolean matchesAdditionalFilters(RecipientGroupMinDto g) {
        if (currentKind != null && !currentKind.equals(g.getKind())) return false;
        if (currentScope != null && !currentScope.equals(g.getScope())) return false;
        return true;
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateRecipientGroupDialog(this, service, levelService, classService, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks — stats + filter bar
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"recipient-group-view"};
    }

    @Override
    protected Component buildPreToolbarContent() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("performance-stats");
        statsRow.setWidthFull();
        statsRow.setSpacing(true);
        statsRow.setPadding(false);
        statsRow.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
        updateStats();
        return statsContainer;
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        bar.addEnumFilter("recipient.group.filter.kind", IEnumRecipientKind.Types.values(),
                k -> I18n.t("recipient.group.kind." + k.name()),
                v -> {
                    currentKind = v;
                    applyLocalFilter();
                });

        bar.addEnumFilter("recipient.group.filter.scope", IEnumAudienceScope.Types.values(),
                s -> I18n.t("recipient.group.scope." + s.name()),
                v -> {
                    currentScope = v;
                    applyLocalFilter();
                });

        return bar;
    }

    @Override
    protected void onPageLoaded() {
        updateStats();
    }

    // ══════════════════════════════════════════════════════════════
    //  Stats row
    // ══════════════════════════════════════════════════════════════

    private void updateStats() {
        statsRow.removeAll();

        long total = currentItems.size();
        long custom  = currentItems.stream().filter(g -> g.getKind() == IEnumRecipientKind.Types.CUSTOM_EMAIL).count();
        long student = currentItems.stream().filter(g -> g.getKind() == IEnumRecipientKind.Types.STUDENT).count();
        long parent  = currentItems.stream().filter(g -> g.getKind() == IEnumRecipientKind.Types.PARENT).count();
        long staff   = currentItems.stream().filter(g -> g.getKind() == IEnumRecipientKind.Types.STAFF).count();

        statsRow.add(createStatCard(I18n.t("recipient.group.stats.total"),
                String.valueOf(total), VaadinIcon.USERS, "primary"));
        statsRow.add(createStatCard(I18n.t("recipient.group.stats.student"),
                String.valueOf(student), VaadinIcon.USER_CARD, "success"));
        statsRow.add(createStatCard(I18n.t("recipient.group.stats.parent"),
                String.valueOf(parent), VaadinIcon.USER_HEART, "contrast"));
        statsRow.add(createStatCard(I18n.t("recipient.group.stats.staff"),
                String.valueOf(staff), VaadinIcon.USERS, "warning"));
        statsRow.add(createStatCard(I18n.t("recipient.group.stats.custom"),
                String.valueOf(custom), VaadinIcon.ENVELOPE, "contrast"));
    }

    private Div createStatCard(String label, String value, VaadinIcon icon, String theme) {
        Div card = new Div();
        card.addClassName("stat-card");
        if (theme != null) card.addClassName("stat-card-" + theme);

        Div iconWrap = new Div(icon.create());
        iconWrap.addClassName("stat-card__icon");

        Div valueDiv = new Div(value);
        valueDiv.addClassName("stat-card__value");

        Div labelDiv = new Div(label);
        labelDiv.addClassName("stat-card__label");

        VerticalLayout layout = new VerticalLayout(iconWrap, valueDiv, labelDiv);
        layout.addClassName("stat-card__content");
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setAlignItems(FlexComponent.Alignment.START);
        card.add(layout);
        return card;
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String getTitleKey() {
        return "recipient.group.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "recipient.group.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "recipient.group.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "recipient.group.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "recipient.group.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "recipient.group.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.USERS;
    }

    @Override
    protected String getLoadErrorKey() {
        return "recipient.group.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("recipient.group.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    public void deleteRecipientGroup(RecipientGroupMinDto dto) {
        new DeleteRecipientGroupDialog(this, service, dto, this::refresh).open();
    }

    /**
     * Opens the read-only details dialog. Passes the level / class services
     * so the dialog can render the audience as {@code Name (CODE)}.
     */
    public void openDetailsDialog(RecipientGroupMinDto dto) {
        RecipientGroupDto full = fetchFull(dto);
        if (full != null) {
            new RecipientGroupDetailsViewDialog(full, levelService, classService).open();
        }
    }

    public void openUpdateDialog(RecipientGroupMinDto dto) {
        RecipientGroupDto full = fetchFull(dto);
        if (full != null) {
            new UpdateRecipientGroupDialog(this, service, levelService, classService, full, this::refresh).open();
        }
    }

    private RecipientGroupDto fetchFull(RecipientGroupMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load recipient group {} details", dto.getId(), e);
        }
        return null;
    }
}