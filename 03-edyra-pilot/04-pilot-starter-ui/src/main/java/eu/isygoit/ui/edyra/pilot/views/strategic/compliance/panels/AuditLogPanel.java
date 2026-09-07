package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.panels;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import eu.isygoit.dto.compliance.AuditLogDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.ComplianceService;

import java.util.List;

/**
 * Panel displaying audit logs in a grid.
 */
public class AuditLogPanel extends VerticalLayout {

    private final ComplianceService service;
    private final Grid<AuditLogDto> grid = new Grid<>();
    private final TextField searchField = new TextField();

    public AuditLogPanel(ComplianceService service) {
        this.service = service;
        setPadding(true);
        setSpacing(true);
        setWidthFull();

        searchField.setPlaceholder(I18n.t("audit.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> refresh());

        Div toolbar = new Div();
        toolbar.addClassName("audit-toolbar");
        toolbar.add(searchField);
        add(toolbar);

        grid.setWidthFull();
        grid.setHeight("500px");
        grid.addColumn(AuditLogDto::getTimestamp)
                .setHeader(I18n.t("audit.field.timestamp"))
                .setWidth("180px")
                .setSortable(true);
        grid.addColumn(AuditLogDto::getUserName)
                .setHeader(I18n.t("audit.field.user"))
                .setWidth("150px");
        grid.addColumn(AuditLogDto::getAction)
                .setHeader(I18n.t("audit.field.action"))
                .setWidth("180px");
        grid.addColumn(AuditLogDto::getTarget)
                .setHeader(I18n.t("audit.field.target"))
                .setFlexGrow(1);
        grid.addColumn(log -> I18n.t("audit.result." + log.getResult()))
                .setHeader(I18n.t("audit.field.result"))
                .setWidth("100px");
        grid.addColumn(AuditLogDto::getDetails)
                .setHeader(I18n.t("audit.field.details"))
                .setFlexGrow(1);

        add(grid);
        refresh();
    }

    public void refresh() {
        String search = searchField.getValue();
        List<AuditLogDto> logs;
        if (search == null || search.isEmpty()) {
            logs = service.findAllAuditLogs();
        } else {
            logs = service.searchAuditLogs(search);
        }
        grid.setItems(logs);
    }
}