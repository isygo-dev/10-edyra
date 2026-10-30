package eu.isygoit.ui.edyra.pilot.views.academic.subject;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog.CreateSubjectDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog.DeleteSubjectDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog.SubjectDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog.UpdateSubjectDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * EDYRA Pilot — Gestion des matières (pagination côté serveur).
 *
 * <p>Metadata-driven filter bar. {@code status} is still an enum criterion
 * and is resolved through a per-field hint; {@code category} is stored as a
 * code of the {@code SUBCAT} annex table and is filtered as free text.
 * {@code coefficient} is no longer a criterion — it lives per level and is
 * edited in the subject dialog's Levels tab.
 *
 * <p>{@code category} values are stored as codes of the {@code SUBCAT} annex
 * table; the dialog manages creation, this view displays the raw stored code.
 */
@Slf4j
@RouteScope
@Route(value = "edyra-pilot/subjects", layout = EdyraPilotMainLayout.class)
@PermitAll
public class SubjectView extends AbstractPaginatedView<SubjectMinDto> {

    private final SubjectServiceApi service;
    private final AnnexServiceApi annexService;

    @Autowired
    public SubjectView(SubjectServiceApi service, AnnexServiceApi annexService) {
        this.service = service;
        this.annexService = annexService;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract — fetch / render / filter / create
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<SubjectMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected PaginatedResponseDto<? extends SubjectMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var r = service.findAllFilteredByCriteria(criteria, page, size);
        return r != null ? r.getBody() : null;
    }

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
    protected Component renderItem(SubjectMinDto item) {
        return new SubjectCard(this, item, this::refresh);
    }

    /**
     * Table mode: the same page as the cards; row actions are the ones of the card.
     * The removed {@code weeklyHours} / {@code coefficient} columns are
     * replaced by their per-level counterparts in the details dialog.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<SubjectMinDto> grid) {
        grid.addColumn(SubjectMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true)
                .setSortable(true);
        grid.addColumn(SubjectMinDto::getName).setHeader(I18n.t("grid.col.name")).setAutoWidth(true).setFlexGrow(1)
                .setSortable(true);
        grid.addColumn(s -> nz(s.getCategory())).setHeader(I18n.t("grid.col.category"))
                .setAutoWidth(true);
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.status"), SubjectMinDto::getStatus, "subject.status");
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(SubjectMinDto s, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(s.getName(), lower)
                || contains(s.getCode(), lower)
                || contains(s.getCategory(), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    @Override
    protected void openCreateDialog() {
        new CreateSubjectDialog(this, service, annexService, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"subject-view"};
    }

    /**
     * Metadata-driven filter bar. {@code status} is still an enum criterion —
     * its nested simple name {@code "Types"} needs the explicit hint.
     * {@code category} is stored as a {@code SUBCAT} annex code (plain
     * {@link String}); the {@link FilterBar} hint map is enum-only, so it is
     * intentionally not hinted here — the field falls through to the default
     * {@code TextField} control and is filtered as free text (contains
     * match, see {@code buildClause}).
     * {@code coefficient} is no longer a criterion — it lives per level.
     */
    @Override
    protected Component buildAdditionalToolbar() {
        Map<String, String> criteria = fetchCriteriaMetadata();

        FilterBar bar = new FilterBar(
                criteria,
                List.of(),
                Map.of(
                        "status", IEnumSubjectStatus.Types.class
                ));
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
        return bar;
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String getTitleKey() {
        return "subject.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "subject.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "subject.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "subject.view.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "subject.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "subject.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.BOOK;
    }

    @Override
    protected String getLoadErrorKey() {
        return "subject.view.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("subject.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  View-level actions (invoked from SubjectCard)
    // ══════════════════════════════════════════════════════════════

    public void deleteSubject(SubjectMinDto dto) {
        new DeleteSubjectDialog(this, service, dto, this::refresh).open();
    }

    public void archiveSubject(SubjectMinDto dto) {
        showLoading(true);
        try {
            SubjectDto full = fetchFull(dto);
            full.setStatus(IEnumSubjectStatus.Types.ARCHIVED);
            service.update(full.getId(), full);
            refresh();
            Notification.show(I18n.t("subject.archive.success", dto.getName()),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("subject.archive.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    /**
     * Creates a copy of the catalogue entry. The per-level plan is copied
     * as well — the new subject gets the same {@code weeklyHours} /
     * {@code coefficient} per level until the user edits them.
     */
    public void duplicateSubject(SubjectMinDto dto) {
        showLoading(true);
        try {
            SubjectDto original = fetchFull(dto);
            SubjectDto copy = SubjectDto.builder()
                    .code(buildDuplicatedCode(dto.getCode()))
                    .name(dto.getName() != null ? dto.getName() + " (copie)" : "Copie")
                    .category(dto.getCategory())
                    .status(IEnumSubjectStatus.Types.ACTIVE)
                    .description(original.getDescription())
                    .subjectForLevels(copyLevels(original))
                    .build();

            service.create(copy);
            refresh();
            Notification.show(I18n.t("subject.duplicate.success", dto.getName()),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("subject.duplicate.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private List<eu.isygoit.dto.data.SubjectForLevelDto> copyLevels(SubjectDto original) {
        List<eu.isygoit.dto.data.SubjectForLevelDto> copy = new ArrayList<>();
        if (original.getSubjectForLevels() == null) return copy;
        for (var sfl : original.getSubjectForLevels()) {
            copy.add(eu.isygoit.dto.data.SubjectForLevelDto.builder()
                    .schoolLevel(sfl.getSchoolLevel())
                    .schoolLevelName(sfl.getSchoolLevelName())
                    .weeklyHours(sfl.getWeeklyHours())
                    .coefficient(sfl.getCoefficient())
                    .build());
        }
        return copy;
    }

    private String buildDuplicatedCode(String original) {
        String base = (original != null && !original.isBlank()) ? original : "SUB";
        String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return base + "-" + suffix;
    }

    public void openDetailsDialog(SubjectMinDto dto) {
        new SubjectDetailsViewDialog(fetchFull(dto)).open();
    }

    public void updateSubject(SubjectMinDto dto) {
        new UpdateSubjectDialog(this, service, annexService, fetchFull(dto), this::refresh).open();
    }

    public void openUpdateDialog(SubjectMinDto dto) {
        updateSubject(dto);
    }

    private SubjectDto fetchFull(SubjectMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load subject {} details", dto.getId(), e);
        }
        return SubjectDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .name(dto.getName())
                .category(dto.getCategory())
                .status(dto.getStatus())
                .subjectForLevels(new ArrayList<>())
                .build();
    }
}