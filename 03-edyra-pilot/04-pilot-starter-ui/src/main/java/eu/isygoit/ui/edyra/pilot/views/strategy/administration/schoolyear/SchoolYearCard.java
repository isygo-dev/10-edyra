package eu.isygoit.ui.edyra.pilot.views.strategy.administration.schoolyear;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class SchoolYearCard extends BaseCard<AdministrationView, Void> {

    private final SchoolYearDto year;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public SchoolYearCard(AdministrationView parentView, SchoolYearDto year, Runnable onRefresh) {
        super(parentView, null);
        this.year = year;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("school-year-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "school-year-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card-title-row");

        Span nameSpan = buildTitleSpan(year.getName(), year.getName());
        nameSpan.addClassName("card-name");
        Span activeChip = buildStatusChip(
                year.getActive() ? I18n.t("school.year.active") : I18n.t("school.year.inactive"),
                year.getActive() ? I18n.t("school.year.active") : I18n.t("school.year.inactive")
        );
        applyChipColor(activeChip, year.getActive() ? ChipColor.SUCCESS : ChipColor.NEUTRAL);

        titleRow.add(nameSpan, activeChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("school.year.edit.tooltip"), () -> parentView.openUpdateDialog(year));
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("school.year.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteSchoolYear(year));
        return List.of(editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String start = year.getStartDate() != null ? year.getStartDate().format(formatter) : "-";
        String end = year.getEndDate() != null ? year.getEndDate().format(formatter) : "-";

        bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("school.year.start"), start));
        bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("school.year.end"), end));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");

        Span labelSpan = new Span(label);
        labelSpan.addClassName("meta-label");
        Span valSpan = new Span(value);
        valSpan.addClassName("meta-value");

        row.add(icon.create());
        row.add(labelSpan);
        row.add(valSpan);
        row.expand(valSpan);
        return row;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}