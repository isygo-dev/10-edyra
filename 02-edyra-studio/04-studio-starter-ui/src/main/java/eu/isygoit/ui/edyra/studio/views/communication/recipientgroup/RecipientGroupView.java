package eu.isygoit.ui.edyra.studio.views.communication.recipientgroup;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RecipientGroupDto;
import eu.isygoit.dto.data.RecipientGroupMinDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumAudienceScope;
import eu.isygoit.enums.IEnumRecipientKind;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.dialog.CreateRecipientGroupDialog;
import eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.dialog.DeleteRecipientGroupDialog;
import eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.dialog.RecipientGroupDetailsViewDialog;
import eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.dialog.UpdateRecipientGroupDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * EDYRA Studio — Groupes destinataires (pagination côté serveur).
 *
 * <p>A group is a named audience whose shape is
 * {@code (kind, scope, schoolYear) → one of schoolLevels / schoolClasses / emails}.
 * This view manages the catalogue; the sending pipeline resolves a group
 * into concrete recipient emails when it delivers a message.
 *
 * <p>The filter bar is <b>metadata-driven</b> — it reflects the four
 * {@code @Criteria}-annotated fields on {@link eu.isygoit.model.RecipientGroup}
 * ({@code code}, {@code name}, {@code kind}, {@code scope}) in the order
 * given by their {@code @Criteria(n)} value. The two enum fields are hinted
 * so they render as {@code ComboBox}; {@code code} / {@code name} fall through
 * to the {@code FilterBar}'s default {@code TextField}. Filtering runs
 * server-side through {@link RecipientGroupServiceApi#findAllFilteredByCriteria}.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/recipient-groups", layout = EdyraStudioMainLayout.class)
@PermitAll
public class RecipientGroupView extends AbstractPaginatedView<RecipientGroupMinDto> {

    private final RecipientGroupServiceApi service;
    private final SchoolLevelServiceApi levelService;
    private final SchoolClassServiceApi classService;
    private final SchoolYearServiceApi schoolYearService;

    /* ─── Stats ───────────────────────────────────────────────────── */
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    /* ─── School-year code → name cache (for card display) ────────── */
    private Map<String, String> schoolYearNameByCode = Map.of();
    private boolean schoolYearLookupsLoaded = false;

    @Autowired
    public RecipientGroupView(RecipientGroupServiceApi service,
                              SchoolLevelServiceApi levelService,
                              SchoolClassServiceApi classService,
                              SchoolYearServiceApi schoolYearService) {
        this.service = service;
        this.levelService = levelService;
        this.classService = classService;
        this.schoolYearService = schoolYearService;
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

    /**
     * Server-side criteria filter — used by {@link FilterBar}'s Apply action
     * (wired through {@code bar.setOnApply(this::applyCriteria)}).
     */
    @Override
    protected PaginatedResponseDto<? extends RecipientGroupMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var response = service.findAllFilteredByCriteria(criteria, page, size);
        return response != null ? response.getBody() : null;
    }

    /**
     * Reads the {@code @Criteria}-annotated fields off the entity (via the
     * REST API) in the order they were declared. The response is already
     * ordered by the {@code @Criteria(n)} value, so a {@link LinkedHashMap}
     * preserves that order in the filter bar.
     */
    @Override
    protected Map<String, String> fetchCriteriaMetadata() {
        try {
            var response = service.getAnnotatedCriteria();
            if (response != null && response.getBody() != null) {
                LinkedHashMap<String, String> ordered = new LinkedHashMap<>(response.getBody().size());
                for (CriteriaFieldDto field : response.getBody()) {
                    ordered.put(field.name(), field.type());
                }
                return ordered;
            }
        } catch (Exception e) {
            log.warn("Cannot load criteria metadata", e);
        }
        return new LinkedHashMap<>();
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

        // Resolve the display name (falls back to the raw code if unknown).
        grid.addColumn(g -> g.getSchoolYear() != null ? schoolYearName(g.getSchoolYear()) : "-")
                .setHeader(I18n.t("grid.col.school.year")).setAutoWidth(true);

        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(RecipientGroupMinDto g, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(g.getName(), lower) || contains(g.getCode(), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateRecipientGroupDialog(this, service, levelService, classService, schoolYearService,
                this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  School-year name resolution (used by the card and the grid)
    // ══════════════════════════════════════════════════════════════

    /**
     * Resolves a stored {@code schoolYear} code to its display name.
     * Falls back to the raw code when the year is not (or no longer) in the
     * catalogue, so the card/grid always shows something meaningful.
     *
     * <p>Mirrors {@link eu.isygoit.ui.edyra.studio.views.communication.messages.MessageView#senderName(String)}:
     * the lookup is loaded lazily once and cached for the view's lifetime.
     */
    public String schoolYearName(String code) {
        if (code == null || code.isBlank()) return null;
        ensureSchoolYearLookups();
        String name = schoolYearNameByCode.get(code);
        return (name != null && !name.isBlank()) ? name : code;
    }

    private void ensureSchoolYearLookups() {
        if (schoolYearLookupsLoaded) return;
        schoolYearLookupsLoaded = true;
        if (schoolYearService == null) return;
        try {
            var r = schoolYearService.findAllList();
            if (r != null && r.getBody() != null) {
                schoolYearNameByCode = r.getBody().stream()
                        .filter(y -> y.getCode() != null)
                        .collect(Collectors.toMap(
                                SchoolYearMinDto::getCode,
                                y -> y.getName() != null ? y.getName() : "",
                                (a, b) -> a));
            }
        } catch (Exception e) {
            log.warn("Cannot load school years for the recipient-group card", e);
        }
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

    /**
     * Metadata-driven filter bar. Criteria (in {@code @Criteria(n)} order):
     * <ol>
     *   <li>{@code code} — text</li>
     *   <li>{@code name} — text</li>
     *   <li>{@code kind} — enum dropdown ({@code IEnumRecipientKind.Types})</li>
     *   <li>{@code scope} — enum dropdown ({@code IEnumAudienceScope.Types})</li>
     * </ol>
     *
     * <p>Apply → {@code applyCriteria(criteria)} → server-side
     * {@link #fetchFilteredPage(String, int, int)}; Clear → {@code clearCriteria()}
     * → reload the unfiltered page.
     */
    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar(fetchCriteriaMetadata(), List.of(), getEnumHints());
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
        return bar;
    }

    /**
     * The {@link FilterBar} hint map is {@code Map<String, Class<? extends Enum<?>>>} —
     * it can only hint enum fields (which then render as {@code ComboBox}).
     * Text criteria ({@code code}, {@code name}) must <b>not</b> be hinted —
     * the {@code FilterBar}'s default branch renders them as a {@code TextField}.
     */
    private Map<String, Class<? extends Enum<?>>> getEnumHints() {
        return Map.of(
                "kind", IEnumRecipientKind.Types.class,
                "scope", IEnumAudienceScope.Types.class
        );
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
        long custom = currentItems.stream().filter(g -> g.getKind() == IEnumRecipientKind.Types.CUSTOM_EMAIL).count();
        long student = currentItems.stream().filter(g -> g.getKind() == IEnumRecipientKind.Types.STUDENT).count();
        long parent = currentItems.stream().filter(g -> g.getKind() == IEnumRecipientKind.Types.PARENT).count();
        long staff = currentItems.stream().filter(g -> g.getKind() == IEnumRecipientKind.Types.STAFF).count();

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
     * Opens the read-only details dialog. Passes the level / class / year
     * services so the dialog can render the audience as {@code Name (CODE)}.
     */
    public void openDetailsDialog(RecipientGroupMinDto dto) {
        RecipientGroupDto full = fetchFull(dto);
        if (full != null) {
            new RecipientGroupDetailsViewDialog(full, levelService, classService, schoolYearService).open();
        }
    }

    public void openUpdateDialog(RecipientGroupMinDto dto) {
        RecipientGroupDto full = fetchFull(dto);
        if (full != null) {
            new UpdateRecipientGroupDialog(this, service, levelService, classService, schoolYearService,
                    full, this::refresh).open();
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