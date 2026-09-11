package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;

import java.util.List;

public class SchoolLevelCard extends BaseCard<AdministrationView, Void> {

    private final SchoolLevelDto level;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public SchoolLevelCard(AdministrationView parentView, SchoolLevelDto level, Runnable onRefresh) {
        super(parentView, null);
        this.level = level;
        this.onRefresh = onRefresh;

        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        Span nameSpan = buildTitleSpan(level.getName(), level.getName());
        nameSpan.addClassName("card__title");

        String activeLabel = level.getActive() ? I18n.t("school.level.active") : I18n.t("school.level.inactive");
        Span activeChip = buildActiveChip(activeLabel, level.getActive());

        titleRow.add(nameSpan, activeChip);
        titleRow.expand(nameSpan);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("school.level.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(level));

        Button editBtn = createEditButton(I18n.t("school.level.edit.tooltip"),
                () -> parentView.openLevelUpdateDialog(level));

        Button toggleBtn = createToggleButton(
                level.getActive(),
                I18n.t("school.level.toggle.enable.tooltip"),
                I18n.t("school.level.toggle.disable.tooltip"),
                () -> parentView.toggleActiveSchoolLevel(level)
        );

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("school.level.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteLevel(level));

        return List.of(detailsBtn, editBtn, toggleBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createInfoRow(VaadinIcon.CODE, I18n.t("school.level.field.code"),
                level.getCode() != null ? level.getCode() : "-"));
        bodyContainer.add(createInfoRow(VaadinIcon.SORT, I18n.t("school.level.field.order"),
                level.getOrderIndex() != null ? String.valueOf(level.getOrderIndex()) : "-"));
        bodyContainer.add(createInfoRow(VaadinIcon.FILE,
                I18n.t("school.level.files"), String.valueOf(getFileCount())));
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    private Span buildActiveChip(String label, boolean active) {
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName(active ? "status-chip--active" : "status-chip--inactive");
        return chip;
    }

    private int getFileCount() {
        return level.getAdditionalFiles() != null ? level.getAdditionalFiles().size() : 0;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}