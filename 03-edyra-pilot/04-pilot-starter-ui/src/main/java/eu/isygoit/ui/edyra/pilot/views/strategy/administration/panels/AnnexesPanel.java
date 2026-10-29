package eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.Grid;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.data.AnnexDto;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.annex.AnnexCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.annex.dialog.CreateAnnexDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.annex.dialog.DeleteAnnexDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.annex.dialog.AnnexDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.annex.dialog.UpdateAnnexDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class AnnexesPanel extends BaseAdministrationPanel<AnnexDto> {

    private final AdministrationView parentView;
    private final AnnexServiceApi service;

    public AnnexesPanel(AdministrationView parentView,
                        AnnexServiceApi service,
                        Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    // ──────────────────────────────────────────────────────────────
    // Filters — metadata-driven
    // ──────────────────────────────────────────────────────────────

    @Override
    protected Component buildAdditionalFilters() {
        FilterBar bar = new FilterBar(fetchCriteriaMetadata(), List.of(), getEnumHints());
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
        return bar;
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
    protected Map<String, Class<? extends Enum<?>>> getEnumHints() {
        return Map.of("language", IEnumLanguage.Types.class);
    }

    @Override
    protected List<? extends AnnexDto> fetchFilteredItems(String criteria) {
        var response = service.findAllFilteredByCriteria(criteria, 0, 1000);
        return extractContent(response);
    }

    // ──────────────────────────────────────────────────────────────
    // Base contract
    // ──────────────────────────────────────────────────────────────

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("annex.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("annex.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("annex.load.error");
    }

    @Override
    protected List<AnnexDto> fetchItems() {
        ResponseEntity<List<AnnexDto>> response = service.findAllList();
        List<AnnexDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        return items.stream()
                .sorted(Comparator
                        .comparing(AnnexDto::getTableCode,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(AnnexDto::getAnnexOrder,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(a -> a.getLanguage() != null ? a.getLanguage().name() : "",
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override
    protected String getSearchKey(AnnexDto item) {
        return (item.getTableCode() != null ? item.getTableCode() : "")
                + " " + (item.getReference() != null ? item.getReference() : "")
                + " " + (item.getValue() != null ? item.getValue() : "")
                + " " + (item.getTranslated() != null ? item.getTranslated() : "");
    }

    @Override
    protected boolean configureTable(Grid<AnnexDto> grid) {
        grid.addColumn(AnnexDto::getTableCode)
                .setHeader(I18n.t("grid.col.table.code"))
                .setAutoWidth(true).setSortable(true);
        grid.addColumn(a -> a.getLanguage() != null
                        ? I18n.t("language." + a.getLanguage().name()) : "-")
                .setHeader(I18n.t("grid.col.language")).setAutoWidth(true);
        grid.addColumn(AnnexDto::getValue).setHeader(I18n.t("grid.col.value"))
                .setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(AnnexDto::getTranslated).setHeader(I18n.t("grid.col.translated"))
                .setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(AnnexDto::getReference).setHeader(I18n.t("grid.col.reference"))
                .setAutoWidth(true);
        grid.addColumn(AnnexDto::getAnnexOrder).setHeader(I18n.t("grid.col.order"))
                .setAutoWidth(true);
        table.cardActionsColumn(this::createCard);
        return true;
    }

    @Override
    protected Component createCard(AnnexDto item) {
        return new AnnexCard(parentView, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateAnnexDialog(this, service, this::refresh).open();
    }

    @Override
    public void deleteItem(AnnexDto item) {
        new DeleteAnnexDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(AnnexDto item) {
        AnnexDto full = fetchFull(item);
        if (full != null) {
            new UpdateAnnexDialog(this, service, full, this::refresh).open();
        }
    }

    @Override
    public void viewItem(AnnexDto item) {
        AnnexDto full = fetchFull(item);
        if (full != null) {
            new AnnexDetailsViewDialog(full).open();
        }
    }

    private AnnexDto fetchFull(AnnexDto min) {
        if (min == null || min.getId() == null) return null;
        ResponseEntity<AnnexDto> response = service.findById(min.getId());
        return response.getStatusCode().is2xxSuccessful() ? response.getBody() : null;
    }
}