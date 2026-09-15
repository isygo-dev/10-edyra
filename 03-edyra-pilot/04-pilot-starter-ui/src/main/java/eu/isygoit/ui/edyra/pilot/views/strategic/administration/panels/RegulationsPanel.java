package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.dto.data.RegulationMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.RegulationCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.CreateRegulationDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.DeleteRegulationDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.RegulationDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.UpdateRegulationDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

@Slf4j
public class RegulationsPanel extends BaseAdministrationPanel<RegulationMinDto> {

    private final RegulationServiceApi service;
    private final AdministrationView parentView;

    public RegulationsPanel(AdministrationView parentView,
                            RegulationServiceApi service,
                            Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    // ==================================================================
    // BaseAdministrationPanel overrides
    // ==================================================================

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("regulation.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("regulation.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("regulation.load.error");
    }

    @Override
    protected List<RegulationMinDto> fetchItems() {
        ResponseEntity<PaginatedResponseDto<RegulationMinDto>> response =
                service.findAll(0, 1000);
        if (response.getStatusCode().is2xxSuccessful()
                && response.getBody() != null
                && response.getBody().getContent() != null) {
            return response.getBody().getContent();
        }
        return Collections.emptyList();
    }

    @Override
    protected String getSearchKey(RegulationMinDto item) {
        return item.getKey();
    }

    @Override
    protected Component createCard(RegulationMinDto item) {
        return new RegulationCard(parentView, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateRegulationDialog(this, service, this::refresh).open();
    }

    @Override
    public void deleteItem(RegulationMinDto minDto) {
        // Delete only needs the min projection (id + key)
        new DeleteRegulationDialog(this, service, minDto, this::refresh).open();
    }

    @Override
    public void updateItem(RegulationMinDto minDto) {
        RegulationDto fullDto = fetchFull(minDto);
        if (fullDto == null) {
            return;
        }
        new UpdateRegulationDialog(this, service, fullDto, this::refresh).open();
    }

    @Override
    public void viewItem(RegulationMinDto item) {
        RegulationDto full = fetchFull(item);
        if (full == null) {
            return;
        }
        new RegulationDetailsViewDialog(full).open();
    }

    // ==================================================================
    // Helpers
    // ==================================================================

    /**
     * Fetch the full DTO (with {@code value}, {@code script}, I/O contract)
     * from a light list projection.
     */
    private RegulationDto fetchFull(RegulationMinDto min) {
        if (min == null || min.getId() == null) {
            return null;
        }
        ResponseEntity<RegulationDto> response = service.findById(min.getId());
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            return response.getBody();
        }
        log.warn("Unable to fetch full regulation for id={}", min.getId());
        return null;
    }
}