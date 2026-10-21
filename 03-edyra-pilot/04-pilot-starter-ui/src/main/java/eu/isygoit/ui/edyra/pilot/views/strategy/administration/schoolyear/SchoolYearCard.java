package eu.isygoit.ui.edyra.pilot.views.strategy.administration.schoolyear;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;

import java.util.List;

public class SchoolYearCard extends BaseCard<AdministrationView, Void> {

    private final SchoolYearMinDto year;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public SchoolYearCard(AdministrationView parentView, SchoolYearMinDto year, Runnable onRefresh) {
        super(parentView, null);
        this.year = year;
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

        Span nameSpan = buildTitleSpan(year.getName(), year.getName());
        nameSpan.addClassName("card__title");

        // Active chip
        String activeLabel = IEnumEnabledBinaryStatus.Types.ENABLED.equals(year.getStatus()) ? I18n.t("school.year.active") : I18n.t("school.year.inactive");
        Span activeChip = buildActiveChip(activeLabel, IEnumEnabledBinaryStatus.Types.ENABLED.equals(year.getStatus()));

        titleRow.add(nameSpan, activeChip);
        titleRow.expand(nameSpan);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("school.year.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(year));

        Button editBtn = createEditButton(I18n.t("school.year.edit.tooltip"),
                () -> parentView.openUpdateDialog(year));

        Button toggleBtn = createToggleButton(
                year.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED,
                I18n.t("school.year.toggle.enable.tooltip"),
                I18n.t("school.year.toggle.disable.tooltip"),
                () -> parentView.toggleActiveSchoolYear(year)
        );

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("school.year.delete.tooltip"));
        deleteBtn.addClickListener(e -> parentView.deleteSchoolYear(year));

        return List.of(detailsBtn, editBtn, toggleBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        String start = year.getStartDate() != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(year.getStartDate())) : "-";
        String end = year.getEndDate() != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(year.getEndDate())) : "-";

        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("school.year.start"), start));
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("school.year.end"), end));

        // File count row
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
        return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                label, active ? "ACTIVE" : "INACTIVE");
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }

    /**
     * Business code as the primary line of the card, with a copy button.
     */
    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, year.getCode());
    }
}
