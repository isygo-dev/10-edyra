package eu.isygoit.ui.edyra.pilot.views.strategy.compliance.panels;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.compliance.ComplianceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.ComplianceService;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.compliance.ComplianceCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.compliance.dialog.CreateComplianceDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ComplianceListPanel extends VerticalLayout {

    private final ComplianceService service;
    private final Runnable onUpdateStats;

    private final Div cardsContainer = new Div();
    private final TextField searchField = new TextField();
    private final Button addButton = new Button(I18n.t("compliance.add.button"), new Icon(VaadinIcon.PLUS_CIRCLE));

    private List<ComplianceDto> allItems = new ArrayList<>();
    private List<ComplianceDto> currentItems = new ArrayList<>();

    public ComplianceListPanel(ComplianceService service, Runnable onUpdateStats) {
        this.service = service;
        this.onUpdateStats = onUpdateStats;

        setPadding(true);
        setSpacing(true);
        setWidthFull();

        HorizontalLayout toolbar = buildToolbar();
        add(toolbar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("compliance-grid");
        add(cardsContainer);

        searchField.setPlaceholder(I18n.t("compliance.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterItems());

        addButton.addClickListener(e -> openCreateDialog());

        refresh();
    }

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setSpacing(true);
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("compliance-toolbar");

        searchField.setWidth("220px");
        searchField.addClassName("toolbar-search");
        addButton.addClassName("toolbar-add-btn");

        HorizontalLayout left = new HorizontalLayout(searchField);
        HorizontalLayout right = new HorizontalLayout(addButton);
        toolbar.add(left, right);
        return toolbar;
    }

    public void refresh() {
        allItems = service.findAllCompliance();
        filterItems();
        if (onUpdateStats != null) onUpdateStats.run();
    }

    private void filterItems() {
        String search = searchField.getValue();
        if (search == null || search.isEmpty()) {
            currentItems = new ArrayList<>(allItems);
        } else {
            String lower = search.toLowerCase();
            currentItems = allItems.stream()
                    .filter(item -> item.getName().toLowerCase().contains(lower) ||
                            item.getCode().toLowerCase().contains(lower))
                    .collect(Collectors.toList());
        }
        renderCards();
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentItems.isEmpty()) {
            Div empty = new Div();
            empty.addClassName(LumoUtility.TextAlignment.CENTER);
            empty.addClassName(LumoUtility.Padding.XLARGE);
            empty.add(new H4(I18n.t("compliance.empty.title")),
                    new Paragraph(I18n.t("compliance.empty.description")));
            cardsContainer.add(empty);
            return;
        }
        for (ComplianceDto dto : currentItems) {
            ComplianceCard card = new ComplianceCard(this, service, dto, this::refresh);
            cardsContainer.add(card);
        }
    }

    private void openCreateDialog() {
        new CreateComplianceDialog(service, this::refresh).open();
    }
}