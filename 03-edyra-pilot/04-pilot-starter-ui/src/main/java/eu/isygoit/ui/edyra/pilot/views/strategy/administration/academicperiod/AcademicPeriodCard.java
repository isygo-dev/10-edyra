package eu.isygoit.ui.edyra.pilot.views.strategy.administration.academicperiod;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;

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

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("period-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "academic-period-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card-title-row");

        Span nameSpan = buildTitleSpan(period.getName(), period.getName());
        nameSpan.addClassName("card-name");
        Span typeSpan = new Span(period.getType());
        typeSpan.addClassName("card-sub");
        Span activeChip = buildStatusChip(
                period.getActive() ? I18n.t("common.active") : I18n.t("common.inactive"),
                period.getActive() ? I18n.t("common.active") : I18n.t("common.inactive")
        );
        applyChipColor(activeChip, period.getActive() ? ChipColor.SUCCESS : ChipColor.NEUTRAL);
        titleRow.add(nameSpan, typeSpan, activeChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("period.edit.tooltip"), () -> parentView.openPeriodUpdateDialog(period));
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("period.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deletePeriod(period));
        return List.of(editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String start = period.getStartDate() != null ? period.getStartDate().format(formatter) : "-";
        String end = period.getEndDate() != null ? period.getEndDate().format(formatter) : "-";
        bodyContainer.add(createInfoRow(I18n.t("period.field.start"), start));
        bodyContainer.add(createInfoRow(I18n.t("period.field.end"), end));
        bodyContainer.add(createInfoRow(I18n.t("period.field.schoolYear"), String.valueOf(period.getSchoolYearId())));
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