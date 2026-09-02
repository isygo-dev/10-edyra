package eu.isygoit.ui.edyra.pilot.views.strategy.administration.regulation;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;

import java.util.List;

public class RegulationCard extends BaseCard<AdministrationView, Void> {

    private final RegulationDto regulation;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public RegulationCard(AdministrationView parentView, RegulationDto regulation, Runnable onRefresh) {
        super(parentView, null);
        this.regulation = regulation;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("regulation-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "regulation-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card-title-row");

        Span nameSpan = buildTitleSpan(regulation.getKey(), regulation.getKey());
        nameSpan.addClassName("card-name");
        Span categorySpan = new Span(regulation.getCategory());
        categorySpan.addClassName("card-sub");
        Span activeChip = buildStatusChip(
                regulation.getActive() ? I18n.t("common.active") : I18n.t("common.inactive"),
                regulation.getActive() ? I18n.t("common.active") : I18n.t("common.inactive")
        );
        applyChipColor(activeChip, regulation.getActive() ? ChipColor.SUCCESS : ChipColor.NEUTRAL);
        titleRow.add(nameSpan, categorySpan, activeChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("regulation.edit.tooltip"), () -> parentView.openRegulationUpdateDialog(regulation));
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("regulation.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteRegulation(regulation));
        return List.of(editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        bodyContainer.add(createInfoRow(I18n.t("regulation.field.value"), regulation.getValue()));
        bodyContainer.add(createInfoRow(I18n.t("regulation.field.description"), regulation.getDescription()));
    }

    private HorizontalLayout createInfoRow(String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");
        Span labelSpan = new Span(label);
        labelSpan.addClassName("meta-label");
        row.add(labelSpan);
        Span valSpan = new Span(value != null ? value : "-");
        valSpan.addClassName("meta-value");
        row.add(valSpan);
        row.expand(valSpan);
        return row;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {}
}