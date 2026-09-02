package eu.isygoit.ui.edyra.pilot.views.strategy.administration.scoollevel;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;

import java.util.List;

public class SchoolLevelCard extends BaseCard<AdministrationView, Void> {

    private final SchoolLevelDto level;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public SchoolLevelCard(AdministrationView parentView, SchoolLevelDto level, Runnable onRefresh) {
        super(parentView, null);
        this.level = level;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("level-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "school-level-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card-title-row");

        Span nameSpan = buildTitleSpan(level.getName(), level.getName());
        nameSpan.addClassName("card-name");
        Span cycleSpan = new Span(level.getCycle());
        cycleSpan.addClassName("card-sub");

        titleRow.add(nameSpan, cycleSpan);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("level.edit.tooltip"), () -> parentView.openLevelUpdateDialog(level));
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("level.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteLevel(level));
        return List.of(editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        bodyContainer.add(createInfoRow(I18n.t("level.field.code"), level.getCode()));
        bodyContainer.add(createInfoRow(I18n.t("level.field.order"), String.valueOf(level.getOrderIndex())));
        bodyContainer.add(createInfoRow(I18n.t("level.field.active"), level.getActive() ? I18n.t("common.yes") : I18n.t("common.no")));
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
        Span valSpan = new Span(value);
        valSpan.addClassName("meta-value");
        row.add(valSpan);
        row.expand(valSpan);
        return row;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {}
}