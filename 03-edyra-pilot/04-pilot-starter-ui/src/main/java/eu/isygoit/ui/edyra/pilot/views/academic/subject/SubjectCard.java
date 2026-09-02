package eu.isygoit.ui.edyra.pilot.views.academic.subject;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

public class SubjectCard extends BaseCard<SubjectView, Void> {

    private final SubjectDto subject;
    private final Runnable onRefresh;

    private Span titleSpan;
    private Span statusChip;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public SubjectCard(SubjectView parentView, SubjectDto subject, Runnable onRefresh) {
        super(parentView, null);
        this.subject = subject;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.addClassName("subject-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "subject-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);
        left.addClassName("subject-card__title-row");

        String displayName = subject.getCode() + " - " + subject.getName();
        titleSpan = buildTitleSpan(displayName, displayName);

        statusChip = buildStatusChip(subject.getStatus().name(), subject.getStatus().name());
        applyChipColor(statusChip, ChipColor.fromStatus(subject.getStatus().name()));

        left.add(titleSpan, statusChip);
        return left;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("subject.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(subject));

        Button editBtn = createEditButton(I18n.t("subject.card.edit.tooltip"), () -> parentView.openUpdateDialog(subject));

        Button archiveBtn = createIconButton(VaadinIcon.ARCHIVE, I18n.t("subject.card.archive.tooltip"));
        archiveBtn.addThemeVariants(ButtonVariant.LUMO_WARNING);
        archiveBtn.setVisible(subject.getStatus() == SubjectDto.SubjectStatus.ACTIVE);
        archiveBtn.addClickListener(e -> parentView.archiveSubject(subject));

        Button duplicateBtn = createIconButton(VaadinIcon.COPY, I18n.t("subject.card.duplicate.tooltip"));
        duplicateBtn.addClickListener(e -> parentView.duplicateSubject(subject));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("subject.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteSubject(subject));

        return List.of(detailsBtn, editBtn, archiveBtn, duplicateBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createIconRow(VaadinIcon.TAG, I18n.t("subject.card.code"), subject.getCode()));
        bodyContainer.add(createIconRow(VaadinIcon.CHART, I18n.t("subject.card.coefficient"), String.valueOf(subject.getCoefficient())));
        bodyContainer.add(createIconRow(VaadinIcon.FOLDER, I18n.t("subject.card.category"), subject.getCategory()));

        if (subject.getDescription() != null && !subject.getDescription().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.FILE_TEXT, I18n.t("subject.card.description"), subject.getDescription()));
        }
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("subject-card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("subject-card__row-label");

        Span valueSpan = new Span(value);
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("subject-card__row-value");
        valueSpan.getStyle().set("color", "var(--lumo-primary-text-color)");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // Rien de spécifique
    }
}