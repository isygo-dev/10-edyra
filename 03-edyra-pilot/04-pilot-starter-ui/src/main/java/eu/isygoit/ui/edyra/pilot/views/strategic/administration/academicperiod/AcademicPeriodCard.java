package eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class AcademicPeriodCard extends BaseCard<AdministrationView, Void> {

    private final AcademicPeriodDto period;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public AcademicPeriodCard(AdministrationView parentView, AcademicPeriodDto period, Runnable onRefresh) {
        super(parentView, null);
        this.period = period;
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

        Span nameSpan = buildTitleSpan(period.getName(), period.getName());
        nameSpan.addClassName("card__title");

        Span typeSpan = new Span(period.getType());
        typeSpan.getStyle().set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)");

        String activeLabel = period.getActive() ? I18n.t("common.active") : I18n.t("common.inactive");
        Span activeChip = buildActiveChip(activeLabel, period.getActive());

        titleRow.add(nameSpan, typeSpan, activeChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("period.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(period));

        Button editBtn = createEditButton(I18n.t("period.edit.tooltip"),
                () -> parentView.openPeriodUpdateDialog(period));
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("period.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deletePeriod(period));
        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String start = period.getStartDate() != null ? period.getStartDate().format(formatter) : "-";
        String end = period.getEndDate() != null ? period.getEndDate().format(formatter) : "-";

        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("period.field.start"), start));
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("period.field.end"), end));
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR_CLOCK, I18n.t("period.field.schoolYear"), String.valueOf(period.getSchoolYearId())));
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

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}